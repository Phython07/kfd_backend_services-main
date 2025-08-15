package za.co.cyber.systems.food.ordering.foodorderingservice.service;

import org.bson.BsonBinarySubType;
import org.bson.types.Binary;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import za.co.cyber.systems.food.ordering.foodorderingservice.model.Photo;
import za.co.cyber.systems.food.ordering.foodorderingservice.repo.PhotoRepository;

import java.io.IOException;

@Service
public class PhotoService {

    @Autowired
    private PhotoRepository photoRepository;

    public String addPhoto(String title, MultipartFile image){
        Photo photo = new Photo(title);
        try {
            photo.setImage(new Binary(BsonBinarySubType.BINARY, image.getBytes()));
            photo = photoRepository.insert(photo);
            return photo.getId();
        } catch (Exception e) {
            e.printStackTrace();
            return "Failed to add Photo!";
        }
    }

    public Photo getPhoto(String id){
        return photoRepository.findById(id).get();
    }


}
