package vn.kttkpm.payment.dao;

import vn.kttkpm.payment.model.Invoice;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;

@Repository
public class InvoiceDAO {
    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Invoice> invoiceRowMapper = (rs, rowNum) -> {
        Invoice invoice = new Invoice();
        invoice.setId(rs.getInt("id"));
        invoice.setContractId(rs.getInt("contract_id"));
        invoice.setAmount(rs.getLong("amount"));
        invoice.setStatus(Invoice.Status.valueOf(rs.getString("status")));
        return invoice;
    };

    public InvoiceDAO(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Invoice create(Invoice invoice) {
        GeneratedKeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO payment_service_invoice(contract_id, amount, status) VALUES (?,?,?)",
                    Statement.RETURN_GENERATED_KEYS
            );
            ps.setInt(1, invoice.getContractId());
            ps.setLong(2, invoice.getAmount());
            ps.setString(3, invoice.getStatus().name());
            return ps;
        }, keyHolder);
        invoice.setId(keyHolder.getKey().intValue());
        return invoice;
    }

    public Invoice findById(int id) {
        try {
            return jdbcTemplate.queryForObject(
                    "SELECT * FROM payment_service_invoice WHERE id = ?",
                    invoiceRowMapper,
                    id
            );
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }
}

