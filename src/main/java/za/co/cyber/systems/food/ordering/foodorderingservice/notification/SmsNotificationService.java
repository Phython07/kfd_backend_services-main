package za.co.cyber.systems.food.ordering.foodorderingservice.notification;

import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import org.springframework.stereotype.Service;

@Service
public class SmsNotificationService {

    private static final String ACCOUNT_SID = "YOUR_TWILIO_SID";
    private static final String AUTH_TOKEN = "YOUR_TWILIO_AUTH_TOKEN";
    private static final String FROM_PHONE = "+1234567890"; // Twilio phone number

    public SmsNotificationService() {
        Twilio.init(ACCOUNT_SID, AUTH_TOKEN);
    }

    public void sendSms(String phoneNumber, String orderNumber, String newStatus) {
        Message.creator(
                new com.twilio.type.PhoneNumber(phoneNumber),
                new com.twilio.type.PhoneNumber(FROM_PHONE),
                "Your order " + orderNumber + " status changed to " + newStatus
        ).create();
    }
}
/*
changeStreamFlux.subscribe(change -> {
    String orderNumber = change.getFullDocument().getString("orderNumber");
    String newStatus = change.getFullDocument().getString("orderStatus");
    String userPhone = "+1234567890"; // Replace with real phone number

    smsNotificationService.sendSms(userPhone, orderNumber, newStatus);
});
 */