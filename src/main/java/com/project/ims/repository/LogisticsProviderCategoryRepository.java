package com.project.ims.repository;

import com.project.ims.entity.LogisticsProviderCategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface LogisticsProviderCategoryRepository extends JpaRepository<LogisticsProviderCategory, Long> {

    @Query("SELECT l FROM LogisticsProviderCategory l WHERE l.isDeleted = false")
    Page<LogisticsProviderCategory> findAllActive(Pageable pageable);

    @Query("SELECT l FROM LogisticsProviderCategory l WHERE l.isDeleted = false AND l.logisticsProviderCategoryId = :id")
    LogisticsProviderCategory findActiveById(@Param("id") Long id);

    @Query("SELECT l FROM LogisticsProviderCategory l WHERE l.isDeleted = false AND " +
           "LOWER(l.logisticsProviderCategoryName) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<LogisticsProviderCategory> findActiveBySearch(@Param("search") String search, Pageable pageable);

    boolean existsByLogisticsProviderCategoryNameAndIsDeletedFalse(String logisticsProviderCategoryName);
}
