package za.co.cyber.systems.food.ordering.foodorderingservice.dto;

import lombok.*;

@Builder
@ToString
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class CustomerSignupResponse {

    private String name;
    private String verificationCode;
    private String message;
}
