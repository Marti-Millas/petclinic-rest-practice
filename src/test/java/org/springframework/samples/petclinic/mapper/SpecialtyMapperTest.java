package org.springframework.samples.petclinic.mapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.samples.petclinic.model.Specialty;
import org.springframework.samples.petclinic.rest.dto.SpecialtyDto;

import java.util.Collection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class SpecialtyMapperTest {

    private SpecialtyMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = Mappers.getMapper(SpecialtyMapper.class);
    }

    @Test
    void shouldMapSpecialtyAndDtos() {
        Specialty specialty = new Specialty();
        specialty.setId(2);
        specialty.setName("surgery");

        SpecialtyDto dto = mapper.toSpecialtyDto(specialty);
        assertNotNull(dto);

        Specialty back = mapper.toSpecialty(dto);
        assertNotNull(back);

        Collection<SpecialtyDto> dtos = mapper.toSpecialtyDtos(List.of(specialty));
        assertEquals(1, dtos.size());

        Collection<Specialty> specialties = mapper.toSpecialtys(List.of(dto));
        assertEquals(1, specialties.size());
    }

    @Test
    void shouldHandleNulls() {
        assertNull(mapper.toSpecialtyDto(null));
        assertNull(mapper.toSpecialty(null));
        assertNull(mapper.toSpecialtyDtos(null));
        assertNull(mapper.toSpecialtys(null));
    }
}
