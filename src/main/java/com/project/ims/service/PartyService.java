package com.project.ims.service;

import com.project.ims.dto.party.CreatePartyDto;
import com.project.ims.dto.party.PartyResponseDto;
import com.project.ims.entity.Party;
import com.project.ims.repository.PartyRepository;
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
public class PartyService {

    @Autowired
    private PartyRepository partyRepository;

    public PartyResponseDto createParty(CreatePartyDto createPartyDto) {
        // Check for duplicate GSTN if provided
        if (createPartyDto.getGstn() != null && !createPartyDto.getGstn().isEmpty()) {
            if (partyRepository.existsByGstnAndIsDeletedFalse(createPartyDto.getGstn())) {
                throw new DuplicateResourceException("Party with GSTN " + createPartyDto.getGstn() + " already exists");
            }
        }

        Party party = new Party();
        party.setPartyName(createPartyDto.getPartyName());
        party.setAddress(createPartyDto.getAddress());
        party.setGstn(createPartyDto.getGstn());
        party.setShippingAddress(createPartyDto.getShippingAddress());

        Party savedParty = partyRepository.save(party);
        return mapToResponseDto(savedParty);
    }

    @Transactional(readOnly = true)
    public PartyResponseDto getPartyById(Long id) {
        Party party = partyRepository.findActiveById(id);
        if (party == null) {
            throw new ResourceNotFoundException("Party not found with id: " + id);
        }
        return mapToResponseDto(party);
    }

    @Transactional(readOnly = true)
    public Page<PartyResponseDto> getAllParties(Pageable pageable) {
        Page<Party> parties = partyRepository.findAllActive(pageable);
        return parties.map(this::mapToResponseDto);
    }

    @Transactional(readOnly = true)
    public Page<PartyResponseDto> searchParties(String search, Pageable pageable) {
        Page<Party> parties = partyRepository.findActiveBySearch(search, pageable);
        return parties.map(this::mapToResponseDto);
    }

    public PartyResponseDto updateParty(Long id, CreatePartyDto updatePartyDto) {
        Party party = partyRepository.findActiveById(id);
        if (party == null) {
            throw new ResourceNotFoundException("Party not found with id: " + id);
        }

        // Check for duplicate GSTN if being updated
        if (updatePartyDto.getGstn() != null && !updatePartyDto.getGstn().isEmpty()) {
            if (!updatePartyDto.getGstn().equals(party.getGstn()) &&
                partyRepository.existsByGstnAndIsDeletedFalse(updatePartyDto.getGstn())) {
                throw new DuplicateResourceException("Party with GSTN " + updatePartyDto.getGstn() + " already exists");
            }
        }

        party.setPartyName(updatePartyDto.getPartyName());
        party.setAddress(updatePartyDto.getAddress());
        party.setGstn(updatePartyDto.getGstn());
        party.setShippingAddress(updatePartyDto.getShippingAddress());

        Party updatedParty = partyRepository.save(party);
        return mapToResponseDto(updatedParty);
    }

    public void deleteParty(Long id) {
        Party party = partyRepository.findActiveById(id);
        if (party == null) {
            throw new ResourceNotFoundException("Party not found with id: " + id);
        }

        // Soft delete
        party.setIsDeleted(true);
        party.setDeletedAt(LocalDateTime.now());
        partyRepository.save(party);
    }

    private PartyResponseDto mapToResponseDto(Party party) {
        PartyResponseDto dto = new PartyResponseDto();
        dto.setPartyId(party.getPartyId());
        dto.setPartyName(party.getPartyName());
        dto.setAddress(party.getAddress());
        dto.setGstn(party.getGstn());
        dto.setShippingAddress(party.getShippingAddress());
        dto.setCreatedAt(party.getCreatedAt());
        dto.setUpdatedAt(party.getUpdatedAt());

        // Map stores information
        if (party.getStores() != null && !party.getStores().isEmpty()) {
            party.getStores().stream()
                .filter(store -> !store.getIsDeleted())
                .forEach(store -> {
                    PartyResponseDto.StoreInfo storeInfo = new PartyResponseDto.StoreInfo();
                    storeInfo.setStoreId(store.getStoreId());
                    storeInfo.setStoreName(store.getStoreName());
                    storeInfo.setStoreCity(store.getStoreCity());
                    storeInfo.setStoreState(store.getStoreState());
                    dto.getStores().add(storeInfo);
                });
        }

        return dto;
    }

    // Enhanced IMS-specific methods for Party-Store relationship
    @Transactional(readOnly = true)
    public PartyResponseDto getPartyWithStores(Long id) {
        Party party = partyRepository.findActiveByIdWithStores(id);
        if (party == null) {
            throw new ResourceNotFoundException("Party not found with id: " + id);
        }
        return mapToResponseDto(party);
    }

    @Transactional(readOnly = true)
    public Page<PartyResponseDto> getPartiesWithStores(Pageable pageable) {
        Page<Party> parties = partyRepository.findAllActiveWithStores(pageable);
        return parties.map(this::mapToResponseDto);
    }

    @Transactional(readOnly = true)
    public Object getPartyStoresSummary(Long partyId) {
        Party party = partyRepository.findActiveById(partyId);
        if (party == null) {
            throw new ResourceNotFoundException("Party not found with id: " + partyId);
        }

        Long storeCount = partyRepository.countStoresByParty(partyId);

        return new Object() {
            public final Long partyId = party.getPartyId();
            public final String partyName = party.getPartyName();
            public final Long totalStores = storeCount != null ? storeCount : 0L;
            public final boolean hasStores = storeCount != null && storeCount > 0;
        };
    }
}
