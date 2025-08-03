package com.project.ims.repository;

import com.project.ims.entity.StockInCategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface StockInCategoryRepository extends JpaRepository<StockInCategory, Long> {

    @Query("SELECT s FROM StockInCategory s WHERE s.isDeleted = false")
    Page<StockInCategory> findAllActive(Pageable pageable);

    @Query("SELECT s FROM StockInCategory s WHERE s.isDeleted = false AND s.stockInCategoryId = :id")
    StockInCategory findActiveById(@Param("id") Long id);

    @Query("SELECT s FROM StockInCategory s WHERE s.isDeleted = false AND " +
           "LOWER(s.name) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<StockInCategory> findActiveBySearch(@Param("search") String search, Pageable pageable);

    boolean existsByNameAndIsDeletedFalse(String name);
}
