package com.project.ims.service;

import com.project.ims.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private StockItemRepository stockItemRepository;

    @Autowired
    private StockInRepository stockInRepository;

    @Autowired
    private StockOutRepository stockOutRepository;

    @Autowired
    private WarehouseRepository warehouseRepository;

    @Autowired
    private PartyRepository partyRepository;

    public Object getDashboardOverview() {
        Long totalItemsCount = itemRepository.count();
        Long totalStockItemsCount = stockItemRepository.count();
        Long availableStockCount = getAvailableStockCount();
        Long dispatchedStockCount = getDispatchedStockCount();
        Long totalWarehousesCount = warehouseRepository.count();
        Long totalSuppliersCount = getSupplierCount();
        Long totalCustomersCount = getCustomerCount();
        Long lowStockItemsCountValue = getLowStockItemsCount();

        return new Object() {
            public final Long totalItems = totalItemsCount != null ? totalItemsCount : 0L;
            public final Long totalStockItems = totalStockItemsCount != null ? totalStockItemsCount : 0L;
            public final Long availableStock = availableStockCount != null ? availableStockCount : 0L;
            public final Long dispatchedStock = dispatchedStockCount != null ? dispatchedStockCount : 0L;
            public final Long totalWarehouses = totalWarehousesCount != null ? totalWarehousesCount : 0L;
            public final Long totalSuppliers = totalSuppliersCount != null ? totalSuppliersCount : 0L;
            public final Long totalCustomers = totalCustomersCount != null ? totalCustomersCount : 0L;
            public final Long lowStockItemsCount = lowStockItemsCountValue != null ? lowStockItemsCountValue : 0L;
            public final Double stockUtilization = totalStockItemsCount != null && totalStockItemsCount > 0 ?
                ((double) dispatchedStockCount / totalStockItemsCount) * 100 : 0.0;
        };
    }

    public Object getStockSummary() {
        Long totalStockCount = stockItemRepository.count();
        Long availableStockCount = getAvailableStockCount();
        Long dispatchedStockCount = getDispatchedStockCount();
        Long pendingReceivalCount = getPendingReceivalCount();

        return new Object() {
            public final Long totalStock = totalStockCount != null ? totalStockCount : 0L;
            public final Long availableStock = availableStockCount != null ? availableStockCount : 0L;
            public final Long dispatchedStock = dispatchedStockCount != null ? dispatchedStockCount : 0L;
            public final Long pendingReceival = pendingReceivalCount != null ? pendingReceivalCount : 0L;
            public final Double availabilityRate = totalStockCount != null && totalStockCount > 0 ?
                ((double) availableStockCount / totalStockCount) * 100 : 0.0;
            public final Double dispatchRate = totalStockCount != null && totalStockCount > 0 ?
                ((double) dispatchedStockCount / totalStockCount) * 100 : 0.0;
        };
    }

    public Object getRecentActivities(int limit) {
        Pageable pageable = PageRequest.of(0, limit / 2, Sort.by("createdAt").descending());
        
        List<Object> activitiesList = new ArrayList<>();

        // Get recent stock in activities
        stockInRepository.findAllActive(pageable).forEach(stockIn -> {
            activitiesList.add(new Object() {
                public final String type = "STOCK_IN";
                public final Long id = stockIn.getStockInId();
                public final String description = "Received stock for invoice: " + stockIn.getInvoiceNo();
                public final String supplierName = stockIn.getParty().getPartyName();
                public final String warehouseName = stockIn.getWarehouse().getName();
                public final Object date = stockIn.getDate();
                public final Object createdAt = stockIn.getCreatedAt();
            });
        });

        // Get recent stock out activities
        stockOutRepository.findAllActive(pageable).forEach(stockOut -> {
            activitiesList.add(new Object() {
                public final String type = "STOCK_OUT";
                public final Long id = stockOut.getStockOutId();
                public final String description = "Dispatched stock for invoice: " + stockOut.getInvoiceNo();
                public final String customerName = stockOut.getParty().getPartyName();
                public final String warehouseName = stockOut.getWarehouse().getName();
                public final Object date = stockOut.getDate();
                public final Object createdAt = stockOut.getCreatedAt();
            });
        });

        return new Object() {
            public final List<Object> activities = activitiesList;
            public final int totalCount = activitiesList.size();
        };
    }

    public Object getSystemAlerts() {
        List<Object> alertsList = new ArrayList<>();

        // Low stock alerts
        Long lowStockCount = getLowStockItemsCount();
        if (lowStockCount > 0) {
            alertsList.add(new Object() {
                public final String type = "LOW_STOCK";
                public final String severity = "WARNING";
                public final String message = lowStockCount + " items are running low on stock";
                public final Long count = lowStockCount;
                public final Object timestamp = LocalDateTime.now();
            });
        }

        // Out of stock alerts
        Long outOfStockCount = getOutOfStockItemsCount();
        if (outOfStockCount > 0) {
            alertsList.add(new Object() {
                public final String type = "OUT_OF_STOCK";
                public final String severity = "CRITICAL";
                public final String message = outOfStockCount + " items are completely out of stock";
                public final Long count = outOfStockCount;
                public final Object timestamp = LocalDateTime.now();
            });
        }

        return new Object() {
            public final List<Object> alerts = alertsList;
            public final int totalAlerts = alertsList.size();
            public final boolean hasAlerts = alertsList.size() > 0;
        };
    }

    public Object getWarehouseSummary() {
        List<Object> warehouseSummariesList = new ArrayList<>();

        warehouseRepository.findAllActive(PageRequest.of(0, 100)).forEach(warehouse -> {
            Long warehouseStockCount = getStockByWarehouse(warehouse.getWarehouseId());
            Long availableStockCount = getAvailableStockByWarehouse(warehouse.getWarehouseId());

            warehouseSummariesList.add(new Object() {
                public final Long warehouseId = warehouse.getWarehouseId();
                public final String warehouseName = warehouse.getName();
                public final String location = warehouse.getAddress();
                public final Long totalStock = warehouseStockCount != null ? warehouseStockCount : 0L;
                public final Long availableStock = availableStockCount != null ? availableStockCount : 0L;
                public final Long dispatchedStock = warehouseStockCount != null && availableStockCount != null ?
                    warehouseStockCount - availableStockCount : 0L;
                public final Double utilization = warehouseStockCount != null && warehouseStockCount > 0 ?
                    ((double) (warehouseStockCount - availableStockCount) / warehouseStockCount) * 100 : 0.0;
            });
        });

        return new Object() {
            public final List<Object> warehouses = warehouseSummariesList;
            public final int totalWarehouses = warehouseSummariesList.size();
        };
    }

    public Object getMonthlyTrends(int months) {
        // This would require more complex date-based queries
        // For now, providing a basic structure
        List<Object> trendsList = new ArrayList<>();

        for (int i = months - 1; i >= 0; i--) {
            final int monthOffset = i;
            trendsList.add(new Object() {
                public final String month = LocalDateTime.now().minusMonths(monthOffset).getMonth().toString();
                public final int year = LocalDateTime.now().minusMonths(monthOffset).getYear();
                public final Long stockIn = 0L; // Would need date-based queries
                public final Long stockOut = 0L; // Would need date-based queries
                public final Long netMovement = 0L;
            });
        }

        return new Object() {
            public final List<Object> trends = trendsList;
            public final String message = "Monthly trends require date-based repository queries implementation";
        };
    }

    // Helper methods - Optimized for better performance
    private Long getAvailableStockCount() {
        try {
            // Use direct repository query instead of loading all data
            return stockItemRepository.countByIsDeletedFalseAndStockOutIsNull();
        } catch (Exception e) {
            return 0L;
        }
    }

    private Long getDispatchedStockCount() {
        try {
            // Use direct repository query instead of loading all data
            return stockItemRepository.countByIsDeletedFalseAndStockOutIsNotNull();
        } catch (Exception e) {
            return 0L;
        }
    }

    private Long getPendingReceivalCount() {
        // This would require additional business logic or status tracking
        // Could be implemented with StockIn records that don't have corresponding StockItems yet
        return 0L;
    }

    private Long getSupplierCount() {
        // This should be implemented with proper Party type/role filtering
        // For now using rough estimation
        return partyRepository.count() / 2;
    }

    private Long getCustomerCount() {
        // This should be implemented with proper Party type/role filtering
        // For now using rough estimation
        return partyRepository.count() / 2;
    }

    private Long getLowStockItemsCount() {
        try {
            return (long) itemRepository.findLowStockItems(PageRequest.of(0, 1000)).getNumberOfElements();
        } catch (Exception e) {
            return 0L;
        }
    }

    private Long getOutOfStockItemsCount() {
        try {
            return (long) itemRepository.findOutOfStockItems(PageRequest.of(0, 1000)).getNumberOfElements();
        } catch (Exception e) {
            return 0L;
        }
    }

    private Long getStockByWarehouse(Long warehouseId) {
        try {
            // This would require a repository method to count stock items by warehouse through StockIn
            return stockItemRepository.countByIsDeletedFalseAndStockInWarehouseWarehouseId(warehouseId);
        } catch (Exception e) {
            return 0L;
        }
    }

    private Long getAvailableStockByWarehouse(Long warehouseId) {
        try {
            // Count available stock items in specific warehouse
            return stockItemRepository.countByIsDeletedFalseAndStockOutIsNullAndStockInWarehouseWarehouseId(warehouseId);
        } catch (Exception e) {
            return 0L;
        }
    }
}
