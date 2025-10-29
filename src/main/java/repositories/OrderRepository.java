package repositories;

import models.Order;
import models.OrderRow;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public class OrderRepository {

    private static final Logger LOGGER = LogManager.getLogger(OrderRepository.class);
    private final JdbcClient jdbcClient;

    public OrderRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public List<Order> getAll() {
        String sql = """
                SELECT o.id, o.order_number, o.book_id, o.customer_id,
                       r.id as row_id, r.item_name, r.quantity, r.price
                FROM orders o
                LEFT JOIN order_rows r ON o.id = r.order_id
                """;
        OrderRowHandler orderRowHandler = new OrderRowHandler();
        jdbcClient.sql(sql)
                .query(orderRowHandler);
        List<Order> orders = orderRowHandler.getResult();
        LOGGER.info("Found {} orders", orders.size());
        return orders;
    }

    public Order getById(int orderId) {
        String sql = """
                SELECT o.id, o.order_number, o.book_id, o.customer_id,
                       r.id as row_id, r.item_name, r.quantity, r.price
                FROM orders o
                LEFT JOIN order_rows r ON o.id = r.order_id
                WHERE o.id = ?
                """;
        OrderRowHandler handler = new OrderRowHandler();
        jdbcClient.sql(sql)
                .param(orderId)
                .query(handler);

        LOGGER.info("Found order nr: {} with {} rows", orderId, handler.getResult().size());
        return handler.getResult().isEmpty() ? null : handler.getResult().getFirst();
    }

    public Order insert(Order order) {
        LOGGER.info("Inserting order: {}", order);

        String sql = """
        INSERT INTO orders (order_number, book_id, customer_id)
        VALUES (?, ?, ?)
        """;

        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcClient.sql(sql)
                .param(order.getOrderNumber())
                .param(order.getBookId())
                .param(order.getCustomerId())
                .update(keyHolder, "id");
        order.setId(keyHolder.getKey().intValue());

        if (order.getOrderRows() != null && !order.getOrderRows().isEmpty()) {
            insertOrderRows(order);
        }
        return order;
    }

    private void insertOrderRows(Order order) {
        String orderRowSql = """
            INSERT INTO order_rows (order_id, item_name, quantity, price)
            VALUES (?, ?, ?, ?)
            """;

        for (OrderRow row : order.getOrderRows()) {
            jdbcClient.sql(orderRowSql)
                    .param(order.getId())
                    .param(row.getItemName())
                    .param(row.getQuantity())
                    .param(row.getPrice())
                    .update();
        }
    }

    public void insert(List<Order> orders) {
        LOGGER.info( "Inserting {} orders", orders.size());

        String sql = "INSERT INTO orders (id, order_number, book_id, customer_id) VALUES (:id, :order_number, :book_id, :customer_id)";
        for (Order order : orders) {
            jdbcClient.sql(sql)
                    .param("id", order.getId())
                    .param("order_number", order.getOrderNumber())
                    .param("book_id", order.getBookId())
                    .param("customer_id", order.getCustomerId())
                    .update();
            if (order.getOrderRows() != null) {
                insertOrderRows(order);
            }
        }
    }

    public void delete(int orderId) {
        String sql = "DELETE FROM orders WHERE id = :id";
        jdbcClient.sql(sql).param("id", orderId).update();
        LOGGER.info("Deleted order with id: {}", orderId);
    }
}
