package org.springframework.samples.petclinic.util;

import org.junit.jupiter.api.Test;
import org.springframework.orm.ObjectRetrievalFailureException;
import org.springframework.samples.petclinic.model.Owner;
import org.springframework.samples.petclinic.model.Pet;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EntityUtilsTest {

    @Test
    void shouldFindEntityById() {
        Owner o1 = new Owner();
        o1.setId(1);
        Owner o2 = new Owner();
        o2.setId(2);

        Owner found = EntityUtils.getById(List.of(o1, o2), Owner.class, 2);
        assertEquals(o2, found);
    }

    @Test
    void shouldThrowWhenNotFound() {
        Owner o1 = new Owner();
        o1.setId(1);

        assertThrows(ObjectRetrievalFailureException.class,
            () -> EntityUtils.getById(List.of(o1), Owner.class, 99));
    }
}
