package org.springframework.samples.petclinic.repository.jpa;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import jakarta.persistence.TypedQuery;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.samples.petclinic.model.Pet;
import org.springframework.samples.petclinic.model.PetType;
import org.springframework.samples.petclinic.model.Specialty;
import org.springframework.samples.petclinic.model.Visit;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JpaRepositoriesUnitTest {

    @Mock
    private EntityManager em;

    @Mock
    @SuppressWarnings("rawtypes")
    private Query rawQuery;

    @Mock
    private TypedQuery<Specialty> specialtyTypedQuery;

    @Mock
    private TypedQuery<PetType> petTypeTypedQuery;

    @InjectMocks
    private JpaPetRepositoryImpl petRepository;

    @InjectMocks
    private JpaSpecialtyRepositoryImpl specialtyRepository;

    @InjectMocks
    private JpaPetTypeRepositoryImpl petTypeRepository;

    @Test
    @SuppressWarnings("unchecked")
    void shouldExerciseJpaPetRepository() {
        PetType type = new PetType();
        type.setId(1);
        when(em.createQuery(anyString())).thenReturn(rawQuery);
        when(rawQuery.getResultList()).thenReturn(List.of(type));

        assertEquals(1, petRepository.findPetTypes().size());

        Pet newPet = new Pet();
        petRepository.save(newPet);
        verify(em).persist(newPet);

        Pet existingPet = new Pet();
        existingPet.setId(7);
        when(em.find(Pet.class, 7)).thenReturn(existingPet);
        assertEquals(existingPet, petRepository.findById(7));

        petRepository.save(existingPet);
        verify(em).merge(existingPet);

        when(rawQuery.getResultList()).thenReturn(List.of(existingPet));
        assertEquals(1, petRepository.findAll().size());

        when(rawQuery.executeUpdate()).thenReturn(1);
        when(em.contains(existingPet)).thenReturn(true);
        petRepository.delete(existingPet);
        verify(em).remove(existingPet);
    }

    @Test
    @SuppressWarnings("unchecked")
    void shouldExerciseJpaSpecialtyRepository() {
        Specialty spec = new Specialty();
        spec.setId(3);
        spec.setName("radiology");

        when(em.find(Specialty.class, 3)).thenReturn(spec);
        assertEquals(spec, specialtyRepository.findById(3));

        when(em.createQuery(anyString(), eq(Specialty.class))).thenReturn(specialtyTypedQuery);
        when(specialtyTypedQuery.setParameter(eq("names"), eq(Set.of("radiology")))).thenReturn(specialtyTypedQuery);
        when(specialtyTypedQuery.getResultList()).thenReturn(List.of(spec));
        assertEquals(1, specialtyRepository.findSpecialtiesByNameIn(Set.of("radiology")).size());

        when(em.createQuery(anyString())).thenReturn(rawQuery);
        when(rawQuery.getResultList()).thenReturn(List.of(spec));
        assertEquals(1, specialtyRepository.findAll().size());

        Specialty newSpec = new Specialty();
        newSpec.setName("surgery");
        specialtyRepository.save(newSpec);
        verify(em).persist(newSpec);

        specialtyRepository.save(spec);
        verify(em).merge(spec);

        when(em.contains(spec)).thenReturn(false);
        when(em.merge(spec)).thenReturn(spec);
        when(em.createNativeQuery(anyString())).thenReturn(rawQuery);
        when(rawQuery.executeUpdate()).thenReturn(1);
        specialtyRepository.delete(spec);
        verify(em).remove(spec);
    }

    @Test
    @SuppressWarnings("unchecked")
    void shouldExerciseJpaPetTypeRepository() {
        PetType type = new PetType();
        type.setId(2);
        type.setName("dog");

        when(em.find(PetType.class, 2)).thenReturn(type);
        assertEquals(type, petTypeRepository.findById(2));

        when(em.createQuery(anyString(), eq(PetType.class))).thenReturn(petTypeTypedQuery);
        when(petTypeTypedQuery.setParameter(eq("name"), eq("dog"))).thenReturn(petTypeTypedQuery);
        when(petTypeTypedQuery.getSingleResult()).thenReturn(type);
        assertEquals(type, petTypeRepository.findByName("dog"));

        when(em.createQuery(anyString())).thenReturn(rawQuery);
        when(rawQuery.getResultList()).thenReturn(List.of(type));
        assertEquals(1, petTypeRepository.findAll().size());

        PetType newType = new PetType();
        newType.setName("cat");
        petTypeRepository.save(newType);
        verify(em).persist(newType);

        petTypeRepository.save(type);
        verify(em).merge(type);

        Pet pet = new Pet();
        pet.setId(10);
        Visit visit = new Visit();
        visit.setId(20);
        pet.setVisits(List.of(visit));

        when(em.contains(type)).thenReturn(true);
        when(rawQuery.getResultList()).thenReturn(List.of(pet));
        when(rawQuery.executeUpdate()).thenReturn(1);

        petTypeRepository.delete(type);
        verify(em).remove(type);
        assertNotNull(type.getId());
    }
}
