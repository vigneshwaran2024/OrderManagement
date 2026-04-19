package com.grocery.controller;

import com.grocery.dto.GroceryItemRequest;
import com.grocery.dto.GroceryItemResponse;
import com.grocery.service.GroceryItemService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/items")
public class GroceryItemController {

    private final GroceryItemService groceryItemService;

    public GroceryItemController(GroceryItemService groceryItemService) {
        this.groceryItemService = groceryItemService;
    }

    @GetMapping
    public List<GroceryItemResponse> getAllItems() {
        return groceryItemService.getAllItems();
    }

    @GetMapping("/{id}")
    public GroceryItemResponse getItemById(@PathVariable Long id) {
        return groceryItemService.getItemById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GroceryItemResponse createItem(@Valid @RequestBody GroceryItemRequest request) {
        return groceryItemService.createItem(request);
    }

    @PutMapping("/{id}")
    public GroceryItemResponse updateItem(@PathVariable Long id, @Valid @RequestBody GroceryItemRequest request) {
        return groceryItemService.updateItem(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteItem(@PathVariable Long id) {
        groceryItemService.deleteItem(id);
    }
}
