package org.springframework.samples.petclinic.mapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.samples.petclinic.model.Pet;
import org.springframework.samples.petclinic.model.Visit;
import org.springframework.samples.petclinic.rest.dto.VisitDto;
import org.springframework.samples.petclinic.rest.dto.VisitFieldsDto;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VisitMapperTest {

    private VisitMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = Mappers.getMapper(VisitMapper.class);
    }

    @Test
    void shouldMapVisitAndDtos() {
        Pet pet = new Pet();
        pet.setId(4);

        Visit visit = new Visit();
        visit.setId(10);
        visit.setDate(LocalDate.of(2025, 3, 15));
        visit.setDescription("Checkup");
        visit.setPet(pet);

        VisitDto dto = mapper.toVisitDto(visit);
        assertNotNull(dto);
        assertEquals(10, dto.getId());
        assertEquals(4, dto.getPetId());
        assertEquals(LocalDate.of(2025, 3, 15), dto.getDate());
        assertEquals("Checkup", dto.getDescription());

        Visit fromDto = mapper.toVisit(dto);
        assertNotNull(fromDto);
        assertEquals(10, fromDto.getId());
        assertEquals(LocalDate.of(2025, 3, 15), fromDto.getDate());
        assertEquals("Checkup", fromDto.getDescription());

        VisitFieldsDto fields = new VisitFieldsDto();
        fields.setDate(LocalDate.of(2025, 4, 1));
        fields.setDescription("Vaccine");
        Visit fromFields = mapper.toVisit(fields);
        assertNotNull(fromFields);
        assertNull(fromFields.getId());
        assertEquals(LocalDate.of(2025, 4, 1), fromFields.getDate());
        assertEquals("Vaccine", fromFields.getDescription());

        Collection<VisitDto> dtos = mapper.toVisitsDto(List.of(visit));
        assertEquals(1, dtos.size());
        assertEquals("Checkup", dtos.iterator().next().getDescription());

        assertTrue(mapper.toVisitsDto(Collections.emptyList()).isEmpty());
    }

    @Test
    void shouldHandleNulls() {
        assertNull(mapper.toVisitDto(null));
        assertNull(mapper.toVisit((VisitDto) null));
        assertNull(mapper.toVisit((VisitFieldsDto) null));
        assertNull(mapper.toVisitsDto(null));
    }
}
