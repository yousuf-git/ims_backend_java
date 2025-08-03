package com.project.ims.repository;

import com.project.ims.entity.Store;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StoreRepository extends JpaRepository<Store, Long> {

    @Query("SELECT s FROM Store s WHERE s.isDeleted = false")
    Page<Store> findAllActive(Pageable pageable);

    @Query("SELECT s FROM Store s WHERE s.isDeleted = false AND s.storeId = :id")
    Store findActiveById(@Param("id") Long id);

    @Query("SELECT s FROM Store s WHERE s.isDeleted = false AND " +
           "(LOWER(s.storeName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(s.storeCity) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(s.storeState) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Store> findActiveBySearch(@Param("search") String search, Pageable pageable);

    @Query("SELECT s FROM Store s WHERE s.isDeleted = false AND s.storeCity = :city")
    Page<Store> findActiveByCity(@Param("city") String city, Pageable pageable);

    // Party-related queries
    @Query("SELECT s FROM Store s WHERE s.isDeleted = false AND s.party.partyId = :partyId")
    Page<Store> findActiveByParty(@Param("partyId") Long partyId, Pageable pageable);

    @Query("SELECT s FROM Store s WHERE s.isDeleted = false AND s.party.partyId = :partyId")
    List<Store> findActiveByPartyId(@Param("partyId") Long partyId);

    @Query("SELECT COUNT(s) FROM Store s WHERE s.isDeleted = false AND s.party.partyId = :partyId")
    Long countActiveByParty(@Param("partyId") Long partyId);

    @Query("SELECT s FROM Store s WHERE s.isDeleted = false AND " +
           "(LOWER(s.storeName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(s.storeCity) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(s.party.partyName) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Store> findActiveBySearchIncludingParty(@Param("search") String search, Pageable pageable);
}
