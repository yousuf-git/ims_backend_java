package com.project.ims.service;

import com.project.ims.dto.stockincategory.CreateStockInCategoryDto;
import com.project.ims.dto.stockincategory.StockInCategoryResponseDto;
import com.project.ims.entity.StockInCategory;
import com.project.ims.repository.StockInCategoryRepository;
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
public class StockInCategoryService {

    @Autowired
    private StockInCategoryRepository stockInCategoryRepository;

    public StockInCategoryResponseDto createStockInCategory(CreateStockInCategoryDto createStockInCategoryDto) {
        // Check for duplicate name
        if (stockInCategoryRepository.existsByNameAndIsDeletedFalse(createStockInCategoryDto.getName())) {
            throw new DuplicateResourceException("Stock in category with name " + createStockInCategoryDto.getName() + " already exists");
        }

        StockInCategory stockInCategory = new StockInCategory();
        stockInCategory.setName(createStockInCategoryDto.getName());
        stockInCategory.setDescription(createStockInCategoryDto.getDescription());

        StockInCategory savedStockInCategory = stockInCategoryRepository.save(stockInCategory);
        return mapToResponseDto(savedStockInCategory);
    }

    @Transactional(readOnly = true)
    public StockInCategoryResponseDto getStockInCategoryById(Long id) {
        StockInCategory stockInCategory = stockInCategoryRepository.findActiveById(id);
        if (stockInCategory == null) {
            throw new ResourceNotFoundException("Stock in category not found with id: " + id);
        }
        return mapToResponseDto(stockInCategory);
    }

    @Transactional(readOnly = true)
    public Page<StockInCategoryResponseDto> getAllStockInCategories(Pageable pageable) {
        Page<StockInCategory> stockInCategories = stockInCategoryRepository.findAllActive(pageable);
        return stockInCategories.map(this::mapToResponseDto);
    }

    @Transactional(readOnly = true)
    public Page<StockInCategoryResponseDto> searchStockInCategories(String search, Pageable pageable) {
        Page<StockInCategory> stockInCategories = stockInCategoryRepository.findActiveBySearch(search, pageable);
        return stockInCategories.map(this::mapToResponseDto);
    }

    public StockInCategoryResponseDto updateStockInCategory(Long id, CreateStockInCategoryDto updateStockInCategoryDto) {
        StockInCategory stockInCategory = stockInCategoryRepository.findActiveById(id);
        if (stockInCategory == null) {
            throw new ResourceNotFoundException("Stock in category not found with id: " + id);
        }

        // Check for duplicate name if being updated
        if (!updateStockInCategoryDto.getName().equals(stockInCategory.getName()) &&
            stockInCategoryRepository.existsByNameAndIsDeletedFalse(updateStockInCategoryDto.getName())) {
            throw new DuplicateResourceException("Stock in category with name " + updateStockInCategoryDto.getName() + " already exists");
        }

        stockInCategory.setName(updateStockInCategoryDto.getName());
        stockInCategory.setDescription(updateStockInCategoryDto.getDescription());

        StockInCategory updatedStockInCategory = stockInCategoryRepository.save(stockInCategory);
        return mapToResponseDto(updatedStockInCategory);
    }

    public void deleteStockInCategory(Long id) {
        StockInCategory stockInCategory = stockInCategoryRepository.findActiveById(id);
        if (stockInCategory == null) {
            throw new ResourceNotFoundException("Stock in category not found with id: " + id);
        }

        // Soft delete
        stockInCategory.setIsDeleted(true);
        stockInCategory.setDeletedAt(LocalDateTime.now());
        stockInCategoryRepository.save(stockInCategory);
    }

    private StockInCategoryResponseDto mapToResponseDto(StockInCategory stockInCategory) {
        StockInCategoryResponseDto dto = new StockInCategoryResponseDto();
        dto.setStockInCategoryId(stockInCategory.getStockInCategoryId());
        dto.setName(stockInCategory.getName());
        dto.setDescription(stockInCategory.getDescription());
        dto.setCreatedAt(stockInCategory.getCreatedAt());
        dto.setUpdatedAt(stockInCategory.getUpdatedAt());
        return dto;
    }
}
