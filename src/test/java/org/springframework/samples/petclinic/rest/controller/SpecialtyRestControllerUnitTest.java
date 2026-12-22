package org.springframework.samples.petclinic.rest.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.samples.petclinic.mapper.SpecialtyMapper;
import org.springframework.samples.petclinic.model.Specialty;
import org.springframework.samples.petclinic.rest.dto.SpecialtyDto;
import org.springframework.samples.petclinic.service.ClinicService;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SpecialtyRestControllerUnitTest {

    @Mock
    private ClinicService clinicService;

    @Mock
    private SpecialtyMapper specialtyMapper;

    private SpecialtyRestController controller;

    @BeforeEach
    void setUp() {
        controller = new SpecialtyRestController(clinicService, specialtyMapper);
    }

    @Test
    void listSpecialtiesEmptyAndOk() {
        when(clinicService.findAllSpecialties()).thenReturn(Collections.emptyList());
        when(specialtyMapper.toSpecialtyDtos(Collections.emptyList())).thenReturn(Collections.emptyList());
        assertEquals(HttpStatus.NOT_FOUND, controller.listSpecialties().getStatusCode());

        Specialty spec = new Specialty();
        spec.setId(1);
        when(clinicService.findAllSpecialties()).thenReturn(List.of(spec));
        when(specialtyMapper.toSpecialtyDtos(List.of(spec))).thenReturn(List.of(new SpecialtyDto()));

        ResponseEntity<List<SpecialtyDto>> ok = controller.listSpecialties();
        assertEquals(HttpStatus.OK, ok.getStatusCode());
        assertEquals(1, ok.getBody().size());
    }

    @Test
    void getAddUpdateDeleteSpecialty() {
        when(clinicService.findSpecialtyById(99)).thenReturn(null);
        assertEquals(HttpStatus.NOT_FOUND, controller.getSpecialty(99).getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND, controller.updateSpecialty(99, new SpecialtyDto()).getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND, controller.deleteSpecialty(99).getStatusCode());

        Specialty spec = new Specialty();
        spec.setId(3);
        when(clinicService.findSpecialtyById(3)).thenReturn(spec);
        when(specialtyMapper.toSpecialtyDto(spec)).thenReturn(new SpecialtyDto());

        assertEquals(HttpStatus.OK, controller.getSpecialty(3).getStatusCode());

        SpecialtyDto updateDto = new SpecialtyDto();
        updateDto.setName("radiology");
        assertEquals(HttpStatus.NO_CONTENT, controller.updateSpecialty(3, updateDto).getStatusCode());
        verify(clinicService).saveSpecialty(spec);

        assertEquals(HttpStatus.NO_CONTENT, controller.deleteSpecialty(3).getStatusCode());
        verify(clinicService).deleteSpecialty(spec);

        SpecialtyDto input = new SpecialtyDto();
        Specialty created = new Specialty();
        created.setId(4);
        when(specialtyMapper.toSpecialty(input)).thenReturn(created);
        when(specialtyMapper.toSpecialtyDto(created)).thenReturn(new SpecialtyDto());

        ResponseEntity<SpecialtyDto> createdResp = controller.addSpecialty(input);
        assertEquals(HttpStatus.CREATED, createdResp.getStatusCode());
    }
}
