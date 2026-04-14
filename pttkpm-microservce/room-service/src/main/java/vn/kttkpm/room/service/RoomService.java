package vn.kttkpm.room.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import vn.kttkpm.room.dao.RoomDAO;
import vn.kttkpm.room.model.Room;

import java.util.List;

@Service
public class RoomService {
    private final RoomDAO roomDAO;

    public RoomService(RoomDAO roomDAO) {
        this.roomDAO = roomDAO;
    }

    public Room createRoom(String roomNumber) {
        if (roomNumber == null || roomNumber.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "roomNumber is required");
        }
        Room room = new Room(0, roomNumber.trim());
        roomDAO.create(room);
        return room;
    }

    public Room getRoom(int id) {
        Room room = roomDAO.findById(id);
        if (room == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Room not found: " + id);
        }
        return room;
    }

    public Room getRoomByNumber(String roomNumber) {
        if (roomNumber == null || roomNumber.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "roomNumber is required");
        }
        Room room = roomDAO.findByRoomNumber(roomNumber.trim());
        if (room == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Room not found (roomNumber): " + roomNumber);
        }
        return room;
    }

    public Room occupyRoom(int roomId, int customerId, int contractId) {
        Room room = getRoom(roomId);
        if (room.getStatus() == Room.Status.OCCUPIED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Room already occupied: " + roomId);
        }
        return roomDAO.occupyRoom(roomId, customerId, contractId);
    }

    public List<Room> listRooms(Room.Status status) {
        return roomDAO.findAll(status);
    }
}

