package za.co.cyber.systems.food.ordering.foodorderingservice.dto;

import lombok.*;
import org.springframework.data.annotation.Id;

@Builder
@ToString
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class OrderDto {

    private String id;
    private String quantity;
    private String price;
    private String menuItemId;
    private String menuCategoryId;
    private String menuCategoryName;
    private String menuItemName;
    private String menuItemDescription;



}
