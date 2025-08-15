package za.co.cyber.systems.food.ordering.foodorderingservice.service;

import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.Notification;
import org.springframework.stereotype.Service;

@Service
public class PushNotificationService {

    public void sendPushNotification(String orderNumber, String newStatus, String deviceToken) {
        Message message = Message.builder()
                .setNotification(Notification.builder()
                        .setTitle("Order Status Update")
                        .setBody("Your order " + orderNumber + " status changed to " + newStatus)
                        .build())
                .setToken(deviceToken)
                .build();

        FirebaseMessaging.getInstance().sendAsync(message);
    }
}
/*
Now, call this service in your Change Stream Listener:
changeStreamFlux.subscribe(change -> {
    String orderNumber = change.getFullDocument().getString("orderNumber");
    String newStatus = change.getFullDocument().getString("orderStatus");
    String deviceToken = "DEVICE_TOKEN_HERE"; // Replace with real token from Firebase

    pushNotificationService.sendPushNotification(orderNumber, newStatus, deviceToken);
});

 */