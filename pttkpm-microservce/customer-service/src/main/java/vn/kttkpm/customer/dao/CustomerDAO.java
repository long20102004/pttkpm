package vn.kttkpm.customer.dao;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;
import vn.kttkpm.customer.model.Customer;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.Instant;
import java.util.List;

@Repository
public class CustomerDAO {
    private final JdbcTemplate jdbcTemplate;
    private final RowMapper<Customer> mapper = (rs, rowNum) -> {
        Customer c = new Customer();
        c.setId(rs.getInt("id"));
        c.setFullName(rs.getString("full_name"));
        c.setPhone(rs.getString("phone"));
        String role = rs.getString("role");
        if (role != null) {
            try {
                c.setRole(Customer.Role.valueOf(role));
            } catch (Exception ignored) {
                c.setRole(Customer.Role.USER);
            }
        }
        java.sql.Timestamp ts = rs.getTimestamp("created_at");
        c.setCreatedAt(ts != null ? ts.toInstant() : Instant.now());
        return c;
    };

    public CustomerDAO(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Customer findById(int id) {
        try {
            return jdbcTemplate.queryForObject(
                    "SELECT * FROM customer_service_customer WHERE id = ?",
                    mapper,
                    id
            );
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    public Customer findByPhone(String phone) {
        try {
            return jdbcTemplate.queryForObject(
                    "SELECT * FROM customer_service_customer WHERE phone = ?",
                    mapper,
                    phone
            );
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    public List<Customer> searchByNameLike(String q) {
        String like = "%" + q + "%";
        return jdbcTemplate.query(
                "SELECT * FROM customer_service_customer WHERE full_name LIKE ? ORDER BY id DESC LIMIT 20",
                mapper,
                like
        );
    }

    public Customer insert(Customer c) {
        GeneratedKeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO customer_service_customer(full_name, phone, role) VALUES (?,?,?)",
                    Statement.RETURN_GENERATED_KEYS
            );
            ps.setString(1, c.getFullName());
            ps.setString(2, c.getPhone());
            ps.setString(3, (c.getRole() != null ? c.getRole() : Customer.Role.USER).name());
            return ps;
        }, keyHolder);
        c.setId(keyHolder.getKey().intValue());
        return c;
    }

    public Customer upsertByPhone(String fullName, String phone) {
        Customer existing = findByPhone(phone);
        if (existing != null) {
            return existing;
        }
        Customer c = new Customer(0, fullName, phone);
        c.setRole(Customer.Role.USER);
        try {
            return insert(c);
        } catch (DuplicateKeyException e) {
            return findByPhone(phone);
        }
    }
}