package za.co.cyber.systems.food.ordering.foodorderingservice.dto;

import lombok.*;
import org.springframework.data.annotation.Id;
import za.co.cyber.systems.food.ordering.foodorderingservice.model.Order;

import java.util.ArrayList;
import java.util.List;
@Builder
@ToString
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class PlaceOrderDto {



    private String id;
    private String orderNumber;
    private String orderNumberRef;
    private String orderStatus;
    private ArrayList<String> listOfOrders;
    private List<Order> listOfOrdersObj;
    private String shopId;
    private String userId;
    private String categoryId;
    private String date;
    private String checkdate;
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


    
}
