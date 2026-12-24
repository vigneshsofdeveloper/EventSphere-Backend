
package com.eventsphere.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.eventsphere.entity.Category;
import com.eventsphere.service.CategoryService;

@ExtendWith(MockitoExtension.class)
class CategoryControllerTest {

    @Mock
    private CategoryService categoryService;

    @InjectMocks
    private CategoryController categoryController;

    private Category category;

    @BeforeEach
    void setUp() {
        category = new Category("Technology", "Technology events");
    }

    @Test
    void createCategory_success() {
        when(categoryService.createCategory(category)).thenReturn(category);

        ResponseEntity<Category> response =
                categoryController.createCategory(category);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals("Technology", response.getBody().getName());
        verify(categoryService).createCategory(category);
    }

    @Test
    void getAllCategories_success() {
        when(categoryService.getAllCategories()).thenReturn(List.of(category));

        ResponseEntity<List<Category>> response =
                categoryController.getAllCategories();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
        verify(categoryService).getAllCategories();
    }

    @Test
    void getCategoryById_success() {
        when(categoryService.getCategoryById(1L)).thenReturn(category);

        ResponseEntity<Category> response =
                categoryController.getCategoryById(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Technology", response.getBody().getName());
        verify(categoryService).getCategoryById(1L);
    }

    @Test
    void updateCategory_success() {
        when(categoryService.updateCategory(1L, category)).thenReturn(category);

        ResponseEntity<Category> response =
                categoryController.updateCategory(1L, category);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Technology", response.getBody().getName());
        verify(categoryService).updateCategory(1L, category);
    }

    @Test
    void deleteCategory_success() {
        doNothing().when(categoryService).deleteCategory(1L);

        ResponseEntity<String> response =
                categoryController.deleteCategory(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Category deleted successfully", response.getBody());
        verify(categoryService).deleteCategory(1L);
    }
}
