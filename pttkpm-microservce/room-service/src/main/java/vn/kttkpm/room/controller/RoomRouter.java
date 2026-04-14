package vn.kttkpm.room.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.bind.annotation.*;
import vn.kttkpm.room.model.Room;
import vn.kttkpm.room.service.RoomService;

import java.util.List;

@RestController
@RequestMapping("/api")
public class RoomRouter {
    private final RoomService roomService;

    public RoomRouter(RoomService roomService) {
        this.roomService = roomService;
    }

    @PostMapping("/rooms")
    public RoomResponse createRoom(@RequestBody @Valid CreateRoomRequest req) {
        return toResponse(roomService.createRoom(req.roomNumber()));
    }

    @GetMapping("/rooms/{id}")
    public RoomResponse getRoom(@PathVariable int id) {
        return toResponse(roomService.getRoom(id));
    }

    @GetMapping("/rooms")
    public List<RoomResponse> listRooms(@RequestParam(name = "status", required = false) Room.Status status) {
        return roomService.listRooms(status).stream().map(RoomRouter::toResponse).toList();
    }

    @GetMapping("/rooms/by-number/{roomNumber}")
    public RoomResponse getRoomByNumber(@PathVariable String roomNumber) {
        return toResponse(roomService.getRoomByNumber(roomNumber));
    }

    @PostMapping("/rooms/{id}/occupy")
    public RoomResponse occupy(@PathVariable int id, @RequestBody @Valid OccupyRequest req) {
        return toResponse(roomService.occupyRoom(id, req.customerId(), req.contractId()));
    }

    private static RoomResponse toResponse(Room room) {
        return new RoomResponse(
                room.getId(),
                room.getRoomNumber(),
                room.getStatus(),
                room.getCurrentCustomerId(),
                room.getContractId()
        );
    }

    public record CreateRoomRequest(@NotNull String roomNumber) {
    }

    public record OccupyRequest(@NotNull int customerId, @NotNull int contractId) {
    }

    public record RoomResponse(
            int id,
            String roomNumber,
            Room.Status status,
            Integer currentCustomerId,
            Integer contractId
    ) {
    }
}

