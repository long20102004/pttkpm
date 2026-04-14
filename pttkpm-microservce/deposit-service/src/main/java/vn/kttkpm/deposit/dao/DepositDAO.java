package vn.kttkpm.deposit.dao;

import vn.kttkpm.deposit.model.Deposit;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;

@Repository
public class DepositDAO {
    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Deposit> depositRowMapper = (rs, rowNum) -> {
        Deposit deposit = new Deposit();
        deposit.setId(rs.getInt("id"));
        deposit.setContractId(rs.getInt("contract_id"));
        deposit.setAmount(rs.getLong("amount"));
        deposit.setStatus(Deposit.Status.valueOf(rs.getString("status")));
        String pm = rs.getString("payment_method");
        if (pm != null) {
            deposit.setPaymentMethod(Deposit.PaymentMethod.valueOf(pm));
        }
        return deposit;
    };

    public DepositDAO(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Deposit create(Deposit deposit) {
        GeneratedKeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO deposit_service_deposit(contract_id, amount, status, payment_method) VALUES (?,?,?,?)",
                    Statement.RETURN_GENERATED_KEYS
            );
            ps.setInt(1, deposit.getContractId());
            ps.setLong(2, deposit.getAmount());
            ps.setString(3, deposit.getStatus().name());
            if (deposit.getPaymentMethod() == null) {
                ps.setNull(4, java.sql.Types.VARCHAR);
            } else {
                ps.setString(4, deposit.getPaymentMethod().name());
            }
            return ps;
        }, keyHolder);
        deposit.setId(keyHolder.getKey().intValue());
        return deposit;
    }

    public void updatePayment(int id, Deposit.Status status, Deposit.PaymentMethod paymentMethod) {
        jdbcTemplate.update(
                "UPDATE deposit_service_deposit SET status = ?, payment_method = ? WHERE id = ?",
                status.name(),
                paymentMethod != null ? paymentMethod.name() : null,
                id
        );
    }

    public Deposit findById(int id) {
        try {
            return jdbcTemplate.queryForObject(
                    "SELECT * FROM deposit_service_deposit WHERE id = ?",
                    depositRowMapper,
                    id
            );
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }
}

