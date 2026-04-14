package vn.kttkpm.booking.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;
import vn.kttkpm.booking.model.Booking;
import vn.kttkpm.booking.service.BookingCheckinOrchestrator;
import vn.kttkpm.booking.service.BookingService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api")
public class BookingRouter {
    private static final Logger log = LoggerFactory.getLogger(BookingRouter.class);
    private final BookingService bookingService;
    private final BookingCheckinOrchestrator bookingCheckinOrchestrator;
    private final RestTemplate restTemplate;
    private final String roomUrl;

    public BookingRouter(BookingService bookingService, BookingCheckinOrchestrator bookingCheckinOrchestrator, RestTemplate restTemplate, Environment env) {
        this.bookingService = bookingService;
        this.bookingCheckinOrchestrator = bookingCheckinOrchestrator;
        this.restTemplate = restTemplate;
        this.roomUrl = env.getProperty("services.room-url", "http://localhost:8082");
    }

    @PostMapping("/bookings")
    public BookingResponse createBooking(@RequestBody @Valid CreateBookingRequest req) {
        log.info("[booking-service] createBooking customerId={} roomId={} checkOutDate={} depositAmount={} rentPrice={}",
                req.customerId(), req.roomId(), req.checkOutDate(), req.depositAmount(), req.rentPrice());
        RoomResponse room;
        try {
            log.info("[booking-service] -> [room-service] GET {}/api/rooms/{} (validate status before booking)", roomUrl, req.roomId());
            room = restTemplate.getForObject(roomUrl + "/api/rooms/" + req.roomId(), RoomResponse.class);
        } catch (org.springframework.web.client.HttpStatusCodeException e) {
            throw new ResponseStatusException(e.getStatusCode(), e.getResponseBodyAsString());
        } catch (org.springframework.web.client.ResourceAccessException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "room-service unavailable");
        }
        if (room == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Room not found: " + req.roomId());
        }
        if ("OCCUPIED".equalsIgnoreCase(String.valueOf(room.status()))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Room is OCCUPIED");
        }

        Booking booking = bookingService.createBooking(
                req.customerId(),
                req.roomId(),
                req.checkOutDate(),
                req.depositAmount(),
                req.rentPrice()
        );
        return toResponse(booking);
    }

    @GetMapping("/bookings/{id}")
    public BookingResponse getBooking(@PathVariable int id) {
        return toResponse(bookingService.getBooking(id));
    }

    @GetMapping("/bookings")
    public List<BookingResponse> list(@RequestParam int customerId) {
        return bookingService.listByCustomer(customerId).stream().map(BookingRouter::toResponse).toList();
    }

    @PostMapping("/bookings/{id}/checkin")
    public BookingResponse checkIn(@PathVariable int id,
                                     @RequestBody @Valid CheckInRequest req) {
        Booking booking = bookingService.checkIn(id, req.contractId(), req.invoiceId());
        return toResponse(booking);
    }

    @PostMapping("/bookings/{id}/checkin-full")
    public BookingCheckinOrchestrator.CheckinFullResponse checkInFull(@PathVariable int id,
                                                                      @RequestBody @Valid CheckinFullRequest req) {
        log.info("[booking-service] checkin-full request bookingId={} checkInDate={} paymentMethod={} depositAmountOverride={}",
                id, req.checkInDate(), req.depositPaymentMethod(), req.depositAmount());
        return bookingCheckinOrchestrator.checkInFull(
                id,
                req.checkInDate(),
                req.depositPaymentMethod(),
                req.depositAmount()
        );
    }

    private static BookingResponse toResponse(Booking booking) {
        return new BookingResponse(
                booking.getId(),
                booking.getCustomerId(),
                booking.getRoomId(),
                booking.getCheckOutDate(),
                booking.getDepositAmount(),
                booking.getRentPrice(),
                booking.getStatus(),
                booking.getContractId(),
                booking.getInvoiceId()
        );
    }

    public record CreateBookingRequest(
            @NotNull int customerId,
            @NotNull int roomId,
            @NotNull LocalDate checkOutDate,
            long depositAmount,
            long rentPrice
    ) {
    }

    public record CheckInRequest(
            @NotNull int contractId,
            @NotNull int invoiceId
    ) {
    }

    public record CheckinFullRequest(
            @NotNull LocalDate checkInDate,
            BookingCheckinOrchestrator.DepositPaymentMethod depositPaymentMethod,
            Long depositAmount
    ) {
    }

    public record BookingResponse(
            int id,
            int customerId,
            int roomId,
            LocalDate checkOutDate,
            long depositAmount,
            long rentPrice,
            Booking.Status status,
            Integer contractId,
            Integer invoiceId
    ) {
    }

    public record RoomResponse(int id, String roomNumber, String status) {
    }
}

