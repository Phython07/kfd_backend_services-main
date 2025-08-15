package za.co.cyber.systems.food.ordering.foodorderingservice.model;

import org.springframework.data.annotation.Id;

public class ShopMenuCategory {
    @Id
    private String id;
    private String name;
    private String description;
    private String isActive;
    private String shopName;


    public ShopMenuCategory(String name, String description, String isActive,String shopName) {
        this.name = name;
        this.description = description;
        this.isActive = isActive;
        this.shopName = shopName;
    }

    public ShopMenuCategory(){}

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

    public void setIsActive(String isActive) {
        this.isActive = isActive;
    }

    public String getShopName() {
        return shopName;
    }

    public void setShopName(String shopName) {
        this.shopName = shopName;
    }
}
