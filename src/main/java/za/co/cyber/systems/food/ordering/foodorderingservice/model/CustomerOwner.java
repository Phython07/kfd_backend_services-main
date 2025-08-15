package za.co.cyber.systems.food.ordering.foodorderingservice.model;

import lombok.*;
import org.springframework.data.annotation.Id;

@Getter
@Setter
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class CustomerOwner {
    @Id
    private String id;
    private String encodedStoreKey;
    private String email;





}
