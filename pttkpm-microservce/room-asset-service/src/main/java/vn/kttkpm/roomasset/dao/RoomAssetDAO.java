package vn.kttkpm.roomasset.dao;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;
import vn.kttkpm.roomasset.model.RoomAsset;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

@Repository
public class RoomAssetDAO {
    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<RoomAsset> rowMapper = (rs, rowNum) -> {
        RoomAsset a = new RoomAsset();
        a.setId(rs.getInt("id"));
        a.setRoomId(rs.getInt("room_id"));
        a.setName(rs.getString("name"));
        a.setCategory(RoomAsset.Category.valueOf(rs.getString("category")));
        a.setQuantity(rs.getInt("quantity"));
        a.setAssetCondition(RoomAsset.Condition.valueOf(rs.getString("asset_condition")));
        a.setNotes(rs.getString("notes"));
        return a;
    };

    public RoomAssetDAO(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public int countByRoomId(int roomId) {
        Integer n = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM room_asset_service_asset WHERE room_id = ?",
                Integer.class,
                roomId
        );
        return n == null ? 0 : n;
    }

    public List<RoomAsset> findByRoomId(int roomId) {
        return jdbcTemplate.query(
                "SELECT * FROM room_asset_service_asset WHERE room_id = ? ORDER BY id",
                rowMapper,
                roomId
        );
    }

    public RoomAsset insert(RoomAsset a) {
        GeneratedKeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO room_asset_service_asset(room_id, name, category, quantity, asset_condition, notes) VALUES (?,?,?,?,?,?)",
                    Statement.RETURN_GENERATED_KEYS
            );
            ps.setInt(1, a.getRoomId());
            ps.setString(2, a.getName());
            ps.setString(3, a.getCategory().name());
            ps.setInt(4, a.getQuantity());
            ps.setString(5, a.getAssetCondition().name());
            ps.setString(6, a.getNotes());
            return ps;
        }, keyHolder);
        a.setId(keyHolder.getKey().intValue());
        return a;
    }

    public RoomAsset findById(int id) {
        try {
            return jdbcTemplate.queryForObject(
                    "SELECT * FROM room_asset_service_asset WHERE id = ?",
                    rowMapper,
                    id
            );
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    public void update(RoomAsset a) {
        jdbcTemplate.update(
                "UPDATE room_asset_service_asset SET name = ?, category = ?, quantity = ?, asset_condition = ?, notes = ? WHERE id = ?",
                a.getName(),
                a.getCategory().name(),
                a.getQuantity(),
                a.getAssetCondition().name(),
                a.getNotes(),
                a.getId()
        );
    }

    public void delete(int id) {
        jdbcTemplate.update("DELETE FROM room_asset_service_asset WHERE id = ?", id);
    }
}
