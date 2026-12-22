package org.springframework.samples.petclinic.mapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.samples.petclinic.model.Owner;
import org.springframework.samples.petclinic.model.Pet;
import org.springframework.samples.petclinic.model.PetType;
import org.springframework.samples.petclinic.model.Visit;
import org.springframework.samples.petclinic.rest.dto.PetDto;
import org.springframework.samples.petclinic.rest.dto.PetFieldsDto;
import org.springframework.samples.petclinic.rest.dto.PetTypeDto;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PetMapperTest {

    private PetMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = Mappers.getMapper(PetMapper.class);
    }

    @Test
    void shouldMapPetToPetDtoAndBack() {
        Owner owner = new Owner();
        owner.setId(7);

        PetType type = new PetType();
        type.setId(2);
        type.setName("dog");

        Visit visit = new Visit();
        visit.setId(99);
        visit.setDate(LocalDate.of(2024, 6, 1));
        visit.setDescription("Checkup");

        Pet pet = new Pet();
        pet.setId(11);
        pet.setName("Leo");
        pet.setBirthDate(LocalDate.of(2020, 5, 1));
        pet.setOwner(owner);
        pet.setType(type);

        PetDto dto = mapper.toPetDto(pet);
        assertNotNull(dto);
        assertEquals(11, dto.getId());
        assertEquals("Leo", dto.getName());
        assertEquals(LocalDate.of(2020, 5, 1), dto.getBirthDate());
        assertEquals(7, dto.getOwnerId());
        assertNotNull(dto.getType());
        assertEquals(2, dto.getType().getId());
        assertEquals("dog", dto.getType().getName());

        Pet mappedBack = mapper.toPet(dto);
        assertNotNull(mappedBack);
        assertEquals(11, mappedBack.getId());
        assertEquals("Leo", mappedBack.getName());
        assertEquals(LocalDate.of(2020, 5, 1), mappedBack.getBirthDate());
        assertNotNull(mappedBack.getOwner());
        assertEquals(7, mappedBack.getOwner().getId());
        assertNotNull(mappedBack.getType());
        assertEquals(2, mappedBack.getType().getId());
        assertEquals("dog", mappedBack.getType().getName());
    }

    @Test
    void shouldMapPetFieldsDtoToPetIgnoringIdOwnerAndVisits() {
        PetTypeDto typeDto = new PetTypeDto();
        typeDto.setId(4);
        typeDto.setName("bird");

        PetFieldsDto fields = new PetFieldsDto();
        fields.setName("Basil");
        fields.setBirthDate(LocalDate.of(2022, 1, 10));
        fields.setType(typeDto);

        Pet pet = mapper.toPet(fields);
        assertNotNull(pet);
        assertEquals("Basil", pet.getName());
        assertEquals(LocalDate.of(2022, 1, 10), pet.getBirthDate());
        assertNull(pet.getId());
        assertNull(pet.getOwner());
        assertNotNull(pet.getType());
        assertEquals(4, pet.getType().getId());
        assertEquals("bird", pet.getType().getName());
    }

    @Test
    void shouldMapCollectionsAndPetTypes() {
        PetType type = new PetType();
        type.setId(3);
        type.setName("cat");

        Pet pet = new Pet();
        pet.setId(1);
        pet.setName("Max");
        pet.setBirthDate(LocalDate.of(2021, 2, 2));
        pet.setType(type);

        Collection<PetDto> dtos = mapper.toPetsDto(List.of(pet));
        assertEquals(1, dtos.size());
        assertEquals("Max", dtos.iterator().next().getName());

        PetTypeDto typeDto = mapper.toPetTypeDto(type);
        assertEquals(3, typeDto.getId());
        assertEquals("cat", typeDto.getName());

        PetType mappedType = mapper.toPetType(typeDto);
        assertEquals(3, mappedType.getId());
        assertEquals("cat", mappedType.getName());

        Collection<PetTypeDto> typeDtos = mapper.toPetTypeDtos(List.of(type));
        assertEquals(1, typeDtos.size());
        assertEquals("cat", typeDtos.iterator().next().getName());

        assertTrue(mapper.toPetsDto(Collections.emptyList()).isEmpty());
        assertTrue(mapper.toPetTypeDtos(Collections.emptyList()).isEmpty());
    }

    @Test
    void shouldHandleNullsGracefully() {
        assertNull(mapper.toPetDto(null));
        assertNull(mapper.toPet((PetDto) null));
        assertNull(mapper.toPet((PetFieldsDto) null));
        assertNull(mapper.toPetTypeDto(null));
        assertNull(mapper.toPetType(null));
        assertNull(mapper.toPetsDto(null));
        assertNull(mapper.toPetTypeDtos(null));
    }
}
