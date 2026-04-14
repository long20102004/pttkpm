package vn.kttkpm.payment.dao;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;
import vn.kttkpm.payment.model.PaymentTransaction;

import java.sql.PreparedStatement;
import java.sql.Statement;

@Repository
public class PaymentTransactionDAO {
    private final JdbcTemplate jdbcTemplate;

    public PaymentTransactionDAO(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public PaymentTransaction create(PaymentTransaction tx) {
        GeneratedKeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO payment_service_payment_transaction(payment_id, provider, request_data, response_data, status) VALUES (?,?,?,?,?)",
                    Statement.RETURN_GENERATED_KEYS
            );
            ps.setInt(1, tx.getPaymentId());
            ps.setString(2, tx.getProvider());
            ps.setString(3, tx.getRequestData());
            ps.setString(4, tx.getResponseData());
            ps.setString(5, tx.getStatus().name());
            return ps;
        }, keyHolder);
        tx.setId(keyHolder.getKey().intValue());
        return tx;
    }
}

