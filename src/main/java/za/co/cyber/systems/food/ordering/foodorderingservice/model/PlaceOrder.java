package za.co.cyber.systems.food.ordering.foodorderingservice.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;


@Document(collection = "placeorder")
public class PlaceOrder {


    @Id
    private String id;
    private String orderNumber;
    private String orderNumberRef;
    private String orderStatus;
    private ArrayList<String> listOfOrders;
    private List<Order> listOfOrdersObj;
    private String shopId;
    private String userId;
    private String categoryId;
    private Date date;
    private Date checkdate;
    private String  errorMessage;

    private String latitude;
    private String longitude;
    private String deliveryAddress;

    private String collectOrDeliver;

//todo addd delivery fee and fee field
    private String deliveryFee;
    private boolean isDeliveryIncluded;
    private String serviceFee;

    private String itemsTotal;
    private String total;

    private String customerAccountNumber;
    private String partnerAccountNumber;

    private String paymentType;


    public PlaceOrder(String errorMessage) {
        this.errorMessage = errorMessage;
    }



    public PlaceOrder(String id, String orderStatusEnum, String orderNumber, ArrayList<String> listOfOrders, String shopId, String userId, String categoryId, String deliveryFee, String serviceFee, String itemsTotal, String total, String partnerAccountNumber, String customerAccountNumber, String paymentType) {
        this.orderNumber = orderNumber;
        this.listOfOrders = listOfOrders;
        this.orderStatus = orderStatusEnum;
        this.id = id;
        this.shopId = shopId;
        this.userId = userId;
        this.categoryId = categoryId;
        this.serviceFee = serviceFee;
        this.deliveryFee = deliveryFee;
        this.itemsTotal = itemsTotal;
        this.total = total;
        this.customerAccountNumber = customerAccountNumber;
        this.partnerAccountNumber = partnerAccountNumber;
        this.paymentType = paymentType;
     }

    public PlaceOrder(String orderStatusEnum, String orderNumber, ArrayList<String> listOfOrders, String shopId, String userId, String categoryId, String deliveryFee, String serviceFee, String itemsTotal, String total, String partnerAccountNumber, String customerAccountNumber, String paymentType) {
        this.orderNumber = orderNumber;
        this.listOfOrders = listOfOrders;
        this.orderStatus = orderStatusEnum;
        this.shopId = shopId;
        this.userId = userId;
        this.categoryId = categoryId;
        this.serviceFee = serviceFee;
        this.deliveryFee = deliveryFee;
        this.itemsTotal = itemsTotal;
        this.total = total;
        this.customerAccountNumber = customerAccountNumber;
        this.partnerAccountNumber = partnerAccountNumber;
        this.paymentType = paymentType;
    }

    public PlaceOrder(String orderNumber, String orderStatusEnum, ArrayList<String> listOfOrders, List<Order> listOfOrdersObj, String shopId, String userId, String categoryId, Date date, String errorMessage, String latitude, String longitude, String deliveryAddress, String collectOrDeliver, String deliveryFee, String serviceFee, String itemsTotal, String total, String partnerAccountNumber, String customerAccountNumber, String paymentType) {
        this.orderNumber = orderNumber;
        this.orderStatus = orderStatusEnum;
        this.listOfOrders = listOfOrders;
        this.listOfOrdersObj = listOfOrdersObj;
        this.shopId = shopId;
        this.userId = userId;
        this.categoryId = categoryId;
        this.date = date;
        this.errorMessage = errorMessage;
        this.latitude = latitude;
        this.longitude = longitude;
        this.deliveryAddress = deliveryAddress;
        this.collectOrDeliver = collectOrDeliver;
        this.serviceFee = serviceFee;
        this.deliveryFee = deliveryFee;
        this.itemsTotal = itemsTotal;
        this.total = total;
        this.customerAccountNumber = customerAccountNumber;
        this.partnerAccountNumber = partnerAccountNumber;
        this.paymentType = paymentType;
    }

