package org.springframework.samples.petclinic.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OwnerTest {

    @Test
    void shouldManageFieldsPetsAndToString() {
        Owner owner = new Owner();
        owner.setId(10);
        owner.setFirstName("Carlos");
        owner.setLastName("Ruiz");
        owner.setAddress("Carrer Major 12");
        owner.setCity("Barcelona");
        owner.setTelephone("6001234567");

        assertEquals("Carrer Major 12", owner.getAddress());
        assertEquals("Barcelona", owner.getCity());
        assertEquals("6001234567", owner.getTelephone());

        Pet existingPet = new Pet();
        existingPet.setId(5);
        existingPet.setName("Max");

        owner.addPet(existingPet);
        assertEquals(existingPet, owner.getPet(5));
        assertNull(owner.getPet(999));

        Pet newPet = new Pet();
        newPet.setName("Luna");
        owner.addPet(newPet);

        assertEquals(thisOwner(owner), owner);
        assertEquals(2, owner.getPets().size());
        assertEquals(newPet, owner.getPet("luna"));
        assertNull(owner.getPet("luna", true));
        assertEquals(existingPet, owner.getPet("MAX", true));
        assertNull(owner.getPet("inexistent"));

        owner.setPets(List.of(existingPet));
        assertEquals(1, owner.getPets().size());

        String text = owner.toString();
        assertNotNull(text);
        assertTrue(text.contains("Barcelona"));
    }

    private Owner thisOwner(Owner owner) {
        return owner;
    }
}
