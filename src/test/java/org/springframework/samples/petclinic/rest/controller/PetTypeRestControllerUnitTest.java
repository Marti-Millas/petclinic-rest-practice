package org.springframework.samples.petclinic.rest.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.samples.petclinic.mapper.PetTypeMapper;
import org.springframework.samples.petclinic.model.PetType;
import org.springframework.samples.petclinic.rest.dto.PetTypeDto;
import org.springframework.samples.petclinic.rest.dto.PetTypeFieldsDto;
import org.springframework.samples.petclinic.service.ClinicService;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PetTypeRestControllerUnitTest {

    @Mock
    private ClinicService clinicService;

    @Mock
    private PetTypeMapper petTypeMapper;

    private PetTypeRestController controller;

    @BeforeEach
    void setUp() {
        controller = new PetTypeRestController(clinicService, petTypeMapper);
    }

    @Test
    void listPetTypesEmptyAndOk() {
        when(clinicService.findAllPetTypes()).thenReturn(Collections.emptyList());
        assertEquals(HttpStatus.NOT_FOUND, controller.listPetTypes().getStatusCode());

        PetType type = new PetType();
        type.setId(1);
        when(clinicService.findAllPetTypes()).thenReturn(List.of(type));
        when(petTypeMapper.toPetTypeDtos(List.of(type))).thenReturn(List.of(new PetTypeDto()));

        assertEquals(HttpStatus.OK, controller.listPetTypes().getStatusCode());
    }

    @Test
    void getAddUpdateDeletePetType() {
        when(clinicService.findPetTypeById(99)).thenReturn(null);
        assertEquals(HttpStatus.NOT_FOUND, controller.getPetType(99).getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND, controller.updatePetType(99, new PetTypeDto()).getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND, controller.deletePetType(99).getStatusCode());

        PetType type = new PetType();
        type.setId(3);
        when(clinicService.findPetTypeById(3)).thenReturn(type);
        when(petTypeMapper.toPetTypeDto(type)).thenReturn(new PetTypeDto());

        assertEquals(HttpStatus.OK, controller.getPetType(3).getStatusCode());

        PetTypeDto updateDto = new PetTypeDto();
        updateDto.setName("hamster");
        assertEquals(HttpStatus.NO_CONTENT, controller.updatePetType(3, updateDto).getStatusCode());
        assertEquals(HttpStatus.NO_CONTENT, controller.deletePetType(3).getStatusCode());
        verify(clinicService).deletePetType(type);

        PetTypeFieldsDto fields = new PetTypeFieldsDto();
        fields.setName("turtle");
        PetType created = new PetType();
        created.setId(4);
        when(petTypeMapper.toPetType(fields)).thenReturn(created);
        when(petTypeMapper.toPetTypeDto(created)).thenReturn(new PetTypeDto());

        ResponseEntity<PetTypeDto> createdResp = controller.addPetType(fields);
        assertEquals(HttpStatus.CREATED, createdResp.getStatusCode());
    }
}
