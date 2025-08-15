package za.co.cyber.systems.food.ordering.foodorderingservice.dto;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import lombok.*;
import org.bson.types.Binary;

@Builder
@ToString
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class OrderStatusDetailsDto {
 private String id;
 private String orderDate;
 private String orderNumber;
 private String orderStatus;
 private String orderDescription;
 private String storeName;
 private String categoryName;

 private String orderMessage;

 @JsonDeserialize
 private Binary shopImage;

}
