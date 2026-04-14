package vn.kttkpm.payment.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
public class Payment {
    public enum Status {
        PENDING,
        SUCCESS,
        FAILED
    }

    private int id;
    private int monthlyInvoiceId;
    private long amount;
    private Status status = Status.PENDING;
    private String provider;
    private String providerTransactionCode;
    private String redirectUrl;
    private Instant createdAt;
    private Instant updatedAt;

    public Payment(int id, int monthlyInvoiceId, long amount, Status status, String provider) {
        this.id = id;
        this.monthlyInvoiceId = monthlyInvoiceId;
        this.amount = amount;
        this.status = status;
        this.provider = provider;
    }
}

