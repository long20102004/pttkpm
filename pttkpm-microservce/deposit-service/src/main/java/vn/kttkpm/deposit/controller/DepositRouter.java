package vn.kttkpm.deposit.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.bind.annotation.*;
import vn.kttkpm.deposit.model.Deposit;
import vn.kttkpm.deposit.service.DepositService;

@RestController
@RequestMapping("/api")
public class DepositRouter {
    private final DepositService depositService;

    public DepositRouter(DepositService depositService) {
        this.depositService = depositService;
    }

    @PostMapping("/deposits")
    public DepositResponse createDeposit(@RequestBody @Valid CreateDepositRequest req) {
        Deposit deposit = depositService.createDeposit(req.contractId(), req.amount(), req.status(), req.paymentMethod());
        return toResponse(deposit);
    }

    @GetMapping("/deposits/{id}")
    public DepositResponse get(@PathVariable int id) {
        return toResponse(depositService.getDeposit(id));
    }

    @PutMapping("/deposits/{id}/pay")
    public DepositResponse pay(@PathVariable int id, @RequestBody @Valid PayDepositRequest req) {
        return toResponse(depositService.payDeposit(id, req.paymentMethod()));
    }

    private static DepositResponse toResponse(Deposit deposit) {
        return new DepositResponse(
                deposit.getId(),
                deposit.getContractId(),
                deposit.getAmount(),
                deposit.getStatus(),
                deposit.getPaymentMethod()
        );
    }

    public record CreateDepositRequest(
            @NotNull int contractId,
            long amount,
            @NotNull Deposit.Status status,
            Deposit.PaymentMethod paymentMethod
    ) {
    }

    public record PayDepositRequest(
            @NotNull Deposit.PaymentMethod paymentMethod
    ) {
    }

    public record DepositResponse(
            int id,
            int contractId,
            long amount,
            Deposit.Status status,
            Deposit.PaymentMethod paymentMethod
    ) {
    }
}

