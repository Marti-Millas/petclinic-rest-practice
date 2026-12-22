package org.springframework.samples.petclinic.repository.jdbc;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabase;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;
import org.springframework.orm.ObjectRetrievalFailureException;
import org.springframework.samples.petclinic.model.Owner;
import org.springframework.samples.petclinic.model.Pet;
import org.springframework.samples.petclinic.model.PetType;
import org.springframework.samples.petclinic.model.Specialty;
import org.springframework.samples.petclinic.model.User;
import org.springframework.samples.petclinic.model.Visit;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JdbcRepositoriesIntegrationTest {

    private EmbeddedDatabase db;

    private JdbcOwnerRepositoryImpl ownerRepository;
    private JdbcPetTypeRepositoryImpl petTypeRepository;
    private JdbcSpecialtyRepositoryImpl specialtyRepository;
    private JdbcVisitRepositoryImpl visitRepository;
    private JdbcPetRepositoryImpl petRepository;
    private JdbcUserRepositoryImpl userRepository;

    @BeforeEach
    void setUp() {
        db = new EmbeddedDatabaseBuilder()
            .setType(EmbeddedDatabaseType.HSQL)
            .addScript("classpath:db/hsqldb/schema.sql")
            .addScript("classpath:db/hsqldb/data.sql")
            .build();

        ownerRepository = new JdbcOwnerRepositoryImpl(db);
        petTypeRepository = new JdbcPetTypeRepositoryImpl(db);
        specialtyRepository = new JdbcSpecialtyRepositoryImpl(db);
        visitRepository = new JdbcVisitRepositoryImpl(db);
        petRepository = new JdbcPetRepositoryImpl(db, ownerRepository, visitRepository);
        userRepository = new JdbcUserRepositoryImpl(db);
    }

    @AfterEach
    void tearDown() {
        if (db != null) {
            db.shutdown();
        }
    }

    @Test
    void shouldExerciseOwnerRepository() {
        Collection<Owner> all = ownerRepository.findAll();
        assertFalse(all.isEmpty());

        Collection<Owner> byLastName = ownerRepository.findByLastName("Franklin");
        assertFalse(byLastName.isEmpty());

        Owner owner = ownerRepository.findById(1);
        assertNotNull(owner);
        assertEquals("George", owner.getFirstName());

        owner.setCity("Girona");
        ownerRepository.save(owner);
        assertEquals("Girona", ownerRepository.findById(1).getCity());

        Owner newOwner = new Owner();
        newOwner.setFirstName("Marta");
        newOwner.setLastName("Soler");
        newOwner.setAddress("Av. Diagonal 100");
        newOwner.setCity("Barcelona");
        newOwner.setTelephone("6001112223");
        ownerRepository.save(newOwner);
        assertNotNull(newOwner.getId());

        ownerRepository.delete(newOwner);
        assertThrows(ObjectRetrievalFailureException.class, () -> ownerRepository.findById(newOwner.getId()));
    }

    @Test
    void shouldExercisePetTypeRepository() {
        Collection<PetType> types = petTypeRepository.findAll();
        assertFalse(types.isEmpty());

        PetType first = petTypeRepository.findById(1);
        assertNotNull(first);

        PetType byName = petTypeRepository.findByName(first.getName());
        assertEquals(first.getId(), byName.getId());

        PetType newType = new PetType();
        newType.setName("iguana");
        petTypeRepository.save(newType);
        assertNotNull(newType.getId());

        newType.setName("iguana-updated");
        petTypeRepository.save(newType);
        assertEquals("iguana-updated", petTypeRepository.findById(newType.getId()).getName());

        petTypeRepository.delete(newType);
        assertThrows(ObjectRetrievalFailureException.class, () -> petTypeRepository.findById(newType.getId()));
    }

    @Test
    void shouldExerciseSpecialtyRepository() {
        Collection<Specialty> all = specialtyRepository.findAll();
        assertFalse(all.isEmpty());

        Specialty first = specialtyRepository.findById(1);
        assertNotNull(first);

        List<Specialty> byNames = specialtyRepository.findSpecialtiesByNameIn(Set.of(first.getName()));
        assertFalse(byNames.isEmpty());

        Specialty newSpec = new Specialty();
        newSpec.setName("cardiology");
        specialtyRepository.save(newSpec);
        assertNotNull(newSpec.getId());

        newSpec.setName("cardiology-v2");
        specialtyRepository.save(newSpec);
        assertEquals("cardiology-v2", specialtyRepository.findById(newSpec.getId()).getName());

        specialtyRepository.delete(newSpec);
        assertThrows(ObjectRetrievalFailureException.class, () -> specialtyRepository.findById(newSpec.getId()));
    }

    @Test
    void shouldExercisePetAndVisitRepositories() {
        assertFalse(petRepository.findPetTypes().isEmpty());
        assertFalse(petRepository.findAll().isEmpty());

        Pet existingPet = petRepository.findById(1);
        assertNotNull(existingPet);

        Owner owner = ownerRepository.findById(1);
        PetType type = petTypeRepository.findById(1);

        Pet newPet = new Pet();
        newPet.setName("Toby");
        newPet.setBirthDate(LocalDate.of(2022, 2, 10));
        newPet.setType(type);
        newPet.setOwner(owner);
        petRepository.save(newPet);
        assertNotNull(newPet.getId());

        newPet.setName("Toby-Updated");
        petRepository.save(newPet);
        assertEquals("Toby-Updated", petRepository.findById(newPet.getId()).getName());

        Visit visit = new Visit();
        visit.setPet(newPet);
        visit.setDate(LocalDate.of(2025, 5, 1));
        visit.setDescription("Annual check");
        visitRepository.save(visit);
        assertNotNull(visit.getId());

        assertFalse(visitRepository.findAll().isEmpty());
        assertFalse(visitRepository.findByPetId(newPet.getId()).isEmpty());
        assertNotNull(visitRepository.findById(visit.getId()));

        visit.setDescription("Updated check");
        visitRepository.save(visit);
        assertEquals("Updated check", visitRepository.findById(visit.getId()).getDescription());

        visitRepository.delete(visit);
        assertThrows(ObjectRetrievalFailureException.class, () -> visitRepository.findById(visit.getId()));

        petRepository.delete(newPet);
        assertThrows(ObjectRetrievalFailureException.class, () -> petRepository.findById(newPet.getId()));
        assertTrue(ownerRepository.findById(1).getPet(newPet.getId()) == null);
    }

    @Test
    void shouldExerciseUserRepository() {
        User user = new User();
        user.setUsername("jdoe");
        user.setPassword("secret");
        user.setEnabled(true);
        user.addRole("ROLE_OWNER");

        userRepository.save(user);

        user.setPassword("newsecret");
        user.addRole("ROLE_ADMIN");
        userRepository.save(user);

        assertDoesNotThrow(() -> userRepository.save(user));
    }
}
