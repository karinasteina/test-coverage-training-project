package lv.bootcamp.shelter.service;

import lv.bootcamp.shelter.audit.AuditLogger;
import lv.bootcamp.shelter.audit.RejectionReason;
import lv.bootcamp.shelter.client.NotificationClient;
import lv.bootcamp.shelter.model.*;
import lv.bootcamp.shelter.repository.AdopterRepository;
import lv.bootcamp.shelter.repository.AnimalRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Write tests for AdoptionEligibilityService.
 * The class and mocks are set up — the rest is yours.
 */
@ExtendWith(MockitoExtension.class)
class AdoptionEligibilityServiceTest {

    @Mock
    private AdopterRepository adopterRepository;

    @Mock
    private AnimalRepository animalRepository;

    @Mock
    private NotificationClient notificationClient;

    @Mock
    private AuditLogger auditLogger;

    @InjectMocks
    private AdoptionEligibilityService service;

    Animal animal = new Animal(1L, "Rex", AnimalType.DOG, "Labrador", 2, "Funny", AnimalStatus.ADOPTED);
    Animal animal2 = new Animal(1L, "Rex", AnimalType.DOG, "Labrador", 2, "Funny", AnimalStatus.AVAILABLE);
    Animal animal3 = new Animal(1L, "Rabbit", AnimalType.RABBIT, "Gray", 2, "Funny", AnimalStatus.AVAILABLE);
    Animal animal4 = new Animal(1L, "Dog", AnimalType.DOG, "Gray", 8, "Funny", AnimalStatus.AVAILABLE);

    Adopter adopter = new Adopter(1L, "Bob", "test", 12, 0, 0, true, false);
    Adopter adopter2 = new Adopter(1L, "Bob", "test", 19, 3, 3, false, false);
    Adopter adopter3 = new Adopter(1L, "Bob", "test", 19, 3, 3, true, false);
    Adopter adopter4 = new Adopter(1L, "Bob", "test", 19, 0, 0, true, true);
    Adopter adopter5 = new Adopter(1L, "Bob", "test", 30, 0, 4, true, false);
    @Test
    void adoptionRejectedWhenAdopterNotFound(){
        when(adopterRepository.findById(900L)).thenReturn(Optional.empty());

        AdoptionResult result = service.evaluateAdoption(900L, 1L);
        assertEquals(RejectionReasons.ADOPTER_NOT_FOUND, result.reason());
    }

    @Test
    void adoptionRejectedWhenAnimalNotFound(){
        when(adopterRepository.findById(1L)).thenReturn(Optional.of(new Adopter()));
        when(animalRepository.findById(900L)).thenReturn(Optional.empty());

        AdoptionResult result = service.evaluateAdoption(1L, 900L);
        assertEquals(RejectionReasons.ANIMAL_NOT_FOUND, result.reason());
    }

    @Test
    void adoptionRejectedIfAnimalIsAdopted(){
       when(adopterRepository.findById(1L)).thenReturn(Optional.of(new Adopter()));
       when(animalRepository.findById(1L)).thenReturn(Optional.of(animal));

       AdoptionResult result = service.evaluateAdoption(1L, 1L);
       assertEquals(RejectionReasons.ANIMAL_NOT_AVAILABLE, result.reason());

    }

    @Test
    void adoptionRejectedIfAdopterIsUnderage(){
        when(adopterRepository.findById(1L)).thenReturn(Optional.of(adopter));
        when(animalRepository.findById(1L)).thenReturn(Optional.of(animal2));

        AdoptionResult result = service.evaluateAdoption(1L, 1L);
        assertEquals(RejectionReasons.UNDERAGE, result.reason());
    }

    @Test
    void adoptionRejectedIfAdoptersPropertyIsSmall(){
        when(adopterRepository.findById(1L)).thenReturn(Optional.of(adopter2));
        when(animalRepository.findById(1L)).thenReturn(Optional.of(animal2));

        AdoptionResult result = service.evaluateAdoption(1L, 1L);
        assertEquals(RejectionReasons.PET_LIMIT_REACHED, result.reason());
    }

    @Test
    void adoptionApprovedIfAdopterHas3PetsButBigProperty(){
        when(adopterRepository.findById(1L)).thenReturn(Optional.of(adopter3));
        when(animalRepository.findById(1L)).thenReturn(Optional.of(animal2));

        AdoptionResult result = service.evaluateAdoption(1L, 1L);
        assertTrue(result.approved());
    }

    @Test
    void adoptionRejectedForExoticAnimalWithoutPermit(){
        when(adopterRepository.findById(1L)).thenReturn(Optional.of(adopter3));
        when(animalRepository.findById(1L)).thenReturn(Optional.of(animal3));

        AdoptionResult result = service.evaluateAdoption(1L, 1L);
        assertEquals(RejectionReasons.EXOTIC_PERMIT_REQUIRED, result.reason());
    }

    @Test
    void adoptionApprovedForExoticAnimalWithPermit(){
        when(adopterRepository.findById(1L)).thenReturn(Optional.of(adopter4));
        when(animalRepository.findById(1L)).thenReturn(Optional.of(animal3));

        AdoptionResult result = service.evaluateAdoption(1L, 1L);
        assertTrue(result.approved());
    }

    // not really sure if this one is meaningful
    @Test
    void adoptionScoreForBestAdopterCandidate(){
        when(adopterRepository.findById(1L)).thenReturn(Optional.of(adopter5));
        when(animalRepository.findById(1L)).thenReturn(Optional.of(animal4));

        AdoptionResult result = service.evaluateAdoption(1L, 1L);
        assertEquals(50, result.priorityScore());
    }

    // I did not manage to write tests for these due to time limit, but I think it would be useful to
    // also check if these were called
    // auditLogger.logApproval(adopterId, animalId, score);
    // notificationClient.sendApprovalNotification(adopter.getEmail(), animal.getName());
    // and also check if the adoption request was rejected that these were not triggerred at all


}
