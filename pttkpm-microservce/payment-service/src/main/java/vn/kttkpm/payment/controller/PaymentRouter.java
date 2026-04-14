package vn.kttkpm.payment.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.bind.annotation.*;
import vn.kttkpm.payment.model.Invoice;
import vn.kttkpm.payment.service.PaymentService;

@RestController
@RequestMapping("/api")
public class PaymentRouter {
    private final PaymentService paymentService;

    public PaymentRouter(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/invoices")
    public InvoiceResponse createInvoice(@RequestBody @Valid CreateInvoiceRequest req) {
        Invoice invoice = paymentService.createPaidInvoice(req.contractId(), req.amount());
        return new InvoiceResponse(invoice.getId(), invoice.getContractId(), invoice.getAmount(), invoice.getStatus());
    }

    public record CreateInvoiceRequest(
            @NotNull int contractId,
            long amount
    ) {
    }

    public record InvoiceResponse(
            int id,
            int contractId,
            long amount,
            Invoice.Status status
    ) {
    }
}

