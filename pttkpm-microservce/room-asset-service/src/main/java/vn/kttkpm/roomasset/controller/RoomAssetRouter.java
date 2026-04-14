package vn.kttkpm.roomasset.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import vn.kttkpm.roomasset.model.RoomAsset;
import vn.kttkpm.roomasset.service.RoomAssetService;

import java.util.List;

@RestController
@RequestMapping("/api")
public class RoomAssetRouter {
    private final RoomAssetService roomAssetService;

    public RoomAssetRouter(RoomAssetService roomAssetService) {
        this.roomAssetService = roomAssetService;
    }

    @GetMapping("/rooms/{roomId}/assets")
    public List<RoomAssetResponse> listByRoom(@PathVariable int roomId) {
        return roomAssetService.listByRoom(roomId).stream().map(RoomAssetResponse::from).toList();
    }

    @PostMapping("/rooms/{roomId}/assets")
    @ResponseStatus(HttpStatus.CREATED)
    public RoomAssetResponse create(@PathVariable int roomId, @RequestBody @Valid CreateRoomAssetRequest req) {
        RoomAsset a = roomAssetService.create(
                roomId,
                req.name(),
                req.category(),
                req.quantity(),
                req.assetCondition(),
                req.notes()
        );
        return RoomAssetResponse.from(a);
    }

    @PostMapping("/rooms/{roomId}/assets/initialize-defaults")
    public InitializeDefaultsResponse initializeDefaults(@PathVariable int roomId) {
        List<RoomAsset> list = roomAssetService.initializeDefaults(roomId);
        return new InitializeDefaultsResponse(roomId, list.size(), list.stream().map(RoomAssetResponse::from).toList());
    }

    @GetMapping("/room-assets/{id}")
    public RoomAssetResponse get(@PathVariable int id) {
        return RoomAssetResponse.from(roomAssetService.get(id));
    }

    @PutMapping("/room-assets/{id}")
    public RoomAssetResponse update(@PathVariable int id, @RequestBody @Valid UpdateRoomAssetRequest req) {
        RoomAsset a = roomAssetService.update(
                id,
                req.name(),
                req.category(),
                req.quantity(),
                req.assetCondition(),
                req.notes()
        );
        return RoomAssetResponse.from(a);
    }

    @DeleteMapping("/room-assets/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable int id) {
        roomAssetService.delete(id);
    }

    @GetMapping("/health")
    public String health() {
        return "ok";
    }

    public record CreateRoomAssetRequest(
            @NotNull String name,
            RoomAsset.Category category,
            @NotNull Integer quantity,
            RoomAsset.Condition assetCondition,
            String notes
    ) {
    }

    public record UpdateRoomAssetRequest(
            @NotNull String name,
            RoomAsset.Category category,
            @NotNull Integer quantity,
            RoomAsset.Condition assetCondition,
            String notes
    ) {
    }

    public record RoomAssetResponse(
            int id,
            int roomId,
            String name,
            RoomAsset.Category category,
            int quantity,
            RoomAsset.Condition assetCondition,
            String notes
    ) {
        static RoomAssetResponse from(RoomAsset a) {
            return new RoomAssetResponse(
                    a.getId(),
                    a.getRoomId(),
                    a.getName(),
                    a.getCategory(),
                    a.getQuantity(),
                    a.getAssetCondition(),
                    a.getNotes()
            );
        }
    }

    public record InitializeDefaultsResponse(int roomId, int createdCount, List<RoomAssetResponse> assets) {
    }
}
