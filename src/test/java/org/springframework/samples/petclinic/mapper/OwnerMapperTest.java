package org.springframework.samples.petclinic.mapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.samples.petclinic.model.Owner;
import org.springframework.samples.petclinic.model.Pet;
import org.springframework.samples.petclinic.rest.dto.OwnerDto;
import org.springframework.samples.petclinic.rest.dto.OwnerFieldsDto;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OwnerMapperTest {

    private OwnerMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = Mappers.getMapper(OwnerMapper.class);
    }

    @Test
    void shouldMapOwnerAndDtos() {
        Pet pet = new Pet();
        pet.setId(5);
        pet.setName("Leo");

        Owner owner = new Owner();
        owner.setId(1);
        owner.setFirstName("George");
        owner.setLastName("Franklin");
        owner.setAddress("110 W. Liberty St.");
        owner.setCity("Madison");
        owner.setTelephone("6085551023");

        OwnerDto dto = mapper.toOwnerDto(owner);
        assertNotNull(dto);
        assertEquals(1, dto.getId());
        assertEquals("George", dto.getFirstName());
        assertEquals("Franklin", dto.getLastName());
        assertEquals("110 W. Liberty St.", dto.getAddress());
        assertEquals("Madison", dto.getCity());
        assertEquals("6085551023", dto.getTelephone());

        Owner back = mapper.toOwner(dto);
        assertNotNull(back);
        assertEquals(1, back.getId());
        assertEquals("George", back.getFirstName());
        assertEquals("Franklin", back.getLastName());
        assertEquals("110 W. Liberty St.", back.getAddress());
        assertEquals("Madison", back.getCity());
        assertEquals("6085551023", back.getTelephone());

        OwnerFieldsDto fields = new OwnerFieldsDto();
        fields.setFirstName("Betty");
        fields.setLastName("Davis");
        fields.setAddress("638 Cardinal Ave.");
        fields.setCity("Sun Prairie");
        fields.setTelephone("6085551749");
        Owner fromFields = mapper.toOwner(fields);
        assertNotNull(fromFields);
        assertNull(fromFields.getId());
        assertEquals("Betty", fromFields.getFirstName());
        assertEquals("Davis", fromFields.getLastName());
        assertEquals("638 Cardinal Ave.", fromFields.getAddress());
        assertEquals("Sun Prairie", fromFields.getCity());
        assertEquals("6085551749", fromFields.getTelephone());

        List<OwnerDto> list = mapper.toOwnerDtoCollection(List.of(owner));
        assertEquals(1, list.size());
        assertEquals("George", list.get(0).getFirstName());

        Collection<Owner> owners = mapper.toOwners(List.of(dto));
        assertEquals(1, owners.size());
        assertEquals("Franklin", owners.iterator().next().getLastName());

        assertTrue(mapper.toOwnerDtoCollection(Collections.emptyList()).isEmpty());
        assertTrue(mapper.toOwners(Collections.emptyList()).isEmpty());
    }

    @Test
    void shouldHandleNulls() {
        assertNull(mapper.toOwnerDto(null));
        assertNull(mapper.toOwner((OwnerDto) null));
        assertNull(mapper.toOwner((OwnerFieldsDto) null));
        assertNull(mapper.toOwnerDtoCollection(null));
        assertNull(mapper.toOwners(null));
    }
}
