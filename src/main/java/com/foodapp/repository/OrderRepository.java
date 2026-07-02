package com.foodapp.repository;

import com.foodapp.model.Order;
import com.foodapp.model.OrderItem;
import oracle.jdbc.OracleTypes;
import oracle.jdbc.OraclePreparedStatement;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.PreparedStatementCallback;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

// NOTE: placeOrder() here is called from OrderService#placeOrder, which is
// @Transactional - so the header insert + item inserts share one connection
// and commit/rollback together, same guarantee as the old manual
// setAutoCommit(false)/commit()/rollback() in the servlet-based DAO.
@Repository
public class OrderRepository {

	private final JdbcTemplate jdbcTemplate;

	public OrderRepository(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	public int insertOrderHeader(Order order) {
		String sql = "INSERT INTO orders (user_id, restaurant_id, total_amount, delivery_address, status) "
				+ "VALUES (?, ?, ?, ?, 'pending') RETURNING order_id INTO ?";
		return jdbcTemplate.execute(sql, (PreparedStatementCallback<Integer>) ps -> {
			OraclePreparedStatement ops = (OraclePreparedStatement) ps;
			ops.setInt(1, order.getUserId());
			ops.setInt(2, order.getRestaurantId());
			ops.setDouble(3, order.getTotalAmount());
			ops.setString(4, order.getDeliveryAddress());
			ops.registerReturnParameter(5, OracleTypes.NUMBER);
			ops.executeUpdate();
			try (ResultSet rs = ops.getReturnResultSet()) {
				return rs.next() ? rs.getInt(1) : -1;
			}
		});
	}

	public void insertOrderItems(int orderId, List<OrderItem> items) {
		String sql = "INSERT INTO order_items (order_id, item_id, item_name, quantity, unit_price) "
				+ "VALUES (?, ?, ?, ?, ?)";
		jdbcTemplate.batchUpdate(sql, items, items.size(), (ps, item) -> {
			ps.setInt(1, orderId);
			ps.setInt(2, item.getItemId());
			ps.setString(3, item.getItemName());
			ps.setInt(4, item.getQuantity());
			ps.setDouble(5, item.getUnitPrice());
		});
	}

	public void updateOrderStatus(int orderId, String status) {
		jdbcTemplate.update("UPDATE orders SET status = ? WHERE order_id = ?", status, orderId);
	}

	public List<Order> getOrdersByUser(int userId) {
		String sql = "SELECT * FROM ("
				+ "  SELECT o.order_id, o.user_id, o.restaurant_id, o.total_amount, "
				+ "         o.delivery_address, o.status, o.order_date, r.name AS restaurant_name "
				+ "  FROM orders o JOIN restaurants r ON o.restaurant_id = r.restaurant_id "
				+ "  WHERE o.user_id = ? ORDER BY o.order_date DESC"
				+ ") WHERE ROWNUM <= 50";

		List<Order> list = jdbcTemplate.query(sql, (rs, rowNum) -> mapOrderRow(rs), userId);
		for (Order o : list) {
			o.setItems(getItemsByOrder(o.getOrderId()));
		}
		return list;
	}

	public List<Order> getAllOrders() {
		String sql = "SELECT o.order_id, o.user_id, o.restaurant_id, o.total_amount, "
				+ "       o.delivery_address, o.status, o.order_date, r.name AS restaurant_name "
				+ "FROM orders o JOIN restaurants r ON o.restaurant_id = r.restaurant_id "
				+ "ORDER BY o.order_date DESC";

		List<Order> list = jdbcTemplate.query(sql, (rs, rowNum) -> mapOrderRow(rs));
		for (Order o : list) {
			o.setItems(getItemsByOrder(o.getOrderId()));
		}
		return list;
	}

	private List<OrderItem> getItemsByOrder(int orderId) {
		String sql = "SELECT item_id, item_name, quantity, unit_price FROM order_items WHERE order_id = ?";
		return jdbcTemplate.query(sql, (rs, rowNum) -> new OrderItem(
				rs.getInt("item_id"),
				rs.getString("item_name"),
				rs.getInt("quantity"),
				rs.getDouble("unit_price")
		), orderId);
	}

	private static Order mapOrderRow(ResultSet rs) throws SQLException {
		Order o = new Order();
		o.setOrderId(rs.getInt("order_id"));
		o.setUserId(rs.getInt("user_id"));
		o.setRestaurantId(rs.getInt("restaurant_id"));
		o.setTotalAmount(rs.getDouble("total_amount"));
		o.setDeliveryAddress(rs.getString("delivery_address"));
		o.setStatus(rs.getString("status"));
		o.setOrderDate(rs.getTimestamp("order_date"));
		o.setRestaurantName(rs.getString("restaurant_name"));
		return o;
	}
}
