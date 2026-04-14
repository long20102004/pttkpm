package vn.kttkpm.payment.dao;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;
import vn.kttkpm.payment.model.MonthlyInvoice;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;

@Repository
public class MonthlyInvoiceDAO {
    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<MonthlyInvoice> mapper = (rs, rowNum) -> {
        MonthlyInvoice i = new MonthlyInvoice();
        i.setId(rs.getInt("id"));
        i.setContractId(rs.getInt("contract_id"));
        i.setYearMonth(rs.getString("year_month"));
        i.setAmount(rs.getLong("amount"));
        i.setPaidAmount(rs.getLong("paid_amount"));
        i.setStatus(MonthlyInvoice.Status.valueOf(rs.getString("status")));
        Timestamp createdAt = rs.getTimestamp("created_at");
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        i.setCreatedAt(createdAt != null ? createdAt.toInstant() : Instant.now());
        i.setUpdatedAt(updatedAt != null ? updatedAt.toInstant() : Instant.now());
        return i;
    };

    public MonthlyInvoiceDAO(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public MonthlyInvoice create(MonthlyInvoice invoice) {
        GeneratedKeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO payment_service_monthly_invoice(contract_id, year_month, amount, paid_amount, status) VALUES (?,?,?,?,?)",
                    Statement.RETURN_GENERATED_KEYS
            );
            ps.setInt(1, invoice.getContractId());
            ps.setString(2, invoice.getYearMonth());
            ps.setLong(3, invoice.getAmount());
            ps.setLong(4, invoice.getPaidAmount());
            ps.setString(5, invoice.getStatus().name());
            return ps;
        }, keyHolder);
        invoice.setId(keyHolder.getKey().intValue());
        return invoice;
    }

    public MonthlyInvoice findById(int id) {
        try {
            return jdbcTemplate.queryForObject(
                    "SELECT * FROM payment_service_monthly_invoice WHERE id = ?",
                    mapper,
                    id
            );
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    public MonthlyInvoice findByContractAndMonth(int contractId, String yearMonth) {
        try {
            return jdbcTemplate.queryForObject(
                    "SELECT * FROM payment_service_monthly_invoice WHERE contract_id = ? AND year_month = ?",
                    mapper,
                    contractId,
                    yearMonth
            );
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    public List<MonthlyInvoice> listByContract(int contractId) {
        return jdbcTemplate.query(
                "SELECT * FROM payment_service_monthly_invoice WHERE contract_id = ? ORDER BY year_month DESC, id DESC",
                mapper,
                contractId
        );
    }

    public MonthlyInvoice updatePaid(int id, long paidAmount, MonthlyInvoice.Status status) {
        jdbcTemplate.update(
                "UPDATE payment_service_monthly_invoice SET paid_amount = ?, status = ? WHERE id = ?",
                paidAmount,
                status.name(),
                id
        );
        return findById(id);
    }
}

