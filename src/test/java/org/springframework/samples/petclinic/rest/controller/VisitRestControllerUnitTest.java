package org.springframework.samples.petclinic.rest.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.samples.petclinic.mapper.VisitMapper;
import org.springframework.samples.petclinic.model.Visit;
import org.springframework.samples.petclinic.rest.dto.VisitDto;
import org.springframework.samples.petclinic.rest.dto.VisitFieldsDto;
import org.springframework.samples.petclinic.service.ClinicService;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VisitRestControllerUnitTest {

    @Mock
    private ClinicService clinicService;

    @Mock
    private VisitMapper visitMapper;

    private VisitRestController controller;

    @BeforeEach
    void setUp() {
        controller = new VisitRestController(clinicService, visitMapper);
    }

    @Test
    void listVisitsWhenEmptyShouldReturnNotFound() {
        when(clinicService.findAllVisits()).thenReturn(Collections.emptyList());
        assertEquals(HttpStatus.NOT_FOUND, controller.listVisits().getStatusCode());
    }

    @Test
    void listVisitsWhenPresentShouldReturnOk() {
        Visit visit = new Visit();
        visit.setId(1);
        when(clinicService.findAllVisits()).thenReturn(List.of(visit));
        when(visitMapper.toVisitsDto(List.of(visit))).thenReturn(List.of(new VisitDto()));

        ResponseEntity<List<VisitDto>> response = controller.listVisits();
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
    }

    @Test
    void getVisitFoundAndNotFound() {
        when(clinicService.findVisitById(99)).thenReturn(null);
        assertEquals(HttpStatus.NOT_FOUND, controller.getVisit(99).getStatusCode());

        Visit visit = new Visit();
        visit.setId(2);
        VisitDto dto = new VisitDto();
        when(clinicService.findVisitById(2)).thenReturn(visit);
        when(visitMapper.toVisitDto(visit)).thenReturn(dto);

        ResponseEntity<VisitDto> ok = controller.getVisit(2);
        assertEquals(HttpStatus.OK, ok.getStatusCode());
        assertEquals(dto, ok.getBody());
    }

    @Test
    void addVisitShouldReturnCreated() {
        VisitDto input = new VisitDto();
        Visit visit = new Visit();
        visit.setId(5);
        VisitDto output = new VisitDto();

        when(visitMapper.toVisit(input)).thenReturn(visit);
        when(visitMapper.toVisitDto(visit)).thenReturn(output);

        ResponseEntity<VisitDto> response = controller.addVisit(input);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        verify(clinicService).saveVisit(visit);
    }

    @Test
    void updateAndDeleteVisitFoundAndNotFound() {
        when(clinicService.findVisitById(7)).thenReturn(null);
        assertEquals(HttpStatus.NOT_FOUND, controller.updateVisit(7, new VisitFieldsDto()).getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND, controller.deleteVisit(7).getStatusCode());

        Visit visit = new Visit();
        visit.setId(8);
        when(clinicService.findVisitById(8)).thenReturn(visit);
        when(visitMapper.toVisitDto(visit)).thenReturn(new VisitDto());

        VisitFieldsDto fields = new VisitFieldsDto();
        fields.setDate(LocalDate.of(2025, 5, 5));
        fields.setDescription("Updated");

        assertEquals(HttpStatus.NO_CONTENT, controller.updateVisit(8, fields).getStatusCode());
        assertEquals(HttpStatus.NO_CONTENT, controller.deleteVisit(8).getStatusCode());
        verify(clinicService).deleteVisit(visit);
    }
}
