package vn.kttkpm.contract.dao;

import vn.kttkpm.contract.model.Contract;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;

@Repository
public class ContractDAO {
    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Contract> contractRowMapper = (rs, rowNum) -> {
        Contract contract = new Contract();
        contract.setId(rs.getInt("id"));
        contract.setBookingId(rs.getInt("booking_id"));
        contract.setCustomerId(rs.getInt("customer_id"));
        contract.setRoomId(rs.getInt("room_id"));
        contract.setStartDate(rs.getDate("start_date").toLocalDate());
        contract.setEndDate(rs.getDate("end_date").toLocalDate());
        contract.setDepositAmount(rs.getLong("deposit_amount"));
        contract.setTotalAmount(rs.getLong("total_amount"));
        return contract;
    };

    public ContractDAO(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Contract create(Contract contract) {
        GeneratedKeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO contract_service_contract(booking_id, customer_id, room_id, start_date, end_date, deposit_amount, total_amount) " +
                            "VALUES (?,?,?,?,?,?,?)",
                    Statement.RETURN_GENERATED_KEYS
            );
            ps.setInt(1, contract.getBookingId());
            ps.setInt(2, contract.getCustomerId());
            ps.setInt(3, contract.getRoomId());
            ps.setDate(4, java.sql.Date.valueOf(contract.getStartDate()));
            ps.setDate(5, java.sql.Date.valueOf(contract.getEndDate()));
            ps.setLong(6, contract.getDepositAmount());
            ps.setLong(7, contract.getTotalAmount());
            return ps;
        }, keyHolder);

        contract.setId(keyHolder.getKey().intValue());
        return contract;
    }

    public Contract findById(int id) {
        try {
            return jdbcTemplate.queryForObject(
                    "SELECT * FROM contract_service_contract WHERE id = ?",
                    contractRowMapper,
                    id
            );
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }
}

