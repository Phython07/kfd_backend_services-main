package za.co.cyber.systems.food.ordering.foodorderingservice.model;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import org.bson.types.Binary;
import org.springframework.data.annotation.Id;

public class MenuItem {
    @Id
    private String id;
    private String name;
    private String description;
    private String isActive;
    private String price;
    private String shopId;
    private String shopName;
    private String categoryId;

    @JsonDeserialize
    private Binary image;

    public MenuItem() {}

    public MenuItem(String name, String description, String isActive, Binary image, String price) {
        this.name = name;
        this.description = description;
        this.isActive = isActive;
        this.image = image;
        this.price = price;

    }

    public String getPrice() {
        return price;
    }

    public void setPrice(String price) {
        this.price = price;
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

    public String getShopId() {
        return shopId;
    }

    public void setShopId(String shopId) {
        this.shopId = shopId;
    }

    public String getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(String categoryId) {
        this.categoryId = categoryId;
    }

    public String getShopName() {
        return shopName;
    }

    public void setShopName(String shopName) {
        this.shopName = shopName;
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