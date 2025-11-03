package com.udacity.jdnd.course3.critter.service;

import com.udacity.jdnd.course3.critter.entity.CustomerEntity;
import com.udacity.jdnd.course3.critter.entity.PetEntity;
import com.udacity.jdnd.course3.critter.pet.PetDTO;
import com.udacity.jdnd.course3.critter.repository.CustomerRepository;
import com.udacity.jdnd.course3.critter.repository.PetRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PetService {
    private final PetRepository petRepository;
    private final CustomerRepository customerRepository;

    public PetService(PetRepository petRepository, CustomerRepository customerRepository) {
        this.petRepository = petRepository;
        this.customerRepository = customerRepository;
    }

    public PetDTO savePet(PetDTO petDTO) {
        PetEntity petEntity = new PetEntity();
        petEntity.setName(petDTO.getName());
        petEntity.setType(petDTO.getType());
        petEntity.setNotes(petDTO.getNotes());
        petEntity.setBirthDate(petDTO.getBirthDate());

        CustomerEntity owner = customerRepository.findById(petDTO.getOwnerId())
                .orElseThrow(() -> new RuntimeException("Owner not found with id: " + petDTO.getOwnerId()));
        petEntity.setOwner(owner);

        PetEntity savedPet = petRepository.save(petEntity);

        if(owner.getPets() != null && !owner.getPets().contains(savedPet)) {
            owner.getPets().add(savedPet);
            customerRepository.save(owner);
        }

        return convertToDto(savedPet);
    }

    public PetDTO getPet(Long petId) {
        PetEntity pet = petRepository.findById(petId)
                .orElseThrow(() -> new RuntimeException("Pet not found: " + petId));
        return convertToDto(pet);
    }

    public List<PetDTO> getPets() {
        return petRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<PetDTO> getPetsByOwner(Long ownerId) {
        CustomerEntity owner = customerRepository.findById(ownerId)
                .orElseThrow(() -> new RuntimeException("Owner not found: " + ownerId));
        return owner.getPets().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    private PetDTO convertToDto(PetEntity pet) {
        PetDTO dto = new PetDTO();
        dto.setId(pet.getId());
        dto.setName(pet.getName());
        dto.setType(pet.getType());
        dto.setNotes(pet.getNotes());
        dto.setBirthDate(pet.getBirthDate());

        if(pet.getOwner() != null) {
            dto.setOwnerId(pet.getOwner().getId());
        }
        return dto;
    }
}
