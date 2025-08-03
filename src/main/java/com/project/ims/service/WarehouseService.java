package com.project.ims.service;

import com.project.ims.dto.warehouse.CreateWarehouseDto;
import com.project.ims.dto.warehouse.WarehouseResponseDto;
import com.project.ims.entity.Warehouse;
import com.project.ims.repository.WarehouseRepository;
import com.project.ims.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service
@Transactional
public class WarehouseService {

    @Autowired
    private WarehouseRepository warehouseRepository;

    public WarehouseResponseDto createWarehouse(CreateWarehouseDto createWarehouseDto) {
        Warehouse warehouse = new Warehouse();
        warehouse.setName(createWarehouseDto.getName());
        warehouse.setAddress(createWarehouseDto.getAddress());
        warehouse.setCity(createWarehouseDto.getCity());
        warehouse.setState(createWarehouseDto.getState());
        warehouse.setPincode(createWarehouseDto.getPincode());

        Warehouse savedWarehouse = warehouseRepository.save(warehouse);
        return mapToResponseDto(savedWarehouse);
    }

    @Transactional(readOnly = true)
    public WarehouseResponseDto getWarehouseById(Long id) {
        Warehouse warehouse = warehouseRepository.findActiveById(id);
        if (warehouse == null) {
            throw new ResourceNotFoundException("Warehouse not found with id: " + id);
        }
        return mapToResponseDto(warehouse);
    }

    @Transactional(readOnly = true)
    public Page<WarehouseResponseDto> getAllWarehouses(Pageable pageable) {
        Page<Warehouse> warehouses = warehouseRepository.findAllActive(pageable);
        return warehouses.map(this::mapToResponseDto);
    }

    @Transactional(readOnly = true)
    public Page<WarehouseResponseDto> searchWarehouses(String search, Pageable pageable) {
        Page<Warehouse> warehouses = warehouseRepository.findActiveBySearch(search, pageable);
        return warehouses.map(this::mapToResponseDto);
    }

    public WarehouseResponseDto updateWarehouse(Long id, CreateWarehouseDto updateWarehouseDto) {
        Warehouse warehouse = warehouseRepository.findActiveById(id);
        if (warehouse == null) {
            throw new ResourceNotFoundException("Warehouse not found with id: " + id);
        }

        warehouse.setName(updateWarehouseDto.getName());
        warehouse.setAddress(updateWarehouseDto.getAddress());
        warehouse.setCity(updateWarehouseDto.getCity());
        warehouse.setState(updateWarehouseDto.getState());
        warehouse.setPincode(updateWarehouseDto.getPincode());

        Warehouse updatedWarehouse = warehouseRepository.save(warehouse);
        return mapToResponseDto(updatedWarehouse);
    }

    public void deleteWarehouse(Long id) {
        Warehouse warehouse = warehouseRepository.findActiveById(id);
        if (warehouse == null) {
            throw new ResourceNotFoundException("Warehouse not found with id: " + id);
        }

        // Soft delete
        warehouse.setIsDeleted(true);
        warehouse.setDeletedAt(LocalDateTime.now());
        warehouseRepository.save(warehouse);
    }

    private WarehouseResponseDto mapToResponseDto(Warehouse warehouse) {
        WarehouseResponseDto dto = new WarehouseResponseDto();
        dto.setWarehouseId(warehouse.getWarehouseId());
        dto.setName(warehouse.getName());
        dto.setAddress(warehouse.getAddress());
        dto.setCity(warehouse.getCity());
        dto.setState(warehouse.getState());
        dto.setPincode(warehouse.getPincode());
        dto.setCreatedAt(warehouse.getCreatedAt());
        dto.setUpdatedAt(warehouse.getUpdatedAt());
        return dto;
    }
}
