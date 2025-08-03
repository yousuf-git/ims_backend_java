package com.project.ims.service;

import com.project.ims.dto.store.CreateStoreDto;
import com.project.ims.dto.store.StoreResponseDto;
import com.project.ims.entity.Store;
import com.project.ims.entity.Party;
import com.project.ims.repository.StoreRepository;
import com.project.ims.repository.PartyRepository;
import com.project.ims.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service
@Transactional
public class StoreService {

    @Autowired
    private StoreRepository storeRepository;

    @Autowired
    private PartyRepository partyRepository;

    public StoreResponseDto createStore(CreateStoreDto createStoreDto) {
        // Validate party exists
        Party party = partyRepository.findActiveById(createStoreDto.getPartyId());
        if (party == null) {
            throw new ResourceNotFoundException("Party not found with id: " + createStoreDto.getPartyId());
        }

        Store store = new Store();
        store.setParty(party);
        store.setStoreName(createStoreDto.getStoreName());
        store.setStoreCity(createStoreDto.getStoreCity());
        store.setStoreState(createStoreDto.getStoreState());
        store.setStoreAddress(createStoreDto.getStoreAddress());
        store.setStorePincode(createStoreDto.getStorePincode());
        store.setStoreManagerName(createStoreDto.getStoreManagerName());
        store.setStoreManagerContact(createStoreDto.getStoreManagerContact());

        Store savedStore = storeRepository.save(store);
        return mapToResponseDto(savedStore);
    }

    @Transactional(readOnly = true)
    public StoreResponseDto getStoreById(Long id) {
        Store store = storeRepository.findActiveById(id);
        if (store == null) {
            throw new ResourceNotFoundException("Store not found with id: " + id);
        }
        return mapToResponseDto(store);
    }

    @Transactional(readOnly = true)
    public Page<StoreResponseDto> getAllStores(Pageable pageable) {
        Page<Store> stores = storeRepository.findAllActive(pageable);
        return stores.map(this::mapToResponseDto);
    }

    @Transactional(readOnly = true)
    public Page<StoreResponseDto> searchStores(String search, Pageable pageable) {
        Page<Store> stores = storeRepository.findActiveBySearch(search, pageable);
        return stores.map(this::mapToResponseDto);
    }

    @Transactional(readOnly = true)
    public Page<StoreResponseDto> getStoresByCity(String city, Pageable pageable) {
        Page<Store> stores = storeRepository.findActiveByCity(city, pageable);
        return stores.map(this::mapToResponseDto);
    }

    public StoreResponseDto updateStore(Long id, CreateStoreDto updateStoreDto) {
        Store store = storeRepository.findActiveById(id);
        if (store == null) {
            throw new ResourceNotFoundException("Store not found with id: " + id);
        }

        // Validate party exists if being updated
        if (!updateStoreDto.getPartyId().equals(store.getParty().getPartyId())) {
            Party party = partyRepository.findActiveById(updateStoreDto.getPartyId());
            if (party == null) {
                throw new ResourceNotFoundException("Party not found with id: " + updateStoreDto.getPartyId());
            }
            store.setParty(party);
        }

        store.setStoreName(updateStoreDto.getStoreName());
        store.setStoreCity(updateStoreDto.getStoreCity());
        store.setStoreState(updateStoreDto.getStoreState());
        store.setStoreAddress(updateStoreDto.getStoreAddress());
        store.setStorePincode(updateStoreDto.getStorePincode());
        store.setStoreManagerName(updateStoreDto.getStoreManagerName());
        store.setStoreManagerContact(updateStoreDto.getStoreManagerContact());

        Store updatedStore = storeRepository.save(store);
        return mapToResponseDto(updatedStore);
    }

    public void deleteStore(Long id) {
        Store store = storeRepository.findActiveById(id);
        if (store == null) {
            throw new ResourceNotFoundException("Store not found with id: " + id);
        }

        // Soft delete
        store.setIsDeleted(true);
        store.setDeletedAt(LocalDateTime.now());
        storeRepository.save(store);
    }

    @Transactional(readOnly = true)
    public Page<StoreResponseDto> getStoresByParty(Long partyId, Pageable pageable) {
        Page<Store> stores = storeRepository.findActiveByParty(partyId, pageable);
        return stores.map(this::mapToResponseDto);
    }

    @Transactional(readOnly = true)
    public Page<StoreResponseDto> searchStoresIncludingParty(String search, Pageable pageable) {
        Page<Store> stores = storeRepository.findActiveBySearchIncludingParty(search, pageable);
        return stores.map(this::mapToResponseDto);
    }

    private StoreResponseDto mapToResponseDto(Store store) {
        StoreResponseDto dto = new StoreResponseDto();
        dto.setStoreId(store.getStoreId());
        dto.setPartyId(store.getParty().getPartyId());
        dto.setPartyName(store.getParty().getPartyName());
        dto.setStoreName(store.getStoreName());
        dto.setStoreCity(store.getStoreCity());
        dto.setStoreState(store.getStoreState());
        dto.setStoreAddress(store.getStoreAddress());
        dto.setStorePincode(store.getStorePincode());
        dto.setStoreManagerName(store.getStoreManagerName());
        dto.setStoreManagerContact(store.getStoreManagerContact());
        dto.setCreatedAt(store.getCreatedAt());
        dto.setUpdatedAt(store.getUpdatedAt());
        return dto;
    }
}
