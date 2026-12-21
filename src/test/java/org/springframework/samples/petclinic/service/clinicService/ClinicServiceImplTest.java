package org.springframework.samples.petclinic.service.clinicService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.samples.petclinic.model.*;
import org.springframework.samples.petclinic.repository.*;
import org.springframework.samples.petclinic.service.ClinicServiceImpl;

import java.util.Collection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClinicServiceImplTest {

    @Mock private PetRepository petRepository;
    @Mock private VetRepository vetRepository;
    @Mock private OwnerRepository ownerRepository;
    @Mock private VisitRepository visitRepository;
    @Mock private SpecialtyRepository specialtyRepository;
    @Mock private PetTypeRepository petTypeRepository;

    @InjectMocks private ClinicServiceImpl clinicService;

    @Test
    void shouldFindOwnerById() {
        Owner owner = new Owner();
        owner.setId(1);
        when(ownerRepository.findById(1)).thenReturn(owner);

        Owner result = clinicService.findOwnerById(1);

        assertNotNull(result);
        assertEquals(1, result.getId());
        verify(ownerRepository).findById(1);
    }

    @Test
    void shouldFindAllOwners() {
        when(ownerRepository.findAll()).thenReturn(List.of(new Owner(), new Owner()));

        Collection<Owner> result = clinicService.findAllOwners();

        assertEquals(2, result.size());
        verify(ownerRepository).findAll();
    }

    @Test
    void shouldSaveOwner() {
        Owner owner = new Owner();
        clinicService.saveOwner(owner);
        verify(ownerRepository).save(owner);
    }

    @Test
    void shouldFindPetById() {
        Pet pet = new Pet();
        pet.setId(7);
        when(petRepository.findById(7)).thenReturn(pet);

        Pet result = clinicService.findPetById(7);

        assertNotNull(result);
        assertEquals(7, result.getId());
    }

    @Test
    void shouldFindAllVets() {
        when(vetRepository.findAll()).thenReturn(List.of(new Vet()));
        assertEquals(1, clinicService.findAllVets().size());
    }

    @Test
    void shouldSaveAndDeleteVisit() {
        Visit visit = new Visit();
        clinicService.saveVisit(visit);
        verify(visitRepository).save(visit);

        clinicService.deleteVisit(visit);
        verify(visitRepository).delete(visit);
    }

    @Test
    void shouldFindPetTypesAndSpecialties() {
        PetType petType = new PetType();
        petType.setId(1);
        petType.setName("Dog");

        Specialty specialty = new Specialty();
        specialty.setId(1);
        specialty.setName("Surgery");

        lenient().when(petTypeRepository.findAll()).thenReturn(List.of(petType));
        lenient().when(specialtyRepository.findAll()).thenReturn(List.of(specialty));

        assertNotNull(clinicService.findPetTypes());
        assertNotNull(clinicService.findAllSpecialties());
    }
}
