package com.project.ims.controller;

import com.project.ims.common.dto.MyApiResponse;
import com.project.ims.common.dto.PagedResponse;
import com.project.ims.dto.installationstatus.CreateInstallationStatusDto;
import com.project.ims.dto.installationstatus.InstallationStatusResponseDto;
import com.project.ims.service.InstallationStatusService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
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
@RequestMapping("/api/installation-statuses")
@CrossOrigin(origins = "*", maxAge = 3600)
@Tag(name = "Installation Status Management", description = "APIs for managing installation statuses")
public class InstallationStatusController {

    @Autowired
    private InstallationStatusService installationStatusService;

    @PostMapping
    @Operation(summary = "Create a new installation status", description = "Creates a new installation status record in the system")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Installation status created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input data"),
        @ApiResponse(responseCode = "409", description = "Installation status with same name already exists")
    })
    public ResponseEntity<MyApiResponse<InstallationStatusResponseDto>> createInstallationStatus(@Valid @RequestBody CreateInstallationStatusDto createInstallationStatusDto) {
        InstallationStatusResponseDto createdInstallationStatus = installationStatusService.createInstallationStatus(createInstallationStatusDto);
        MyApiResponse<InstallationStatusResponseDto> response = MyApiResponse.success("Installation status created successfully", createdInstallationStatus);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get installation status by ID", description = "Retrieves an installation status by its unique identifier")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Installation status found"),
        @ApiResponse(responseCode = "404", description = "Installation status not found")
    })
    public ResponseEntity<MyApiResponse<InstallationStatusResponseDto>> getInstallationStatusById(
            @Parameter(description = "ID of the installation status to retrieve", required = true)
            @PathVariable Long id) {
        InstallationStatusResponseDto installationStatus = installationStatusService.getInstallationStatusById(id);
        MyApiResponse<InstallationStatusResponseDto> response = MyApiResponse.success(installationStatus);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Get all installation statuses", description = "Retrieves all installation statuses with pagination, sorting, and search capabilities")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Installation statuses retrieved successfully")
    })
    public ResponseEntity<MyApiResponse<PagedResponse<InstallationStatusResponseDto>>> getAllInstallationStatuses(
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Field to sort by") @RequestParam(defaultValue = "installationStatusId") String sortBy,
            @Parameter(description = "Sort direction (asc/desc)") @RequestParam(defaultValue = "asc") String sortDir,
            @Parameter(description = "Search term for status name") @RequestParam(required = false) String search) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ?
            Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<InstallationStatusResponseDto> installationStatuses;
        if (search != null && !search.trim().isEmpty()) {
            installationStatuses = installationStatusService.searchInstallationStatuses(search, pageable);
        } else {
            installationStatuses = installationStatusService.getAllInstallationStatuses(pageable);
        }

        PagedResponse<InstallationStatusResponseDto> pagedResponse = new PagedResponse<>(installationStatuses);
        MyApiResponse<PagedResponse<InstallationStatusResponseDto>> response = MyApiResponse.success(pagedResponse);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update installation status", description = "Updates an existing installation status record")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Installation status updated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input data"),
        @ApiResponse(responseCode = "404", description = "Installation status not found"),
        @ApiResponse(responseCode = "409", description = "Installation status with same name already exists")
    })
    public ResponseEntity<MyApiResponse<InstallationStatusResponseDto>> updateInstallationStatus(
            @Parameter(description = "ID of the installation status to update", required = true) @PathVariable Long id,
            @Valid @RequestBody CreateInstallationStatusDto updateInstallationStatusDto) {
        InstallationStatusResponseDto updatedInstallationStatus = installationStatusService.updateInstallationStatus(id, updateInstallationStatusDto);
        MyApiResponse<InstallationStatusResponseDto> response = MyApiResponse.success("Installation status updated successfully", updatedInstallationStatus);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete installation status", description = "Soft deletes an installation status record")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Installation status deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Installation status not found")
    })
    public ResponseEntity<MyApiResponse<Object>> deleteInstallationStatus(
            @Parameter(description = "ID of the installation status to delete", required = true) @PathVariable Long id) {
        installationStatusService.deleteInstallationStatus(id);
        MyApiResponse<Object> response = MyApiResponse.success("Installation status deleted successfully", null);
        return ResponseEntity.ok(response);
    }
}
