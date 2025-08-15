package za.co.cyber.systems.food.ordering.foodorderingservice.model;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import org.bson.types.Binary;
import org.springframework.data.annotation.Id;

public class MenuCategory {
    @Id
    private String id;
    private String name;
    private String description;
    private String isActive;
    @JsonDeserialize
    private Binary image;


   public MenuCategory() {}

    public MenuCategory(String name, String description, String isActive, Binary image ) {
        this.name = name;
        this.description = description;
        this.isActive = isActive;
        this.image = image;

    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getIsActive() {
        return isActive;
    }

    public void setIsActive(String active) {
        isActive = active;
    }

    public Binary getImage() {
        return image;
    }

    public void setImage(Binary image) {
        this.image = image;
    }


    @Override
    public String toString() {
        return "Menu{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", isActive=" + isActive +
                 ", image=" + image +
                '}';
    }


}
