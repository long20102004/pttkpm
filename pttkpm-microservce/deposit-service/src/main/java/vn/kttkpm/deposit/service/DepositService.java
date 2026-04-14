package vn.kttkpm.deposit.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import vn.kttkpm.deposit.dao.DepositDAO;
import vn.kttkpm.deposit.model.Deposit;

@Service
public class DepositService {
    private final DepositDAO depositDAO;

    public DepositService(DepositDAO depositDAO) {
        this.depositDAO = depositDAO;
    }

    public Deposit createDeposit(int contractId, long amount, Deposit.Status status, Deposit.PaymentMethod paymentMethod) {
        if (amount < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "deposit amount must be >= 0");
        }
        if (contractId <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "contractId must be > 0");
        }
        Deposit deposit = new Deposit(0, contractId, amount, status, paymentMethod);
        return depositDAO.create(deposit);
    }

    public Deposit payDeposit(int id, Deposit.PaymentMethod method) {
        if (id <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "id must be > 0");
        }
        if (method == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "paymentMethod is required");
        }
        Deposit existing = depositDAO.findById(id);
        if (existing == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Deposit not found: " + id);
        }
        if (existing.getStatus() == Deposit.Status.PAID) {
            return existing;
        }
        depositDAO.updatePayment(id, Deposit.Status.PAID, method);
        return depositDAO.findById(id);
    }

    public Deposit getDeposit(int id) {
        if (id <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "id must be > 0");
        }
        Deposit d = depositDAO.findById(id);
        if (d == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Deposit not found: " + id);
        }
        return d;
    }
}

