package org.springframework.samples.petclinic.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class PetClinicModelTest {

    @Test
    void testOwnerAndPets() {
        Owner owner = new Owner();
        owner.setId(10);
        owner.setFirstName("Marti");
        owner.setLastName("Millas");
        owner.setAddress("Carrer Major 1");
        owner.setCity("Barcelona");
        owner.setTelephone("600111222");

        PetType dogType = new PetType();
        dogType.setId(1);
        dogType.setName("Dog");

        Pet pet = new Pet();
        pet.setId(5);
        pet.setName("Rex");
        pet.setBirthDate(LocalDate.of(2020, 1, 15));
        pet.setType(dogType);

        Visit visit = new Visit();
        visit.setId(2);
        visit.setDate(LocalDate.of(2025, 3, 1));
        visit.setDescription("Vaccination");

        pet.addVisit(visit);
        owner.addPet(pet);

        assertEquals(10, owner.getId());
        assertEquals("Marti", owner.getFirstName());
        assertEquals("Millas", owner.getLastName());
        assertEquals("Carrer Major 1", owner.getAddress());
        assertEquals("Barcelona", owner.getCity());
        assertEquals("600111222", owner.getTelephone());
        assertEquals(1, owner.getPets().size());
        assertEquals(1, pet.getVisits().size());
        assertFalse(owner.isNew());
        assertFalse(pet.isNew());
    }

    @Test
    void testVetAndSpecialties() {
        Specialty spec = new Specialty();
        spec.setId(1);
        spec.setName("Surgery");

        Vet vet = new Vet();
        vet.setId(3);
        vet.setFirstName("Anna");
        vet.setLastName("Soler");
        vet.addSpecialty(spec);

        assertEquals(1, vet.getNrOfSpecialties());
        assertEquals("Surgery", vet.getSpecialties().get(0).getName());
        assertNotNull(vet.toString());
    }

    @Test
    void testUserAndRoles() {
        Role role = new Role();
        role.setId(1);
        role.setName("ROLE_ADMIN");

        User user = new User();
        user.setUsername("marti");
        user.setPassword("1234");
        user.setEnabled(true);
        user.addRole(role.getName());

        assertEquals("marti", user.getUsername());
        assertEquals("1234", user.getPassword());
        assertTrue(user.getEnabled());
        assertEquals(1, user.getRoles().size());
    }
}
