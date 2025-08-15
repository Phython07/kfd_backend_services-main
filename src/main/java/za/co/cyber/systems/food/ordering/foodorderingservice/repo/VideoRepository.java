package za.co.cyber.systems.food.ordering.foodorderingservice.repo;

import org.springframework.data.mongodb.repository.MongoRepository;
import za.co.cyber.systems.food.ordering.foodorderingservice.model.Photo;
import za.co.cyber.systems.food.ordering.foodorderingservice.model.Video;

public interface VideoRepository extends MongoRepository<Video,String> {
}
