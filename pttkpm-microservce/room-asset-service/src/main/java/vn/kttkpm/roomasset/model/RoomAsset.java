package vn.kttkpm.roomasset.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class RoomAsset {
    public enum Category {
        FURNITURE,
        ELECTRONICS,
        OTHER
    }

    public enum Condition {
        GOOD,
        NEEDS_REPAIR,
        DAMAGED
    }

    private int id;
    private int roomId;
    private String name;
    private Category category = Category.OTHER;
    private int quantity = 1;
    private Condition assetCondition = Condition.GOOD;
    private String notes;
}
