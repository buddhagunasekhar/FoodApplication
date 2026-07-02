package com.foodapp.repository;

import com.foodapp.model.Payment;
import oracle.jdbc.OracleTypes;
import oracle.jdbc.OraclePreparedStatement;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.PreparedStatementCallback;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
public class PaymentRepository {

	private final JdbcTemplate jdbcTemplate;

	public PaymentRepository(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	private static final RowMapper<Payment> ROW_MAPPER = (rs, rowNum) -> mapRow(rs);

	public int processPayment(Payment p) {
		String sql = "INSERT INTO payments (order_id, user_id, amount, payment_method, payment_status, transaction_id) "
				+ "VALUES (?, ?, ?, ?, ?, ?) RETURNING payment_id INTO ?";
		return jdbcTemplate.execute(sql, (PreparedStatementCallback<Integer>) ps -> {
			OraclePreparedStatement ops = (OraclePreparedStatement) ps;
			ops.setInt(1, p.getOrderId());
			ops.setInt(2, p.getUserId());
			ops.setDouble(3, p.getAmount());
			ops.setString(4, p.getPaymentMethod());
			ops.setString(5, p.getPaymentStatus());
			ops.setString(6, p.getTransactionId());
			ops.registerReturnParameter(7, OracleTypes.NUMBER);
			ops.executeUpdate();
			try (ResultSet rs = ops.getReturnResultSet()) {
				return rs.next() ? rs.getInt(1) : -1;
			}
		});
	}

	public List<Payment> getAllPayments() {
		return jdbcTemplate.query("SELECT * FROM payments ORDER BY payment_date DESC", ROW_MAPPER);
	}

	public double getTotalRevenue() {
		Double revenue = jdbcTemplate.queryForObject(
				"SELECT NVL(SUM(amount), 0) FROM payments WHERE payment_status = 'success'", Double.class);
		return revenue != null ? revenue : 0.0;
	}

	private static Payment mapRow(ResultSet rs) throws SQLException {
		Payment p = new Payment();
		p.setPaymentId(rs.getInt("payment_id"));
		p.setOrderId(rs.getInt("order_id"));
		p.setUserId(rs.getInt("user_id"));
		p.setAmount(rs.getDouble("amount"));
		p.setPaymentMethod(rs.getString("payment_method"));
		p.setPaymentStatus(rs.getString("payment_status"));
		p.setTransactionId(rs.getString("transaction_id"));
		p.setPaymentDate(rs.getTimestamp("payment_date"));
		return p;
	}
}
