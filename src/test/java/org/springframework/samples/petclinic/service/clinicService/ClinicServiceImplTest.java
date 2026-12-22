package org.springframework.samples.petclinic.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.orm.ObjectRetrievalFailureException;
import org.springframework.samples.petclinic.model.Owner;
import org.springframework.samples.petclinic.model.Pet;
import org.springframework.samples.petclinic.model.PetType;
import org.springframework.samples.petclinic.model.Specialty;
import org.springframework.samples.petclinic.model.Vet;
import org.springframework.samples.petclinic.model.Visit;
import org.springframework.samples.petclinic.repository.OwnerRepository;
import org.springframework.samples.petclinic.repository.PetRepository;
import org.springframework.samples.petclinic.repository.PetTypeRepository;
import org.springframework.samples.petclinic.repository.SpecialtyRepository;
import org.springframework.samples.petclinic.repository.VetRepository;
import org.springframework.samples.petclinic.repository.VisitRepository;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClinicServiceImplTest {

    @Mock private PetRepository petRepository;
    @Mock private VetRepository vetRepository;
    @Mock private OwnerRepository ownerRepository;
    @Mock private VisitRepository visitRepository;
    @Mock private SpecialtyRepository specialtyRepository;
    @Mock private PetTypeRepository petTypeRepository;

    private ClinicServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new ClinicServiceImpl(
            petRepository, vetRepository, ownerRepository,
            visitRepository, specialtyRepository, petTypeRepository
        );
    }

    @Test
    void shouldDelegateReadsAndDeletes() {
        when(petRepository.findAll()).thenReturn(List.of(new Pet()));
        assertEquals(1, service.findAllPets().size());
        Pet pet = new Pet();
        service.deletePet(pet);
        verify(petRepository).delete(pet);

        when(visitRepository.findAll()).thenReturn(List.of(new Visit()));
        assertEquals(1, service.findAllVisits().size());
        Visit visit = new Visit();
        service.deleteVisit(visit);
        verify(visitRepository).delete(visit);

        when(vetRepository.findAll()).thenReturn(List.of(new Vet()));
        assertEquals(1, service.findAllVets().size());
        assertEquals(1, service.findVets().size());
        Vet vet = new Vet();
        service.saveVet(vet);
        service.deleteVet(vet);
        verify(vetRepository).save(vet);
        verify(vetRepository).delete(vet);

        when(ownerRepository.findAll()).thenReturn(List.of(new Owner()));
        assertEquals(1, service.findAllOwners().size());
        Owner owner = new Owner();
        service.saveOwner(owner);
        service.deleteOwner(owner);
        verify(ownerRepository).save(owner);
        verify(ownerRepository).delete(owner);
        when(ownerRepository.findByLastName("Smith")).thenReturn(List.of(owner));
        assertEquals(1, service.findOwnerByLastName("Smith").size());

        when(petTypeRepository.findAll()).thenReturn(List.of(new PetType()));
        assertEquals(1, service.findAllPetTypes().size());
        PetType type = new PetType();
        service.savePetType(type);
        service.deletePetType(type);
        verify(petTypeRepository).save(type);
        verify(petTypeRepository).delete(type);

        when(specialtyRepository.findAll()).thenReturn(List.of(new Specialty()));
        assertEquals(1, service.findAllSpecialties().size());
        Specialty spec = new Specialty();
        service.saveSpecialty(spec);
        service.deleteSpecialty(spec);
        verify(specialtyRepository).save(spec);
        verify(specialtyRepository).delete(spec);

        when(petRepository.findPetTypes()).thenReturn(List.of(type));
        assertEquals(1, service.findPetTypes().size());

        when(visitRepository.findByPetId(3)).thenReturn(List.of(visit));
        assertEquals(1, service.findVisitsByPetId(3).size());
    }

    @Test
    void shouldHandleFindByIdSuccessAndNotFoundExceptions() {
        Owner owner = new Owner();
        when(ownerRepository.findById(1)).thenReturn(owner);
        assertEquals(owner, service.findOwnerById(1));

        when(ownerRepository.findById(99)).thenThrow(new ObjectRetrievalFailureException(Owner.class, 99));
        assertNull(service.findOwnerById(99));

        when(petRepository.findById(99)).thenThrow(new EmptyResultDataAccessException(1));
        assertNull(service.findPetById(99));

        when(visitRepository.findById(99)).thenThrow(new EmptyResultDataAccessException(1));
        assertNull(service.findVisitById(99));

        when(vetRepository.findById(99)).thenThrow(new EmptyResultDataAccessException(1));
        assertNull(service.findVetById(99));

        when(petTypeRepository.findById(99)).thenThrow(new EmptyResultDataAccessException(1));
        assertNull(service.findPetTypeById(99));

        when(specialtyRepository.findById(99)).thenThrow(new EmptyResultDataAccessException(1));
        assertNull(service.findSpecialtyById(99));

        when(specialtyRepository.findSpecialtiesByNameIn(Set.of("none"))).thenThrow(new EmptyResultDataAccessException(1));
        assertNull(service.findSpecialtiesByNameIn(Set.of("none")));
    }

    @Test
    void shouldSavePetSettingResolvedType() {
        PetType existingType = new PetType();
        existingType.setId(2);
        when(petTypeRepository.findById(2)).thenReturn(existingType);

        Pet pet = new Pet();
        PetType inputType = new PetType();
        inputType.setId(2);
        pet.setType(inputType);

        service.savePet(pet);

        assertNotNull(pet.getType());
        assertEquals(existingType, pet.getType());
        verify(petRepository).save(pet);

        Visit visit = new Visit();
        service.saveVisit(visit);
        verify(visitRepository).save(visit);
    }
}
