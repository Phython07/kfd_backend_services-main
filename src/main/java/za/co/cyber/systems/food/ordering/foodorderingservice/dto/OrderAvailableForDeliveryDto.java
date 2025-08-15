package za.co.cyber.systems.food.ordering.foodorderingservice.dto;

import lombok.*;

@Builder
@ToString
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class OrderAvailableForDeliveryDto {
    private String id;
    private String orderNumber;
    private String shopLatitude;
    private String shopLongitude;
    private String shopDistance;
    private String shopAddress;

    private String deliveryLatitude;
    private String deliveryLongitude;
    private String deliveryDistance;
    private String deliveryAddress;

    private String errorMessage;

    private String deliveryRecipient;//the person who ordered (app user)
    private String deliverySender;//the shop dealing with the  order (partner user)
    private String deliveryFee;
}
