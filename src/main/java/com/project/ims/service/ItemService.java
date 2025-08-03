package com.project.ims.service;

import com.project.ims.dto.item.CreateItemDto;
import com.project.ims.dto.item.ItemResponseDto;
import com.project.ims.entity.Item;
import com.project.ims.entity.ItemGroup;
import com.project.ims.repository.ItemRepository;
import com.project.ims.repository.ItemGroupRepository;
import com.project.ims.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service
@Transactional
public class ItemService {

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private ItemGroupRepository itemGroupRepository;

    public ItemResponseDto createItem(CreateItemDto createItemDto) {
        // Validate item group exists
        ItemGroup itemGroup = itemGroupRepository.findActiveById(createItemDto.getItemGroupId());
        if (itemGroup == null) {
            throw new ResourceNotFoundException("Item group not found with id: " + createItemDto.getItemGroupId());
        }

        Item item = new Item();
        item.setItemGroup(itemGroup);
        item.setItemName(createItemDto.getItemName());
        item.setModelNo(createItemDto.getModelNo());
        item.setRequiresInstallation(createItemDto.getRequiresInstallation());
        item.setRequiresSerialNumberManagement(createItemDto.getRequiresSerialNumberManagement());
        item.setDescription(createItemDto.getDescription());

        Item savedItem = itemRepository.save(item);
        return mapToResponseDto(savedItem);
    }

    @Transactional(readOnly = true)
    public ItemResponseDto getItemById(Long id) {
        Item item = itemRepository.findActiveById(id);
        if (item == null) {
            throw new ResourceNotFoundException("Item not found with id: " + id);
        }
        return mapToResponseDto(item);
    }

    @Transactional(readOnly = true)
    public Page<ItemResponseDto> getAllItems(Pageable pageable) {
        Page<Item> items = itemRepository.findAllActive(pageable);
        return items.map(this::mapToResponseDto);
    }

    @Transactional(readOnly = true)
    public Page<ItemResponseDto> searchItems(String search, Pageable pageable) {
        Page<Item> items = itemRepository.findActiveBySearch(search, pageable);
        return items.map(this::mapToResponseDto);
    }

    @Transactional(readOnly = true)
    public Page<ItemResponseDto> getItemsByGroup(Long itemGroupId, Pageable pageable) {
        Page<Item> items = itemRepository.findActiveByItemGroup(itemGroupId, pageable);
        return items.map(this::mapToResponseDto);
    }

    public ItemResponseDto updateItem(Long id, CreateItemDto updateItemDto) {
        Item item = itemRepository.findActiveById(id);
        if (item == null) {
            throw new ResourceNotFoundException("Item not found with id: " + id);
        }

        // Validate item group exists if being updated
        if (!updateItemDto.getItemGroupId().equals(item.getItemGroup().getItemGroupId())) {
            ItemGroup itemGroup = itemGroupRepository.findActiveById(updateItemDto.getItemGroupId());
            if (itemGroup == null) {
                throw new ResourceNotFoundException("Item group not found with id: " + updateItemDto.getItemGroupId());
            }
            item.setItemGroup(itemGroup);
        }

        item.setItemName(updateItemDto.getItemName());
        item.setModelNo(updateItemDto.getModelNo());
        item.setRequiresInstallation(updateItemDto.getRequiresInstallation());
        item.setRequiresSerialNumberManagement(updateItemDto.getRequiresSerialNumberManagement());
        item.setDescription(updateItemDto.getDescription());

        Item updatedItem = itemRepository.save(item);
        return mapToResponseDto(updatedItem);
    }

    public void deleteItem(Long id) {
        Item item = itemRepository.findActiveById(id);
        if (item == null) {
            throw new ResourceNotFoundException("Item not found with id: " + id);
        }

        // Soft delete
        item.setIsDeleted(true);
        item.setDeletedAt(LocalDateTime.now());
        itemRepository.save(item);
    }

    private ItemResponseDto mapToResponseDto(Item item) {
        ItemResponseDto dto = new ItemResponseDto();
        dto.setItemId(item.getItemId());
        dto.setItemGroupId(item.getItemGroup().getItemGroupId());
        dto.setItemGroupName(item.getItemGroup().getName());
        dto.setItemName(item.getItemName());
        dto.setModelNo(item.getModelNo());
        dto.setRequiresInstallation(item.getRequiresInstallation());
        dto.setRequiresSerialNumberManagement(item.getRequiresSerialNumberManagement());
        dto.setDescription(item.getDescription());
        dto.setCreatedAt(item.getCreatedAt());
        dto.setUpdatedAt(item.getUpdatedAt());
        return dto;
    }

    // Enhanced IMS-specific methods
    @Transactional(readOnly = true)
    public Object getItemStockSummary(Long itemId) {
        Item item = itemRepository.findActiveById(itemId);
        if (item == null) {
            throw new ResourceNotFoundException("Item not found with id: " + itemId);
        }

        Long totalStockCount = itemRepository.getTotalStockByItem(itemId);
        Long availableStockCount = itemRepository.getAvailableStockByItem(itemId);
        Long dispatchedStockCount = itemRepository.getDispatchedStockByItem(itemId);

        return new Object() {
            public final Long itemId = item.getItemId();
            public final String itemName = item.getItemName();
            public final String modelNo = item.getModelNo();
            public final Long totalStock = totalStockCount != null ? totalStockCount : 0L;
            public final Long availableStock = availableStockCount != null ? availableStockCount : 0L;
            public final Long dispatchedStock = dispatchedStockCount != null ? dispatchedStockCount : 0L;
            public final Double stockUtilization = totalStockCount != null && totalStockCount > 0 ?
                ((double) dispatchedStockCount / totalStockCount) * 100 : 0.0;
        };
    }

    @Transactional(readOnly = true)
    public Page<ItemResponseDto> getLowStockItems(Pageable pageable) {
        Page<Item> items = itemRepository.findLowStockItems(pageable);
        return items.map(this::mapToResponseDto);
    }

    @Transactional(readOnly = true)
    public Page<ItemResponseDto> getOutOfStockItems(Pageable pageable) {
        Page<Item> items = itemRepository.findOutOfStockItems(pageable);
        return items.map(this::mapToResponseDto);
    }

    @Transactional(readOnly = true)
    public Page<ItemResponseDto> getTrendingItems(int days, Pageable pageable) {
        LocalDateTime startDate = LocalDateTime.now().minusDays(days);
        Page<Item> items = itemRepository.findTrendingItems(startDate, pageable);
        return items.map(this::mapToResponseDto);
    }
}
