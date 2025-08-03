package com.project.ims.repository;

import com.project.ims.entity.Warehouse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface WarehouseRepository extends JpaRepository<Warehouse, Long> {

    @Query("SELECT w FROM Warehouse w WHERE w.isDeleted = false")
    Page<Warehouse> findAllActive(Pageable pageable);

    @Query("SELECT w FROM Warehouse w WHERE w.isDeleted = false AND w.warehouseId = :id")
    Warehouse findActiveById(@Param("id") Long id);

    @Query("SELECT w FROM Warehouse w WHERE w.isDeleted = false AND " +
           "(LOWER(w.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(w.city) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(w.state) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Warehouse> findActiveBySearch(@Param("search") String search, Pageable pageable);
}
