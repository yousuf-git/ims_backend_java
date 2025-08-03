package com.project.ims.service;

import com.project.ims.dto.stockitem.CreateStockItemDto;
import com.project.ims.dto.stockitem.StockItemResponseDto;
import com.project.ims.entity.*;
import com.project.ims.repository.*;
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
public class StockItemService {

    @Autowired
    private StockItemRepository stockItemRepository;

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private StockInRepository stockInRepository;

    @Autowired
    private StockOutRepository stockOutRepository;

    public StockItemResponseDto createStockItem(CreateStockItemDto createStockItemDto) {
        // Validate item exists
        Item item = itemRepository.findActiveById(createStockItemDto.getItemId());
        if (item == null) {
            throw new ResourceNotFoundException("Item not found with id: " + createStockItemDto.getItemId());
        }

        // Check for duplicate serial number if provided
        if (createStockItemDto.getSerialNo() != null && !createStockItemDto.getSerialNo().isEmpty()) {
            if (stockItemRepository.existsBySerialNoAndIsDeletedFalse(createStockItemDto.getSerialNo())) {
                throw new DuplicateResourceException("Stock item with serial number " + createStockItemDto.getSerialNo() + " already exists");
            }
        }

        StockItem stockItem = new StockItem();
        stockItem.setItem(item);
        stockItem.setSerialNo(createStockItemDto.getSerialNo());

        // Validate and set stock in reference if provided
        if (createStockItemDto.getStockInId() != null) {
            StockIn stockIn = stockInRepository.findActiveById(createStockItemDto.getStockInId());
            if (stockIn == null) {
                throw new ResourceNotFoundException("Stock in record not found with id: " + createStockItemDto.getStockInId());
            }
            stockItem.setStockIn(stockIn);
        }

        // Validate and set stock out reference if provided
        if (createStockItemDto.getStockOutId() != null) {
            StockOut stockOut = stockOutRepository.findActiveById(createStockItemDto.getStockOutId());
            if (stockOut == null) {
                throw new ResourceNotFoundException("Stock out record not found with id: " + createStockItemDto.getStockOutId());
            }
            stockItem.setStockOut(stockOut);
        }

        StockItem savedStockItem = stockItemRepository.save(stockItem);
        return mapToResponseDto(savedStockItem);
    }

    @Transactional(readOnly = true)
    public StockItemResponseDto getStockItemById(Long id) {
        StockItem stockItem = stockItemRepository.findActiveById(id);
        if (stockItem == null) {
            throw new ResourceNotFoundException("Stock item not found with id: " + id);
        }
        return mapToResponseDto(stockItem);
    }

    @Transactional(readOnly = true)
    public StockItemResponseDto getStockItemBySerialNo(String serialNo) {
        StockItem stockItem = stockItemRepository.findActiveBySerialNo(serialNo);
        if (stockItem == null) {
            throw new ResourceNotFoundException("Stock item not found with serial number: " + serialNo);
        }
        return mapToResponseDto(stockItem);
    }

    @Transactional(readOnly = true)
    public Page<StockItemResponseDto> getAllStockItems(Pageable pageable) {
        Page<StockItem> stockItems = stockItemRepository.findAllActive(pageable);
        return stockItems.map(this::mapToResponseDto);
    }

    @Transactional(readOnly = true)
    public Page<StockItemResponseDto> getStockItemsByItem(Long itemId, Pageable pageable) {
        Page<StockItem> stockItems = stockItemRepository.findActiveByItem(itemId, pageable);
        return stockItems.map(this::mapToResponseDto);
    }

    @Transactional(readOnly = true)
    public Page<StockItemResponseDto> getAvailableStockItems(Pageable pageable) {
        Page<StockItem> stockItems = stockItemRepository.findActiveByStockOutIsNull(pageable);
        return stockItems.map(this::mapToResponseDto);
    }

    public StockItemResponseDto updateStockItem(Long id, CreateStockItemDto updateStockItemDto) {
        StockItem stockItem = stockItemRepository.findActiveById(id);
        if (stockItem == null) {
            throw new ResourceNotFoundException("Stock item not found with id: " + id);
        }

        // Check for duplicate serial number if being updated
        if (updateStockItemDto.getSerialNo() != null &&
            !updateStockItemDto.getSerialNo().equals(stockItem.getSerialNo()) &&
            stockItemRepository.existsBySerialNoAndIsDeletedFalse(updateStockItemDto.getSerialNo())) {
            throw new DuplicateResourceException("Stock item with serial number " + updateStockItemDto.getSerialNo() + " already exists");
        }

        // Validate and update item if changed
        if (!updateStockItemDto.getItemId().equals(stockItem.getItem().getItemId())) {
            Item item = itemRepository.findActiveById(updateStockItemDto.getItemId());
            if (item == null) {
                throw new ResourceNotFoundException("Item not found with id: " + updateStockItemDto.getItemId());
            }
            stockItem.setItem(item);
        }

        stockItem.setSerialNo(updateStockItemDto.getSerialNo());

        // Update stock in/out references if provided
        if (updateStockItemDto.getStockInId() != null) {
            StockIn stockIn = stockInRepository.findActiveById(updateStockItemDto.getStockInId());
            if (stockIn == null) {
                throw new ResourceNotFoundException("Stock in record not found with id: " + updateStockItemDto.getStockInId());
            }
            stockItem.setStockIn(stockIn);
        }

        if (updateStockItemDto.getStockOutId() != null) {
            StockOut stockOut = stockOutRepository.findActiveById(updateStockItemDto.getStockOutId());
            if (stockOut == null) {
                throw new ResourceNotFoundException("Stock out record not found with id: " + updateStockItemDto.getStockOutId());
            }
            stockItem.setStockOut(stockOut);
        }

        StockItem updatedStockItem = stockItemRepository.save(stockItem);
        return mapToResponseDto(updatedStockItem);
    }

