package com.project.ims.repository;

import com.project.ims.entity.StockOut;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;

@Repository
public interface StockOutRepository extends JpaRepository<StockOut, Long> {

    @Query("SELECT s FROM StockOut s WHERE s.isDeleted = false")
    Page<StockOut> findAllActive(Pageable pageable);

    @Query("SELECT s FROM StockOut s WHERE s.isDeleted = false AND s.stockOutId = :id")
    StockOut findActiveById(@Param("id") Long id);

    @Query("SELECT s FROM StockOut s WHERE s.isDeleted = false AND s.item.itemId = :itemId")
    Page<StockOut> findActiveByItem(@Param("itemId") Long itemId, Pageable pageable);

    @Query("SELECT s FROM StockOut s WHERE s.isDeleted = false AND s.warehouse.warehouseId = :warehouseId")
    Page<StockOut> findActiveByWarehouse(@Param("warehouseId") Long warehouseId, Pageable pageable);

    @Query("SELECT s FROM StockOut s WHERE s.isDeleted = false AND s.date BETWEEN :startDate AND :endDate")
    Page<StockOut> findActiveByDateRange(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate, Pageable pageable);

    @Query("SELECT s FROM StockOut s WHERE s.isDeleted = false AND s.deliveryStatus.deliveryStatusId = :statusId")
    Page<StockOut> findActiveByDeliveryStatus(@Param("statusId") Long statusId, Pageable pageable);

    // Enhanced IMS-specific queries for StockOut
    @Query("SELECT s FROM StockOut s WHERE s.isDeleted = false AND s.party.partyId = :customerId")
    Page<StockOut> findActiveByCustomer(@Param("customerId") Long customerId, Pageable pageable);

    @Query("SELECT s FROM StockOut s WHERE s.isDeleted = false AND " +
           "(LOWER(s.invoiceNo) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(s.party.partyName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(s.item.itemName) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<StockOut> findActiveBySearch(@Param("search") String search, Pageable pageable);

    @Query("SELECT s FROM StockOut s WHERE s.isDeleted = false AND " +
           "(s.deliveryStatus IS NULL OR s.deliveryStatus.name = 'PENDING')")
    Page<StockOut> findPendingDispatch(Pageable pageable);
}
