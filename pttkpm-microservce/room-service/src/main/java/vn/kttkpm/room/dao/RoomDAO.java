package vn.kttkpm.room.dao;

import vn.kttkpm.room.model.Room;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

@Repository
public class RoomDAO {
    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Room> roomRowMapper = (rs, rowNum) -> {
        Room room = new Room();
        room.setId(rs.getInt("id"));
        room.setRoomNumber(rs.getString("room_number"));
        room.setStatus(Room.Status.valueOf(rs.getString("status")));
        room.setCurrentCustomerId((Integer) rs.getObject("current_customer_id"));
        room.setContractId((Integer) rs.getObject("contract_id"));
        return room;
    };

    public RoomDAO(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Room create(Room room) {
        GeneratedKeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO room_service_room(room_number, status, current_customer_id, contract_id) VALUES (?,?,?,?)",
                    Statement.RETURN_GENERATED_KEYS
            );
            ps.setString(1, room.getRoomNumber());
            ps.setString(2, room.getStatus().name());
            if (room.getCurrentCustomerId() == null) {
                ps.setNull(3, java.sql.Types.INTEGER);
            } else {
                ps.setInt(3, room.getCurrentCustomerId());
            }
            if (room.getContractId() == null) {
                ps.setNull(4, java.sql.Types.INTEGER);
            } else {
                ps.setInt(4, room.getContractId());
            }
            return ps;
        }, keyHolder);

        room.setId(keyHolder.getKey().intValue());
        return room;
    }

    public Room findById(int id) {
        try {
            return jdbcTemplate.queryForObject(
                    "SELECT * FROM room_service_room WHERE id = ?",
                    roomRowMapper,
                    id
            );
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    public Room findByRoomNumber(String roomNumber) {
        try {
            return jdbcTemplate.queryForObject(
                    "SELECT * FROM room_service_room WHERE room_number = ?",
                    roomRowMapper,
                    roomNumber
            );
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    public Room occupyRoom(int roomId, int customerId, int contractId) {
        jdbcTemplate.update(
                "UPDATE room_service_room SET status = ?, current_customer_id = ?, contract_id = ? WHERE id = ?",
                Room.Status.OCCUPIED.name(),
                customerId,
                contractId,
                roomId
        );
        return findById(roomId);
    }

    public List<Room> findAll(Room.Status status) {
        if (status == null) {
            return jdbcTemplate.query(
                    "SELECT * FROM room_service_room ORDER BY id DESC",
                    roomRowMapper
            );
        }
        return jdbcTemplate.query(
                "SELECT * FROM room_service_room WHERE status = ? ORDER BY id DESC",
                roomRowMapper,
                status.name()
        );
    }
}

