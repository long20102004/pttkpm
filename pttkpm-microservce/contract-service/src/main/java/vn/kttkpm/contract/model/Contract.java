package vn.kttkpm.contract.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
public class Contract {
    private int id;
    private int bookingId;
    private int customerId;
    private int roomId;

    private LocalDate startDate;
    private LocalDate endDate;

    private long depositAmount;
    private long totalAmount;

    public Contract(int id,
                     int bookingId,
                     int customerId,
                     int roomId,
                     LocalDate startDate,
                     LocalDate endDate,
                     long depositAmount,
                     long totalAmount) {
        this.id = id;
        this.bookingId = bookingId;
        this.customerId = customerId;
        this.roomId = roomId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.depositAmount = depositAmount;
        this.totalAmount = totalAmount;
    }
}

