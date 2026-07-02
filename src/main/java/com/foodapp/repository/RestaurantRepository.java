package com.foodapp.repository;

import com.foodapp.model.Restaurant;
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
public class RestaurantRepository {

	private final JdbcTemplate jdbcTemplate;

	public RestaurantRepository(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	private static final RowMapper<Restaurant> ROW_MAPPER = (rs, rowNum) -> mapRow(rs);

	public List<Restaurant> getAllRestaurants() {
		return jdbcTemplate.query("SELECT * FROM restaurants ORDER BY restaurant_id", ROW_MAPPER);
	}

	public List<Restaurant> getAllActiveRestaurants() {
		return jdbcTemplate.query("SELECT * FROM restaurants WHERE is_active = 1 ORDER BY name", ROW_MAPPER);
	}

	public List<Restaurant> searchRestaurants(String keyword) {
		String sql = "SELECT * FROM restaurants WHERE is_active = 1 "
				+ "AND (UPPER(name) LIKE UPPER('%' || ? || '%') "
				+ "  OR UPPER(cuisine_type) LIKE UPPER('%' || ? || '%')) ORDER BY name";
		return jdbcTemplate.query(sql, ROW_MAPPER, keyword, keyword);
	}

	public Restaurant getRestaurantById(int id) {
		List<Restaurant> list = jdbcTemplate.query("SELECT * FROM restaurants WHERE restaurant_id = ?", ROW_MAPPER, id);
		return list.isEmpty() ? null : list.get(0);
	}

	public int addRestaurant(Restaurant r) {
		String sql = "INSERT INTO restaurants (name, cuisine_type, address, phone, image_url) "
				+ "VALUES (?, ?, ?, ?, ?) RETURNING restaurant_id INTO ?";
		return jdbcTemplate.execute(sql, (PreparedStatementCallback<Integer>) ps -> {
			OraclePreparedStatement ops = (OraclePreparedStatement) ps;
			ops.setString(1, r.getName());
			ops.setString(2, r.getCuisineType());
			ops.setString(3, r.getAddress());
			ops.setString(4, r.getPhone());
			ops.setString(5, r.getImageUrl());
			ops.registerReturnParameter(6, OracleTypes.NUMBER);
			ops.executeUpdate();
			try (ResultSet rs = ops.getReturnResultSet()) {
				return rs.next() ? rs.getInt(1) : -1;
			}
		});
	}

	// Soft-delete: deactivates restaurant + its food items, keeps order history intact.
	// Caller (service layer) wraps both calls in @Transactional.
	public void deactivateFoodItemsForRestaurant(int restaurantId) {
		jdbcTemplate.update("UPDATE food_items SET is_available = 0 WHERE restaurant_id = ?", restaurantId);
	}

	public void setRestaurantActive(int restaurantId, boolean active) {
		jdbcTemplate.update("UPDATE restaurants SET is_active = ? WHERE restaurant_id = ?", active ? 1 : 0, restaurantId);
	}

	public void activateFoodItemsForRestaurant(int restaurantId) {
		jdbcTemplate.update("UPDATE food_items SET is_available = 1 WHERE restaurant_id = ?", restaurantId);
	}

	private static Restaurant mapRow(ResultSet rs) throws SQLException {
		Restaurant r = new Restaurant();
		r.setRestaurantId(rs.getInt("restaurant_id"));
		r.setName(rs.getString("name"));
		r.setCuisineType(rs.getString("cuisine_type"));
		r.setAddress(rs.getString("address"));
		r.setPhone(rs.getString("phone"));
		r.setImageUrl(rs.getString("image_url"));
		r.setActive(rs.getInt("is_active") == 1);
		r.setCreatedAt(rs.getTimestamp("created_at"));
		// NOTE: original DAO never read a "rating" column - if your restaurants
		// table has one, uncomment the line below.
		// r.setRating(rs.getDouble("rating"));
		return r;
	}
}
