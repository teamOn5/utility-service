package com.teamon5.livepick.category.repository;

import com.teamon5.livepick.category.entity.Category;
import com.teamon5.livepick.category.entity.CategoryStatus;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository {

    Category save(Category category);

    Optional<Category> findByCategoryUuid(String categoryUuid);

    boolean existsByCategoryName(String categoryName);

    boolean existsByCategoryNameAndCategoryUuidNot(String categoryName, String categoryUuid);

    void flush();

    List<Category> findAll();

    List<Category> findAllByStatus(CategoryStatus status);

    void delete(Category category);
}
