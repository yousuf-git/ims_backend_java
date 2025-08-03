package com.project.ims.service;

import com.project.ims.dto.stockoutcategory.CreateStockOutCategoryDto;
import com.project.ims.dto.stockoutcategory.StockOutCategoryResponseDto;
import com.project.ims.entity.StockOutCategory;
import com.project.ims.repository.StockOutCategoryRepository;
import com.project.ims.exception.ResourceNotFoundException;
import com.project.ims.exception.DuplicateResourceException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service
@Transactional
public class StockOutCategoryService {

    @Autowired
    private StockOutCategoryRepository stockOutCategoryRepository;

    public StockOutCategoryResponseDto createStockOutCategory(CreateStockOutCategoryDto createStockOutCategoryDto) {
        if (stockOutCategoryRepository.existsByNameAndIsDeletedFalse(createStockOutCategoryDto.getName())) {
            throw new DuplicateResourceException("Stock out category with name " + createStockOutCategoryDto.getName() + " already exists");
        }

        StockOutCategory stockOutCategory = new StockOutCategory();
        stockOutCategory.setName(createStockOutCategoryDto.getName());
        stockOutCategory.setDescription(createStockOutCategoryDto.getDescription());

        StockOutCategory savedStockOutCategory = stockOutCategoryRepository.save(stockOutCategory);
        return mapToResponseDto(savedStockOutCategory);
    }

    @Transactional(readOnly = true)
    public StockOutCategoryResponseDto getStockOutCategoryById(Long id) {
        StockOutCategory stockOutCategory = stockOutCategoryRepository.findActiveById(id);
        if (stockOutCategory == null) {
            throw new ResourceNotFoundException("Stock out category not found with id: " + id);
        }
        return mapToResponseDto(stockOutCategory);
    }

    @Transactional(readOnly = true)
    public Page<StockOutCategoryResponseDto> getAllStockOutCategories(Pageable pageable) {
        Page<StockOutCategory> stockOutCategories = stockOutCategoryRepository.findAllActive(pageable);
        return stockOutCategories.map(this::mapToResponseDto);
    }

    @Transactional(readOnly = true)
    public Page<StockOutCategoryResponseDto> searchStockOutCategories(String search, Pageable pageable) {
        Page<StockOutCategory> stockOutCategories = stockOutCategoryRepository.findActiveBySearch(search, pageable);
        return stockOutCategories.map(this::mapToResponseDto);
    }

    public StockOutCategoryResponseDto updateStockOutCategory(Long id, CreateStockOutCategoryDto updateStockOutCategoryDto) {
        StockOutCategory stockOutCategory = stockOutCategoryRepository.findActiveById(id);
        if (stockOutCategory == null) {
            throw new ResourceNotFoundException("Stock out category not found with id: " + id);
        }

        if (!updateStockOutCategoryDto.getName().equals(stockOutCategory.getName()) &&
            stockOutCategoryRepository.existsByNameAndIsDeletedFalse(updateStockOutCategoryDto.getName())) {
            throw new DuplicateResourceException("Stock out category with name " + updateStockOutCategoryDto.getName() + " already exists");
        }

        stockOutCategory.setName(updateStockOutCategoryDto.getName());
        stockOutCategory.setDescription(updateStockOutCategoryDto.getDescription());

        StockOutCategory updatedStockOutCategory = stockOutCategoryRepository.save(stockOutCategory);
        return mapToResponseDto(updatedStockOutCategory);
    }

    public void deleteStockOutCategory(Long id) {
        StockOutCategory stockOutCategory = stockOutCategoryRepository.findActiveById(id);
        if (stockOutCategory == null) {
            throw new ResourceNotFoundException("Stock out category not found with id: " + id);
        }

        stockOutCategory.setIsDeleted(true);
        stockOutCategory.setDeletedAt(LocalDateTime.now());
        stockOutCategoryRepository.save(stockOutCategory);
    }

    private StockOutCategoryResponseDto mapToResponseDto(StockOutCategory stockOutCategory) {
        StockOutCategoryResponseDto dto = new StockOutCategoryResponseDto();
        dto.setStockOutCategoryId(stockOutCategory.getStockOutCategoryId());
        dto.setName(stockOutCategory.getName());
        dto.setDescription(stockOutCategory.getDescription());
        dto.setCreatedAt(stockOutCategory.getCreatedAt());
        dto.setUpdatedAt(stockOutCategory.getUpdatedAt());
        return dto;
    }
}
