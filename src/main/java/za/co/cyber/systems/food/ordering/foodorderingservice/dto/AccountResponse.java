package za.co.cyber.systems.food.ordering.foodorderingservice.dto;

import lombok.*;

import java.math.BigDecimal;

@Builder
@ToString
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class AccountResponse {

    private BigDecimal balance;
    private BigDecimal cashin;
    private String accNumber;
    private String dateCreated;
    private String dateExpired;
    private String dateModified;
    private String message;
}
