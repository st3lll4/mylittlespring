package repositories;

import lombok.Getter;
import models.Order;
import models.OrderRow;
import org.springframework.jdbc.core.RowCallbackHandler;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

public class OrderRowHandler implements RowCallbackHandler {

    private final Map<Integer, Order> resultMap = new HashMap<>();
    @Getter
    private List<Order> result = new ArrayList<>();

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        int orderId = rs.getInt("id");

        resultMap.computeIfAbsent(orderId, id -> {
            try {
                return new Order(
                        id,
                        rs.getString("order_number"),
                        rs.getString("book_id"),
                        rs.getString("customer_id"),
                        new ArrayList<>()
                );
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        });
        OrderRow row = new OrderRow(
                rs.getInt("row_id"),
                orderId,
                rs.getString("item_name"),
                rs.getInt("quantity"),
                rs.getDouble("price")
        );
        resultMap.get(orderId).getOrderRows().add(row);

        result = new ArrayList<>(resultMap.values());
    }
}
