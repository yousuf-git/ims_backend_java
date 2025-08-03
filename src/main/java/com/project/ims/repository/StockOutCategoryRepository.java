package com.project.ims.repository;

import com.project.ims.entity.StockOutCategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface StockOutCategoryRepository extends JpaRepository<StockOutCategory, Long> {

    @Query("SELECT s FROM StockOutCategory s WHERE s.isDeleted = false")
    Page<StockOutCategory> findAllActive(Pageable pageable);

    @Query("SELECT s FROM StockOutCategory s WHERE s.isDeleted = false AND s.stockOutCategoryId = :id")
    StockOutCategory findActiveById(@Param("id") Long id);

    @Query("SELECT s FROM StockOutCategory s WHERE s.isDeleted = false AND " +
           "LOWER(s.name) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<StockOutCategory> findActiveBySearch(@Param("search") String search, Pageable pageable);

    boolean existsByNameAndIsDeletedFalse(String name);
}
