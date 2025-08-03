package com.project.ims.service;

import com.project.ims.dto.itemgroup.CreateItemGroupDto;
import com.project.ims.dto.itemgroup.ItemGroupResponseDto;
import com.project.ims.entity.ItemGroup;
import com.project.ims.repository.ItemGroupRepository;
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
public class ItemGroupService {

    @Autowired
    private ItemGroupRepository itemGroupRepository;

    public ItemGroupResponseDto createItemGroup(CreateItemGroupDto createItemGroupDto) {
        // Check for duplicate name
        if (itemGroupRepository.existsByNameAndIsDeletedFalse(createItemGroupDto.getName())) {
            throw new DuplicateResourceException("Item group with name " + createItemGroupDto.getName() + " already exists");
        }

        ItemGroup itemGroup = new ItemGroup();
        itemGroup.setName(createItemGroupDto.getName());
        itemGroup.setDescription(createItemGroupDto.getDescription());

        ItemGroup savedItemGroup = itemGroupRepository.save(itemGroup);
        return mapToResponseDto(savedItemGroup);
    }

    @Transactional(readOnly = true)
    public ItemGroupResponseDto getItemGroupById(Long id) {
        ItemGroup itemGroup = itemGroupRepository.findActiveById(id);
        if (itemGroup == null) {
            throw new ResourceNotFoundException("Item group not found with id: " + id);
        }
        return mapToResponseDto(itemGroup);
    }

    @Transactional(readOnly = true)
    public Page<ItemGroupResponseDto> getAllItemGroups(Pageable pageable) {
        Page<ItemGroup> itemGroups = itemGroupRepository.findAllActive(pageable);
        return itemGroups.map(this::mapToResponseDto);
    }

    @Transactional(readOnly = true)
    public Page<ItemGroupResponseDto> searchItemGroups(String search, Pageable pageable) {
        Page<ItemGroup> itemGroups = itemGroupRepository.findActiveBySearch(search, pageable);
        return itemGroups.map(this::mapToResponseDto);
    }

    public ItemGroupResponseDto updateItemGroup(Long id, CreateItemGroupDto updateItemGroupDto) {
        ItemGroup itemGroup = itemGroupRepository.findActiveById(id);
        if (itemGroup == null) {
            throw new ResourceNotFoundException("Item group not found with id: " + id);
        }

        // Check for duplicate name if being updated
        if (!updateItemGroupDto.getName().equals(itemGroup.getName()) &&
            itemGroupRepository.existsByNameAndIsDeletedFalse(updateItemGroupDto.getName())) {
            throw new DuplicateResourceException("Item group with name " + updateItemGroupDto.getName() + " already exists");
        }

        itemGroup.setName(updateItemGroupDto.getName());
        itemGroup.setDescription(updateItemGroupDto.getDescription());

        ItemGroup updatedItemGroup = itemGroupRepository.save(itemGroup);
        return mapToResponseDto(updatedItemGroup);
    }

    public void deleteItemGroup(Long id) {
        ItemGroup itemGroup = itemGroupRepository.findActiveById(id);
        if (itemGroup == null) {
            throw new ResourceNotFoundException("Item group not found with id: " + id);
        }

        // Soft delete
        itemGroup.setIsDeleted(true);
        itemGroup.setDeletedAt(LocalDateTime.now());
        itemGroupRepository.save(itemGroup);
    }

    private ItemGroupResponseDto mapToResponseDto(ItemGroup itemGroup) {
        ItemGroupResponseDto dto = new ItemGroupResponseDto();
        dto.setItemGroupId(itemGroup.getItemGroupId());
        dto.setName(itemGroup.getName());
        dto.setDescription(itemGroup.getDescription());
        dto.setCreatedAt(itemGroup.getCreatedAt());
        dto.setUpdatedAt(itemGroup.getUpdatedAt());
        return dto;
    }
}
