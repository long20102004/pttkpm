package vn.kttkpm.payment.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.bind.annotation.*;
import vn.kttkpm.payment.model.Invoice;
import vn.kttkpm.payment.model.MonthlyInvoice;
import vn.kttkpm.payment.model.Payment;
import vn.kttkpm.payment.service.PaymentService;

import java.util.List;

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

    @PostMapping("/monthly-invoices")
    public MonthlyInvoiceResponse createMonthlyInvoice(@RequestBody @Valid CreateMonthlyInvoiceRequest req) {
        MonthlyInvoice invoice = paymentService.createOrGetMonthlyInvoice(req.contractId(), req.yearMonth(), req.amount());
        return MonthlyInvoiceResponse.from(invoice);
    }

    @GetMapping("/monthly-invoices")
    public List<MonthlyInvoiceResponse> listMonthlyInvoices(@RequestParam int contractId) {
        return paymentService.listMonthlyInvoices(contractId).stream().map(MonthlyInvoiceResponse::from).toList();
    }

    @PostMapping("/payments")
    public PaymentResponse initiatePayment(@RequestBody @Valid InitiatePaymentRequest req) {
        Payment payment = paymentService.initiatePayment(req.monthlyInvoiceId(), req.amount(), req.provider());
        return PaymentResponse.from(payment);
    }

    @PostMapping("/payments/{id}/callback")
    public PaymentResponse callback(@PathVariable int id, @RequestBody CallbackRequest req) {
        Payment payment = paymentService.handleCallback(id, req.status(), req.providerTransactionCode(), req.raw());
        return PaymentResponse.from(payment);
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

    public record CreateMonthlyInvoiceRequest(
            @NotNull int contractId,
            @NotNull String yearMonth,
            long amount
    ) {}

    public record MonthlyInvoiceResponse(
            int id,
            int contractId,
            String yearMonth,
            long amount,
            long paidAmount,
            MonthlyInvoice.Status status
    ) {
        static MonthlyInvoiceResponse from(MonthlyInvoice i) {
            return new MonthlyInvoiceResponse(i.getId(), i.getContractId(), i.getYearMonth(), i.getAmount(), i.getPaidAmount(), i.getStatus());
        }
    }

    public record InitiatePaymentRequest(
            @NotNull int monthlyInvoiceId,
            long amount,
            @NotNull String provider
    ) {}

    public record CallbackRequest(
            @NotNull String status,
            String providerTransactionCode,
            String raw
    ) {}

    public record PaymentResponse(
            int id,
            int monthlyInvoiceId,
            long amount,
            Payment.Status status,
            String provider,
            String providerTransactionCode,
            String redirectUrl
    ) {
        static PaymentResponse from(Payment p) {
            return new PaymentResponse(
                    p.getId(),
                    p.getMonthlyInvoiceId(),
                    p.getAmount(),
                    p.getStatus(),
                    p.getProvider(),
                    p.getProviderTransactionCode(),
                    p.getRedirectUrl()
            );
        }
    }
}

