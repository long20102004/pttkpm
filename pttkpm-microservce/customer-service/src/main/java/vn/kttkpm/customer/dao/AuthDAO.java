package vn.kttkpm.customer.dao;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.Instant;

@Repository
public class AuthDAO {
    private final JdbcTemplate jdbcTemplate;

    public AuthDAO(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void upsertPasswordHash(int customerId, String passwordHash) {
        jdbcTemplate.update(
                "INSERT INTO customer_service_auth(customer_id, password_hash) VALUES (?, ?) " +
                        "ON DUPLICATE KEY UPDATE password_hash = VALUES(password_hash)",
                customerId,
                passwordHash
        );
    }

    public String findPasswordHash(int customerId) {
        try {
            return jdbcTemplate.queryForObject(
                    "SELECT password_hash FROM customer_service_auth WHERE customer_id = ?",
                    String.class,
                    customerId
            );
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    public void createSession(String token, int customerId, Instant expiresAt) {
        jdbcTemplate.update(
                "INSERT INTO customer_service_session(token, customer_id, expires_at) VALUES (?,?,?)",
                token,
                customerId,
                Timestamp.from(expiresAt)
        );
    }

    public Integer findCustomerIdByToken(String token, Instant now) {
        try {
            return jdbcTemplate.queryForObject(
                    "SELECT customer_id FROM customer_service_session WHERE token = ? AND expires_at > ?",
                    Integer.class,
                    token,
                    Timestamp.from(now)
            );
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }
}

