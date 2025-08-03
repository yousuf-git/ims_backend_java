package com.project.ims.service;

import com.project.ims.dto.user.CreateUserDto;
import com.project.ims.dto.user.UserResponseDto;
import com.project.ims.entity.User;
import com.project.ims.entity.Role;
import com.project.ims.repository.UserRepository;
import com.project.ims.repository.RoleRepository;
import com.project.ims.exception.ResourceNotFoundException;
import com.project.ims.exception.DuplicateResourceException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    public UserResponseDto createUser(CreateUserDto createUserDto) {
        if (userRepository.existsByEmailAndIsDeletedFalse(createUserDto.getEmail())) {
            throw new DuplicateResourceException("User with email " + createUserDto.getEmail() + " already exists");
        }

        User user = new User();
        user.setEmail(createUserDto.getEmail());
        user.setPassword(createUserDto.getPassword()); // In real app, encode password

        // Assign roles if provided
        if (createUserDto.getRoleIds() != null && !createUserDto.getRoleIds().isEmpty()) {
            Set<Role> roles = roleRepository.findActiveByRoleIds(createUserDto.getRoleIds());
            if (roles.size() != createUserDto.getRoleIds().size()) {
                throw new ResourceNotFoundException("One or more role IDs not found");
            }
            user.setRoles(roles);
        }

        User savedUser = userRepository.save(user);
        return mapToResponseDto(savedUser);
    }

    @Transactional(readOnly = true)
    public UserResponseDto getUserById(Long id) {
        User user = userRepository.findActiveByIdWithRoles(id);
        if (user == null) {
            throw new ResourceNotFoundException("User not found with id: " + id);
        }
        return mapToResponseDto(user);
    }

    @Transactional(readOnly = true)
    public Page<UserResponseDto> getAllUsers(Pageable pageable) {
        Page<User> users = userRepository.findAllActive(pageable);
        return users.map(this::mapToResponseDto);
    }

    @Transactional(readOnly = true)
    public Page<UserResponseDto> searchUsers(String search, Pageable pageable) {
        Page<User> users = userRepository.findActiveBySearch(search, pageable);
        return users.map(this::mapToResponseDto);
    }

    public UserResponseDto updateUser(Long id, CreateUserDto updateUserDto) {
        User user = userRepository.findActiveByIdWithRoles(id);
        if (user == null) {
            throw new ResourceNotFoundException("User not found with id: " + id);
        }

        // Check for duplicate email if being updated
        if (!updateUserDto.getEmail().equals(user.getEmail()) &&
            userRepository.existsByEmailAndIsDeletedFalse(updateUserDto.getEmail())) {
            throw new DuplicateResourceException("User with email " + updateUserDto.getEmail() + " already exists");
        }

        user.setEmail(updateUserDto.getEmail());
        if (updateUserDto.getPassword() != null && !updateUserDto.getPassword().isEmpty()) {
            user.setPassword(updateUserDto.getPassword()); // In real app, encode password
        }

        // Update roles if provided
        if (updateUserDto.getRoleIds() != null) {
            if (updateUserDto.getRoleIds().isEmpty()) {
                user.getRoles().clear();
            } else {
                Set<Role> roles = roleRepository.findActiveByRoleIds(updateUserDto.getRoleIds());
                if (roles.size() != updateUserDto.getRoleIds().size()) {
                    throw new ResourceNotFoundException("One or more role IDs not found");
                }
                user.setRoles(roles);
            }
        }

        User updatedUser = userRepository.save(user);
        return mapToResponseDto(updatedUser);
    }

    public void deleteUser(Long id) {
        User user = userRepository.findActiveById(id);
        if (user == null) {
            throw new ResourceNotFoundException("User not found with id: " + id);
        }

        // Soft delete
        user.setIsDeleted(true);
        user.setDeletedAt(LocalDateTime.now());
        userRepository.save(user);
    }

    public UserResponseDto assignRoleToUser(Long userId, Long roleId) {
        User user = userRepository.findActiveByIdWithRoles(userId);
        if (user == null) {
            throw new ResourceNotFoundException("User not found with id: " + userId);
        }

        Role role = roleRepository.findActiveById(roleId);
        if (role == null) {
            throw new ResourceNotFoundException("Role not found with id: " + roleId);
        }

        user.getRoles().add(role);
        User updatedUser = userRepository.save(user);
        return mapToResponseDto(updatedUser);
    }

    public UserResponseDto removeRoleFromUser(Long userId, Long roleId) {
        User user = userRepository.findActiveByIdWithRoles(userId);
        if (user == null) {
            throw new ResourceNotFoundException("User not found with id: " + userId);
        }

        Role role = roleRepository.findActiveById(roleId);
        if (role == null) {
            throw new ResourceNotFoundException("Role not found with id: " + roleId);
        }

        user.getRoles().remove(role);
        User updatedUser = userRepository.save(user);
        return mapToResponseDto(updatedUser);
    }

    private UserResponseDto mapToResponseDto(User user) {
        UserResponseDto dto = new UserResponseDto();
        dto.setUserId(user.getUserId());
        dto.setEmail(user.getEmail());

        if (user.getRoles() != null) {
            Set<String> roleNames = user.getRoles().stream()
                .map(Role::getRoleName)
                .collect(Collectors.toSet());
            dto.setRoleNames(roleNames);
        }

        dto.setCreatedAt(user.getCreatedAt());
        dto.setUpdatedAt(user.getUpdatedAt());
        return dto;
    }
}
