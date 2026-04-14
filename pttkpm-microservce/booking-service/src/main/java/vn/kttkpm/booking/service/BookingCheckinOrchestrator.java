package vn.kttkpm.booking.service;

import org.springframework.core.env.Environment;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import vn.kttkpm.booking.model.Booking;

import java.time.LocalDate;

@Service
public class BookingCheckinOrchestrator {
    private static final Logger log = LoggerFactory.getLogger(BookingCheckinOrchestrator.class);
    private final RestTemplate restTemplate;
    private final BookingService bookingService;

    private final String roomUrl;
    private final String contractUrl;
    private final String depositUrl;
    private final String paymentUrl;
    private final String roomAssetUrl;

    public BookingCheckinOrchestrator(RestTemplate restTemplate, BookingService bookingService, Environment env) {
        this.restTemplate = restTemplate;
        this.bookingService = bookingService;
        this.roomUrl = env.getProperty("services.room-url", "http://localhost:8082");
        this.contractUrl = env.getProperty("services.contract-url", "http://localhost:8083");
        this.depositUrl = env.getProperty("services.deposit-url", "http://localhost:8084");
        this.paymentUrl = env.getProperty("services.payment-url", "http://localhost:8085");
        this.roomAssetUrl = env.getProperty("services.room-asset-url", "http://localhost:8087");
    }

    public CheckinFullResponse checkInFull(int bookingId, LocalDate checkInDate, DepositPaymentMethod paymentMethod, Long depositAmountOverride) {
        log.info("[booking-service] checkin-full start bookingId={} checkInDate={} paymentMethod={} depositOverride={}",
                bookingId, checkInDate, paymentMethod, depositAmountOverride);
        Booking booking = bookingService.getBooking(bookingId);

        LocalDate startDate = checkInDate;
        LocalDate endDate = booking.getCheckOutDate();
        if (startDate != null && endDate != null && !endDate.isAfter(startDate)) {
            endDate = startDate.plusDays(1);
        }

        long depositAmount = depositAmountOverride != null ? depositAmountOverride : booking.getDepositAmount();
        if (depositAmount < 0) {
            throw new ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST, "depositAmount must be >= 0");
        }

        CreateContractRequest contractReq = new CreateContractRequest(
                bookingId,
                booking.getCustomerId(),
                booking.getRoomId(),
                startDate,
                endDate,
                depositAmount,
                booking.getRentPrice()
        );
        log.info("[booking-service] -> [contract-service] POST {}/api/contracts bookingId={} roomId={}", contractUrl, bookingId, booking.getRoomId());
        ContractResponse contract = post(contractUrl + "/api/contracts", contractReq, ContractResponse.class);

        CreateDepositRequest depositReq = new CreateDepositRequest(
                contract.id(),
                contract.depositAmount(),
                "PENDING",
                paymentMethod != null ? paymentMethod.name() : null
        );
        log.info("[booking-service] -> [deposit-service] POST {}/api/deposits contractId={}", depositUrl, contract.id());
        DepositResponse deposit = post(depositUrl + "/api/deposits", depositReq, DepositResponse.class);

        log.info("[booking-service] -> [payment-service] POST {}/api/invoices contractId={}", paymentUrl, contract.id());
        CreateInvoiceRequest invoiceReq = new CreateInvoiceRequest(contract.id(), contract.totalAmount());
        InvoiceResponse invoice = post(paymentUrl + "/api/invoices", invoiceReq, InvoiceResponse.class);

        OccupyRequest occupyReq = new OccupyRequest(booking.getCustomerId(), contract.id());
        log.info("[booking-service] -> [room-service] POST {}/api/rooms/{}/occupy customerId={} contractId={}", roomUrl, booking.getRoomId(), booking.getCustomerId(), contract.id());
        post(roomUrl + "/api/rooms/" + booking.getRoomId() + "/occupy", occupyReq, Object.class);

        Booking updated = bookingService.checkIn(bookingId, contract.id(), invoice.id());

        try {
            log.info("[booking-service] -> [room-asset-service] POST {}/api/rooms/{}/assets/initialize-defaults", roomAssetUrl, booking.getRoomId());
            restTemplate.exchange(
                    roomAssetUrl + "/api/rooms/" + booking.getRoomId() + "/assets/initialize-defaults",
                    HttpMethod.POST,
                    HttpEntity.EMPTY,
                    Object.class
            );
        } catch (org.springframework.web.client.ResourceAccessException ignored) {
            log.warn("[booking-service] room-asset-service unavailable (initialize-defaults skipped) roomId={}", booking.getRoomId());
        }

        log.info("[booking-service] checkin-full done bookingId={} contractId={} depositId={} invoiceId={}",
                bookingId, contract.id(), deposit.id(), invoice.id());
        return new CheckinFullResponse(
                BookingDTO.from(updated),
                contract,
                deposit,
                invoice
        );
    }

    private <T> T post(String url, Object req, Class<T> responseType) {
        try {
            return restTemplate.postForObject(url, req, responseType);
        } catch (org.springframework.web.client.HttpStatusCodeException e) {
            throw new ResponseStatusException(e.getStatusCode(), e.getResponseBodyAsString());
        }
    }

    public enum DepositPaymentMethod {OFFLINE, ONLINE}

    public record CreateContractRequest(
            int bookingId,
            int customerId,
            int roomId,
            LocalDate startDate,
            LocalDate endDate,
            long depositAmount,
            long totalAmount
    ) {}

    public record ContractResponse(
            int id,
            int bookingId,
            int customerId,
            int roomId,
            LocalDate startDate,
            LocalDate endDate,
            long depositAmount,
            long totalAmount
    ) {}

    public record CreateDepositRequest(int contractId, long amount, String status, String paymentMethod) {}

    public record DepositResponse(int id, int contractId, long amount, String status, String paymentMethod) {}

    public record CreateInvoiceRequest(int contractId, long amount) {}

    public record InvoiceResponse(int id, int contractId, long amount, String status) {}

    public record OccupyRequest(int customerId, int contractId) {}

    public record BookingDTO(
            int id,
            int customerId,
            int roomId,
            LocalDate checkOutDate,
            long depositAmount,
            long rentPrice,
            String status,
            Integer contractId,
            Integer invoiceId
    ) {
        static BookingDTO from(Booking b) {
            return new BookingDTO(
                    b.getId(),
                    b.getCustomerId(),
                    b.getRoomId(),
                    b.getCheckOutDate(),
                    b.getDepositAmount(),
                    b.getRentPrice(),
                    b.getStatus().name(),
                    b.getContractId(),
                    b.getInvoiceId()
            );
        }
    }

    public record CheckinFullResponse(
            BookingDTO booking,
            ContractResponse contract,
            DepositResponse deposit,
            InvoiceResponse invoice
    ) {}
}


