package org.springframework.samples.petclinic.mapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.samples.petclinic.model.Vet;
import org.springframework.samples.petclinic.rest.dto.VetDto;
import org.springframework.samples.petclinic.rest.dto.VetFieldsDto;

import java.util.Collection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class VetMapperTest {

    private VetMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = Mappers.getMapper(VetMapper.class);
    }

    @Test
    void shouldMapVetAndDtos() {
        Vet vet = new Vet();
        vet.setId(3);
        vet.setFirstName("Helen");
        vet.setLastName("Leary");

        VetDto dto = mapper.toVetDto(vet);
        assertNotNull(dto);

        Vet fromDto = mapper.toVet(dto);
        assertNotNull(fromDto);

        VetFieldsDto fields = new VetFieldsDto();
        fields.setFirstName("James");
        fields.setLastName("Carter");
        Vet fromFields = mapper.toVet(fields);
        assertNotNull(fromFields);
        assertNull(fromFields.getId());

        Collection<VetDto> dtos = mapper.toVetDtos(List.of(vet));
        assertEquals(1, dtos.size());
    }

    @Test
    void shouldHandleNulls() {
        assertNull(mapper.toVetDto(null));
        assertNull(mapper.toVet((VetDto) null));
        assertNull(mapper.toVet((VetFieldsDto) null));
        assertNull(mapper.toVetDtos(null));
    }
}
