package za.co.cyber.systems.food.ordering.foodorderingservice.model;

import lombok.*;
import org.springframework.data.annotation.Id;

@Builder
@ToString
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class OrderStatusDetails {
 @Id
 private String id;
 private String userId;
 private String shopId;
 private String categoryId;
 private String orderPrice;

 private String orderDate;
 private String orderNumber;
 private String orderStatus;
 private String orderDescription;
 private String storeName;
}
