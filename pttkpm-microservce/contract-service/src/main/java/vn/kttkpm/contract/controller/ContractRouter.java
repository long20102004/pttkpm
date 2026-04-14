package vn.kttkpm.contract.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.bind.annotation.*;
import vn.kttkpm.contract.model.Contract;
import vn.kttkpm.contract.service.ContractService;

import java.time.LocalDate;

@RestController
@RequestMapping("/api")
public class ContractRouter {
    private final ContractService contractService;

    public ContractRouter(ContractService contractService) {
        this.contractService = contractService;
    }

    @PostMapping("/contracts")
    public ContractResponse createContract(@RequestBody @Valid CreateContractRequest req) {
        Contract contract = contractService.createContract(
                req.bookingId(),
                req.customerId(),
                req.roomId(),
                req.startDate(),
                req.endDate(),
                req.depositAmount(),
                req.totalAmount()
        );
        return toResponse(contract);
    }

    private static ContractResponse toResponse(Contract contract) {
        return new ContractResponse(
                contract.getId(),
                contract.getBookingId(),
                contract.getCustomerId(),
                contract.getRoomId(),
                contract.getStartDate(),
                contract.getEndDate(),
                contract.getDepositAmount(),
                contract.getTotalAmount()
        );
    }

    public record CreateContractRequest(
            @NotNull int bookingId,
            @NotNull int customerId,
            @NotNull int roomId,
            @NotNull LocalDate startDate,
            @NotNull LocalDate endDate,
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
}

