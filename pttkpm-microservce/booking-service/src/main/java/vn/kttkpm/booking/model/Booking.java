package vn.kttkpm.booking.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
public class Booking {
    public enum Status {
        CONFIRMED,
        CHECKED_IN
    }

    private int id;
    private int customerId;
    private int roomId;
    private LocalDate checkOutDate;
    private long depositAmount;
    private long rentPrice;

    private Status status = Status.CONFIRMED;
    private Integer contractId;
    private Integer invoiceId;

    public Booking(int id, int customerId, int roomId, LocalDate checkOutDate, long depositAmount, long rentPrice) {
        this.id = id;
        this.customerId = customerId;
        this.roomId = roomId;
        this.checkOutDate = checkOutDate;
        this.depositAmount = depositAmount;
        this.rentPrice = rentPrice;
    }
}

