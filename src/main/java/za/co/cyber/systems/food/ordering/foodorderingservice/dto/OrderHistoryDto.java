package za.co.cyber.systems.food.ordering.foodorderingservice.dto;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import lombok.*;
import org.bson.types.Binary;
import za.co.cyber.systems.food.ordering.foodorderingservice.model.PlaceOrder;

@Builder
@ToString
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class OrderHistoryDto {
 private String id;
 private String orderDate;
 private String storeName;
 private String menuCategoryNames;
 private String menuDescriptions;
 private String menuNames;
 private String userId;
 private String totalMenuPrice;
 private PlaceOrder placeOrder;
 @JsonDeserialize
 private Binary image;

}
