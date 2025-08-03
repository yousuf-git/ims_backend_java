package com.project.ims.service;

import com.project.ims.dto.role.CreateRoleDto;
import com.project.ims.dto.role.RoleResponseDto;
import com.project.ims.entity.Role;
import com.project.ims.repository.RoleRepository;
import com.project.ims.exception.ResourceNotFoundException;
import com.project.ims.exception.DuplicateResourceException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service
@Transactional
public class RoleService {

    @Autowired
    private RoleRepository roleRepository;

    public RoleResponseDto createRole(CreateRoleDto createRoleDto) {
        if (roleRepository.existsByRoleNameAndIsDeletedFalse(createRoleDto.getRoleName())) {
            throw new DuplicateResourceException("Role with name " + createRoleDto.getRoleName() + " already exists");
        }

        Role role = new Role();
        role.setRoleName(createRoleDto.getRoleName());

        Role savedRole = roleRepository.save(role);
        return mapToResponseDto(savedRole);
    }

    @Transactional(readOnly = true)
    public RoleResponseDto getRoleById(Long id) {
        Role role = roleRepository.findActiveById(id);
        if (role == null) {
            throw new ResourceNotFoundException("Role not found with id: " + id);
        }
        return mapToResponseDto(role);
    }

    @Transactional(readOnly = true)
    public Page<RoleResponseDto> getAllRoles(Pageable pageable) {
        Page<Role> roles = roleRepository.findAllActive(pageable);
        return roles.map(this::mapToResponseDto);
    }

    @Transactional(readOnly = true)
    public Page<RoleResponseDto> searchRoles(String search, Pageable pageable) {
        Page<Role> roles = roleRepository.findActiveBySearch(search, pageable);
        return roles.map(this::mapToResponseDto);
    }

    public RoleResponseDto updateRole(Long id, CreateRoleDto updateRoleDto) {
        Role role = roleRepository.findActiveById(id);
        if (role == null) {
            throw new ResourceNotFoundException("Role not found with id: " + id);
        }

        if (!updateRoleDto.getRoleName().equals(role.getRoleName()) &&
            roleRepository.existsByRoleNameAndIsDeletedFalse(updateRoleDto.getRoleName())) {
            throw new DuplicateResourceException("Role with name " + updateRoleDto.getRoleName() + " already exists");
        }

        role.setRoleName(updateRoleDto.getRoleName());

        Role updatedRole = roleRepository.save(role);
        return mapToResponseDto(updatedRole);
    }

    public void deleteRole(Long id) {
        Role role = roleRepository.findActiveById(id);
        if (role == null) {
            throw new ResourceNotFoundException("Role not found with id: " + id);
        }

        role.setIsDeleted(true);
        role.setDeletedAt(LocalDateTime.now());
        roleRepository.save(role);
    }

    private RoleResponseDto mapToResponseDto(Role role) {
        RoleResponseDto dto = new RoleResponseDto();
        dto.setRoleId(role.getRoleId());
        dto.setRoleName(role.getRoleName());
        dto.setCreatedAt(role.getCreatedAt());
        dto.setUpdatedAt(role.getUpdatedAt());
        return dto;
    }
}
