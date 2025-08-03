package com.project.ims.repository;

import com.project.ims.entity.Item;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface ItemRepository extends JpaRepository<Item, Long> {

    @Query("SELECT i FROM Item i WHERE i.isDeleted = false")
    Page<Item> findAllActive(Pageable pageable);

    @Query("SELECT i FROM Item i WHERE i.isDeleted = false AND i.itemId = :id")
    Item findActiveById(@Param("id") Long id);

    @Query("SELECT i FROM Item i WHERE i.isDeleted = false AND " +
           "(LOWER(i.itemName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(i.modelNo) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Item> findActiveBySearch(@Param("search") String search, Pageable pageable);

    @Query("SELECT i FROM Item i WHERE i.isDeleted = false AND i.itemGroup.itemGroupId = :itemGroupId")
    Page<Item> findActiveByItemGroup(@Param("itemGroupId") Long itemGroupId, Pageable pageable);

    // Enhanced IMS-specific queries for stock management
    @Query("SELECT COUNT(si) FROM StockItem si WHERE si.isDeleted = false AND si.item.itemId = :itemId")
    Long getTotalStockByItem(@Param("itemId") Long itemId);

    @Query("SELECT COUNT(si) FROM StockItem si WHERE si.isDeleted = false AND si.item.itemId = :itemId AND si.stockOut IS NULL")
    Long getAvailableStockByItem(@Param("itemId") Long itemId);

    @Query("SELECT COUNT(si) FROM StockItem si WHERE si.isDeleted = false AND si.item.itemId = :itemId AND si.stockOut IS NOT NULL")
    Long getDispatchedStockByItem(@Param("itemId") Long itemId);

    @Query("SELECT i FROM Item i WHERE i.isDeleted = false AND " +
           "(SELECT COUNT(si) FROM StockItem si WHERE si.isDeleted = false AND si.item.itemId = i.itemId AND si.stockOut IS NULL) < 5")
    Page<Item> findLowStockItems(Pageable pageable);

    @Query("SELECT i FROM Item i WHERE i.isDeleted = false AND " +
           "(SELECT COUNT(si) FROM StockItem si WHERE si.isDeleted = false AND si.item.itemId = i.itemId AND si.stockOut IS NULL) = 0")
    Page<Item> findOutOfStockItems(Pageable pageable);

    @Query("SELECT i FROM Item i WHERE i.isDeleted = false ORDER BY " +
           "(SELECT COUNT(si) FROM StockItem si WHERE si.isDeleted = false AND si.item.itemId = i.itemId AND " +
           "si.createdAt >= :startDate) DESC")
    Page<Item> findTrendingItems(@Param("startDate") LocalDateTime startDate, Pageable pageable);
}
