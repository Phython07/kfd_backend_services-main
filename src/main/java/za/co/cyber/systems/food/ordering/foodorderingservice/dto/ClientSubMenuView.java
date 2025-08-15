package za.co.cyber.systems.food.ordering.foodorderingservice.dto;

import java.io.Serializable;

public class ClientSubMenuView implements Serializable {
    //SubMenu fields
    private String subMenuId;
    private String subMenuName;
    private String subMenuDescription;
    private boolean subActive;
    private double price;

    public ClientSubMenuView(String subMenuId, String subMenuName, String subMenuDescription, boolean subActive, double price) {
        this.subMenuId = subMenuId;
        this.subMenuName = subMenuName;
        this.subMenuDescription = subMenuDescription;
        this.subActive = subActive;
        this.price = price;
    }


    public String getSubMenuId() {
        return subMenuId;
    }

    public void setSubMenuId(String subMenuId) {
        this.subMenuId = subMenuId;
    }

    public String getSubMenuName() {
        return subMenuName;
    }

    public void setSubMenuName(String subMenuName) {
        this.subMenuName = subMenuName;
    }

    public String getSubMenuDescription() {
        return subMenuDescription;
    }

    public void setSubMenuDescription(String subMenuDescription) {
        this.subMenuDescription = subMenuDescription;
    }

    public boolean isSubActive() {
        return subActive;
    }

    public void setSubActive(boolean subActive) {
        this.subActive = subActive;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    @Override
    public String toString() {
        return "{" +
                "subMenuId:" + subMenuId  +
                ", subMenuName:" + subMenuName  +
                ", subMenuDescription:" + subMenuDescription +
                ", subActive:" + subActive +
                ", price:" + price +
                '}';
    }
}
