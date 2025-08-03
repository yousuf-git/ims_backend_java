package com.project.ims.service;

import com.project.ims.dto.stockin.CreateStockInDto;
import com.project.ims.dto.stockin.StockInResponseDto;
import com.project.ims.entity.*;
import com.project.ims.repository.*;
import com.project.ims.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service
@Transactional
public class StockInService {

    @Autowired
    private StockInRepository stockInRepository;

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private PartyRepository partyRepository;

    @Autowired
    private WarehouseRepository warehouseRepository;

    @Autowired
    private StockInCategoryRepository stockInCategoryRepository;

    public StockInResponseDto createStockIn(CreateStockInDto createStockInDto) {
        // Validate foreign key references
        Item item = itemRepository.findActiveById(createStockInDto.getItemId());
        if (item == null) {
            throw new ResourceNotFoundException("Item not found with id: " + createStockInDto.getItemId());
        }

        Party party = partyRepository.findActiveById(createStockInDto.getPartyId());
        if (party == null) {
            throw new ResourceNotFoundException("Party not found with id: " + createStockInDto.getPartyId());
        }

        Warehouse warehouse = warehouseRepository.findActiveById(createStockInDto.getWarehouseId());
        if (warehouse == null) {
            throw new ResourceNotFoundException("Warehouse not found with id: " + createStockInDto.getWarehouseId());
        }

        StockInCategory stockInCategory = stockInCategoryRepository.findActiveById(createStockInDto.getStockInCategoryId());
        if (stockInCategory == null) {
            throw new ResourceNotFoundException("Stock in category not found with id: " + createStockInDto.getStockInCategoryId());
        }

        StockIn stockIn = new StockIn();
        stockIn.setItem(item);
        stockIn.setParty(party);
        stockIn.setWarehouse(warehouse);
        stockIn.setStockInCategory(stockInCategory);
        stockIn.setDate(createStockInDto.getDate());
        stockIn.setOpening(createStockInDto.getOpening());
        stockIn.setClosing(createStockInDto.getClosing());
        stockIn.setStockAdded(createStockInDto.getStockAdded());
        stockIn.setStockRemaining(createStockInDto.getStockRemaining());
        stockIn.setInvoiceNo(createStockInDto.getInvoiceNo());
        stockIn.setNote(createStockInDto.getNote());

        StockIn savedStockIn = stockInRepository.save(stockIn);
        return mapToResponseDto(savedStockIn);
    }

    @Transactional(readOnly = true)
    public StockInResponseDto getStockInById(Long id) {
        StockIn stockIn = stockInRepository.findActiveById(id);
        if (stockIn == null) {
            throw new ResourceNotFoundException("Stock in record not found with id: " + id);
        }
        return mapToResponseDto(stockIn);
    }

    @Transactional(readOnly = true)
    public Page<StockInResponseDto> getAllStockIns(Pageable pageable) {
        Page<StockIn> stockIns = stockInRepository.findAllActive(pageable);
        return stockIns.map(this::mapToResponseDto);
    }

    @Transactional(readOnly = true)
    public Page<StockInResponseDto> getStockInsByItem(Long itemId, Pageable pageable) {
        Page<StockIn> stockIns = stockInRepository.findActiveByItem(itemId, pageable);
        return stockIns.map(this::mapToResponseDto);
    }

    @Transactional(readOnly = true)
    public Page<StockInResponseDto> getStockInsByWarehouse(Long warehouseId, Pageable pageable) {
        Page<StockIn> stockIns = stockInRepository.findActiveByWarehouse(warehouseId, pageable);
        return stockIns.map(this::mapToResponseDto);
    }

