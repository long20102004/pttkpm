package vn.kttkpm.booking.dao;

import vn.kttkpm.booking.model.Booking;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

@Repository
public class BookingDAO {
    private final JdbcTemplate jdbcTemplate;
    private final RowMapper<Booking> bookingRowMapper = (rs, rowNum) -> {
        Booking booking = new Booking();
        booking.setId(rs.getInt("id"));
        booking.setCustomerId(rs.getInt("customer_id"));
        booking.setRoomId(rs.getInt("room_id"));
        booking.setCheckOutDate(rs.getDate("check_out_date").toLocalDate());
        booking.setDepositAmount(rs.getLong("deposit_amount"));
        booking.setRentPrice(rs.getLong("rent_price"));
        booking.setStatus(Booking.Status.valueOf(rs.getString("status")));
        booking.setContractId((Integer) rs.getObject("contract_id"));
        booking.setInvoiceId((Integer) rs.getObject("invoice_id"));
        return booking;
    };

    public BookingDAO(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Booking create(Booking booking) {
        GeneratedKeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO booking_service_booking(customer_id, room_id, check_out_date, deposit_amount, rent_price, status, contract_id, invoice_id) " +
                            "VALUES (?,?,?,?,?,?,?,?)",
                    Statement.RETURN_GENERATED_KEYS
            );
            ps.setInt(1, booking.getCustomerId());
            ps.setInt(2, booking.getRoomId());
            ps.setDate(3, java.sql.Date.valueOf(booking.getCheckOutDate()));
            ps.setLong(4, booking.getDepositAmount());
            ps.setLong(5, booking.getRentPrice());
            ps.setString(6, booking.getStatus().name());
            if (booking.getContractId() == null) {
                ps.setNull(7, java.sql.Types.INTEGER);
            } else {
                ps.setInt(7, booking.getContractId());
            }
            if (booking.getInvoiceId() == null) {
                ps.setNull(8, java.sql.Types.INTEGER);
            } else {
                ps.setInt(8, booking.getInvoiceId());
            }
            return ps;
        }, keyHolder);

        booking.setId(keyHolder.getKey().intValue());
        return booking;
    }

    public Booking findById(int id) {
        try {
            return jdbcTemplate.queryForObject(
                    "SELECT * FROM booking_service_booking WHERE id = ?",
                    bookingRowMapper,
                    id
            );
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    public List<Booking> findByCustomerId(int customerId) {
        return jdbcTemplate.query(
                "SELECT * FROM booking_service_booking WHERE customer_id = ? ORDER BY id DESC",
                bookingRowMapper,
                customerId
        );
    }

    public Booking update(Booking booking) {
        jdbcTemplate.update(
                "UPDATE booking_service_booking SET status = ?, contract_id = ?, invoice_id = ? WHERE id = ?",
                booking.getStatus().name(),
                booking.getContractId(),
                booking.getInvoiceId(),
                booking.getId()
        );
        return booking;
    }

    public Booking updateCheckIn(int bookingId, int contractId, int invoiceId) {
        jdbcTemplate.update(
                "UPDATE booking_service_booking SET status = ?, contract_id = ?, invoice_id = ? WHERE id = ?",
                Booking.Status.CHECKED_IN.name(),
                contractId,
                invoiceId,
                bookingId
        );
        return findById(bookingId);
    }
}

