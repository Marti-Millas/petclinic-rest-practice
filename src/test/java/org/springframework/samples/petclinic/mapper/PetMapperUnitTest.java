package org.springframework.samples.petclinic.mapper;

import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.samples.petclinic.model.Owner;
import org.springframework.samples.petclinic.model.Pet;
import org.springframework.samples.petclinic.model.PetType;
import org.springframework.samples.petclinic.rest.dto.PetDto;
import org.springframework.samples.petclinic.rest.dto.PetFieldsDto;
import org.springframework.samples.petclinic.rest.dto.PetTypeDto;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class PetMapperUnitTest {

    private final PetMapper mapper = Mappers.getMapper(PetMapper.class);

    @Test
    void shouldMapPetsAndNullBranches() {
        assertNull(mapper.toPetDto(null));
        assertNull(mapper.toPetsDto(null));
        assertNull(mapper.toPets(null));
        assertNull(mapper.toPet((PetDto) null));
        assertNull(mapper.toPet((PetFieldsDto) null));
        assertNull(mapper.toPetTypeDto(null));
        assertNull(mapper.toPetType(null));
        assertNull(mapper.toPetTypeDtos(null));

        Owner owner = new Owner();
        owner.setId(4);

        PetType type = new PetType();
        type.setId(2);
        type.setName("dog");

        Pet pet = new Pet();
        pet.setId(8);
        pet.setName("Rex");
        pet.setBirthDate(LocalDate.of(2021, 3, 15));
        pet.setOwner(owner);
        pet.setType(type);

        PetDto dto = mapper.toPetDto(pet);
        assertNotNull(dto);
        assertEquals(8, dto.getId());
        assertEquals(4, dto.getOwnerId());

        assertEquals(1, mapper.toPetsDto(List.of(pet)).size());
        assertEquals(1, mapper.toPets(List.of(dto)).size());

        Pet mappedBack = mapper.toPet(dto);
        assertNotNull(mappedBack);
        assertEquals(8, mappedBack.getId());

        PetTypeDto typeDto = mapper.toPetTypeDto(type);
        assertNotNull(typeDto);

        PetFieldsDto fieldsDto = new PetFieldsDto();
        fieldsDto.setName("Pip");
        fieldsDto.setBirthDate(LocalDate.of(2023, 1, 1));
        fieldsDto.setType(typeDto);
        Pet fromFields = mapper.toPet(fieldsDto);
        assertNotNull(fromFields);
        assertEquals("Pip", fromFields.getName());

        assertEquals(1, mapper.toPetTypeDtos(List.of(type)).size());
        assertNotNull(mapper.toPetType(typeDto));
    }
}