    public void deleteStockItem(Long id) {
        StockItem stockItem = stockItemRepository.findActiveById(id);
        if (stockItem == null) {
            throw new ResourceNotFoundException("Stock item not found with id: " + id);
        }

        stockItem.setIsDeleted(true);
        stockItem.setDeletedAt(LocalDateTime.now());
        stockItemRepository.save(stockItem);
    }

    private StockItemResponseDto mapToResponseDto(StockItem stockItem) {
        StockItemResponseDto dto = new StockItemResponseDto();
        dto.setStockItemId(stockItem.getStockItemId());
        dto.setItemId(stockItem.getItem().getItemId());
        dto.setItemName(stockItem.getItem().getItemName());
        dto.setSerialNo(stockItem.getSerialNo());

        if (stockItem.getStockIn() != null) {
            dto.setStockInId(stockItem.getStockIn().getStockInId());
            dto.setStockInInvoiceNo(stockItem.getStockIn().getInvoiceNo());
        }

        if (stockItem.getStockOut() != null) {
            dto.setStockOutId(stockItem.getStockOut().getStockOutId());
            dto.setStockOutInvoiceNo(stockItem.getStockOut().getInvoiceNo());
            dto.setStatus("DISPATCHED");
        } else {
            dto.setStatus("IN_STOCK");
        }

        dto.setCreatedAt(stockItem.getCreatedAt());
        dto.setUpdatedAt(stockItem.getUpdatedAt());
        return dto;
    }

    // Enhanced IMS-specific methods
    @Transactional(readOnly = true)
    public Page<StockItemResponseDto> searchStockItems(String search, Pageable pageable) {
        Page<StockItem> stockItems = stockItemRepository.findActiveBySerialNoContaining(search, pageable);
        return stockItems.map(this::mapToResponseDto);
    }

    @Transactional(readOnly = true)
    public Object getStockItemHistory(String serialNo) {
        StockItem stockItem = stockItemRepository.findActiveBySerialNo(serialNo);
        if (stockItem == null) {
            throw new ResourceNotFoundException("Stock item not found with serial number: " + serialNo);
        }

        return new Object() {
            public final Long stockItemId = stockItem.getStockItemId();
            public final String serialNo = stockItem.getSerialNo();
            public final String itemName = stockItem.getItem().getItemName();
            public final String modelNo = stockItem.getItem().getModelNo();
            public final Object stockInDetails = stockItem.getStockIn() != null ? new Object() {
                public final Long stockInId = stockItem.getStockIn().getStockInId();
                public final String invoiceNo = stockItem.getStockIn().getInvoiceNo();
                public final Object receivedDate = stockItem.getStockIn().getDate();
                public final String supplierName = stockItem.getStockIn().getParty().getPartyName();
                public final String warehouseName = stockItem.getStockIn().getWarehouse().getName();
            } : null;
            public final Object stockOutDetails = stockItem.getStockOut() != null ? new Object() {
                public final Long stockOutId = stockItem.getStockOut().getStockOutId();
                public final String invoiceNo = stockItem.getStockOut().getInvoiceNo();
                public final Object dispatchDate = stockItem.getStockOut().getDate();
                public final String customerName = stockItem.getStockOut().getParty().getPartyName();
                public final String warehouseName = stockItem.getStockOut().getWarehouse().getName();
            } : null;
            public final String currentStatus = stockItem.getStockOut() != null ? "DISPATCHED" : "IN_STOCK";
            public final Object createdAt = stockItem.getCreatedAt();
        };
    }

    @Transactional
    public Object bulkDispatchStockItems(Object bulkDispatchDto) {
        // Implementation for bulk dispatch would require proper DTO structure
        // For now, returning a placeholder response
        return new Object() {
            public final String message = "Bulk dispatch functionality requires proper DTO implementation";
            public final int processedCount = 0;
        };
    }

    @Transactional(readOnly = true)
    public Page<StockItemResponseDto> getAvailableStockItemsByWarehouse(Long warehouseId, Pageable pageable) {
        Page<StockItem> stockItems = stockItemRepository.findAvailableByWarehouse(warehouseId, pageable);
        return stockItems.map(this::mapToResponseDto);
    }
}
