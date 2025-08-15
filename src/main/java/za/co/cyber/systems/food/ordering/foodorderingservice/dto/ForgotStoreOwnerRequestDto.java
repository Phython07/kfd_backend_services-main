package za.co.cyber.systems.food.ordering.foodorderingservice.dto;


import lombok.*;

@Builder
@ToString
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class ForgotStoreOwnerRequestDto {

private String email;
private String identification;




}
