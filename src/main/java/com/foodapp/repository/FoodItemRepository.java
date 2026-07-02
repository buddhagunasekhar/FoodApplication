package com.foodapp.repository;

import com.foodapp.model.FoodItem;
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
public class FoodItemRepository {

	private final JdbcTemplate jdbcTemplate;

	public FoodItemRepository(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	private static final RowMapper<FoodItem> ROW_MAPPER = (rs, rowNum) -> mapRow(rs);

	public List<FoodItem> getItemsByRestaurant(int restaurantId) {
		return jdbcTemplate.query(
				"SELECT * FROM food_items WHERE restaurant_id = ? AND is_available = 1 ORDER BY category, name",
				ROW_MAPPER, restaurantId);
	}

	// For admin - returns ALL items including is_available = 0
	public List<FoodItem> getAllItemsByRestaurant(int restaurantId) {
		return jdbcTemplate.query(
				"SELECT * FROM food_items WHERE restaurant_id = ? ORDER BY category, name",
				ROW_MAPPER, restaurantId);
	}

	public FoodItem getItemById(int itemId) {
		List<FoodItem> list = jdbcTemplate.query("SELECT * FROM food_items WHERE item_id = ?", ROW_MAPPER, itemId);
		return list.isEmpty() ? null : list.get(0);
	}

	public int addFoodItem(FoodItem fi) {
		String sql = "INSERT INTO food_items (restaurant_id, name, description, price, category, image_url) "
				+ "VALUES (?, ?, ?, ?, ?, ?) RETURNING item_id INTO ?";
		return jdbcTemplate.execute(sql, (PreparedStatementCallback<Integer>) ps -> {
			OraclePreparedStatement ops = (OraclePreparedStatement) ps;
			ops.setInt(1, fi.getRestaurantId());
			ops.setString(2, fi.getName());
			ops.setString(3, fi.getDescription());
			ops.setDouble(4, fi.getPrice());
			ops.setString(5, fi.getCategory());
			ops.setString(6, fi.getImageUrl());
			ops.registerReturnParameter(7, OracleTypes.NUMBER);
			ops.executeUpdate();
			try (ResultSet rs = ops.getReturnResultSet()) {
				return rs.next() ? rs.getInt(1) : -1;
			}
		});
	}

	public void toggleFoodItem(int itemId, int available) {
		jdbcTemplate.update("UPDATE food_items SET is_available = ? WHERE item_id = ?", available, itemId);
	}

	private static FoodItem mapRow(ResultSet rs) throws SQLException {
		FoodItem fi = new FoodItem();
		fi.setItemId(rs.getInt("item_id"));
		fi.setRestaurantId(rs.getInt("restaurant_id"));
		fi.setName(rs.getString("name"));
		fi.setDescription(rs.getString("description"));
		fi.setPrice(rs.getDouble("price"));
		fi.setCategory(rs.getString("category"));
		fi.setImageUrl(rs.getString("image_url"));
		fi.setAvailable(rs.getInt("is_available") == 1);
		return fi;
	}
}
