package vn.kttkpm.roomasset.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import vn.kttkpm.roomasset.dao.RoomAssetDAO;
import vn.kttkpm.roomasset.model.RoomAsset;

import java.util.ArrayList;
import java.util.List;

@Service
public class RoomAssetService {
    private final RoomAssetDAO roomAssetDAO;

    public RoomAssetService(RoomAssetDAO roomAssetDAO) {
        this.roomAssetDAO = roomAssetDAO;
    }

    public List<RoomAsset> listByRoom(int roomId) {
        return roomAssetDAO.findByRoomId(roomId);
    }

    public RoomAsset get(int id) {
        RoomAsset a = roomAssetDAO.findById(id);
        if (a == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Room asset not found: " + id);
        }
        return a;
    }

    public RoomAsset create(int roomId, String name, RoomAsset.Category category, int quantity,
                            RoomAsset.Condition condition, String notes) {
        if (name == null || name.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "name is required");
        }
        if (quantity < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "quantity must be >= 1");
        }
        RoomAsset a = new RoomAsset();
        a.setRoomId(roomId);
        a.setName(name.trim());
        a.setCategory(category != null ? category : RoomAsset.Category.OTHER);
        a.setQuantity(quantity);
        a.setAssetCondition(condition != null ? condition : RoomAsset.Condition.GOOD);
        a.setNotes(notes);
        return roomAssetDAO.insert(a);
    }

    public RoomAsset update(int id, String name, RoomAsset.Category category, int quantity,
                            RoomAsset.Condition condition, String notes) {
        RoomAsset a = get(id);
        if (name == null || name.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "name is required");
        }
        if (quantity < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "quantity must be >= 1");
        }
        a.setName(name.trim());
        a.setCategory(category != null ? category : RoomAsset.Category.OTHER);
        a.setQuantity(quantity);
        a.setAssetCondition(condition != null ? condition : RoomAsset.Condition.GOOD);
        a.setNotes(notes);
        roomAssetDAO.update(a);
        return roomAssetDAO.findById(id);
    }

    public void delete(int id) {
        get(id);
        roomAssetDAO.delete(id);
    }

    public List<RoomAsset> initializeDefaults(int roomId) {
        if (roomAssetDAO.countByRoomId(roomId) > 0) {
            return roomAssetDAO.findByRoomId(roomId);
        }
        List<RoomAsset> created = new ArrayList<>();
        created.add(insertDefault(roomId, "Giường đôi", RoomAsset.Category.FURNITURE, 1, RoomAsset.Condition.GOOD, "Kiểm tra khi nhận phòng"));
        created.add(insertDefault(roomId, "Tủ quần áo", RoomAsset.Category.FURNITURE, 1, RoomAsset.Condition.GOOD, null));
        created.add(insertDefault(roomId, "TV", RoomAsset.Category.ELECTRONICS, 1, RoomAsset.Condition.GOOD, null));
        created.add(insertDefault(roomId, "Điều hòa", RoomAsset.Category.ELECTRONICS, 1, RoomAsset.Condition.GOOD, null));
        created.add(insertDefault(roomId, "Minibar / Tủ lạnh nhỏ", RoomAsset.Category.ELECTRONICS, 1, RoomAsset.Condition.GOOD, null));
        created.add(insertDefault(roomId, "Bàn làm việc + ghế", RoomAsset.Category.FURNITURE, 1, RoomAsset.Condition.GOOD, null));
        return created;
    }

    private RoomAsset insertDefault(int roomId, String name, RoomAsset.Category category, int qty,
                                    RoomAsset.Condition condition, String notes) {
        RoomAsset a = new RoomAsset();
        a.setRoomId(roomId);
        a.setName(name);
        a.setCategory(category);
        a.setQuantity(qty);
        a.setAssetCondition(condition);
        a.setNotes(notes);
        return roomAssetDAO.insert(a);
    }
}
