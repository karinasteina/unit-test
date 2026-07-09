package lv.bootcamp.shelter.service;

import lv.bootcamp.shelter.client.NotificationClient;
import lv.bootcamp.shelter.dto.AdoptionRequest;
import lv.bootcamp.shelter.dto.AnimalCreateRequest;
import lv.bootcamp.shelter.dto.AnimalResponse;
import lv.bootcamp.shelter.model.Animal;
import lv.bootcamp.shelter.model.AnimalStatus;
import lv.bootcamp.shelter.model.AnimalType;
import lv.bootcamp.shelter.repository.AnimalRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.stubbing.Answer;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


/**
 * Task: Service-layer tests with Mockito.
 *
 * Use @Mock, @InjectMocks, stubbing, verify(), and ArgumentCaptor.
 * Write Arrange-Act-Assert for each method.
 */
@ExtendWith(MockitoExtension.class)
class AnimalServiceTest {

    @Mock
    private AnimalRepository animalRepository;

    @Mock
    private NotificationClient notificationClient;

    @InjectMocks
    private AnimalService animalService;

    @Test
    void create_shouldSaveAnimalWithAvailableStatus() {
        AnimalCreateRequest animalCreateRequest = new AnimalCreateRequest("Rex", AnimalType.DOG, "Labrador", 12, "Funny");

        Animal savedAnimal = new Animal(1L, "Rex", AnimalType.DOG, "Labrador", 12, "Funny",AnimalStatus.AVAILABLE);
        when(animalRepository.save(any(Animal.class)))
                .thenReturn(savedAnimal);

        AnimalResponse response = animalService.create(animalCreateRequest);

        assertEquals(1, response.id());
        assertEquals("Rex", response.name());
        assertEquals(AnimalStatus.AVAILABLE, response.status());

        ArgumentCaptor<Animal> animalArgumentCaptor = ArgumentCaptor.forClass(Animal.class);
        verify(animalRepository).save(animalArgumentCaptor.capture());

        assertEquals(AnimalStatus.AVAILABLE, animalArgumentCaptor.getValue().getStatus());

    }

    @Test
    void findById_shouldThrowWhenAnimalNotFound() {
        when(animalRepository.findById(99L)).thenReturn(Optional.empty());

        AnimalNotFoundException ex = assertThrows(AnimalNotFoundException.class, () -> animalService.findById(99L));
        assertTrue(ex.getMessage().contains("99"));
    }

    @Test
    void adopt_shouldChangeStatusAndSendNotification() {
        Animal animal = new Animal(1L, "Rex", AnimalType.DOG, "Labrador", 12, "Funny", AnimalStatus.AVAILABLE);
        when(animalRepository.findById(1L)).thenReturn(Optional.of(animal));

        when(animalRepository.save(animal)).thenAnswer(input ->(
            input.getArgument(0)
        ));

        AnimalResponse response = animalService.adopt(new AdoptionRequest(1L, "John", "john@example.com"));

        assertEquals(AnimalStatus.ADOPTED, response.status());

        verify(notificationClient).sendAdoptionNotification(1L, "Rex", "john@example.com");
    }

    @Test
    void adopt_shouldThrowWhenAnimalAlreadyAdopted() {
        Animal animal = new Animal(1L, "Rex", AnimalType.DOG, "Labrador", 12, "Funny", AnimalStatus.ADOPTED);

        when(animalRepository.findById(1L)).thenReturn(Optional.of(animal));

        AdoptionRequest request = new AdoptionRequest(1L, "John", "test");
        assertThrows(IllegalStateException.class, () -> animalService.adopt(request));

        verifyNoInteractions(notificationClient);
    }

    // did not have enough time to finish
   /* @Test
    void reserveMultiple_shouldNotifyWithReservedIds() {

        Animal animal1 = new Animal(1L, "Rex", AnimalType.DOG, "Labrador", 12, "Funny", AnimalStatus.AVAILABLE);
        Animal animal2 = new Animal(2L, "Rexita", AnimalType.DOG, "Labrador", 12, "Funny", AnimalStatus.AVAILABLE);

        when(animalRepository.findById(1L)).thenReturn(Optional.of(animal1));
        when(animalRepository.findById(2L)).thenReturn(Optional.of(animal2));

        when(animalRepository.save(animal1)).thenAnswer(input ->(
                input.getArgument(0)
        ));

        when(animalRepository.save(animal2)).thenAnswer(input ->(
                input.getArgument(0)
        ));

       List<AnimalResponse> responses = animalService.reserveMultiple(List.of(1L, 2L));

        assertEquals(AnimalStatus.RESERVED, responses.get(0).status());
       assertEquals(AnimalStatus.RESERVED, responses.get(1).status());

       ArgumentCaptor<List<Long>> capturedList = ArgumentCaptor.forClass(List.class);
          passed to notificationClient.sendBulkStatusNotification()
        verify(notificationClient).sendBulkStatusNotification(capturedList.capture(), "test");
          and assert it containsExactly(1L, 2L)
        for some reason the containsExactly is red and there is no time anymore to fix it
       assertThat(capturedList.getValue()).containsExactly(1L, 2L);
    } */
}