    public StockInResponseDto updateStockIn(Long id, CreateStockInDto updateStockInDto) {
        StockIn stockIn = stockInRepository.findActiveById(id);
        if (stockIn == null) {
            throw new ResourceNotFoundException("Stock in record not found with id: " + id);
        }

        // Validate foreign key references if they are being updated
        if (!updateStockInDto.getItemId().equals(stockIn.getItem().getItemId())) {
            Item item = itemRepository.findActiveById(updateStockInDto.getItemId());
            if (item == null) {
                throw new ResourceNotFoundException("Item not found with id: " + updateStockInDto.getItemId());
            }
            stockIn.setItem(item);
        }

        if (!updateStockInDto.getPartyId().equals(stockIn.getParty().getPartyId())) {
            Party party = partyRepository.findActiveById(updateStockInDto.getPartyId());
            if (party == null) {
                throw new ResourceNotFoundException("Party not found with id: " + updateStockInDto.getPartyId());
            }
            stockIn.setParty(party);
        }

        if (!updateStockInDto.getWarehouseId().equals(stockIn.getWarehouse().getWarehouseId())) {
            Warehouse warehouse = warehouseRepository.findActiveById(updateStockInDto.getWarehouseId());
            if (warehouse == null) {
                throw new ResourceNotFoundException("Warehouse not found with id: " + updateStockInDto.getWarehouseId());
            }
            stockIn.setWarehouse(warehouse);
        }

        if (!updateStockInDto.getStockInCategoryId().equals(stockIn.getStockInCategory().getStockInCategoryId())) {
            StockInCategory stockInCategory = stockInCategoryRepository.findActiveById(updateStockInDto.getStockInCategoryId());
            if (stockInCategory == null) {
                throw new ResourceNotFoundException("Stock in category not found with id: " + updateStockInDto.getStockInCategoryId());
            }
            stockIn.setStockInCategory(stockInCategory);
        }

        stockIn.setDate(updateStockInDto.getDate());
        stockIn.setOpening(updateStockInDto.getOpening());
        stockIn.setClosing(updateStockInDto.getClosing());
        stockIn.setStockAdded(updateStockInDto.getStockAdded());
        stockIn.setStockRemaining(updateStockInDto.getStockRemaining());
        stockIn.setInvoiceNo(updateStockInDto.getInvoiceNo());
        stockIn.setNote(updateStockInDto.getNote());

        StockIn updatedStockIn = stockInRepository.save(stockIn);
        return mapToResponseDto(updatedStockIn);
    }

    public void deleteStockIn(Long id) {
        StockIn stockIn = stockInRepository.findActiveById(id);
        if (stockIn == null) {
            throw new ResourceNotFoundException("Stock in record not found with id: " + id);
        }

        stockIn.setIsDeleted(true);
        stockIn.setDeletedAt(LocalDateTime.now());
        stockInRepository.save(stockIn);
    }

    private StockInResponseDto mapToResponseDto(StockIn stockIn) {
        StockInResponseDto dto = new StockInResponseDto();
        dto.setStockInId(stockIn.getStockInId());
        dto.setItemId(stockIn.getItem().getItemId());
        dto.setItemName(stockIn.getItem().getItemName());
        dto.setPartyId(stockIn.getParty().getPartyId());
        dto.setPartyName(stockIn.getParty().getPartyName());
        dto.setWarehouseId(stockIn.getWarehouse().getWarehouseId());
        dto.setWarehouseName(stockIn.getWarehouse().getName());
        dto.setStockInCategoryId(stockIn.getStockInCategory().getStockInCategoryId());
        dto.setStockInCategoryName(stockIn.getStockInCategory().getName());
        dto.setDate(stockIn.getDate());
        dto.setOpening(stockIn.getOpening());
        dto.setClosing(stockIn.getClosing());
        dto.setStockAdded(stockIn.getStockAdded());
        dto.setStockRemaining(stockIn.getStockRemaining());
        dto.setInvoiceNo(stockIn.getInvoiceNo());
        dto.setNote(stockIn.getNote());
        dto.setCreatedAt(stockIn.getCreatedAt());
        dto.setUpdatedAt(stockIn.getUpdatedAt());
        return dto;
    }

    // Enhanced IMS-specific methods
    @Transactional(readOnly = true)
    public Page<StockInResponseDto> getStockInsBySupplier(Long supplierId, Pageable pageable) {
        Page<StockIn> stockIns = stockInRepository.findActiveBySupplier(supplierId, pageable);
        return stockIns.map(this::mapToResponseDto);
    }

    @Transactional(readOnly = true)
    public Page<StockInResponseDto> searchStockIns(String search, Pageable pageable) {
        Page<StockIn> stockIns = stockInRepository.findActiveBySearch(search, pageable);
        return stockIns.map(this::mapToResponseDto);
    }

    @Transactional(readOnly = true)
    public Object getMonthlyStockInSummary(int months) {
        // This would require complex date-based aggregation queries
        // For now, providing a basic structure
        return new Object() {
            public final String message = "Monthly summary functionality requires date-based aggregation queries";
            public final int monthsAnalyzed = months;
            public final Object summary = "Implementation pending for complex date queries";
        };
    }
}
