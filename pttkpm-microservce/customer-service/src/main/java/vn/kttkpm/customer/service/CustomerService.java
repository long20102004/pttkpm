package vn.kttkpm.customer.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import vn.kttkpm.customer.dao.CustomerDAO;
import vn.kttkpm.customer.dao.AuthDAO;
import vn.kttkpm.customer.model.Customer;

import java.time.LocalDate;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
public class CustomerService {
    private static final Logger log = LoggerFactory.getLogger(CustomerService.class);
    private final CustomerDAO customerDAO;
    private final AuthDAO authDAO;
    private final RestTemplate restTemplate;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    private final String bookingUrl;
    private final String roomUrl;
    private final String contractUrl;
    private final String depositUrl;
    private final String paymentUrl;
    private final String roomAssetUrl;

    public CustomerService(CustomerDAO customerDAO, AuthDAO authDAO, RestTemplate restTemplate, Environment env) {
        this.customerDAO = customerDAO;
        this.authDAO = authDAO;
        this.restTemplate = restTemplate;
        this.bookingUrl = env.getProperty("services.booking-url", "http://localhost:8081");
        this.roomUrl = env.getProperty("services.room-url", "http://localhost:8082");
        this.contractUrl = env.getProperty("services.contract-url", "http://localhost:8083");
        this.depositUrl = env.getProperty("services.deposit-url", "http://localhost:8084");
        this.paymentUrl = env.getProperty("services.payment-url", "http://localhost:8085");
        this.roomAssetUrl = env.getProperty("services.room-asset-url", "http://localhost:8087");
    }

