
package com.eventsphere.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eventsphere.entity.Category;
import com.eventsphere.repository.CategoryRepository;
import com.eventsphere.repository.EventRepository;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final EventRepository eventRepository;

    public CategoryService(
            CategoryRepository categoryRepository,
            EventRepository eventRepository) {

        this.categoryRepository = categoryRepository;
        this.eventRepository = eventRepository;
    }

    // CREATE CATEGORY
    public Category createCategory(Category category) {

        if (category.getName() == null
                || category.getName().isBlank()) {

            throw new IllegalArgumentException(
                    "Category name cannot be empty");
        }

        if (categoryRepository.existsByNameIgnoreCase(
                category.getName().trim())) {

            throw new RuntimeException("Category already exists");
        }

        category.setName(category.getName().trim());

        return categoryRepository.save(category);
    }

    // GET ALL CATEGORIES
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    // GET CATEGORY BY ID
    public Category getCategoryById(Long id) {

        return categoryRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Category not found"));
    }

    // UPDATE CATEGORY
    @Transactional
    public Category updateCategory(
            Long id,
            Category updatedCategory) {

        if (updatedCategory.getName() == null
                || updatedCategory.getName().isBlank()) {

            throw new IllegalArgumentException(
                    "Category name cannot be empty");
        }

        Category category = getCategoryById(id);

        String newName = updatedCategory.getName().trim();

        if (categoryRepository.existsByNameIgnoreCase(newName)
                && !category.getName().equalsIgnoreCase(newName)) {

            throw new RuntimeException(
                    "Category name already exists");
        }

        category.setName(newName);
        category.setDescription(updatedCategory.getDescription());

        return categoryRepository.save(category);
    }

    // DELETE CATEGORY
    @Transactional
    public void deleteCategory(Long id) {

        Category category = getCategoryById(id);

        // Prevent deletion if events use this category
        if (!eventRepository.findByCategory_Id(id).isEmpty()) {

            throw new IllegalStateException(
                    "Cannot delete category because events are using it");
        }

        categoryRepository.delete(category);
    }
}
