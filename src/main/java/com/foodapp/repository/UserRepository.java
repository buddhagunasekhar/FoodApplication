package com.foodapp.repository;

import com.foodapp.model.User;
import com.foodapp.util.PasswordUtil;
import oracle.jdbc.OracleTypes;
import oracle.jdbc.OraclePreparedStatement;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.PreparedStatementCallback;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
public class UserRepository {

	private final JdbcTemplate jdbcTemplate;

	public UserRepository(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	private static final RowMapper<User> ROW_MAPPER = (rs, rowNum) -> mapRow(rs);

	public int registerUser(User user) {

		String hashed = PasswordUtil.sha256(user.getPasswordHash());

		String sql = """
        INSERT INTO users
        (user_id, full_name, email, password_hash, phone, address, role)
        VALUES
        (users_seq.NEXTVAL, ?, ?, ?, ?, ?, 'user')
        """;

		try {

			return jdbcTemplate.update(
					sql,
					user.getFullName(),
					user.getEmail(),
					hashed,
					user.getPhone(),
					user.getAddress()
			);

		} catch (DataAccessException e) {

			if (e.getCause() instanceof SQLException se
					&& se.getErrorCode() == 1) {

				return -1;
			}

			throw e;
		}
	}

	public User loginUser(String email, String rawPassword) {
		String hashed = PasswordUtil.sha256(rawPassword);
		String sql = "SELECT * FROM ("
				+ "  SELECT user_id, full_name, email, password_hash, phone, address, role, created_at "
				+ "  FROM users WHERE email = ? AND password_hash = ?" + ") WHERE ROWNUM = 1";
		List<User> results = jdbcTemplate.query(sql, ROW_MAPPER, email, hashed);
		return results.isEmpty() ? null : results.get(0);
	}

	public List<User> getAllUsers() {
		String sql = "SELECT user_id, full_name, email, password_hash, phone, address, role, created_at "
				+ "FROM users ORDER BY user_id";
		return jdbcTemplate.query(sql, ROW_MAPPER);
	}

	private static User mapRow(ResultSet rs) throws SQLException {
		User u = new User();
		u.setUserId(rs.getInt("user_id"));
		u.setFullName(rs.getString("full_name"));
		u.setEmail(rs.getString("email"));
		u.setPasswordHash(rs.getString("password_hash"));
		u.setPhone(rs.getString("phone"));
		u.setAddress(rs.getString("address"));
		u.setRole(rs.getString("role"));
		u.setCreatedAt(rs.getTimestamp("created_at"));
		return u;
	}
}
