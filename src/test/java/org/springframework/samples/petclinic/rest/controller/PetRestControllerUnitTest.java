package org.springframework.samples.petclinic.rest.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.samples.petclinic.mapper.PetMapper;
import org.springframework.samples.petclinic.model.Pet;
import org.springframework.samples.petclinic.model.PetType;
import org.springframework.samples.petclinic.rest.dto.PetDto;
import org.springframework.samples.petclinic.rest.dto.PetTypeDto;
import org.springframework.samples.petclinic.service.ClinicService;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PetRestControllerUnitTest {

    @Mock
    private ClinicService clinicService;

    @Mock
    private PetMapper petMapper;

    private PetRestController controller;

    @BeforeEach
    void setUp() {
        controller = new PetRestController(clinicService, petMapper);
    }

    @Test
    void getPetFoundAndNotFound() {
        when(clinicService.findPetById(99)).thenReturn(null);
        when(petMapper.toPetDto(null)).thenReturn(null);
        assertEquals(HttpStatus.NOT_FOUND, controller.getPet(99).getStatusCode());

        Pet pet = new Pet();
        pet.setId(1);
        PetDto dto = new PetDto();
        when(clinicService.findPetById(1)).thenReturn(pet);
        when(petMapper.toPetDto(pet)).thenReturn(dto);

        ResponseEntity<PetDto> ok = controller.getPet(1);
        assertEquals(HttpStatus.OK, ok.getStatusCode());
        assertEquals(dto, ok.getBody());
    }

    @Test
    void listPetsEmptyAndOk() {
        when(clinicService.findAllPets()).thenReturn(Collections.emptyList());
        when(petMapper.toPetsDto(Collections.emptyList())).thenReturn(Collections.emptyList());
        assertEquals(HttpStatus.NOT_FOUND, controller.listPets().getStatusCode());

        Pet pet = new Pet();
        pet.setId(2);
        when(clinicService.findAllPets()).thenReturn(List.of(pet));
        when(petMapper.toPetsDto(List.of(pet))).thenReturn(List.of(new PetDto()));

        ResponseEntity<List<PetDto>> ok = controller.listPets();
        assertEquals(HttpStatus.OK, ok.getStatusCode());
        assertEquals(1, ok.getBody().size());
    }

    @Test
    void updateAndDeletePetFoundAndNotFound() {
        when(clinicService.findPetById(77)).thenReturn(null);
        assertEquals(HttpStatus.NOT_FOUND, controller.updatePet(77, new PetDto()).getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND, controller.deletePet(77).getStatusCode());

        Pet current = new Pet();
        current.setId(5);
        when(clinicService.findPetById(5)).thenReturn(current);

        PetTypeDto typeDto = new PetTypeDto();
        PetType type = new PetType();
        when(petMapper.toPetType(typeDto)).thenReturn(type);
        when(petMapper.toPetDto(current)).thenReturn(new PetDto());

        PetDto updateDto = new PetDto();
        updateDto.setName("Leo");
        updateDto.setBirthDate(LocalDate.of(2021, 6, 1));
        updateDto.setType(typeDto);

        assertEquals(HttpStatus.NO_CONTENT, controller.updatePet(5, updateDto).getStatusCode());
        verify(clinicService).savePet(current);

        assertEquals(HttpStatus.NO_CONTENT, controller.deletePet(5).getStatusCode());
        verify(clinicService).deletePet(current);
    }
}
