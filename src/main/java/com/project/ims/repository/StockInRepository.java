package com.project.ims.repository;

import com.project.ims.entity.StockIn;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;

@Repository
public interface StockInRepository extends JpaRepository<StockIn, Long> {

    @Query("SELECT s FROM StockIn s WHERE s.isDeleted = false")
    Page<StockIn> findAllActive(Pageable pageable);

    @Query("SELECT s FROM StockIn s WHERE s.isDeleted = false AND s.stockInId = :id")
    StockIn findActiveById(@Param("id") Long id);

    @Query("SELECT s FROM StockIn s WHERE s.isDeleted = false AND s.item.itemId = :itemId")
    Page<StockIn> findActiveByItem(@Param("itemId") Long itemId, Pageable pageable);

    @Query("SELECT s FROM StockIn s WHERE s.isDeleted = false AND s.warehouse.warehouseId = :warehouseId")
    Page<StockIn> findActiveByWarehouse(@Param("warehouseId") Long warehouseId, Pageable pageable);

    @Query("SELECT s FROM StockIn s WHERE s.isDeleted = false AND s.date BETWEEN :startDate AND :endDate")
    Page<StockIn> findActiveByDateRange(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate, Pageable pageable);

    // Enhanced IMS-specific queries
    @Query("SELECT s FROM StockIn s WHERE s.isDeleted = false AND s.party.partyId = :supplierId")
    Page<StockIn> findActiveBySupplier(@Param("supplierId") Long supplierId, Pageable pageable);

    @Query("SELECT s FROM StockIn s WHERE s.isDeleted = false AND " +
           "(LOWER(s.invoiceNo) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(s.party.partyName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(s.item.itemName) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<StockIn> findActiveBySearch(@Param("search") String search, Pageable pageable);
}
