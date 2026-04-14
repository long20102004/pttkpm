package vn.kttkpm.customer.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.bind.annotation.*;
import vn.kttkpm.customer.model.Customer;
import vn.kttkpm.customer.service.CustomerService;

import java.time.LocalDate;
import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api")
public class CustomerRouter {
    private final CustomerService customerService;

    public CustomerRouter(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping("/auth/register")
    public AuthResponse register(@RequestBody @Valid RegisterRequest req) {
        CustomerService.AuthResult r = customerService.register(req.fullName(), req.phone(), req.password());
        return new AuthResponse(r.customerId(), r.token(), r.expiresAt());
    }

    @PostMapping("/auth/login")
    public AuthResponse login(@RequestBody @Valid LoginRequest req) {
        CustomerService.AuthResult r = customerService.login(req.phone(), req.password());
        return new AuthResponse(r.customerId(), r.token(), r.expiresAt());
    }

    @GetMapping("/auth/me")
    public CustomerResponse me(@RequestHeader(name = "X-Auth-Token", required = false) String token) {
        return CustomerResponse.from(customerService.me(token));
    }

    @GetMapping("/customers/{id}")
    public CustomerResponse get(@PathVariable int id) {
        return CustomerResponse.from(customerService.get(id));
    }

    @GetMapping("/customers/by-phone")
    public CustomerResponse findByPhone(@RequestParam String phone) {
        return CustomerResponse.from(customerService.findByPhone(phone));
    }

    @GetMapping("/customers/search")
    public List<CustomerResponse> searchByName(@RequestParam String q) {
        return customerService.searchByName(q).stream().map(CustomerResponse::from).toList();
    }

    @PostMapping("/customers")
    public CustomerResponse create(@RequestBody @Valid CreateCustomerRequest req) {
        return CustomerResponse.from(customerService.createOrGet(req.fullName(), req.phone()));
    }

    @PostMapping("/checkins")
    public CheckinResponse checkIn(@RequestBody @Valid CheckinRequest req) {
        CustomerService.CheckinResult r = customerService.checkIn(req.bookingId(), req.checkInDate());
        return new CheckinResponse(r.bookingId(), r.customerId(), r.roomId(), r.contractId(), r.depositId(), r.invoiceId());
    }

    public record CreateCustomerRequest(
            @NotNull String fullName,
            @NotNull String phone
    ) {
    }

    public record RegisterRequest(
            @NotNull String fullName,
            @NotNull String phone,
            @NotNull String password
    ) {}

    public record LoginRequest(
            @NotNull String phone,
            @NotNull String password
    ) {}

    public record CheckinRequest(
            @NotNull int bookingId,
            @NotNull LocalDate checkInDate
    ) {
    }

    public record CustomerResponse(
            int id,
            String fullName,
            String phone,
            String role,
            Instant createdAt
    ) {
        static CustomerResponse from(Customer c) {
            return new CustomerResponse(c.getId(), c.getFullName(), c.getPhone(), String.valueOf(c.getRole()), c.getCreatedAt());
        }
    }

    public record AuthResponse(
            int customerId,
            String token,
            Instant expiresAt
    ) {}

    public record CheckinResponse(
            int bookingId,
            int customerId,
            int roomId,
            int contractId,
            int depositId,
            int invoiceId
    ) {
    }
}