    public Customer get(int id) {
        if (id <= 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "id must be > 0");
        Customer c = customerDAO.findById(id);
        if (c == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found: " + id);
        return c;
    }

    public Customer findByPhone(String phone) {
        if (phone == null || phone.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "phone is required");
        Customer c = customerDAO.findByPhone(phone.trim());
        if (c == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found (phone): " + phone);
        return c;
    }

    public List<Customer> searchByName(String q) {
        if (q == null || q.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "q is required");
        return customerDAO.searchByNameLike(q.trim());
    }

    public Customer createOrGet(String fullName, String phone) {
        if (fullName == null || fullName.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "fullName is required");
        if (phone == null || phone.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "phone is required");
        return customerDAO.upsertByPhone(fullName.trim(), phone.trim());
    }

    public AuthResult register(String fullName, String phone, String password) {
        if (fullName == null || fullName.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "fullName is required");
        if (phone == null || phone.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "phone is required");
        if (password == null || password.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "password is required");
        if (password.length() < 6) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "password must be >= 6 chars");

        Customer customer = customerDAO.upsertByPhone(fullName.trim(), phone.trim());
        String hash = passwordEncoder.encode(password);
        authDAO.upsertPasswordHash(customer.getId(), hash);
        return createSession(customer.getId());
    }

    public AuthResult login(String phone, String password) {
        if (phone == null || phone.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "phone is required");
        if (password == null || password.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "password is required");
        Customer c = customerDAO.findByPhone(phone.trim());
        if (c == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found (phone): " + phone);

        String hash = authDAO.findPasswordHash(c.getId());
        if (hash == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Account has no password (register first)");
        if (!passwordEncoder.matches(password, hash)) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid phone/password");
        return createSession(c.getId());
    }

    public Customer me(String token) {
        if (token == null || token.isBlank()) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing token");
        Integer customerId = authDAO.findCustomerIdByToken(token.trim(), Instant.now());
        if (customerId == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid/expired token");
        return get(customerId);
    }

    private AuthResult createSession(int customerId) {
        String token = UUID.randomUUID().toString().replace("-", "");
        Instant expiresAt = Instant.now().plus(30, ChronoUnit.DAYS);
        authDAO.createSession(token, customerId, expiresAt);
        return new AuthResult(customerId, token, expiresAt);
    }

    public CheckinResult checkIn(int bookingId, LocalDate checkInDate) {
        log.info("[customer-service] checkIn start bookingId={} checkInDate={}", bookingId, checkInDate);
        BookingResponse booking = getBooking(bookingId);

        LocalDate startDate = checkInDate;
        LocalDate endDate = booking.checkOutDate();
        if (startDate != null && endDate != null && !endDate.isAfter(startDate)) {
            endDate = startDate.plusDays(1);
        }

        CreateContractRequest contractReq = new CreateContractRequest(
                bookingId,
                booking.customerId(),
                booking.roomId(),
                startDate,
                endDate,
                booking.depositAmount(),
                booking.rentPrice()
        );

        ContractResponse contract;
        try {
            log.info("[customer-service] -> [contract-service] POST {}/api/contracts bookingId={}", contractUrl, bookingId);
            contract = post(contractUrl + "/api/contracts", contractReq, ContractResponse.class);
        } catch (org.springframework.web.client.HttpClientErrorException.BadRequest e) {
            throw new ResponseStatusException(
                    org.springframework.http.HttpStatus.BAD_REQUEST,
                    "Create contract failed: " + e.getResponseBodyAsString()
            );
        }

        CreateDepositRequest depositReq = new CreateDepositRequest(
                contract.id(),
                contract.depositAmount(),
                "PENDING"
        );
        log.info("[customer-service] -> [deposit-service] POST {}/api/deposits contractId={}", depositUrl, contract.id());
        DepositResponse deposit = post(depositUrl + "/api/deposits", depositReq, DepositResponse.class);

        log.info("[customer-service] -> [payment-service] POST {}/api/invoices contractId={}", paymentUrl, contract.id());
        CreateInvoiceRequest invoiceReq = new CreateInvoiceRequest(
                contract.id(),
                contract.totalAmount()
        );
        InvoiceResponse invoice = post(paymentUrl + "/api/invoices", invoiceReq, InvoiceResponse.class);

        OccupyRequest occupyReq = new OccupyRequest(booking.customerId(), contract.id());
        try {
            log.info("[customer-service] -> [room-service] POST {}/api/rooms/{}/occupy customerId={} contractId={}", roomUrl, booking.roomId(), booking.customerId(), contract.id());
            post(roomUrl + "/api/rooms/" + booking.roomId() + "/occupy", occupyReq, RoomResponse.class);
        } catch (org.springframework.web.client.HttpClientErrorException.Conflict e) {
            throw new ResponseStatusException(
                    org.springframework.http.HttpStatus.CONFLICT,
                    "Room already occupied: " + booking.roomId() + " (" + e.getResponseBodyAsString() + ")"
            );
        }

        CheckInBookingRequest checkInReq = new CheckInBookingRequest(contract.id(), invoice.id());
        log.info("[customer-service] -> [booking-service] POST {}/api/bookings/{}/checkin", bookingUrl, bookingId);
        post(bookingUrl + "/api/bookings/" + bookingId + "/checkin", checkInReq, BookingResponse.class);

        try {
            log.info("[customer-service] -> [room-asset-service] POST {}/api/rooms/{}/assets/initialize-defaults", roomAssetUrl, booking.roomId());
            restTemplate.exchange(
                    roomAssetUrl + "/api/rooms/" + booking.roomId() + "/assets/initialize-defaults",
                    HttpMethod.POST,
                    HttpEntity.EMPTY,
                    Object.class
            );
        } catch (org.springframework.web.client.ResourceAccessException ignored) {
            log.warn("[customer-service] room-asset-service unavailable (initialize-defaults skipped) roomId={}", booking.roomId());
        }

        log.info("[customer-service] checkIn done bookingId={} contractId={} depositId={} invoiceId={}",
                bookingId, contract.id(), deposit.id(), invoice.id());
        return new CheckinResult(
                bookingId,
                booking.customerId(),
                booking.roomId(),
                contract.id(),
                deposit.id(),
                invoice.id()
        );
    }

    private BookingResponse getBooking(int bookingId) {
        try {
            log.info("[customer-service] -> [booking-service] GET {}/api/bookings/{}", bookingUrl, bookingId);
            org.springframework.http.ResponseEntity<BookingResponse> resp =
                    restTemplate.getForEntity(bookingUrl + "/api/bookings/" + bookingId, BookingResponse.class);
            if (resp.getBody() == null) {
                throw new ResponseStatusException(resp.getStatusCode(), "Booking not found: " + bookingId);
            }
            return resp.getBody();
        } catch (org.springframework.web.client.HttpClientErrorException.NotFound e) {
            throw new ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "Booking not found: " + bookingId);
        }
    }

    private <T> T post(String url, Object request, Class<T> responseType) {
        return restTemplate.postForObject(url, request, responseType);
    }

    public record CheckinResult(
            int bookingId,
            int customerId,
            int roomId,
            int contractId,
            int depositId,
            int invoiceId
    ) {
    }

    public record AuthResult(int customerId, String token, Instant expiresAt) {}

    public record BookingResponse(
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
    }

    public record CreateContractRequest(
            int bookingId,
            int customerId,
            int roomId,
            LocalDate startDate,
            LocalDate endDate,
            long depositAmount,
            long totalAmount
    ) {
    }

    public record ContractResponse(
            int id,
            int bookingId,
            int customerId,
            int roomId,
            LocalDate startDate,
            LocalDate endDate,
            long depositAmount,
            long totalAmount
    ) {
    }

    public record CreateDepositRequest(int contractId, long amount, String status) {
    }

    public record DepositResponse(int id, int contractId, long amount, String status) {
    }

    public record CreateInvoiceRequest(int contractId, long amount) {
    }

    public record InvoiceResponse(int id, int contractId, long amount, String status) {
    }

    public record OccupyRequest(int customerId, int contractId) {
    }

    public record RoomResponse(int id, String roomNumber, String status, Integer currentCustomerId, Integer contractId) {
    }

    public record CheckInBookingRequest(int contractId, int invoiceId) {
    }
}
