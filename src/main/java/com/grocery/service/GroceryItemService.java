package com.grocery.service;

import com.grocery.dto.GroceryItemRequest;
import com.grocery.dto.GroceryItemResponse;
import com.grocery.entity.GroceryItem;
import com.grocery.exception.ResourceNotFoundException;
import com.grocery.repository.GroceryItemRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GroceryItemService {

    private final GroceryItemRepository groceryItemRepository;

    public GroceryItemService(GroceryItemRepository groceryItemRepository) {
        this.groceryItemRepository = groceryItemRepository;
    }

    public List<GroceryItemResponse> getAllItems() {
        return groceryItemRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public GroceryItemResponse getItemById(Long id) {
        return toResponse(findItem(id));
    }

    public GroceryItemResponse createItem(GroceryItemRequest request) {
        GroceryItem item = new GroceryItem();
        updateEntity(item, request);
        return toResponse(groceryItemRepository.save(item));
    }

    public GroceryItemResponse updateItem(Long id, GroceryItemRequest request) {
        GroceryItem item = findItem(id);
        updateEntity(item, request);
        return toResponse(groceryItemRepository.save(item));
    }

    public void deleteItem(Long id) {
        GroceryItem item = findItem(id);
        groceryItemRepository.delete(item);
    }

    public GroceryItem findItem(Long id) {
        return groceryItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Grocery item not found with id " + id));
    }

    private void updateEntity(GroceryItem item, GroceryItemRequest request) {
        item.setName(request.name());
        item.setCategory(request.category());
        item.setPrice(request.price());
        item.setQuantity(request.quantity());
    }

    private GroceryItemResponse toResponse(GroceryItem item) {
        return new GroceryItemResponse(
                item.getId(),
                item.getName(),
                item.getCategory(),
                item.getPrice(),
                item.getQuantity()
        );
    }
}
