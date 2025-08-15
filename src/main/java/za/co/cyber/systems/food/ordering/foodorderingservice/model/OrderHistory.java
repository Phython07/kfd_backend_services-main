package za.co.cyber.systems.food.ordering.foodorderingservice.model;

import lombok.*;
import org.springframework.data.annotation.Id;

import java.util.Date;

@Getter
@Setter
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class OrderHistory {

    @Id
    private String id;
    private Date date;
    private Date checkdate;
    private String userId;
    private String orderStatus;
    private String  errorMessage;
    private PlaceOrder placeOrder;
}
