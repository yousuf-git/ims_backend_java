package com.project.ims.service;

import com.project.ims.dto.deliverystatus.CreateDeliveryStatusDto;
import com.project.ims.dto.deliverystatus.DeliveryStatusResponseDto;
import com.project.ims.entity.DeliveryStatus;
import com.project.ims.repository.DeliveryStatusRepository;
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
public class DeliveryStatusService {

    @Autowired
    private DeliveryStatusRepository deliveryStatusRepository;

    public DeliveryStatusResponseDto createDeliveryStatus(CreateDeliveryStatusDto createDeliveryStatusDto) {
        if (deliveryStatusRepository.existsByNameAndIsDeletedFalse(createDeliveryStatusDto.getName())) {
            throw new DuplicateResourceException("Delivery status with name " + createDeliveryStatusDto.getName() + " already exists");
        }

        DeliveryStatus deliveryStatus = new DeliveryStatus();
        deliveryStatus.setName(createDeliveryStatusDto.getName());
        deliveryStatus.setDescription(createDeliveryStatusDto.getDescription());

        DeliveryStatus savedDeliveryStatus = deliveryStatusRepository.save(deliveryStatus);
        return mapToResponseDto(savedDeliveryStatus);
    }

    @Transactional(readOnly = true)
    public DeliveryStatusResponseDto getDeliveryStatusById(Long id) {
        DeliveryStatus deliveryStatus = deliveryStatusRepository.findActiveById(id);
        if (deliveryStatus == null) {
            throw new ResourceNotFoundException("Delivery status not found with id: " + id);
        }
        return mapToResponseDto(deliveryStatus);
    }

    @Transactional(readOnly = true)
    public Page<DeliveryStatusResponseDto> getAllDeliveryStatuses(Pageable pageable) {
        Page<DeliveryStatus> deliveryStatuses = deliveryStatusRepository.findAllActive(pageable);
        return deliveryStatuses.map(this::mapToResponseDto);
    }

    @Transactional(readOnly = true)
    public Page<DeliveryStatusResponseDto> searchDeliveryStatuses(String search, Pageable pageable) {
        Page<DeliveryStatus> deliveryStatuses = deliveryStatusRepository.findActiveBySearch(search, pageable);
        return deliveryStatuses.map(this::mapToResponseDto);
    }

    public DeliveryStatusResponseDto updateDeliveryStatus(Long id, CreateDeliveryStatusDto updateDeliveryStatusDto) {
        DeliveryStatus deliveryStatus = deliveryStatusRepository.findActiveById(id);
        if (deliveryStatus == null) {
            throw new ResourceNotFoundException("Delivery status not found with id: " + id);
        }

        if (!updateDeliveryStatusDto.getName().equals(deliveryStatus.getName()) &&
            deliveryStatusRepository.existsByNameAndIsDeletedFalse(updateDeliveryStatusDto.getName())) {
            throw new DuplicateResourceException("Delivery status with name " + updateDeliveryStatusDto.getName() + " already exists");
        }

        deliveryStatus.setName(updateDeliveryStatusDto.getName());
        deliveryStatus.setDescription(updateDeliveryStatusDto.getDescription());

        DeliveryStatus updatedDeliveryStatus = deliveryStatusRepository.save(deliveryStatus);
        return mapToResponseDto(updatedDeliveryStatus);
    }

    public void deleteDeliveryStatus(Long id) {
        DeliveryStatus deliveryStatus = deliveryStatusRepository.findActiveById(id);
        if (deliveryStatus == null) {
            throw new ResourceNotFoundException("Delivery status not found with id: " + id);
        }

        deliveryStatus.setIsDeleted(true);
        deliveryStatus.setDeletedAt(LocalDateTime.now());
        deliveryStatusRepository.save(deliveryStatus);
    }

    private DeliveryStatusResponseDto mapToResponseDto(DeliveryStatus deliveryStatus) {
        DeliveryStatusResponseDto dto = new DeliveryStatusResponseDto();
        dto.setDeliveryStatusId(deliveryStatus.getDeliveryStatusId());
        dto.setName(deliveryStatus.getName());
        dto.setDescription(deliveryStatus.getDescription());
        dto.setCreatedAt(deliveryStatus.getCreatedAt());
        dto.setUpdatedAt(deliveryStatus.getUpdatedAt());
        return dto;
    }
}
