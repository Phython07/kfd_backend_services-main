package za.co.cyber.systems.food.ordering.foodorderingservice.dto;

import lombok.*;

@Builder
@ToString
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class ShopSignupResponse {

    private String shopName;
    private String verificationCode;
    private String message;
}
