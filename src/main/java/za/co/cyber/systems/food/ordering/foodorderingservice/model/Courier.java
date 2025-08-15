package za.co.cyber.systems.food.ordering.foodorderingservice.model;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import lombok.*;
import org.bson.types.Binary;
import org.springframework.data.annotation.Id;
@Getter
@Setter
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class Courier {
    @Id
    private String id;
    private String courierId;

    private String firstname;
    private String lastname;
    private String email;
    private String phone;
    private String dateCreated;
    private String dateModified;
    private String dateExpired;
    private String secret;
    private String passportNo;
    private String idNumber;
    private boolean isForeign;
    private boolean isActive;
    private String verificationCode;
    private String accountId;
    private String ownerAddress;
    private String ownerIdType;
    private String lat;
    private String lon;
    private String coordinatesAddress;
    private StoreOwner storeOwner;



    @JsonDeserialize
    private Binary shopLogo;

}
