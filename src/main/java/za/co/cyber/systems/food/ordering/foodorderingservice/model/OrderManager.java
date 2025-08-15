package za.co.cyber.systems.food.ordering.foodorderingservice.model;

import org.springframework.data.annotation.Id;

import java.math.BigDecimal;

public class OrderManager {
    @Id
    private String id;

    private String shopId;
    private int currentCounter;
    private String currentDate;
    private BigDecimal currentBalance;

    public OrderManager(){}

    public OrderManager(String id, String shopId, int currentCounter, String currentDate, BigDecimal currentBalance) {
        this.id = id;
        this.shopId = shopId;
        this.currentCounter = currentCounter;
        this.currentDate = currentDate;
        this.currentBalance = currentBalance;
    }

    public OrderManager(String shopId, int currentCounter, String currentDate, BigDecimal currentBalance) {
        this.shopId = shopId;
        this.currentCounter = currentCounter;
        this.currentDate = currentDate;
        this.currentBalance = currentBalance;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getShopId() {
        return shopId;
    }

    public void setShopId(String shopId) {
        this.shopId = shopId;
    }

    public int getCurrentCounter() {
        return currentCounter;
    }

    public void setCurrentCounter(int currentCounter) {
        this.currentCounter = currentCounter;
    }

    public String getCurrentDate() {
        return currentDate;
    }

    public void setCurrentDate(String currentDate) {
        this.currentDate = currentDate;
    }

    public BigDecimal getCurrentBalance() {
        return currentBalance;
    }

    public void setCurrentBalance(BigDecimal currentBalance) {
        this.currentBalance = currentBalance;
    }

    @Override
    public String toString() {
        return "OrderManage{" +
                "id='" + id + '\'' +
                ", shopId='" + shopId + '\'' +
                ", currentCounter=" + currentCounter +
                ", currentDate='" + currentDate + '\'' +
                ", currentBalance=" + currentBalance +
                '}';
    }
}
