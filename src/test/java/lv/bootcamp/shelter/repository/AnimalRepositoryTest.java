package lv.bootcamp.shelter.repository;

import lv.bootcamp.shelter.dto.AnimalResponse;
import lv.bootcamp.shelter.model.Animal;
import lv.bootcamp.shelter.model.AnimalStatus;
import lv.bootcamp.shelter.model.AnimalType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Task: Repository tests with @DataJpaTest.
 *
 * Use entityManager.persist() + entityManager.flush() to set up test data.
 * Each test rolls back automatically — no cleanup needed.
 */
@DataJpaTest
class AnimalRepositoryTest {

    @Autowired
    private AnimalRepository animalRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void save_shouldPersistAnimalAndGenerateId() {
        Animal animal = new Animal(null, "Bob", AnimalType.DOG, "None", 12, "Funny", AnimalStatus.AVAILABLE);
        Animal savedAnimal = animalRepository.save(animal);
        assertNotNull(savedAnimal.getId());
    }

    @Test
    void findByStatus_shouldReturnOnlyMatchingAnimals() {
        Animal animal1 = new Animal(null, "Bob", AnimalType.DOG, "None", 12, "Funny", AnimalStatus.AVAILABLE);
        Animal animal2 = new Animal(null, "Bobita", AnimalType.DOG, "None", 12, "Funny", AnimalStatus.AVAILABLE);
        Animal animal3 = new Animal(null, "Bobita2", AnimalType.DOG, "None", 12, "Funny", AnimalStatus.ADOPTED);

        entityManager.persist(animal1);
        entityManager.persist(animal2);
        entityManager.persist(animal3);

        entityManager.flush();

        List<Animal> availableAnimals = animalRepository.findByStatus(AnimalStatus.AVAILABLE);
        assertEquals(2, availableAnimals.size());
    }

    @Test
    void findByType_shouldReturnAnimalsOfGivenType() {
        Animal animal1 = new Animal(null,"Bob", AnimalType.DOG, "None", 12, "Funny", AnimalStatus.AVAILABLE);
        Animal animal2 = new Animal(null,"Bobita", AnimalType.CAT, "None", 12, "Funny", AnimalStatus.AVAILABLE);

        entityManager.persist(animal1);
        entityManager.persist(animal2);

        entityManager.flush();

        List<Animal> foundAnimals = animalRepository.findByType(AnimalType.DOG);

        assertEquals(1, foundAnimals.size());
    }

    @Test
    void findByNameContainingIgnoreCase_shouldMatchPartialName() {
        Animal animal1 = new Animal(null,"Rex", AnimalType.DOG, "None", 12, "Funny", AnimalStatus.AVAILABLE);
        Animal animal2 = new Animal(null,"Rexy Jr", AnimalType.CAT, "None", 12, "Funny", AnimalStatus.AVAILABLE);
        Animal animal3 = new Animal(null,"Mia", AnimalType.CAT, "None", 12, "Funny", AnimalStatus.AVAILABLE);

        entityManager.persist(animal1);
        entityManager.persist(animal2);
        entityManager.persist(animal3);

        entityManager.flush();

        List<Animal> foundAnimals = animalRepository.findByNameContainingIgnoreCase("rex");

        assertEquals(2, foundAnimals.size());
    }
}
