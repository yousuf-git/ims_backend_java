package com.project.ims.service;

import com.project.ims.dto.stockout.CreateStockOutDto;
import com.project.ims.dto.stockout.StockOutResponseDto;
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
public class StockOutService {

    @Autowired
    private StockOutRepository stockOutRepository;

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private PartyRepository partyRepository;

    @Autowired
    private WarehouseRepository warehouseRepository;

    @Autowired
    private StockOutCategoryRepository stockOutCategoryRepository;

    @Autowired
    private DeliveryStatusRepository deliveryStatusRepository;

    @Autowired
    private InstallationStatusRepository installationStatusRepository;

    @Autowired
    private StoreRepository storeRepository;

    @Autowired
    private LogisticsProviderCategoryRepository logisticsProviderCategoryRepository;

    public StockOutResponseDto createStockOut(CreateStockOutDto createStockOutDto) {
        // Validate required foreign key references
        Item item = itemRepository.findActiveById(createStockOutDto.getItemId());
        if (item == null) {
            throw new ResourceNotFoundException("Item not found with id: " + createStockOutDto.getItemId());
        }

        Party party = partyRepository.findActiveById(createStockOutDto.getPartyId());
        if (party == null) {
            throw new ResourceNotFoundException("Party not found with id: " + createStockOutDto.getPartyId());
        }

        Warehouse warehouse = warehouseRepository.findActiveById(createStockOutDto.getWarehouseId());
        if (warehouse == null) {
            throw new ResourceNotFoundException("Warehouse not found with id: " + createStockOutDto.getWarehouseId());
        }

        StockOutCategory stockOutCategory = stockOutCategoryRepository.findActiveById(createStockOutDto.getStockOutCategoryId());
        if (stockOutCategory == null) {
            throw new ResourceNotFoundException("Stock out category not found with id: " + createStockOutDto.getStockOutCategoryId());
        }

        StockOut stockOut = new StockOut();
        stockOut.setItem(item);
        stockOut.setParty(party);
        stockOut.setWarehouse(warehouse);
        stockOut.setStockOutCategory(stockOutCategory);

        // Set optional foreign key references
        if (createStockOutDto.getDeliveryStatusId() != null) {
            DeliveryStatus deliveryStatus = deliveryStatusRepository.findActiveById(createStockOutDto.getDeliveryStatusId());
            if (deliveryStatus == null) {
                throw new ResourceNotFoundException("Delivery status not found with id: " + createStockOutDto.getDeliveryStatusId());
            }
            stockOut.setDeliveryStatus(deliveryStatus);
        }

        if (createStockOutDto.getInstallationStatusId() != null) {
            InstallationStatus installationStatus = installationStatusRepository.findActiveById(createStockOutDto.getInstallationStatusId());
            if (installationStatus == null) {
                throw new ResourceNotFoundException("Installation status not found with id: " + createStockOutDto.getInstallationStatusId());
            }
            stockOut.setInstallationStatus(installationStatus);
        }

        if (createStockOutDto.getStoreId() != null) {
            Store store = storeRepository.findActiveById(createStockOutDto.getStoreId());
            if (store == null) {
                throw new ResourceNotFoundException("Store not found with id: " + createStockOutDto.getStoreId());
            }
            stockOut.setStore(store);
        }

        if (createStockOutDto.getLogisticsProviderCategoryId() != null) {
            LogisticsProviderCategory logisticsProviderCategory = logisticsProviderCategoryRepository.findActiveById(createStockOutDto.getLogisticsProviderCategoryId());
            if (logisticsProviderCategory == null) {
                throw new ResourceNotFoundException("Logistics provider category not found with id: " + createStockOutDto.getLogisticsProviderCategoryId());
            }
            stockOut.setLogisticsProviderCategory(logisticsProviderCategory);
        }

        stockOut.setDate(createStockOutDto.getDate());
        stockOut.setInvoiceNo(createStockOutDto.getInvoiceNo());
        stockOut.setQuantity(createStockOutDto.getQuantity());
        stockOut.setNote(createStockOutDto.getNote());

        StockOut savedStockOut = stockOutRepository.save(stockOut);
        return mapToResponseDto(savedStockOut);
    }

    @Transactional(readOnly = true)
    public StockOutResponseDto getStockOutById(Long id) {
        StockOut stockOut = stockOutRepository.findActiveById(id);
        if (stockOut == null) {
            throw new ResourceNotFoundException("Stock out record not found with id: " + id);
        }
        return mapToResponseDto(stockOut);
    }

    @Transactional(readOnly = true)
    public Page<StockOutResponseDto> getAllStockOuts(Pageable pageable) {
        Page<StockOut> stockOuts = stockOutRepository.findAllActive(pageable);
        return stockOuts.map(this::mapToResponseDto);
    }

    @Transactional(readOnly = true)
    public Page<StockOutResponseDto> getStockOutsByItem(Long itemId, Pageable pageable) {
        Page<StockOut> stockOuts = stockOutRepository.findActiveByItem(itemId, pageable);
        return stockOuts.map(this::mapToResponseDto);
    }

    @Transactional(readOnly = true)
    public Page<StockOutResponseDto> getStockOutsByWarehouse(Long warehouseId, Pageable pageable) {
        Page<StockOut> stockOuts = stockOutRepository.findActiveByWarehouse(warehouseId, pageable);
        return stockOuts.map(this::mapToResponseDto);
    }

