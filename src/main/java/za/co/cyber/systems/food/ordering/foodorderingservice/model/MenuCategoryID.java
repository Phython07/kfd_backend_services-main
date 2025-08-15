package za.co.cyber.systems.food.ordering.foodorderingservice.model;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import org.bson.types.Binary;
import org.springframework.data.annotation.Id;

import java.io.Serializable;

public class MenuCategoryID implements Serializable {

    private String id;

   public MenuCategoryID() {}

    public MenuCategoryID(String id, String description, String isActive, Binary image, String shopId) {
        this.id = id;


    }
    public MenuCategoryID(String id) {
        this.id = id;


    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }


    @Override
    public String toString() {
        return "Menu{" +
                "id='" + id + '\'' +
                '}';
    }


}
