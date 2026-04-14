package vn.kttkpm.payment.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
public class MonthlyInvoice {
    public enum Status {
        UNPAID,
        PARTIALLY_PAID,
        PAID
    }

    private int id;
    private int contractId;
    private String yearMonth; // YYYY-MM
    private long amount;
    private long paidAmount;
    private Status status = Status.UNPAID;
    private Instant createdAt;
    private Instant updatedAt;

    public MonthlyInvoice(int id, int contractId, String yearMonth, long amount, long paidAmount, Status status) {
        this.id = id;
        this.contractId = contractId;
        this.yearMonth = yearMonth;
        this.amount = amount;
        this.paidAmount = paidAmount;
        this.status = status;
    }
}

