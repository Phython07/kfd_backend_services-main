package za.co.cyber.systems.food.ordering.foodorderingservice.model;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class WithdrawalRequest {
    private String id;
    private String shopId;
    private BigDecimal balance;
    private BigDecimal withdrawalAmount;
    private String accountNumber;
    private String dateCreated;
    private String dateModified;
    private String dateExpired;
    private boolean isDebited;
    private boolean isProcessed;
    private String currentStatus;
    private String reference;
}
