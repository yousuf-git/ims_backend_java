package com.project.ims.repository;

import com.project.ims.entity.ItemGroup;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ItemGroupRepository extends JpaRepository<ItemGroup, Long> {

    @Query("SELECT ig FROM ItemGroup ig WHERE ig.isDeleted = false")
    Page<ItemGroup> findAllActive(Pageable pageable);

    @Query("SELECT ig FROM ItemGroup ig WHERE ig.isDeleted = false AND ig.itemGroupId = :id")
    ItemGroup findActiveById(@Param("id") Long id);

    @Query("SELECT ig FROM ItemGroup ig WHERE ig.isDeleted = false AND " +
           "LOWER(ig.name) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<ItemGroup> findActiveBySearch(@Param("search") String search, Pageable pageable);

    boolean existsByNameAndIsDeletedFalse(String name);
}
