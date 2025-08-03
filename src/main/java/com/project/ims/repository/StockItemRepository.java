package com.project.ims.repository;

import com.project.ims.entity.StockItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface StockItemRepository extends JpaRepository<StockItem, Long> {

    @Query("SELECT s FROM StockItem s WHERE s.isDeleted = false")
    Page<StockItem> findAllActive(Pageable pageable);

    @Query("SELECT s FROM StockItem s WHERE s.isDeleted = false AND s.stockItemId = :id")
    StockItem findActiveById(@Param("id") Long id);

    @Query("SELECT s FROM StockItem s WHERE s.isDeleted = false AND s.serialNo = :serialNo")
    StockItem findActiveBySerialNo(@Param("serialNo") String serialNo);

    @Query("SELECT s FROM StockItem s WHERE s.isDeleted = false AND s.item.itemId = :itemId")
    Page<StockItem> findActiveByItem(@Param("itemId") Long itemId, Pageable pageable);

    @Query("SELECT s FROM StockItem s WHERE s.isDeleted = false AND s.stockOut IS NULL")
    Page<StockItem> findActiveByStockOutIsNull(Pageable pageable);

    @Query("SELECT CASE WHEN COUNT(s) > 0 THEN true ELSE false END FROM StockItem s " +
           "WHERE s.isDeleted = false AND s.serialNo = :serialNo")
    boolean existsBySerialNoAndIsDeletedFalse(@Param("serialNo") String serialNo);

    // Additional useful queries
    @Query("SELECT s FROM StockItem s WHERE s.isDeleted = false AND s.stockIn.stockInId = :stockInId")
    Page<StockItem> findActiveByStockIn(@Param("stockInId") Long stockInId, Pageable pageable);

    @Query("SELECT s FROM StockItem s WHERE s.isDeleted = false AND s.stockOut.stockOutId = :stockOutId")
    Page<StockItem> findActiveByStockOut(@Param("stockOutId") Long stockOutId, Pageable pageable);

    @Query("SELECT s FROM StockItem s WHERE s.isDeleted = false AND " +
           "LOWER(s.serialNo) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<StockItem> findActiveBySerialNoContaining(@Param("search") String search, Pageable pageable);

    @Query("SELECT COUNT(s) FROM StockItem s WHERE s.isDeleted = false AND s.item.itemId = :itemId AND s.stockOut IS NULL")
    Long countAvailableByItem(@Param("itemId") Long itemId);

    @Query("SELECT COUNT(s) FROM StockItem s WHERE s.isDeleted = false AND s.item.itemId = :itemId")
    Long countTotalByItem(@Param("itemId") Long itemId);

    // Additional warehouse-specific query
    @Query("SELECT s FROM StockItem s WHERE s.isDeleted = false AND s.stockOut IS NULL AND " +
           "s.stockIn.warehouse.warehouseId = :warehouseId")
    Page<StockItem> findAvailableByWarehouse(@Param("warehouseId") Long warehouseId, Pageable pageable);

    // Optimized count methods for Dashboard analytics
    Long countByIsDeletedFalseAndStockOutIsNull();

    Long countByIsDeletedFalseAndStockOutIsNotNull();

    Long countByIsDeletedFalseAndStockInWarehouseWarehouseId(Long warehouseId);

    Long countByIsDeletedFalseAndStockOutIsNullAndStockInWarehouseWarehouseId(Long warehouseId);
}
