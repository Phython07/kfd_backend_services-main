package za.co.cyber.systems.food.ordering.foodorderingservice.model;

import lombok.*;
import org.springframework.data.annotation.Id;

@Getter
@Setter
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class PartnerBankInfo {
    @Id
    private String id;
    private boolean isActive;
    private String dateCreated;
    private String dateModified;
    private String dateExpired;
    private String shopId;
    private String bankName;
    private String bankAcc;
    private String bankBranch;
    private String bankRefNo;
    private String bankAccType;
    private String bankAccHolder;



}
