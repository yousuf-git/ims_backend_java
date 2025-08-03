package com.project.ims.service;

import com.project.ims.dto.installationstatus.CreateInstallationStatusDto;
import com.project.ims.dto.installationstatus.InstallationStatusResponseDto;
import com.project.ims.entity.InstallationStatus;
import com.project.ims.repository.InstallationStatusRepository;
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
public class InstallationStatusService {

    @Autowired
    private InstallationStatusRepository installationStatusRepository;

    public InstallationStatusResponseDto createInstallationStatus(CreateInstallationStatusDto createInstallationStatusDto) {
        if (installationStatusRepository.existsByNameAndIsDeletedFalse(createInstallationStatusDto.getName())) {
            throw new DuplicateResourceException("Installation status with name " + createInstallationStatusDto.getName() + " already exists");
        }

        InstallationStatus installationStatus = new InstallationStatus();
        installationStatus.setName(createInstallationStatusDto.getName());
        installationStatus.setDescription(createInstallationStatusDto.getDescription());

        InstallationStatus savedInstallationStatus = installationStatusRepository.save(installationStatus);
        return mapToResponseDto(savedInstallationStatus);
    }

    @Transactional(readOnly = true)
    public InstallationStatusResponseDto getInstallationStatusById(Long id) {
        InstallationStatus installationStatus = installationStatusRepository.findActiveById(id);
        if (installationStatus == null) {
            throw new ResourceNotFoundException("Installation status not found with id: " + id);
        }
        return mapToResponseDto(installationStatus);
    }

    @Transactional(readOnly = true)
    public Page<InstallationStatusResponseDto> getAllInstallationStatuses(Pageable pageable) {
        Page<InstallationStatus> installationStatuses = installationStatusRepository.findAllActive(pageable);
        return installationStatuses.map(this::mapToResponseDto);
    }

    @Transactional(readOnly = true)
    public Page<InstallationStatusResponseDto> searchInstallationStatuses(String search, Pageable pageable) {
        Page<InstallationStatus> installationStatuses = installationStatusRepository.findActiveBySearch(search, pageable);
        return installationStatuses.map(this::mapToResponseDto);
    }

    public InstallationStatusResponseDto updateInstallationStatus(Long id, CreateInstallationStatusDto updateInstallationStatusDto) {
        InstallationStatus installationStatus = installationStatusRepository.findActiveById(id);
        if (installationStatus == null) {
            throw new ResourceNotFoundException("Installation status not found with id: " + id);
        }

        if (!updateInstallationStatusDto.getName().equals(installationStatus.getName()) &&
            installationStatusRepository.existsByNameAndIsDeletedFalse(updateInstallationStatusDto.getName())) {
            throw new DuplicateResourceException("Installation status with name " + updateInstallationStatusDto.getName() + " already exists");
        }

        installationStatus.setName(updateInstallationStatusDto.getName());
        installationStatus.setDescription(updateInstallationStatusDto.getDescription());

        InstallationStatus updatedInstallationStatus = installationStatusRepository.save(installationStatus);
        return mapToResponseDto(updatedInstallationStatus);
    }

    public void deleteInstallationStatus(Long id) {
        InstallationStatus installationStatus = installationStatusRepository.findActiveById(id);
        if (installationStatus == null) {
            throw new ResourceNotFoundException("Installation status not found with id: " + id);
        }

        installationStatus.setIsDeleted(true);
        installationStatus.setDeletedAt(LocalDateTime.now());
        installationStatusRepository.save(installationStatus);
    }

    private InstallationStatusResponseDto mapToResponseDto(InstallationStatus installationStatus) {
        InstallationStatusResponseDto dto = new InstallationStatusResponseDto();
        dto.setInstallationStatusId(installationStatus.getInstallationStatusId());
        dto.setName(installationStatus.getName());
        dto.setDescription(installationStatus.getDescription());
        dto.setCreatedAt(installationStatus.getCreatedAt());
        dto.setUpdatedAt(installationStatus.getUpdatedAt());
        return dto;
    }
}
