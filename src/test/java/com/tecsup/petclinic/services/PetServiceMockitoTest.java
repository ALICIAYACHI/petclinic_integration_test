package com.tecsup.petclinic.services;

import com.tecsup.petclinic.dtos.PetDTO;
import com.tecsup.petclinic.entities.Pet;
import com.tecsup.petclinic.exceptions.PetNotFoundException;
import com.tecsup.petclinic.mapper.PetMapper;
import com.tecsup.petclinic.repositories.PetRepository;
import com.tecsup.petclinic.util.TObjectCreator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * ✅ Pruebas unitarias de PetService usando Mockito
 */
public class PetServiceMockitoTest {

    @Mock
    private PetRepository repository;

    @Mock
    private PetMapper petMapper;

    @InjectMocks
    private PetService petService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    /**
     * 🔹 Buscar mascota por ID
     */
    @Test
    public void testFindPetById() throws Exception {

        Pet petExpected = new Pet(1, "Leo", 1, 1, null);
        PetDTO petExpectedDTO = new PetDTO();
        petExpectedDTO.setId(1);
        petExpectedDTO.setName("Leo");
        petExpectedDTO.setTypeId(1);
        petExpectedDTO.setOwnerId(1);

        when(repository.findById(1)).thenReturn(Optional.of(petExpected));
        when(petMapper.mapToDto(petExpected)).thenReturn(petExpectedDTO);

        PetDTO pet = petService.findById(1);

        assertEquals("Leo", pet.getName());
        assertEquals(1, pet.getTypeId());
        assertEquals(1, pet.getOwnerId());
    }

    /**
     * 🔹 Buscar mascota por nombre
     */
    @Test
    public void testFindPetByName() {
        String FIND_NAME = "Leo";
        List<Pet> petsExpected = TObjectCreator.getPetsForFindByName();

        when(repository.findByName(FIND_NAME)).thenReturn(petsExpected);
        when(petMapper.mapToDto(any(Pet.class)))
                .thenAnswer(invocation -> {
                    Pet p = invocation.getArgument(0);
                    PetDTO dto = new PetDTO();
                    dto.setId(p.getId());
                    dto.setName(p.getName());
                    dto.setTypeId(p.getTypeId());
                    dto.setOwnerId(p.getOwnerId());
                    dto.setBirthDate(p.getBirthDate());
                    return dto;
                });

        List<PetDTO> pets = petService.findByName(FIND_NAME);

        assertEquals(petsExpected.size(), pets.size());
    }

    /**
     * 🔹 Buscar mascota por tipo
     */
    @Test
    public void testFindPetByTypeId() {
        int TYPE_ID = 5;
        List<Pet> petsExpected = TObjectCreator.getPetsForFindByTypeId();

        when(repository.findByTypeId(TYPE_ID)).thenReturn(petsExpected);

        List<Pet> pets = petService.findByTypeId(TYPE_ID);

        assertEquals(petsExpected.size(), pets.size());
    }

    /**
     * 🔹 Buscar mascota por propietario
     */
    @Test
    public void testFindPetByOwnerId() {
        int OWNER_ID = 10;
        List<Pet> petsExpected = TObjectCreator.getPetsForFindByOwnerId();

        when(repository.findByOwnerId(OWNER_ID)).thenReturn(petsExpected);

        List<Pet> pets = petService.findByOwnerId(OWNER_ID);

        assertEquals(petsExpected.size(), pets.size());
    }

    /**
     * 🔹 Crear mascota
     */
    @Test
    public void testCreatePet() {
        Pet newPet = TObjectCreator.newPet();
        Pet newPetCreated = TObjectCreator.newPetCreated();

        PetDTO newPetDTO = new PetDTO();
        newPetDTO.setName(newPet.getName());
        newPetDTO.setTypeId(newPet.getTypeId());
        newPetDTO.setOwnerId(newPet.getOwnerId());
        newPetDTO.setBirthDate(newPet.getBirthDate());

        PetDTO createdPetDTO = new PetDTO();
        createdPetDTO.setId(newPetCreated.getId());
        createdPetDTO.setName(newPetCreated.getName());
        createdPetDTO.setTypeId(newPetCreated.getTypeId());
        createdPetDTO.setOwnerId(newPetCreated.getOwnerId());
        createdPetDTO.setBirthDate(newPetCreated.getBirthDate());

        when(petMapper.mapToEntity(newPetDTO)).thenReturn(newPet);
        when(repository.save(newPet)).thenReturn(newPetCreated);
        when(petMapper.mapToDto(newPetCreated)).thenReturn(createdPetDTO);

        PetDTO result = petService.create(newPetDTO);

        assertNotNull(result.getId());
        assertEquals(createdPetDTO.getName(), result.getName());
    }

    /**
     * 🔹 Actualizar mascota
     */
    @Test
    public void testUpdatePet() {
        String UP_PET_NAME = "Bear2";
        int UP_OWNER_ID = 2;
        int UP_TYPE_ID = 2;

        Pet existingPet = TObjectCreator.newPetCreatedForUpdate();
        Pet updatedPet = new Pet(existingPet.getId(), UP_PET_NAME, UP_TYPE_ID, UP_OWNER_ID, existingPet.getBirthDate());

        PetDTO existingDTO = new PetDTO();
        existingDTO.setId(existingPet.getId());
        existingDTO.setName(existingPet.getName());
        existingDTO.setTypeId(existingPet.getTypeId());
        existingDTO.setOwnerId(existingPet.getOwnerId());
        existingDTO.setBirthDate(existingPet.getBirthDate());

        PetDTO updatedDTO = new PetDTO();
        updatedDTO.setId(updatedPet.getId());
        updatedDTO.setName(UP_PET_NAME);
        updatedDTO.setTypeId(UP_TYPE_ID);
        updatedDTO.setOwnerId(UP_OWNER_ID);
        updatedDTO.setBirthDate(updatedPet.getBirthDate());

        when(petMapper.mapToEntity(existingDTO)).thenReturn(existingPet);
        when(repository.save(existingPet)).thenReturn(updatedPet);
        when(petMapper.mapToDto(updatedPet)).thenReturn(updatedDTO);

        PetDTO result = petService.update(existingDTO);

        assertEquals(UP_PET_NAME, result.getName());
        assertEquals(UP_TYPE_ID, result.getTypeId());
        assertEquals(UP_OWNER_ID, result.getOwnerId());
    }

    /**
     * 🔹 Eliminar mascota
     */
    @Test
    public void testDeletePet() throws PetNotFoundException {
        Pet pet = TObjectCreator.newPetCreatedForDelete();
        PetDTO petDTO = new PetDTO();
        petDTO.setId(pet.getId());
        petDTO.setName(pet.getName());
        petDTO.setTypeId(pet.getTypeId());
        petDTO.setOwnerId(pet.getOwnerId());
        petDTO.setBirthDate(pet.getBirthDate());

        when(repository.findById(pet.getId())).thenReturn(Optional.of(pet));
        doNothing().when(repository).delete(pet);

        petService.delete(petDTO.getId());

        verify(repository, times(1)).delete(pet);
    }
}
