package za.co.cyber.systems.food.ordering.foodorderingservice.model;

import org.springframework.data.annotation.Id;


public class Order {
    @Id
    private String id;
    private String quantity;
    private String price;
    private String menuItemId;
    private String menuCategoryName;
    private String menuCategoryId;
    private String menuItemName;
    private String menuItemDescription;


    public Order(){}

    public Order(String quantity, String price, String menuItemId, String menuCategoryName, String menuItemName, String menuItemDescription,String menuCategoryId) {
        this.quantity = quantity;
        this.price = price;
        this.menuItemId = menuItemId;
        this.menuCategoryName = menuCategoryName;
        this.menuItemName = menuItemName;
        this.menuItemDescription = menuItemDescription;
        this.menuCategoryId = menuCategoryId;
    }

    public String getMenuCategoryName() {
        return menuCategoryName;
    }

    public void setMenuCategoryName(String menuCategoryName) {
        this.menuCategoryName = menuCategoryName;
    }

    public String getMenuItemName() {
        return menuItemName;
    }

    public void setMenuItemName(String menuItemName) {
        this.menuItemName = menuItemName;
    }

    public String getMenuItemDescription() {
        return menuItemDescription;
    }

    public void setMenuItemDescription(String menuItemDescription) {
        this.menuItemDescription = menuItemDescription;
    }

    public String getId() {
        return id;
    }


    public String getQuantity() {
        return quantity;
    }

    public String getPrice() {
        return price;
    }


    public void setId(String id) {
        this.id = id;
    }

    public void setQuantity(String quantity) {
        this.quantity = quantity;
    }

    public void setPrice(String price) {
        this.price = price;
    }

    public String getMenuItemId() {
        return menuItemId;
    }

    public void setMenuItemId(String menuItemId) {
        this.menuItemId = menuItemId;
    }

    public String getMenuCategoryId() {
        return menuCategoryId;
    }

    public void setMenuCategoryId(String menuCategoryId) {
        this.menuCategoryId = menuCategoryId;
    }
}
