package com.project.ims.controller;

import com.project.ims.common.dto.MyApiResponse;
import com.project.ims.common.dto.PagedResponse;
import com.project.ims.dto.deliverystatus.CreateDeliveryStatusDto;
import com.project.ims.dto.deliverystatus.DeliveryStatusResponseDto;
import com.project.ims.service.DeliveryStatusService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@RequestMapping("/api/delivery-statuses")
@CrossOrigin(origins = "*", maxAge = 3600)
@Tag(name = "Delivery Status Management", description = "APIs for managing delivery statuses")
public class DeliveryStatusController {

    @Autowired
    private DeliveryStatusService deliveryStatusService;

    @PostMapping
    @Operation(summary = "Create a new delivery status", description = "Creates a new delivery status record in the system")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Delivery status created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input data"),
        @ApiResponse(responseCode = "409", description = "Delivery status with same name already exists")
    })
    public ResponseEntity<MyApiResponse<DeliveryStatusResponseDto>> createDeliveryStatus(@Valid @RequestBody CreateDeliveryStatusDto createDeliveryStatusDto) {
        DeliveryStatusResponseDto createdDeliveryStatus = deliveryStatusService.createDeliveryStatus(createDeliveryStatusDto);
        MyApiResponse<DeliveryStatusResponseDto> response = MyApiResponse.success("Delivery status created successfully", createdDeliveryStatus);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get delivery status by ID", description = "Retrieves a delivery status by its unique identifier")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Delivery status found"),
        @ApiResponse(responseCode = "404", description = "Delivery status not found")
    })
    public ResponseEntity<MyApiResponse<DeliveryStatusResponseDto>> getDeliveryStatusById(
            @Parameter(description = "ID of the delivery status to retrieve", required = true)
            @PathVariable Long id) {
        DeliveryStatusResponseDto deliveryStatus = deliveryStatusService.getDeliveryStatusById(id);
        MyApiResponse<DeliveryStatusResponseDto> response = MyApiResponse.success(deliveryStatus);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Get all delivery statuses", description = "Retrieves all delivery statuses with pagination, sorting, and search capabilities")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Delivery statuses retrieved successfully")
    })
    public ResponseEntity<MyApiResponse<PagedResponse<DeliveryStatusResponseDto>>> getAllDeliveryStatuses(
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Field to sort by") @RequestParam(defaultValue = "deliveryStatusId") String sortBy,
            @Parameter(description = "Sort direction (asc/desc)") @RequestParam(defaultValue = "asc") String sortDir,
            @Parameter(description = "Search term for status name") @RequestParam(required = false) String search) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ?
            Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<DeliveryStatusResponseDto> deliveryStatuses;
        if (search != null && !search.trim().isEmpty()) {
            deliveryStatuses = deliveryStatusService.searchDeliveryStatuses(search, pageable);
        } else {
            deliveryStatuses = deliveryStatusService.getAllDeliveryStatuses(pageable);
        }

        PagedResponse<DeliveryStatusResponseDto> pagedResponse = new PagedResponse<>(deliveryStatuses);
        MyApiResponse<PagedResponse<DeliveryStatusResponseDto>> response = MyApiResponse.success(pagedResponse);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update delivery status", description = "Updates an existing delivery status record")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Delivery status updated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input data"),
        @ApiResponse(responseCode = "404", description = "Delivery status not found"),
        @ApiResponse(responseCode = "409", description = "Delivery status with same name already exists")
    })
    public ResponseEntity<MyApiResponse<DeliveryStatusResponseDto>> updateDeliveryStatus(
            @Parameter(description = "ID of the delivery status to update", required = true) @PathVariable Long id,
            @Valid @RequestBody CreateDeliveryStatusDto updateDeliveryStatusDto) {
        DeliveryStatusResponseDto updatedDeliveryStatus = deliveryStatusService.updateDeliveryStatus(id, updateDeliveryStatusDto);
        MyApiResponse<DeliveryStatusResponseDto> response = MyApiResponse.success("Delivery status updated successfully", updatedDeliveryStatus);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete delivery status", description = "Soft deletes a delivery status record")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Delivery status deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Delivery status not found")
    })
    public ResponseEntity<MyApiResponse<Object>> deleteDeliveryStatus(
            @Parameter(description = "ID of the delivery status to delete", required = true) @PathVariable Long id) {
        deliveryStatusService.deleteDeliveryStatus(id);
        MyApiResponse<Object> response = MyApiResponse.success("Delivery status deleted successfully", null);
        return ResponseEntity.ok(response);
    }
}
