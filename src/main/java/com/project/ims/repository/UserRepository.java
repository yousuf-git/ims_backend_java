package com.project.ims.repository;

import com.project.ims.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    @Query("SELECT u FROM User u WHERE u.isDeleted = false")
    Page<User> findAllActive(Pageable pageable);

    @Query("SELECT u FROM User u WHERE u.isDeleted = false AND u.userId = :id")
    User findActiveById(@Param("id") Long id);

    @Query("SELECT u FROM User u WHERE u.isDeleted = false AND " +
           "LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<User> findActiveBySearch(@Param("search") String search, Pageable pageable);

    boolean existsByEmailAndIsDeletedFalse(String email);

    @Query("SELECT u FROM User u LEFT JOIN FETCH u.roles WHERE u.isDeleted = false AND u.userId = :id")
    User findActiveByIdWithRoles(@Param("id") Long id);
}
