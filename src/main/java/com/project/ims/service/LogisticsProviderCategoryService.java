package com.project.ims.service;

import com.project.ims.dto.logisticsprovidercategory.CreateLogisticsProviderCategoryDto;
import com.project.ims.dto.logisticsprovidercategory.LogisticsProviderCategoryResponseDto;
import com.project.ims.entity.LogisticsProviderCategory;
import com.project.ims.repository.LogisticsProviderCategoryRepository;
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
public class LogisticsProviderCategoryService {

    @Autowired
    private LogisticsProviderCategoryRepository logisticsProviderCategoryRepository;

    public LogisticsProviderCategoryResponseDto createLogisticsProviderCategory(CreateLogisticsProviderCategoryDto createLogisticsProviderCategoryDto) {
        if (logisticsProviderCategoryRepository.existsByLogisticsProviderCategoryNameAndIsDeletedFalse(createLogisticsProviderCategoryDto.getLogisticsProviderCategoryName())) {
            throw new DuplicateResourceException("Logistics provider category with name " + createLogisticsProviderCategoryDto.getLogisticsProviderCategoryName() + " already exists");
        }

        LogisticsProviderCategory logisticsProviderCategory = new LogisticsProviderCategory();
        logisticsProviderCategory.setLogisticsProviderCategoryName(createLogisticsProviderCategoryDto.getLogisticsProviderCategoryName());

        LogisticsProviderCategory savedLogisticsProviderCategory = logisticsProviderCategoryRepository.save(logisticsProviderCategory);
        return mapToResponseDto(savedLogisticsProviderCategory);
    }

    @Transactional(readOnly = true)
    public LogisticsProviderCategoryResponseDto getLogisticsProviderCategoryById(Long id) {
        LogisticsProviderCategory logisticsProviderCategory = logisticsProviderCategoryRepository.findActiveById(id);
        if (logisticsProviderCategory == null) {
            throw new ResourceNotFoundException("Logistics provider category not found with id: " + id);
        }
        return mapToResponseDto(logisticsProviderCategory);
    }

    @Transactional(readOnly = true)
    public Page<LogisticsProviderCategoryResponseDto> getAllLogisticsProviderCategories(Pageable pageable) {
        Page<LogisticsProviderCategory> logisticsProviderCategories = logisticsProviderCategoryRepository.findAllActive(pageable);
        return logisticsProviderCategories.map(this::mapToResponseDto);
    }

    @Transactional(readOnly = true)
    public Page<LogisticsProviderCategoryResponseDto> searchLogisticsProviderCategories(String search, Pageable pageable) {
        Page<LogisticsProviderCategory> logisticsProviderCategories = logisticsProviderCategoryRepository.findActiveBySearch(search, pageable);
        return logisticsProviderCategories.map(this::mapToResponseDto);
    }

    public LogisticsProviderCategoryResponseDto updateLogisticsProviderCategory(Long id, CreateLogisticsProviderCategoryDto updateLogisticsProviderCategoryDto) {
        LogisticsProviderCategory logisticsProviderCategory = logisticsProviderCategoryRepository.findActiveById(id);
        if (logisticsProviderCategory == null) {
            throw new ResourceNotFoundException("Logistics provider category not found with id: " + id);
        }

        if (!updateLogisticsProviderCategoryDto.getLogisticsProviderCategoryName().equals(logisticsProviderCategory.getLogisticsProviderCategoryName()) &&
            logisticsProviderCategoryRepository.existsByLogisticsProviderCategoryNameAndIsDeletedFalse(updateLogisticsProviderCategoryDto.getLogisticsProviderCategoryName())) {
            throw new DuplicateResourceException("Logistics provider category with name " + updateLogisticsProviderCategoryDto.getLogisticsProviderCategoryName() + " already exists");
        }

        logisticsProviderCategory.setLogisticsProviderCategoryName(updateLogisticsProviderCategoryDto.getLogisticsProviderCategoryName());

        LogisticsProviderCategory updatedLogisticsProviderCategory = logisticsProviderCategoryRepository.save(logisticsProviderCategory);
        return mapToResponseDto(updatedLogisticsProviderCategory);
    }

    public void deleteLogisticsProviderCategory(Long id) {
        LogisticsProviderCategory logisticsProviderCategory = logisticsProviderCategoryRepository.findActiveById(id);
        if (logisticsProviderCategory == null) {
            throw new ResourceNotFoundException("Logistics provider category not found with id: " + id);
        }

        logisticsProviderCategory.setIsDeleted(true);
        logisticsProviderCategory.setDeletedAt(LocalDateTime.now());
        logisticsProviderCategoryRepository.save(logisticsProviderCategory);
    }

    private LogisticsProviderCategoryResponseDto mapToResponseDto(LogisticsProviderCategory logisticsProviderCategory) {
        LogisticsProviderCategoryResponseDto dto = new LogisticsProviderCategoryResponseDto();
        dto.setLogisticsProviderCategoryId(logisticsProviderCategory.getLogisticsProviderCategoryId());
        dto.setLogisticsProviderCategoryName(logisticsProviderCategory.getLogisticsProviderCategoryName());
        dto.setCreatedAt(logisticsProviderCategory.getCreatedAt());
        dto.setUpdatedAt(logisticsProviderCategory.getUpdatedAt());
        return dto;
    }
}
