package com.grocery.service;

import com.grocery.dto.GroceryItemResponse;
import com.grocery.dto.OrderRequest;
import com.grocery.dto.OrderResponse;
import com.grocery.entity.Customer;
import com.grocery.entity.GroceryItem;
import com.grocery.entity.GroceryOrder;
import com.grocery.exception.ResourceNotFoundException;
import com.grocery.repository.GroceryItemRepository;
import com.grocery.repository.GroceryOrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class OrderService {

    private final GroceryOrderRepository groceryOrderRepository;
    private final CustomerService customerService;
    private final GroceryItemRepository groceryItemRepository;

    public OrderService(GroceryOrderRepository groceryOrderRepository,
                        CustomerService customerService,
                        GroceryItemRepository groceryItemRepository) {
        this.groceryOrderRepository = groceryOrderRepository;
        this.customerService = customerService;
        this.groceryItemRepository = groceryItemRepository;
    }

    public List<OrderResponse> getAllOrders() {
        return groceryOrderRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public OrderResponse getOrderById(Long id) {
        return toResponse(findOrder(id));
    }

    public OrderResponse createOrder(OrderRequest request) {
        GroceryOrder order = new GroceryOrder();
        updateEntity(order, request);
        return toResponse(groceryOrderRepository.save(order));
    }

    public OrderResponse updateOrder(Long id, OrderRequest request) {
        GroceryOrder order = findOrder(id);
        updateEntity(order, request);
        return toResponse(groceryOrderRepository.save(order));
    }

    public void deleteOrder(Long id) {
        GroceryOrder order = findOrder(id);
        groceryOrderRepository.delete(order);
    }

    private GroceryOrder findOrder(Long id) {
        return groceryOrderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id " + id));
    }

    private void updateEntity(GroceryOrder order, OrderRequest request) {
        Customer customer = customerService.findCustomer(request.customerId());
        Set<GroceryItem> items = new LinkedHashSet<>(
                groceryItemRepository.findAllById(request.itemIds())
        );

        if (items.size() != request.itemIds().size()) {
            throw new ResourceNotFoundException("One or more grocery items were not found");
        }

        order.setCustomer(customer);
        order.setItems(items);
        order.setOrderDate(request.orderDate());
        order.setTotalPrice(calculateTotal(items));
    }

    private BigDecimal calculateTotal(Set<GroceryItem> items) {
        return items.stream()
                .map(GroceryItem::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private OrderResponse toResponse(GroceryOrder order) {
        List<GroceryItemResponse> itemResponses = order.getItems()
                .stream()
                .map(item -> new GroceryItemResponse(
                        item.getId(),
                        item.getName(),
                        item.getCategory(),
                        item.getPrice(),
                        item.getQuantity()
                ))
                .toList();

        return new OrderResponse(
                order.getId(),
                order.getCustomer().getId(),
                order.getCustomer().getName(),
                itemResponses,
                order.getOrderDate(),
                order.getTotalPrice()
        );
    }
}
