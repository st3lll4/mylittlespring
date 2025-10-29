package controllers;

import framework.annotations.Delete;
import framework.annotations.Get;
import framework.annotations.MyController;
import framework.annotations.Post;
import models.Order;
import repositories.OrderRepository;

import java.util.List;

@MyController
public class OrderController {

    private OrderRepository repository;

    public OrderController(OrderRepository repository) {
        this.repository = repository;
    }

    @Get("/api/v2/orders")
    public List<Order> getAllOrders() {
        return repository.getAll();
    }

    @Get("/api/v2/orders/\\d+")
    public Order getOrderById(int id) {
        return repository.getById(id);
    }

    @Post("/api/v2/orders")
    public Order createOrder(Order order) {
        return repository.insert(order);
    }

    @Delete("/api/v2/orders/\\d+")
    public void deleteOrder(int id) {
        repository.delete(id);
    }

}