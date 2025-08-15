package za.co.cyber.systems.food.ordering.foodorderingservice.repo;

import org.springframework.data.mongodb.repository.MongoRepository;
import za.co.cyber.systems.food.ordering.foodorderingservice.model.Photo;

public interface PhotoRepository extends MongoRepository<Photo,String> {
}
