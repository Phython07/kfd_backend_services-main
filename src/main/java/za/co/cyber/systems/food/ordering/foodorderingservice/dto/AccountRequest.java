package za.co.cyber.systems.food.ordering.foodorderingservice.dto;

import lombok.*;

import java.math.BigDecimal;

@Builder
@ToString
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class AccountRequest {

    private String sessionId;
    private String accNumber;
    private BigDecimal depositAmount;
    private BigDecimal creditAmount;
    private BigDecimal debitAmount;
    private String accountId;
    private String userid;
    private boolean searchUserId = true;
}
