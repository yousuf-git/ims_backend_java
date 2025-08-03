package com.project.ims.repository;

import com.project.ims.entity.InstallationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface InstallationStatusRepository extends JpaRepository<InstallationStatus, Long> {

    @Query("SELECT i FROM InstallationStatus i WHERE i.isDeleted = false")
    Page<InstallationStatus> findAllActive(Pageable pageable);

    @Query("SELECT i FROM InstallationStatus i WHERE i.isDeleted = false AND i.installationStatusId = :id")
    InstallationStatus findActiveById(@Param("id") Long id);

    @Query("SELECT i FROM InstallationStatus i WHERE i.isDeleted = false AND " +
           "LOWER(i.name) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<InstallationStatus> findActiveBySearch(@Param("search") String search, Pageable pageable);

    boolean existsByNameAndIsDeletedFalse(String name);
}
