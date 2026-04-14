package vn.kttkpm.deposit.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class Deposit {
    public enum Status {
        PENDING,
        PAID,
        RELEASED
    }

    public enum PaymentMethod {
        OFFLINE,
        ONLINE
    }

    private int id;
    private int contractId;
    private long amount;
    private Status status = Status.PENDING;
    private PaymentMethod paymentMethod;

    public Deposit(int id, int contractId, long amount, Status status, PaymentMethod paymentMethod) {
        this.id = id;
        this.contractId = contractId;
        this.amount = amount;
        this.status = status;
        this.paymentMethod = paymentMethod;
    }
}

