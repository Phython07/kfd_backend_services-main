package za.co.cyber.systems.food.ordering.foodorderingservice.dto;

import lombok.*;

@Getter
@Setter
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class UnVerifiedProfileDto {
    private String id;
    private String firstname;
    private String lastname;
    private String email;
    private String phone;
    private String dateCreated;
    private boolean isActive;
    private String verificationCode;
    private String accountId;

}



