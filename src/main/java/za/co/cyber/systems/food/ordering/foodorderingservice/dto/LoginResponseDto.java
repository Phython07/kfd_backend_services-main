package za.co.cyber.systems.food.ordering.foodorderingservice.dto;

import lombok.*;

@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class LoginResponseDto {

  private boolean isAuthenticated;
  private String message;
  private String sessionId;
  private String username;
  private String ttl;//todo valid for 30minutes session fix
  private String accountNumber;
  private String shopName;
  private boolean withdrawalAccountSet;


}
