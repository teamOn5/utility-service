package com.teamon5.livepick.category.repository;

import com.teamon5.livepick.category.entity.Category;
import com.teamon5.livepick.category.entity.CategoryStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoryJpaRepository extends JpaRepository<Category, Long> {

    Optional<Category> findByCategoryUuid(String categoryUuid);

    boolean existsByCategoryName(String categoryName);

    boolean existsByCategoryNameAndCategoryUuidNot(String categoryName, String categoryUuid);

    List<Category> findAllByOrderByDisplayOrderAscCategoryNameAsc();

    List<Category> findAllByStatusOrderByDisplayOrderAscCategoryNameAsc(CategoryStatus status);
}
