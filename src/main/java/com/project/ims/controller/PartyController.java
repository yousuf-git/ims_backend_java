package com.project.ims.controller;

import com.project.ims.common.dto.MyApiResponse;
import com.project.ims.common.dto.PagedResponse;
import com.project.ims.dto.party.CreatePartyDto;
import com.project.ims.dto.party.PartyResponseDto;
import com.project.ims.service.PartyService;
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
@RequestMapping("/api/parties")
@CrossOrigin(origins = "*", maxAge = 3600)
@Tag(name = "Party Management", description = "APIs for managing parties (suppliers/customers)")
public class PartyController {

    @Autowired
    private PartyService partyService;

    @PostMapping
    @Operation(summary = "Create a new party", description = "Creates a new party record in the system")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Party created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input data"),
        @ApiResponse(responseCode = "409", description = "Party with same GSTN already exists")
    })
    public ResponseEntity<MyApiResponse<PartyResponseDto>> createParty(@Valid @RequestBody CreatePartyDto createPartyDto) {
        PartyResponseDto createdParty = partyService.createParty(createPartyDto);
        MyApiResponse<PartyResponseDto> response = MyApiResponse.success("Party created successfully", createdParty);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get party by ID", description = "Retrieves a party by its unique identifier")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Party found"),
        @ApiResponse(responseCode = "404", description = "Party not found")
    })
    public ResponseEntity<MyApiResponse<PartyResponseDto>> getPartyById(
            @Parameter(description = "ID of the party to retrieve", required = true)
            @PathVariable Long id) {
        PartyResponseDto party = partyService.getPartyById(id);
        MyApiResponse<PartyResponseDto> response = MyApiResponse.success(party);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Get all parties", description = "Retrieves all parties with pagination, sorting, and search capabilities")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Parties retrieved successfully")
    })
    public ResponseEntity<MyApiResponse<PagedResponse<PartyResponseDto>>> getAllParties(
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Field to sort by") @RequestParam(defaultValue = "partyId") String sortBy,
            @Parameter(description = "Sort direction (asc/desc)") @RequestParam(defaultValue = "asc") String sortDir,
            @Parameter(description = "Search term for party name or GSTN") @RequestParam(required = false) String search) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ?
            Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<PartyResponseDto> parties;
        if (search != null && !search.trim().isEmpty()) {
            parties = partyService.searchParties(search, pageable);
        } else {
            parties = partyService.getAllParties(pageable);
        }

        PagedResponse<PartyResponseDto> pagedResponse = new PagedResponse<>(parties);
        MyApiResponse<PagedResponse<PartyResponseDto>> response = MyApiResponse.success(pagedResponse);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update party", description = "Updates an existing party record")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Party updated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input data"),
        @ApiResponse(responseCode = "404", description = "Party not found"),
        @ApiResponse(responseCode = "409", description = "Party with same GSTN already exists")
    })
    public ResponseEntity<MyApiResponse<PartyResponseDto>> updateParty(
            @Parameter(description = "ID of the party to update", required = true) @PathVariable Long id,
            @Valid @RequestBody CreatePartyDto updatePartyDto) {
        PartyResponseDto updatedParty = partyService.updateParty(id, updatePartyDto);
        MyApiResponse<PartyResponseDto> response = MyApiResponse.success("Party updated successfully", updatedParty);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete party", description = "Soft deletes a party record")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Party deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Party not found")
    })
    public ResponseEntity<MyApiResponse<Object>> deleteParty(
            @Parameter(description = "ID of the party to delete", required = true) @PathVariable Long id) {
        partyService.deleteParty(id);
        MyApiResponse<Object> response = MyApiResponse.success("Party deleted successfully", null);
        return ResponseEntity.ok(response);
    }

    // Enhanced Store-Party relationship endpoints
    @GetMapping("/{id}/with-stores")
    @Operation(summary = "Get party with stores", description = "Retrieves a party along with all its stores")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Party with stores retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "Party not found")
    })
    public ResponseEntity<MyApiResponse<PartyResponseDto>> getPartyWithStores(
            @Parameter(description = "ID of the party", required = true) @PathVariable Long id) {
        PartyResponseDto party = partyService.getPartyWithStores(id);
        MyApiResponse<PartyResponseDto> response = MyApiResponse.success("Party with stores retrieved successfully", party);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/with-stores")
    @Operation(summary = "Get all parties with stores", description = "Retrieves all parties along with their store information")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Parties with stores retrieved successfully")
    })
    public ResponseEntity<MyApiResponse<PagedResponse<PartyResponseDto>>> getPartiesWithStores(
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("partyName").ascending());
        Page<PartyResponseDto> parties = partyService.getPartiesWithStores(pageable);
        PagedResponse<PartyResponseDto> pagedResponse = new PagedResponse<>(parties);
        MyApiResponse<PagedResponse<PartyResponseDto>> response = MyApiResponse.success(pagedResponse);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/stores-summary")
    @Operation(summary = "Get party stores summary", description = "Retrieves summary information about stores owned by a party")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Party stores summary retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "Party not found")
    })
    public ResponseEntity<MyApiResponse<Object>> getPartyStoresSummary(
            @Parameter(description = "ID of the party", required = true) @PathVariable Long id) {
        Object summary = partyService.getPartyStoresSummary(id);
        MyApiResponse<Object> response = MyApiResponse.success("Party stores summary retrieved successfully", summary);
        return ResponseEntity.ok(response);
    }
}
