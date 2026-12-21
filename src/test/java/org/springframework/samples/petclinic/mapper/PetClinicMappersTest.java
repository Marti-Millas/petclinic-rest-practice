package org.springframework.samples.petclinic.mapper;

import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.samples.petclinic.model.*;
import org.springframework.samples.petclinic.rest.dto.*;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class PetClinicMappersTest {

    private final OwnerMapper ownerMapper = Mappers.getMapper(OwnerMapper.class);
    private final PetMapper petMapper = Mappers.getMapper(PetMapper.class);
    private final PetTypeMapper petTypeMapper = Mappers.getMapper(PetTypeMapper.class);
    private final VetMapper vetMapper = Mappers.getMapper(VetMapper.class);
    private final SpecialtyMapper specialtyMapper = Mappers.getMapper(SpecialtyMapper.class);
    private final VisitMapper visitMapper = Mappers.getMapper(VisitMapper.class);
    private final UserMapper userMapper = Mappers.getMapper(UserMapper.class);

    @Test
    void testPetTypeMapper() {
        PetType petType = new PetType();
        petType.setId(1);
        petType.setName("Dog");

        PetTypeDto dto = petTypeMapper.toPetTypeDto(petType);
        assertNotNull(dto);
        assertEquals(1, dto.getId());
        assertEquals("Dog", dto.getName());

        PetType mappedBack = petTypeMapper.toPetType(dto);
        assertNotNull(mappedBack);
        assertEquals(1, mappedBack.getId());
        assertEquals("Dog", mappedBack.getName());

        assertNull(petTypeMapper.toPetTypeDto(null));
        assertNull(petTypeMapper.toPetType((PetTypeDto) null));
        assertNull(petTypeMapper.toPetType((PetTypeFieldsDto) null));
    }

    @Test
    void testSpecialtyMapper() {
        Specialty specialty = new Specialty();
        specialty.setId(1);
        specialty.setName("Radiology");

        SpecialtyDto dto = specialtyMapper.toSpecialtyDto(specialty);
        assertNotNull(dto);
        assertEquals("Radiology", dto.getName());

        Specialty mappedBack = specialtyMapper.toSpecialty(dto);
        assertNotNull(mappedBack);
        assertEquals("Radiology", mappedBack.getName());

        assertNull(specialtyMapper.toSpecialtyDto(null));
        assertNull(specialtyMapper.toSpecialty(null));
    }

    @Test
    void testVetMapper() {
        ReflectionTestUtils.setField(vetMapper, "specialtyMapper", specialtyMapper);

        Specialty specialty = new Specialty();
        specialty.setId(1);
        specialty.setName("Surgery");

        Vet vet = new Vet();
        vet.setId(1);
        vet.setFirstName("James");
        vet.setLastName("Carter");
        vet.addSpecialty(specialty);

        VetDto dto = vetMapper.toVetDto(vet);
        assertNotNull(dto);
        assertEquals("James", dto.getFirstName());

        Vet mappedBack = vetMapper.toVet(dto);
        assertNotNull(mappedBack);
        assertEquals("Carter", mappedBack.getLastName());

        assertNull(vetMapper.toVetDto(null));
        assertNull(vetMapper.toVet((VetDto) null));
        assertNull(vetMapper.toVet((VetFieldsDto) null));
    }

    @Test
    void testVisitMapper() {
        Visit visit = new Visit();
        visit.setId(1);
        visit.setDate(LocalDate.of(2025, 1, 10));
        visit.setDescription("Checkup");

        VisitDto dto = visitMapper.toVisitDto(visit);
        assertNotNull(dto);
        assertEquals("Checkup", dto.getDescription());

        Visit mappedBack = visitMapper.toVisit(dto);
        assertNotNull(mappedBack);
        assertEquals("Checkup", mappedBack.getDescription());

        assertNull(visitMapper.toVisitDto(null));
        assertNull(visitMapper.toVisit((VisitDto) null));
        assertNull(visitMapper.toVisit((VisitFieldsDto) null));
    }

    @Test
    void testPetMapper() {
        PetType type = new PetType();
        type.setId(1);
        type.setName("Cat");

        Pet pet = new Pet();
        pet.setId(1);
        pet.setName("Mittens");
        pet.setBirthDate(LocalDate.of(2022, 5, 1));
        pet.setType(type);

        PetDto dto = petMapper.toPetDto(pet);
        assertNotNull(dto);
        assertEquals("Mittens", dto.getName());

        Pet mappedBack = petMapper.toPet(dto);
        assertNotNull(mappedBack);
        assertEquals("Mittens", mappedBack.getName());

        assertNull(petMapper.toPetDto(null));
        assertNull(petMapper.toPet((PetDto) null));
        assertNull(petMapper.toPet((PetFieldsDto) null));
    }

    @Test
    void testOwnerMapper() {
        Owner owner = new Owner();
        owner.setId(1);
        owner.setFirstName("George");
        owner.setLastName("Franklin");
        owner.setAddress("110 W. Liberty St.");
        owner.setCity("Madison");
        owner.setTelephone("6085551023");

        OwnerDto dto = ownerMapper.toOwnerDto(owner);
        assertNotNull(dto);
        assertEquals("George", dto.getFirstName());

        Owner mappedBack = ownerMapper.toOwner(dto);
        assertNotNull(mappedBack);
        assertEquals("Franklin", mappedBack.getLastName());

        assertNull(ownerMapper.toOwnerDto(null));
        assertNull(ownerMapper.toOwner((OwnerDto) null));
        assertNull(ownerMapper.toOwner((OwnerFieldsDto) null));
    }

    @Test
    void testUserMapper() {
        Role role = new Role();
        role.setName("ROLE_OWNER_ADMIN");

        User user = new User();
        user.setUsername("admin");
        user.setPassword("secret");
        user.setEnabled(true);
        user.setRoles(Set.of(role));

        UserDto dto = userMapper.toUserDto(user);
        assertNotNull(dto);
        assertEquals("admin", dto.getUsername());

        User mappedBack = userMapper.toUser(dto);
        assertNotNull(mappedBack);
        assertEquals("admin", mappedBack.getUsername());

        assertNull(userMapper.toUserDto(null));
        assertNull(userMapper.toUser(null));
    }
}
