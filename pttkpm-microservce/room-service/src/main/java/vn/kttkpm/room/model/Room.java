package vn.kttkpm.room.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class Room {
    public enum Status {
        AVAILABLE,
        OCCUPIED
    }

    private int id;
    private String roomNumber;
    private Status status = Status.AVAILABLE;

    private Integer currentCustomerId;
    private Integer contractId;

    public Room(int id, String roomNumber) {
        this.id = id;
        this.roomNumber = roomNumber;
    }
}

