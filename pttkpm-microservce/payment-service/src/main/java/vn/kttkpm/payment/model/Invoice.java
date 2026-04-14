package vn.kttkpm.payment.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class Invoice {
    public enum Status {
        UNPAID,
        PAID
    }

    private int id;
    private int contractId;
    private long amount;
    private Status status = Status.PAID;

    public Invoice(int id, int contractId, long amount, Status status) {
        this.id = id;
        this.contractId = contractId;
        this.amount = amount;
        this.status = status;
    }
}

