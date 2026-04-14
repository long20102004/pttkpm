package vn.kttkpm.payment.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import vn.kttkpm.payment.dao.InvoiceDAO;
import vn.kttkpm.payment.model.Invoice;

@Service
public class PaymentService {
    private final InvoiceDAO invoiceDAO;

    public PaymentService(InvoiceDAO invoiceDAO) {
        this.invoiceDAO = invoiceDAO;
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
}

