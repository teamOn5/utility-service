package com.teamon5.livepick.category.repository;

import com.teamon5.livepick.category.entity.Category;
import com.teamon5.livepick.category.entity.CategoryStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class CategoryRepositoryImpl implements CategoryRepository {

    private final CategoryJpaRepository categoryJpaRepository;

    @Override
    public Category save(Category category) {
        return categoryJpaRepository.save(category);
    }

    @Override
    public Optional<Category> findByCategoryUuid(String categoryUuid) {
        return categoryJpaRepository.findByCategoryUuid(categoryUuid);
    }

    @Override
    public boolean existsByCategoryName(String categoryName) {
        return categoryJpaRepository.existsByCategoryName(categoryName);
    }

    @Override
    public boolean existsByCategoryNameAndCategoryUuidNot(String categoryName, String categoryUuid) {
        return categoryJpaRepository.existsByCategoryNameAndCategoryUuidNot(categoryName, categoryUuid);
    }

    @Override
    public void flush() {
        categoryJpaRepository.flush();
    }

    @Override
    public List<Category> findAll() {
        return categoryJpaRepository.findAllByOrderByDisplayOrderAscCategoryNameAsc();
    }

    @Override
    public List<Category> findAllByStatus(CategoryStatus status) {
        return categoryJpaRepository.findAllByStatusOrderByDisplayOrderAscCategoryNameAsc(status);
    }

    @Override
    public void delete(Category category) {
        categoryJpaRepository.delete(category);
    }
}