    @Transactional(readOnly = true)
    public Page<StockOutResponseDto> getStockOutsByDeliveryStatus(Long statusId, Pageable pageable) {
        Page<StockOut> stockOuts = stockOutRepository.findActiveByDeliveryStatus(statusId, pageable);
        return stockOuts.map(this::mapToResponseDto);
    }

    public StockOutResponseDto updateStockOut(Long id, CreateStockOutDto updateStockOutDto) {
        StockOut stockOut = stockOutRepository.findActiveById(id);
        if (stockOut == null) {
            throw new ResourceNotFoundException("Stock out record not found with id: " + id);
        }

        // Validate and update required foreign key references
        if (!updateStockOutDto.getItemId().equals(stockOut.getItem().getItemId())) {
            Item item = itemRepository.findActiveById(updateStockOutDto.getItemId());
            if (item == null) {
                throw new ResourceNotFoundException("Item not found with id: " + updateStockOutDto.getItemId());
            }
            stockOut.setItem(item);
        }

        // Update other fields...
        stockOut.setDate(updateStockOutDto.getDate());
        stockOut.setInvoiceNo(updateStockOutDto.getInvoiceNo());
        stockOut.setQuantity(updateStockOutDto.getQuantity());
        stockOut.setNote(updateStockOutDto.getNote());

        StockOut updatedStockOut = stockOutRepository.save(stockOut);
        return mapToResponseDto(updatedStockOut);
    }

    public void deleteStockOut(Long id) {
        StockOut stockOut = stockOutRepository.findActiveById(id);
        if (stockOut == null) {
            throw new ResourceNotFoundException("Stock out record not found with id: " + id);
        }

        stockOut.setIsDeleted(true);
        stockOut.setDeletedAt(LocalDateTime.now());
        stockOutRepository.save(stockOut);
    }

    private StockOutResponseDto mapToResponseDto(StockOut stockOut) {
        StockOutResponseDto dto = new StockOutResponseDto();
        dto.setStockOutId(stockOut.getStockOutId());
        dto.setItemId(stockOut.getItem().getItemId());
        dto.setItemName(stockOut.getItem().getItemName());
        dto.setPartyId(stockOut.getParty().getPartyId());
        dto.setPartyName(stockOut.getParty().getPartyName());
        dto.setWarehouseId(stockOut.getWarehouse().getWarehouseId());
        dto.setWarehouseName(stockOut.getWarehouse().getName());
        dto.setStockOutCategoryId(stockOut.getStockOutCategory().getStockOutCategoryId());
        dto.setStockOutCategoryName(stockOut.getStockOutCategory().getName());

        // Set optional fields
        if (stockOut.getDeliveryStatus() != null) {
            dto.setDeliveryStatusId(stockOut.getDeliveryStatus().getDeliveryStatusId());
            dto.setDeliveryStatusName(stockOut.getDeliveryStatus().getName());
        }

        if (stockOut.getInstallationStatus() != null) {
            dto.setInstallationStatusId(stockOut.getInstallationStatus().getInstallationStatusId());
            dto.setInstallationStatusName(stockOut.getInstallationStatus().getName());
        }

        if (stockOut.getStore() != null) {
            dto.setStoreId(stockOut.getStore().getStoreId());
            dto.setStoreName(stockOut.getStore().getStoreName());
        }

        if (stockOut.getLogisticsProviderCategory() != null) {
            dto.setLogisticsProviderCategoryId(stockOut.getLogisticsProviderCategory().getLogisticsProviderCategoryId());
            dto.setLogisticsProviderCategoryName(stockOut.getLogisticsProviderCategory().getLogisticsProviderCategoryName());
        }

        dto.setDate(stockOut.getDate());
        dto.setInvoiceNo(stockOut.getInvoiceNo());
        dto.setQuantity(stockOut.getQuantity());
        dto.setNote(stockOut.getNote());
        dto.setCreatedAt(stockOut.getCreatedAt());
        dto.setUpdatedAt(stockOut.getUpdatedAt());
        return dto;
    }

    // Enhanced IMS-specific methods for StockOut
    @Transactional(readOnly = true)
    public Page<StockOutResponseDto> getStockOutsByCustomer(Long customerId, Pageable pageable) {
        Page<StockOut> stockOuts = stockOutRepository.findActiveByCustomer(customerId, pageable);
        return stockOuts.map(this::mapToResponseDto);
    }

    @Transactional(readOnly = true)
    public Page<StockOutResponseDto> searchStockOuts(String search, Pageable pageable) {
        Page<StockOut> stockOuts = stockOutRepository.findActiveBySearch(search, pageable);
        return stockOuts.map(this::mapToResponseDto);
    }

    @Transactional(readOnly = true)
    public Page<StockOutResponseDto> getPendingDispatchRecords(Pageable pageable) {
        Page<StockOut> stockOuts = stockOutRepository.findPendingDispatch(pageable);
        return stockOuts.map(this::mapToResponseDto);
    }

    @Transactional(readOnly = true)
    public Object getMonthlyStockOutSummary(int months) {
        // This would require complex date-based aggregation queries
        // For now, providing a basic structure
        return new Object() {
            public final String message = "Monthly summary functionality requires date-based aggregation queries";
            public final int monthsAnalyzed = months;
            public final Object summary = "Implementation pending for complex date queries";
        };
    }
}
