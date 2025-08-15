package za.co.cyber.systems.food.ordering.foodorderingservice.model;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import lombok.*;
import org.bson.types.Binary;
import org.springframework.data.annotation.Id;

import java.io.InputStream;
import java.util.List;

@Getter
@Setter
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class Shop {
    @Id
    private String id;
    private String shopRegNo;
    private String shopName;
    private String lat;
    private String lon;
    private String coordinatesAddress;
    private String ownerName;
    private String ownerLastname;
    private String ownerEmail;
    private String ownerAddress;
    private String phone;
    private String ownerIdType;
    private String idNumber;
    private String passportNo;
    private boolean isForeign;
    private boolean isActive;
    private String verificationCode;
    private String passCode;
    private String accountId;
    private StoreOwner storeOwner;
    private List<MenuCategoryID> listOfMenuCategoryId;
    private String dateCreated;
    private String dateModified;
    private String dateExpired;

    @JsonDeserialize
    private Binary imageDataLogoBin;
    @JsonDeserialize
    private Binary imageDataOwnerBin;


}
