package za.co.cyber.systems.food.ordering.foodorderingservice.dto;

import org.springframework.data.annotation.Id;

import java.io.Serializable;
import java.util.List;

public class ClientMenuView implements Serializable {
    //Menu fields

    private String menuId;
    private String menuName;
    private String menuDescription;
    private String active;

    private List<ClientSubMenuView> clientSubMenuViews;

    public ClientMenuView(){}


    public ClientMenuView(String menuId,String menuName, String menuDescription, String active) {
        this.menuId = menuId;
        this.menuName = menuName;
        this.menuDescription = menuDescription;
        this.active = active;
    }

    public ClientMenuView(String menuId,String menuName, String menuDescription, String active,List<ClientSubMenuView> clientSubMenuViews) {
        this.menuId = menuId;
        this.menuName = menuName;
        this.menuDescription = menuDescription;
        this.active = active;
        this.clientSubMenuViews = clientSubMenuViews;
    }

    public String getMenuId() {
        return menuId;
    }

    public void setMenuId(String menuId) {
        this.menuId = menuId;
    }

    public String getMenuName() {
        return menuName;
    }

    public void setMenuName(String menuName) {
        this.menuName = menuName;
    }

    public String getMenuDescription() {
        return menuDescription;
    }

    public void setMenuDescription(String menuDescription) {
        this.menuDescription = menuDescription;
    }

    public String getActive() {
        return active;
    }

    public void setActive(String active) {
        this.active = active;
    }

    public List<ClientSubMenuView> getClientSubMenuViews() {
        return clientSubMenuViews;
    }

    public void setClientSubMenuViews(List<ClientSubMenuView> clientSubMenuViews) {
        this.clientSubMenuViews = clientSubMenuViews;
    }



    @Override
    public String toString() {
        return "{" +
                "menuId:" + menuId  +
                ", menuName:" + menuName  +
                ", menuDescription:" + menuDescription +
                ", active:" + active +
                ", ClientSubMenuViews:" + clientSubMenuViews.toString() +
                '}';
    }
}
