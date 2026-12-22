package org.springframework.samples.petclinic.mapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.samples.petclinic.model.PetType;
import org.springframework.samples.petclinic.rest.dto.PetTypeDto;
import org.springframework.samples.petclinic.rest.dto.PetTypeFieldsDto;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class PetTypeMapperTest {

    private PetTypeMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = Mappers.getMapper(PetTypeMapper.class);
    }

    @Test
    void shouldMapPetTypeAndDtos() {
        PetType type = new PetType();
        type.setId(1);
        type.setName("bird");

        PetTypeDto dto = mapper.toPetTypeDto(type);
        assertNotNull(dto);

        PetTypeFieldsDto fieldsDto = mapper.toPetTypeFieldsDto(type);
        assertNotNull(fieldsDto);

        PetType fromDto = mapper.toPetType(dto);
        assertNotNull(fromDto);

        PetType fromFields = mapper.toPetType(fieldsDto);
        assertNotNull(fromFields);
        assertNull(fromFields.getId());

        List<PetTypeDto> list = mapper.toPetTypeDtos(List.of(type));
        assertEquals(1, list.size());
    }

    @Test
    void shouldHandleNulls() {
        assertNull(mapper.toPetTypeDto(null));
        assertNull(mapper.toPetTypeFieldsDto(null));
        assertNull(mapper.toPetType((PetTypeDto) null));
        assertNull(mapper.toPetType((PetTypeFieldsDto) null));
        assertNull(mapper.toPetTypeDtos(null));
    }
}
