package vn.kttkpm.payment.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import vn.kttkpm.payment.dao.InvoiceDAO;
import vn.kttkpm.payment.dao.MonthlyInvoiceDAO;
import vn.kttkpm.payment.dao.PaymentDAO;
import vn.kttkpm.payment.dao.PaymentTransactionDAO;
import vn.kttkpm.payment.model.Invoice;
import vn.kttkpm.payment.model.MonthlyInvoice;
import vn.kttkpm.payment.model.Payment;
import vn.kttkpm.payment.model.PaymentTransaction;

import java.time.YearMonth;

@Service
public class PaymentService {
    private final InvoiceDAO invoiceDAO;
    private final MonthlyInvoiceDAO monthlyInvoiceDAO;
    private final PaymentDAO paymentDAO;
    private final PaymentTransactionDAO paymentTransactionDAO;

    public PaymentService(
            InvoiceDAO invoiceDAO,
            MonthlyInvoiceDAO monthlyInvoiceDAO,
            PaymentDAO paymentDAO,
            PaymentTransactionDAO paymentTransactionDAO
    ) {
        this.invoiceDAO = invoiceDAO;
        this.monthlyInvoiceDAO = monthlyInvoiceDAO;
        this.paymentDAO = paymentDAO;
        this.paymentTransactionDAO = paymentTransactionDAO;
    }

    public Invoice createPaidInvoice(int contractId, long amount) {
        if (contractId <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "contractId must be > 0");
        }
        if (amount < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "amount must be >= 0");
        }
        Invoice invoice = new Invoice(0, contractId, amount, Invoice.Status.PAID);
        return invoiceDAO.create(invoice);
    }

    public MonthlyInvoice createOrGetMonthlyInvoice(int contractId, String yearMonth, long amount) {
        if (contractId <= 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "contractId must be > 0");
        if (yearMonth == null || yearMonth.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "yearMonth is required");
        try {
            YearMonth.parse(yearMonth);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "yearMonth must be YYYY-MM");
        }
        if (amount < 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "amount must be >= 0");

        MonthlyInvoice existing = monthlyInvoiceDAO.findByContractAndMonth(contractId, yearMonth);
        if (existing != null) return existing;
        MonthlyInvoice invoice = new MonthlyInvoice(0, contractId, yearMonth, amount, 0, MonthlyInvoice.Status.UNPAID);
        return monthlyInvoiceDAO.create(invoice);
    }

    public java.util.List<MonthlyInvoice> listMonthlyInvoices(int contractId) {
        if (contractId <= 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "contractId must be > 0");
        return monthlyInvoiceDAO.listByContract(contractId);
    }

    public Payment initiatePayment(int monthlyInvoiceId, long amount, String provider) {
        if (monthlyInvoiceId <= 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "monthlyInvoiceId must be > 0");
        if (amount <= 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "amount must be > 0");
        if (provider == null || provider.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "provider is required");
        MonthlyInvoice invoice = monthlyInvoiceDAO.findById(monthlyInvoiceId);
        if (invoice == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "MonthlyInvoice not found: " + monthlyInvoiceId);

        long remaining = Math.max(0, invoice.getAmount() - invoice.getPaidAmount());
        if (remaining == 0) throw new ResponseStatusException(HttpStatus.CONFLICT, "Invoice already paid");
        if (amount > remaining) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "amount exceeds remaining: " + remaining);

        Payment p = new Payment(0, monthlyInvoiceId, amount, Payment.Status.PENDING, provider.trim());
        p.setRedirectUrl("https://third-party.example/pay?paymentId=PENDING");
        Payment created = paymentDAO.create(p);

        created.setRedirectUrl("https://third-party.example/pay?paymentId=" + created.getId());
        // store request placeholder
        paymentTransactionDAO.create(new PaymentTransaction(
                0,
                created.getId(),
                created.getProvider(),
                "{\"placeholder\":\"initiate\"}",
                null,
                PaymentTransaction.Status.REQUESTED
        ));
        return created;
    }

    public Payment handleCallback(int paymentId, String status, String providerTransactionCode, String raw) {
        if (paymentId <= 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "paymentId must be > 0");
        Payment payment = paymentDAO.findById(paymentId);
        if (payment == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment not found: " + paymentId);
        Payment.Status st;
        try {
            st = Payment.Status.valueOf(String.valueOf(status).trim().toUpperCase());
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "status must be SUCCESS|FAILED");
        }

        Payment updated = paymentDAO.updateStatus(paymentId, st, providerTransactionCode);
        paymentTransactionDAO.create(new PaymentTransaction(
                0,
                paymentId,
                payment.getProvider(),
                null,
                raw,
                PaymentTransaction.Status.CALLBACK_RECEIVED
        ));

        if (st == Payment.Status.SUCCESS) {
            MonthlyInvoice invoice = monthlyInvoiceDAO.findById(payment.getMonthlyInvoiceId());
            if (invoice != null) {
                long newPaid = invoice.getPaidAmount() + payment.getAmount();
                if (newPaid >= invoice.getAmount()) {
                    monthlyInvoiceDAO.updatePaid(invoice.getId(), invoice.getAmount(), MonthlyInvoice.Status.PAID);
                } else {
                    monthlyInvoiceDAO.updatePaid(invoice.getId(), newPaid, MonthlyInvoice.Status.PARTIALLY_PAID);
                }
            }
        }
        return updated;
    }
}

