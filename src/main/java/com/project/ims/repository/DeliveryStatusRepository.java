package com.project.ims.repository;

import com.project.ims.entity.DeliveryStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface DeliveryStatusRepository extends JpaRepository<DeliveryStatus, Long> {

    @Query("SELECT d FROM DeliveryStatus d WHERE d.isDeleted = false")
    Page<DeliveryStatus> findAllActive(Pageable pageable);

    @Query("SELECT d FROM DeliveryStatus d WHERE d.isDeleted = false AND d.deliveryStatusId = :id")
    DeliveryStatus findActiveById(@Param("id") Long id);

    @Query("SELECT d FROM DeliveryStatus d WHERE d.isDeleted = false AND " +
           "LOWER(d.name) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<DeliveryStatus> findActiveBySearch(@Param("search") String search, Pageable pageable);

    boolean existsByNameAndIsDeletedFalse(String name);
}
