package com.project.ims.controller;

import com.project.ims.common.dto.MyApiResponse;
import com.project.ims.common.dto.PagedResponse;
import com.project.ims.dto.role.CreateRoleDto;
import com.project.ims.dto.role.RoleResponseDto;
import com.project.ims.service.RoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/roles")
@CrossOrigin(origins = "*", maxAge = 3600)
@Tag(name = "Role Management", description = "APIs for managing user roles")
public class RoleController {

    @Autowired
    private RoleService roleService;

    @PostMapping
    @Operation(summary = "Create a new role", description = "Creates a new role in the system")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Role created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input data"),
        @ApiResponse(responseCode = "409", description = "Role with same name already exists")
    })
    public ResponseEntity<MyApiResponse<RoleResponseDto>> createRole(@Valid @RequestBody CreateRoleDto createRoleDto) {
        RoleResponseDto createdRole = roleService.createRole(createRoleDto);
        MyApiResponse<RoleResponseDto> response = MyApiResponse.success("Role created successfully", createdRole);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get role by ID", description = "Retrieves a role by its unique identifier")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Role found"),
        @ApiResponse(responseCode = "404", description = "Role not found")
    })
    public ResponseEntity<MyApiResponse<RoleResponseDto>> getRoleById(
            @Parameter(description = "ID of the role to retrieve", required = true)
            @PathVariable Long id) {
        RoleResponseDto role = roleService.getRoleById(id);
        MyApiResponse<RoleResponseDto> response = MyApiResponse.success(role);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Get all roles", description = "Retrieves all roles with pagination, sorting, and search capabilities")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Roles retrieved successfully")
    })
    public ResponseEntity<MyApiResponse<PagedResponse<RoleResponseDto>>> getAllRoles(
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Field to sort by") @RequestParam(defaultValue = "roleId") String sortBy,
            @Parameter(description = "Sort direction (asc/desc)") @RequestParam(defaultValue = "asc") String sortDir,
            @Parameter(description = "Search term for role name") @RequestParam(required = false) String search) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ?
            Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<RoleResponseDto> roles;
        if (search != null && !search.trim().isEmpty()) {
            roles = roleService.searchRoles(search, pageable);
        } else {
            roles = roleService.getAllRoles(pageable);
        }

        PagedResponse<RoleResponseDto> pagedResponse = new PagedResponse<>(roles);
        MyApiResponse<PagedResponse<RoleResponseDto>> response = MyApiResponse.success(pagedResponse);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update role", description = "Updates an existing role")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Role updated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input data"),
        @ApiResponse(responseCode = "404", description = "Role not found"),
        @ApiResponse(responseCode = "409", description = "Role with same name already exists")
    })
    public ResponseEntity<MyApiResponse<RoleResponseDto>> updateRole(
            @Parameter(description = "ID of the role to update", required = true) @PathVariable Long id,
            @Valid @RequestBody CreateRoleDto updateRoleDto) {
        RoleResponseDto updatedRole = roleService.updateRole(id, updateRoleDto);
        MyApiResponse<RoleResponseDto> response = MyApiResponse.success("Role updated successfully", updatedRole);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete role", description = "Soft deletes a role")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Role deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Role not found")
    })
    public ResponseEntity<MyApiResponse<Object>> deleteRole(
            @Parameter(description = "ID of the role to delete", required = true) @PathVariable Long id) {
        roleService.deleteRole(id);
        MyApiResponse<Object> response = MyApiResponse.success("Role deleted successfully", null);
        return ResponseEntity.ok(response);
    }
}
