package com.project.ims.repository;

import com.project.ims.entity.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.Set;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {

    @Query("SELECT r FROM Role r WHERE r.isDeleted = false")
    Page<Role> findAllActive(Pageable pageable);

    @Query("SELECT r FROM Role r WHERE r.isDeleted = false AND r.roleId = :id")
    Role findActiveById(@Param("id") Long id);

    @Query("SELECT r FROM Role r WHERE r.isDeleted = false AND " +
           "LOWER(r.roleName) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<Role> findActiveBySearch(@Param("search") String search, Pageable pageable);

    boolean existsByRoleNameAndIsDeletedFalse(String roleName);

    @Query("SELECT r FROM Role r WHERE r.isDeleted = false AND r.roleId IN :roleIds")
    Set<Role> findActiveByRoleIds(@Param("roleIds") Set<Long> roleIds);
}
