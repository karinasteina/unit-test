package lv.bootcamp.shelter;

import lv.bootcamp.shelter.client.NotificationClient;
import lv.bootcamp.shelter.dto.AdoptionRequest;
import lv.bootcamp.shelter.dto.AnimalCreateRequest;
import lv.bootcamp.shelter.dto.AnimalResponse;
import lv.bootcamp.shelter.model.AnimalStatus;
import lv.bootcamp.shelter.model.AnimalType;
import lv.bootcamp.shelter.service.AnimalService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

/**
 * Task: Integration test with @SpringBootTest.
 *
 * The full application context loads — use @MockitoBean only for the external
 * NotificationClient. Everything else (service, repository, JPA) is real.
 * @Transactional rolls back after each test.
 */
@SpringBootTest
@Transactional
class AdoptionIntegrationTest {

    @Autowired
    private AnimalService animalService;

    @MockitoBean
    private NotificationClient notificationClient;

    // did not have enough time for this
   /* @Test
    void adoptionFlow_shouldPersistStatusAndNotifyExternalSystem() {
        // TODO:

        AnimalCreateRequest createRequest = new AnimalCreateRequest(
                "Bob", AnimalType.DOG, "test", 12, "test"
        );
        // 2. Adopt it via animalService.adopt() with an email address
        AnimalResponse response = animalService.create(createRequest);
        animalService.adopt(response,);
        // 3. Assert the returned response has status ADOPTED
        // 4. Verify notificationClient.sendAdoptionNotification() was called
        //    with the correct animalId, name, and email
        // 5. Re-fetch the animal via animalService.findById() and assert it is still ADOPTED
    } (/
} */
}

