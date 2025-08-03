package com.project.ims.repository;

import com.project.ims.entity.Party;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface PartyRepository extends JpaRepository<Party, Long> {

    @Query("SELECT p FROM Party p WHERE p.isDeleted = false")
    Page<Party> findAllActive(Pageable pageable);

    @Query("SELECT p FROM Party p WHERE p.isDeleted = false AND p.partyId = :id")
    Party findActiveById(@Param("id") Long id);

    @Query("SELECT p FROM Party p WHERE p.isDeleted = false AND " +
           "(LOWER(p.partyName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(p.gstn) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Party> findActiveBySearch(@Param("search") String search, Pageable pageable);

    boolean existsByGstnAndIsDeletedFalse(String gstn);

    // Enhanced Store-Party relationship queries
    @Query("SELECT p FROM Party p LEFT JOIN FETCH p.stores s WHERE p.isDeleted = false AND p.partyId = :id AND (s.isDeleted = false OR s IS NULL)")
    Party findActiveByIdWithStores(@Param("id") Long id);

    @Query("SELECT DISTINCT p FROM Party p LEFT JOIN FETCH p.stores s WHERE p.isDeleted = false AND (s.isDeleted = false OR s IS NULL)")
    Page<Party> findAllActiveWithStores(Pageable pageable);

    @Query("SELECT COUNT(s) FROM Store s WHERE s.isDeleted = false AND s.party.partyId = :partyId")
    Long countStoresByParty(@Param("partyId") Long partyId);

    @Query("SELECT p FROM Party p WHERE p.isDeleted = false AND EXISTS (SELECT 1 FROM Store s WHERE s.party.partyId = p.partyId AND s.isDeleted = false)")
    Page<Party> findActivePartiesWithStores(Pageable pageable);

    @Query("SELECT p FROM Party p WHERE p.isDeleted = false AND NOT EXISTS (SELECT 1 FROM Store s WHERE s.party.partyId = p.partyId AND s.isDeleted = false)")
    Page<Party> findActivePartiesWithoutStores(Pageable pageable);
}
