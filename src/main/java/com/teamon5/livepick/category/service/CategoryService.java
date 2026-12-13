package com.teamon5.livepick.category.service;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.category.dto.request.CategoryCreateRequest;
import com.teamon5.livepick.category.dto.request.CategoryStatusRequest;
import com.teamon5.livepick.category.dto.request.CategoryUpdateRequest;
import com.teamon5.livepick.category.dto.response.CategoryResponse;
import com.teamon5.livepick.category.entity.Category;
import com.teamon5.livepick.category.entity.CategoryStatus;
import com.teamon5.livepick.category.error.CategoryErrorCode;
import com.teamon5.livepick.category.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoryService {

    private final CategoryRepository categoryRepository;

    @Transactional
    public CategoryResponse create(CategoryCreateRequest request) {
        if (categoryRepository.existsByCategoryName(request.categoryName())) {
            throw duplicatedName(request.categoryName());
        }
        Category category = Category.create(request.categoryName(), request.displayOrder());
        return CategoryResponse.from(categoryRepository.save(category));
    }

    public List<CategoryResponse> findAll(CategoryStatus status) {
        List<Category> categories = status == null
                ? categoryRepository.findAll()
                : categoryRepository.findAllByStatus(status);
        return categories.stream()
                .map(CategoryResponse::from)
                .toList();
    }

    public CategoryResponse findByUuid(String categoryUuid) {
        return CategoryResponse.from(getCategory(categoryUuid));
    }

    public List<CategoryResponse> findActive() {
        return categoryRepository.findAllByStatus(CategoryStatus.ACTIVE).stream()
                .map(CategoryResponse::from)
                .toList();
    }

    public CategoryResponse findActiveByUuid(String categoryUuid) {
        Category category = getCategory(categoryUuid);
        if (!category.isActive()) {
            throw new BusinessException(
                    CategoryErrorCode.CATEGORY_NOT_FOUND,
                    "categoryUuid=" + categoryUuid
            );
        }
        return CategoryResponse.from(category);
    }

    @Transactional
    public CategoryResponse update(String categoryUuid, CategoryUpdateRequest request) {
        Category category = getCategory(categoryUuid);
        if (categoryRepository.existsByCategoryNameAndCategoryUuidNot(request.categoryName(), categoryUuid)) {
            throw duplicatedName(request.categoryName());
        }
        category.update(request.categoryName(), request.displayOrder());
        // 응답에 갱신된 version, updatedAt 을 담기 위해 먼저 반영한다
        categoryRepository.flush();
        return CategoryResponse.from(category);
    }

    @Transactional
    public CategoryResponse changeStatus(String categoryUuid, CategoryStatusRequest request) {
        Category category = getCategory(categoryUuid);
        category.changeStatus(request.status());
        categoryRepository.flush();
        return CategoryResponse.from(category);
    }

    @Transactional
    public void delete(String categoryUuid) {
        categoryRepository.delete(getCategory(categoryUuid));
    }

    private BusinessException duplicatedName(String categoryName) {
        return new BusinessException(
                CategoryErrorCode.CATEGORY_NAME_DUPLICATED,
                "categoryName=" + categoryName
        );
    }

    private Category getCategory(String categoryUuid) {
        return categoryRepository.findByCategoryUuid(categoryUuid)
                .orElseThrow(() -> new BusinessException(
                        CategoryErrorCode.CATEGORY_NOT_FOUND,
                        "categoryUuid=" + categoryUuid
                ));
    }
}
