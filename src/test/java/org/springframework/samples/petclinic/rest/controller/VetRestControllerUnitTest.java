package org.springframework.samples.petclinic.rest.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.samples.petclinic.mapper.SpecialtyMapper;
import org.springframework.samples.petclinic.mapper.VetMapper;
import org.springframework.samples.petclinic.model.Specialty;
import org.springframework.samples.petclinic.model.Vet;
import org.springframework.samples.petclinic.rest.dto.SpecialtyDto;
import org.springframework.samples.petclinic.rest.dto.VetDto;
import org.springframework.samples.petclinic.service.ClinicService;

import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VetRestControllerUnitTest {

    @Mock
    private ClinicService clinicService;

    @Mock
    private VetMapper vetMapper;

    @Mock
    private SpecialtyMapper specialtyMapper;

    private VetRestController controller;

    @BeforeEach
    void setUp() {
        controller = new VetRestController(clinicService, vetMapper, specialtyMapper);
    }

    @Test
    void listVetsEmptyAndOk() {
        when(clinicService.findAllVets()).thenReturn(Collections.emptyList());
        when(vetMapper.toVetDtos(Collections.emptyList())).thenReturn(Collections.emptyList());
        assertEquals(HttpStatus.NOT_FOUND, controller.listVets().getStatusCode());

        Vet vet = new Vet();
        vet.setId(1);
        when(clinicService.findAllVets()).thenReturn(List.of(vet));
        when(vetMapper.toVetDtos(List.of(vet))).thenReturn(List.of(new VetDto()));

        ResponseEntity<List<VetDto>> ok = controller.listVets();
        assertEquals(HttpStatus.OK, ok.getStatusCode());
        assertEquals(1, ok.getBody().size());
    }

    @Test
    void getVetFoundAndNotFound() {
        when(clinicService.findVetById(99)).thenReturn(null);
        assertEquals(HttpStatus.NOT_FOUND, controller.getVet(99).getStatusCode());

        Vet vet = new Vet();
        vet.setId(2);
        when(clinicService.findVetById(2)).thenReturn(vet);
        when(vetMapper.toVetDto(vet)).thenReturn(new VetDto());

        assertEquals(HttpStatus.OK, controller.getVet(2).getStatusCode());
    }

    @Test
    void addVetWithAndWithoutSpecialties() {
        VetDto dto = new VetDto();
        Vet vetNoSpec = new Vet();
        vetNoSpec.setId(10);
        when(vetMapper.toVet(dto)).thenReturn(vetNoSpec);
        when(vetMapper.toVetDto(vetNoSpec)).thenReturn(new VetDto());

        assertEquals(HttpStatus.CREATED, controller.addVet(dto).getStatusCode());
        verify(clinicService).saveVet(vetNoSpec);

        Specialty spec = new Specialty();
        spec.setName("surgery");
        Vet vetWithSpec = new Vet();
        vetWithSpec.setId(11);
        vetWithSpec.addSpecialty(spec);
        when(vetMapper.toVet(dto)).thenReturn(vetWithSpec);
        when(clinicService.findSpecialtiesByNameIn(Set.of("surgery"))).thenReturn(List.of(spec));
        when(vetMapper.toVetDto(vetWithSpec)).thenReturn(new VetDto());

        assertEquals(HttpStatus.CREATED, controller.addVet(dto).getStatusCode());
    }

    @Test
    void updateAndDeleteVetFoundAndNotFound() {
        when(clinicService.findVetById(88)).thenReturn(null);
        assertEquals(HttpStatus.NOT_FOUND, controller.updateVet(88, new VetDto()).getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND, controller.deleteVet(88).getStatusCode());

        Vet current = new Vet();
        current.setId(5);
        when(clinicService.findVetById(5)).thenReturn(current);

        SpecialtyDto specDto = new SpecialtyDto();
        Specialty spec = new Specialty();
        spec.setName("dentistry");
        VetDto updateDto = new VetDto();
        updateDto.setFirstName("Linda");
        updateDto.setLastName("Douglas");
        updateDto.setSpecialties(List.of(specDto));

        when(specialtyMapper.toSpecialtys(List.of(specDto))).thenReturn(List.of(spec));
        when(clinicService.findSpecialtiesByNameIn(Set.of("dentistry"))).thenReturn(List.of(spec));
        when(vetMapper.toVetDto(current)).thenReturn(new VetDto());

        assertEquals(HttpStatus.NO_CONTENT, controller.updateVet(5, updateDto).getStatusCode());
        verify(clinicService).saveVet(current);

        assertEquals(HttpStatus.NO_CONTENT, controller.deleteVet(5).getStatusCode());
        verify(clinicService).deleteVet(current);
    }
}