    public PlaceOrder(){

    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getOrderNumber(){
        return orderNumber;
    }

    public void setOrderNumber(String orderNumber){
        this.orderNumber = orderNumber;
    }

    public List<String> getListOfOrders() {
        return listOfOrders;
    }

    public void setListOfOrders(ArrayList<String> listOfOrders) {
        this.listOfOrders = listOfOrders;
    }

    public String getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(String orderStatusEnum) {
        this.orderStatus = orderStatusEnum;
    }

    public String getShopId() {
        return shopId;
    }

    public void setShopId(String shopId) {
        this.shopId = shopId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(String categoryId) {
        this.categoryId = categoryId;
    }


    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public List<Order> getListOfOrdersObj() {
        return listOfOrdersObj;
    }

    public void setListOfOrdersObj(List<Order> listOfOrdersObj) {
        this.listOfOrdersObj = listOfOrdersObj;
    }

    public String getLatitude() {
        return latitude;
    }

    public void setLatitude(String latitude) {
        this.latitude = latitude;
    }

    public String getLongitude() {
        return longitude;
    }

    public void setLongitude(String longitude) {
        this.longitude = longitude;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public void setDeliveryAddress(String deliveryAddress) {
        this.deliveryAddress = deliveryAddress;
    }


    public String getCollectOrDeliver() {
        return collectOrDeliver;
    }

    public void setCollectOrDeliver(String collectOrDeliver) {
        this.collectOrDeliver = collectOrDeliver;
    }

    public String getOrderNumberRef() {
        return orderNumberRef;
    }

    public String getDeliveryFee() {
        return deliveryFee;
    }

    public void setDeliveryFee(String deliveryFee) {
        this.deliveryFee = deliveryFee;
    }

    public String getServiceFee() {
        return serviceFee;
    }

    public void setServiceFee(String serviceFee) {
        this.serviceFee = serviceFee;
    }

    public String getItemsTotal() {
        return itemsTotal;
    }

    public void setItemsTotal(String itemsTotal) {
        this.itemsTotal = itemsTotal;
    }

    public String getTotal() {
        return total;
    }

    public void setTotal(String total) {
        this.total = total;
    }

    public String getCustomerAccountNumber() {
        return customerAccountNumber;
    }

    public void setCustomerAccountNumber(String customerAccountNumber) {
        this.customerAccountNumber = customerAccountNumber;
    }

    public String getPartnerAccountNumber() {
        return partnerAccountNumber;
    }

    public void setPartnerAccountNumber(String partnerAccountNumber) {
        this.partnerAccountNumber = partnerAccountNumber;
    }

    public String getPaymentType() {
        return paymentType;
    }

    public void setPaymentType(String paymentType) {
        this.paymentType = paymentType;
    }

    public boolean isDeliveryIncluded() {
        return Boolean.getBoolean(collectOrDeliver);
    }

    public void setDeliveryIncluded(boolean deliveryIncluded) {
        isDeliveryIncluded = deliveryIncluded;
    }

    @Override
    public String toString() {
        return "PlaceOrder{" +
                "id='" + id + '\'' +
                ", orderNumber='" + orderNumber + '\'' +
                ", orderNumberRef='" + orderNumberRef + '\'' +
                ", orderStatus=" + orderStatus +
                ", listOfOrders=" + listOfOrders +
                ", listOfOrdersObj=" + listOfOrdersObj +
                ", shopId='" + shopId + '\'' +
                ", userId='" + userId + '\'' +
                ", categoryId='" + categoryId + '\'' +
                ", date='" + date + '\'' +
                ", errorMessage='" + errorMessage + '\'' +
                ", latitude='" + latitude + '\'' +
                ", longitude='" + longitude + '\'' +
                ", deliveryAddress='" + deliveryAddress + '\'' +
                ", collectOrDeliver='" + collectOrDeliver + '\'' +
                ", deliveryFee='" + deliveryFee + '\'' +
                ", serviceFee='" + serviceFee + '\'' +
                ", itemsTotal='" + itemsTotal + '\'' +
                ", total='" + total + '\'' +
                ", customerAccountNumber='" + customerAccountNumber + '\'' +
                ", partnerAccountNumber='" + partnerAccountNumber + '\'' +
                '}';
    }

    public Date getCheckdate() {
        return checkdate;
    }

    public void setCheckdate(Date checkdate) {
        this.checkdate = checkdate;
    }

    public void setOrderNumberRef(String orderNumberRef) {
        this.orderNumberRef = orderNumberRef;
    }

}
