package org.springframework.samples.petclinic.rest.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.samples.petclinic.mapper.OwnerMapper;
import org.springframework.samples.petclinic.mapper.PetMapper;
import org.springframework.samples.petclinic.mapper.VisitMapper;
import org.springframework.samples.petclinic.model.Owner;
import org.springframework.samples.petclinic.model.Pet;
import org.springframework.samples.petclinic.model.PetType;
import org.springframework.samples.petclinic.model.Visit;
import org.springframework.samples.petclinic.rest.dto.OwnerDto;
import org.springframework.samples.petclinic.rest.dto.OwnerFieldsDto;
import org.springframework.samples.petclinic.rest.dto.PetDto;
import org.springframework.samples.petclinic.rest.dto.PetFieldsDto;
import org.springframework.samples.petclinic.rest.dto.VisitDto;
import org.springframework.samples.petclinic.rest.dto.VisitFieldsDto;
import org.springframework.samples.petclinic.service.ClinicService;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OwnerRestControllerUnitTest {

    @Mock
    private ClinicService clinicService;

    @Mock
    private OwnerMapper ownerMapper;

    @Mock
    private PetMapper petMapper;

    @Mock
    private VisitMapper visitMapper;

    private OwnerRestController controller;

    @BeforeEach
    void setUp() {
        controller = new OwnerRestController(clinicService, ownerMapper, petMapper, visitMapper);
    }

    @Test
    void listOwnersShouldReturnOkWithMappedOwners() {
        Owner owner = new Owner();
        owner.setId(1);
        OwnerDto dto = new OwnerDto();

        when(clinicService.findAllOwners()).thenReturn(List.of(owner));
        when(ownerMapper.toOwnerDtoCollection(List.of(owner))).thenReturn(List.of(dto));

        ResponseEntity<List<OwnerDto>> response = controller.listOwners(null);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        verify(clinicService).findAllOwners();
    }

    @Test
    void listOwnersWithLastNameShouldQueryByLastName() {
        Owner owner = new Owner();
        OwnerDto dto = new OwnerDto();

        when(clinicService.findOwnerByLastName("Davis")).thenReturn(List.of(owner));
        when(ownerMapper.toOwnerDtoCollection(List.of(owner))).thenReturn(List.of(dto));

        ResponseEntity<List<OwnerDto>> response = controller.listOwners("Davis");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        verify(clinicService).findOwnerByLastName("Davis");
    }

    @Test
    void listOwnersWhenEmptyShouldReturnNotFound() {
        when(clinicService.findAllOwners()).thenReturn(Collections.emptyList());

        ResponseEntity<List<OwnerDto>> response = controller.listOwners(null);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void getOwnerWhenFoundShouldReturnOk() {
        Owner owner = new Owner();
        owner.setId(5);
        OwnerDto dto = new OwnerDto();

        when(clinicService.findOwnerById(5)).thenReturn(owner);
        when(ownerMapper.toOwnerDto(owner)).thenReturn(dto);

        ResponseEntity<OwnerDto> response = controller.getOwner(5);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(dto, response.getBody());
    }

    @Test
    void getOwnerWhenNotFoundShouldReturnNotFound() {
        when(clinicService.findOwnerById(999)).thenReturn(null);

        ResponseEntity<OwnerDto> response = controller.getOwner(999);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void addOwnerShouldReturnCreated() {
        OwnerFieldsDto fieldsDto = new OwnerFieldsDto();
        Owner owner = new Owner();
        owner.setId(10);
        OwnerDto responseDto = new OwnerDto();

        when(ownerMapper.toOwner(fieldsDto)).thenReturn(owner);
        when(ownerMapper.toOwnerDto(owner)).thenReturn(responseDto);

        ResponseEntity<OwnerDto> response = controller.addOwner(fieldsDto);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(responseDto, response.getBody());
        verify(clinicService).saveOwner(owner);
    }

    @Test
    void updateOwnerWhenFoundShouldReturnNoContentOrOk() {
        Owner existing = new Owner();
        existing.setId(3);
        OwnerFieldsDto fieldsDto = new OwnerFieldsDto();

        when(clinicService.findOwnerById(3)).thenReturn(existing);

        ResponseEntity<OwnerDto> response = controller.updateOwner(3, fieldsDto);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(clinicService).saveOwner(existing);
    }

    @Test
    void updateOwnerWhenNotFoundShouldReturnNotFound() {
        when(clinicService.findOwnerById(99)).thenReturn(null);

        ResponseEntity<OwnerDto> response = controller.updateOwner(99, new OwnerFieldsDto());

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void deleteOwnerWhenFoundShouldReturnNoContent() {
        Owner existing = new Owner();
        existing.setId(4);

        when(clinicService.findOwnerById(4)).thenReturn(existing);

        ResponseEntity<OwnerDto> response = controller.deleteOwner(4);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(clinicService).deleteOwner(existing);
    }

    @Test
    void deleteOwnerWhenNotFoundShouldReturnNotFound() {
        when(clinicService.findOwnerById(88)).thenReturn(null);

        ResponseEntity<OwnerDto> response = controller.deleteOwner(88);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void addPetToOwnerWhenOwnerFoundShouldReturnCreated() {
        PetFieldsDto petFields = new PetFieldsDto();
        Pet pet = new Pet();
        pet.setType(new PetType());
        PetDto petDto = new PetDto();

        when(petMapper.toPet(petFields)).thenReturn(pet);
        when(petMapper.toPetDto(pet)).thenReturn(petDto);

        ResponseEntity<PetDto> response = controller.addPetToOwner(2, petFields);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(petDto, response.getBody());
        verify(clinicService).savePet(pet);
    }

    @Test
    void addPetToOwnerWhenOwnerNotFoundShouldStillReturnCreated() {
        Pet pet = new Pet();
        pet.setType(new PetType());

        when(petMapper.toPet(any(PetFieldsDto.class))).thenReturn(pet);

        ResponseEntity<PetDto> response = controller.addPetToOwner(77, new PetFieldsDto());

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
    }

    @Test
    void updateOwnersPetWhenOwnerNotFoundShouldReturnNotFound() {
        when(clinicService.findOwnerById(2)).thenReturn(null);

        ResponseEntity<Void> response = controller.updateOwnersPet(2, 9, new PetFieldsDto());

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void addVisitToOwnerWhenOwnerNotFoundShouldStillReturnCreated() {
        when(visitMapper.toVisit(any(VisitFieldsDto.class))).thenReturn(new Visit());

        ResponseEntity<VisitDto> response = controller.addVisitToOwner(2, 9, new VisitFieldsDto());

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
    }

    @Test
    void getOwnersPetWhenOwnerNotFoundShouldReturnNotFound() {
        when(clinicService.findOwnerById(2)).thenReturn(null);

        ResponseEntity<PetDto> response = controller.getOwnersPet(2, 9);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }
}
