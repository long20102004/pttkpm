package vn.kttkpm.payment.dao;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;
import vn.kttkpm.payment.model.Payment;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.Instant;

@Repository
public class PaymentDAO {
    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Payment> mapper = (rs, rowNum) -> {
        Payment p = new Payment();
        p.setId(rs.getInt("id"));
        p.setMonthlyInvoiceId(rs.getInt("monthly_invoice_id"));
        p.setAmount(rs.getLong("amount"));
        p.setStatus(Payment.Status.valueOf(rs.getString("status")));
        p.setProvider(rs.getString("provider"));
        p.setProviderTransactionCode(rs.getString("provider_transaction_code"));
        p.setRedirectUrl(rs.getString("redirect_url"));
        Timestamp createdAt = rs.getTimestamp("created_at");
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        p.setCreatedAt(createdAt != null ? createdAt.toInstant() : Instant.now());
        p.setUpdatedAt(updatedAt != null ? updatedAt.toInstant() : Instant.now());
        return p;
    };

    public PaymentDAO(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Payment create(Payment payment) {
        GeneratedKeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO payment_service_payment(monthly_invoice_id, amount, status, provider, provider_transaction_code, redirect_url) VALUES (?,?,?,?,?,?)",
                    Statement.RETURN_GENERATED_KEYS
            );
            ps.setInt(1, payment.getMonthlyInvoiceId());
            ps.setLong(2, payment.getAmount());
            ps.setString(3, payment.getStatus().name());
            ps.setString(4, payment.getProvider());
            ps.setString(5, payment.getProviderTransactionCode());
            ps.setString(6, payment.getRedirectUrl());
            return ps;
        }, keyHolder);
        payment.setId(keyHolder.getKey().intValue());
        return payment;
    }

    public Payment findById(int id) {
        try {
            return jdbcTemplate.queryForObject(
                    "SELECT * FROM payment_service_payment WHERE id = ?",
                    mapper,
                    id
            );
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    public Payment updateStatus(int id, Payment.Status status, String providerTxCode) {
        jdbcTemplate.update(
                "UPDATE payment_service_payment SET status = ?, provider_transaction_code = ? WHERE id = ?",
                status.name(),
                providerTxCode,
                id
        );
        return findById(id);
    }
}

