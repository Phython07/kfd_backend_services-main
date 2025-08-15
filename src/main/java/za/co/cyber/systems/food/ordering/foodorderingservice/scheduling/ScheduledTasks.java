package za.co.cyber.systems.food.ordering.foodorderingservice.scheduling;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import za.co.cyber.systems.food.ordering.foodorderingservice.dto.OrderHistoryDto;
import za.co.cyber.systems.food.ordering.foodorderingservice.dto.UnVerifiedProfileDto;
import za.co.cyber.systems.food.ordering.foodorderingservice.model.*;
import za.co.cyber.systems.food.ordering.foodorderingservice.service.FoodOrderingService;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@Component
public class ScheduledTasks {
    private static final Logger logger = LoggerFactory.getLogger(ScheduledTasks.class);
    private static final SimpleDateFormat dateFormat = new SimpleDateFormat("HH:mm:ss");

    private final FoodOrderingService foodOrderingService;

    public ScheduledTasks(FoodOrderingService foodOrderingService) {
        this.foodOrderingService = foodOrderingService;
    }

    /**
     * THis method will be called every {{fixedRate}} the idea for it
     * is that it will check for new customer/partner that have registered
     * and automatically activate the newly created account
     *
     * @throws InterruptedException
     */
    @Scheduled(fixedRate = 15000)
    public void findUnVerifiedCustomerProfiles() throws InterruptedException {
        //logger.info("findUnVerifiedCustomerProfiles time is now {}", dateFormat.format(new Date()));

        List<UnVerifiedProfileDto> listOfUnVerifiedProfilesCustomer = foodOrderingService.findUnVerifiedProfiles("customer");
       // logger.info("listOfUnVerifiedProfilesCustomer ......"+listOfUnVerifiedProfilesCustomer.size());

        for(UnVerifiedProfileDto unVerifiedProfileDtoCustomer : listOfUnVerifiedProfilesCustomer){
            Customer customer = foodOrderingService.verifyCustomerByVerificationCode(unVerifiedProfileDtoCustomer.getVerificationCode());
          //  logger.info("list-Of-Un-Verified-Profiles-Customer ......"+customer.isActive());
                foodOrderingService.verifyCustomer(customer);
             //   logger.info("customer "+customer.getFirstname() +"verified successfully!");
        }

    }

    /**
     * THis method will be called every {{fixedRate}} the idea for it
     * is that it will check for new customer/partner that have registered
     * and automatically activate the newly created account
     *
     * @throws InterruptedException
     */
    @Scheduled(fixedRate = 30000)
    public void findUnVerifiedPartnerProfiles() throws InterruptedException {
       // logger.info("findUnVerifiedPartnerProfiles time is now {}", dateFormat.format(new Date()));

        List<UnVerifiedProfileDto> listOfUnVerifiedProfilesPartners = foodOrderingService.findUnVerifiedProfiles("partner");
       // logger.info("list-Of-Un-Verified-Profiles-Partners ......"+listOfUnVerifiedProfilesPartners.size());

        for (UnVerifiedProfileDto unVerifiedProfileDtoPartner : listOfUnVerifiedProfilesPartners) {
           Shop shop = foodOrderingService.findVerificationCodeByShopName(unVerifiedProfileDtoPartner.getVerificationCode());
               foodOrderingService.verifyStore(shop);
               //logger.info("shop "+shop.getShopName() +"verified successfully!");
        }
    }

    @Scheduled(fixedRate = 60000)
    public void createOrderHistory() throws InterruptedException {
        logger.debug("createOrderHistory {}"+ dateFormat.format(new Date()));
        OrderHistory orderHistory;

        // find orders with completed status
        List<PlaceOrder> listOfCompletedOrders = foodOrderingService.findAllLastThirtyOrdersByStatus(OrderStatusEnum.ORDER_COMPLETED.name());

        logger.debug("number of orders: "+listOfCompletedOrders.size());

        for(PlaceOrder placeOrder : listOfCompletedOrders){

            orderHistory = OrderHistory.builder()
                    .userId(placeOrder.getUserId())
                    .date(placeOrder.getDate())
                    .checkdate(placeOrder.getCheckdate())
                    .orderStatus(OrderStatusEnum.ORDER_COMPLETED_FINAL.name())
                    .placeOrder(placeOrder).build();

            //create history record
           OrderHistory newOrderHistory = foodOrderingService.createOrderHistory(orderHistory);

            if(newOrderHistory != null) {
                foodOrderingService.updatePlacedOrder(OrderStatusEnum.ORDER_COMPLETED_FINAL.name(), placeOrder.getId(), placeOrder.getCheckdate());
            }
        }
    }


    /*
    Seconds 	Minutes 	Hours 	Day Of Month 	Month 	Day Of Week
    0             0           4         1           Jan-Dec    any day=?
    */
    @Scheduled(cron = "0 0 4 1 1-12 ?")
    public void doSomethingOnFirstDayOfTheMonth() {
        logger.info("################ ");
        logger.info("################ ");
        logger.info("################ ");
        logger.info("################ Must do Something On First Day Of The Month {}", dateFormat.format(new Date()));
        logger.info("################ ");
        logger.info("################ ");
        logger.info("################ ");
    }

}
