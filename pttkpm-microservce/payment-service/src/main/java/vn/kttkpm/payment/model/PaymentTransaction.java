package vn.kttkpm.payment.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
public class PaymentTransaction {
    public enum Status {
        REQUESTED,
        CALLBACK_RECEIVED
    }

    private int id;
    private int paymentId;
    private String provider;
    private String requestData;
    private String responseData;
    private Status status = Status.REQUESTED;
    private Instant createdAt;

    public PaymentTransaction(int id, int paymentId, String provider, String requestData, String responseData, Status status) {
        this.id = id;
        this.paymentId = paymentId;
        this.provider = provider;
        this.requestData = requestData;
        this.responseData = responseData;
        this.status = status;
    }
}

