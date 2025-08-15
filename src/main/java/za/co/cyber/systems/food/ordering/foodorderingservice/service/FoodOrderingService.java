package za.co.cyber.systems.food.ordering.foodorderingservice.service;

import ch.qos.logback.core.net.server.Client;
import org.bson.BsonBinarySubType;
import org.bson.types.Binary;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.multipart.MultipartFile;
import za.co.cyber.systems.food.ordering.foodorderingservice.dto.*;
import za.co.cyber.systems.food.ordering.foodorderingservice.exceptions.FailedToPlaceOrderException;
import za.co.cyber.systems.food.ordering.foodorderingservice.exceptions.ShopNotFoundException;
import za.co.cyber.systems.food.ordering.foodorderingservice.login.FoodEncrypter;
import za.co.cyber.systems.food.ordering.foodorderingservice.model.*;
import za.co.cyber.systems.food.ordering.foodorderingservice.repo.FoodOrderingServiceRepository;
import za.co.cyber.systems.food.ordering.foodorderingservice.repo.IFoodOrderingService;
import za.co.cyber.systems.food.ordering.foodorderingservice.util.ConstantUtil;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

import static za.co.cyber.systems.food.ordering.foodorderingservice.util.ConstantUtil.*;


@Service
public class FoodOrderingService implements IFoodOrderingService {
    private Logger logger = LoggerFactory.getLogger(FoodOrderingService.class);

    private final FoodOrderingServiceRepository foodOrderingServiceRepository;

    @Autowired
    public FoodOrderingService(FoodOrderingServiceRepository foodOrderingServiceRepository) {
        this.foodOrderingServiceRepository = foodOrderingServiceRepository;
    }
    @Override
    public MenuItem updateMenu(MenuItem menuItem, String menuId, InputStream incomingImageData) {
        if(menuItem != null){
            menuItem.setImage(new Binary(BsonBinarySubType.BINARY, getImage(incomingImageData)));
            return foodOrderingServiceRepository.updateMenu(menuItem,menuId);
        }
        return null;
    }

    @Override
    public MenuItem updateMenuImage(MenuItem updatedMenuItem, String menuId, InputStream incomingImageData) {
        if(updatedMenuItem != null){
            updatedMenuItem.setImage(new Binary(BsonBinarySubType.BINARY, getImage(incomingImageData)));
            return foodOrderingServiceRepository.updateMenu(updatedMenuItem,menuId);
        }
        return null;
    }

    public Shop updateShop(Shop shop, String shopId, InputStream incomingImageData) {
        if(shop != null){
            //shop.setImage(new Binary(BsonBinarySubType.BINARY, getImage(incomingImageData)));

            return foodOrderingServiceRepository.updateShop(shop,shopId);
        }
        return null;
    }

    @Override
    public PlaceOrder updatePlacedOrder(String orderStatus, String orderNumber, Date date) {
        return foodOrderingServiceRepository.updatePlacedOrder(orderStatus,orderNumber,date);
    }

    public MenuItem uploadMenuItemImage(String shopId, String categoryId, String menuItemId, MultipartFile image){
        MenuItem menuItem;
        try {

            menuItem = foodOrderingServiceRepository.uploadMenuItemImage(shopId,categoryId,menuItemId);

            if(menuItem != null){
                menuItem.setImage(new Binary(BsonBinarySubType.BINARY, image.getBytes()));
                return foodOrderingServiceRepository.saveMenu(menuItem);
            }

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return null;
    }

    public Customer updateCustomer(Customer customer, String shopId, InputStream incomingImageData) {
        if(customer != null){
            //shop.setImage(new Binary(BsonBinarySubType.BINARY, getImage(incomingImageData)));

            return foodOrderingServiceRepository.updateCustomer(customer,shopId);
        }
        return null;
    }
    public Courier updateCourier(Courier  courier, String id, InputStream incomingImageData) {
        if(courier != null){
            //shop.setImage(new Binary(BsonBinarySubType.BINARY, getImage(incomingImageData)));

            return foodOrderingServiceRepository.updateCourier(courier,id);
        }
        return null;
    }

    @Override
    public MenuItem saveMenu(MenuItem menuItem, InputStream inputStream)  {
        MenuItem existingMenuItem = foodOrderingServiceRepository.findMenuByName(menuItem.getName()).orElse(null);
        if(existingMenuItem == null) {
            menuItem.setImage(new Binary(BsonBinarySubType.BINARY, getImage(inputStream)));
            return foodOrderingServiceRepository.saveMenu(menuItem);
        }
        return null;
    }

    @Override
    public MenuCategory saveMenuCategory(List<MenuCategory> menuCategoryList, InputStream inputStream)  {
        for(MenuCategory menuCategory : menuCategoryList) {
            MenuCategory existingMenu = foodOrderingServiceRepository.findMenuCategoryByName(menuCategory.getName()).orElse(null);
            if (existingMenu == null) {
                menuCategory.setImage(new Binary(BsonBinarySubType.BINARY, getImage(inputStream)));
                foodOrderingServiceRepository.saveMenuCategory(menuCategory);
            }
        }
        return null;
    }

    @Override
    public MenuCategory findMenuCategoryById(String id) {
        return foodOrderingServiceRepository.findMenuCategoryById(id);
    }

    @Override
    public Shop saveShop(Shop shop, InputStream incomingLogoData,InputStream incomingOwnerData)  {
        Shop existingShop = foodOrderingServiceRepository.findShopByName(shop.getShopName()).orElse(null);
        if(existingShop == null) {
            String encryptedStoreKey = FoodEncrypter.getInstance().encryptPasswordCode(shop.getPassCode());
            shop.setImageDataLogoBin(new Binary(BsonBinarySubType.BINARY, getImage(incomingLogoData)));
            shop.setImageDataOwnerBin(new Binary(BsonBinarySubType.BINARY, getImage(incomingOwnerData)));
            shop.setActive(false);
            shop.setVerificationCode(generateVerificationCode("#"+shop.getShopName() + shop.getShopRegNo()));
            StoreOwner storeOwner = StoreOwner.builder().encodedStoreKey(encryptedStoreKey).email(shop.getOwnerEmail()).build();
            storeOwner.setEmail(shop.getOwnerEmail());
            saveStoreOwner(storeOwner);
            shop.setStoreOwner(storeOwner);
            shop.setAccountId(null);

            Shop newShop = foodOrderingServiceRepository.saveShop(shop);

            Account account = createAccount(buildAccount(true, newShop.getId(),UserType.PARTNER ));

            newShop.setAccountId(account.getId());

            updateShop(newShop, shop.getId(), null);


            return newShop;
        }
        return null;
    }


    private Account buildAccount(boolean isWithdrawable, String shopId,UserType userType){

        Account account = new Account();
        account.setAccNumber(UUID.randomUUID().toString());
        account.setCashin(new BigDecimal(0.00));
        account.setBalance(new BigDecimal(0.00));
        account.setWithdrawable(isWithdrawable);
        account.setDateCreated(ConstantUtil.getCurrentDateTimeFormatter());
        account.setDateExpired(null);
        account.setUserId(shopId);
        account.setUserType(userType.name());
        return account;
    }


    void findCategoryMenu(){

    }

    @Override
    public Shop findVerificationCodeByShopName(String verificationCode) {
        return foodOrderingServiceRepository.findVerificationCodeByShopName(verificationCode);
    }

    private String generateVerificationCode(String code) {

        return UUID.randomUUID().toString();
    }


    @Override
    public Optional<MenuItem> findMenuByName(String menuName) {
        return foodOrderingServiceRepository.findMenuByName(menuName);
    }

    @Override
    public List<MenuItem> findAllMenu() {
        return foodOrderingServiceRepository.findAllMenu();
    }

    @Override
    public List<MenuCategory> findAllMenuCategory() {
        return foodOrderingServiceRepository.findAllMenuCategory();
    }



    @Override
    public List<Shop> findAllShop() {
        return foodOrderingServiceRepository.findAllShop();
    }



    @Override
    public Order saveOrder(Order order) {
        return foodOrderingServiceRepository.saveOrder(order);
    }

    @Override
    public boolean removeAccount(String idNumber) {
        return foodOrderingServiceRepository.removeAccount(idNumber);
    }

    @Override
    public PlaceOrder placeOrder(PlaceOrder placeOrder) throws FailedToPlaceOrderException {
        String orderNumber = null;
        String orderNumberRef = null;
        String currentDateTime = getCurrentDateTimeFormatter();
        Date orderDate = new Date();



        logger.info("**** currentDateTime *****"+currentDateTime);
        placeOrder.setDate(orderDate);

        currentDateTime = getCurrentDateFormatter(currentDateTime);
        placeOrder.setCheckdate(orderDate);
        logger.info("**** currentDate  *****"+currentDateTime);

        logger.info("**** getLastThreeCharacters  *****"+getLastThreeCharacters("6542bddc6b6ba7707a480b62"));

        /**
         * handling order manager this need to be move to a method
         */
        OrderManager orderManager = findOrderManagerByShopIdAndDate(placeOrder.getShopId(), currentDateTime);
        int currentCounter = -1;

        if(orderManager != null){
            //updates the existing record on mongo

            currentCounter = orderManager.getCurrentCounter() + ONE;
            //    -00 2
            orderNumberRef =  getLastThreeCharacters(placeOrder.getShopId()) + currentDateTime +"-"+ LEADING_ZEROS + currentCounter;
            orderNumber = LEADING_ZEROS + currentCounter;

            orderManager.setShopId(placeOrder.getShopId());
            orderManager.setCurrentCounter(currentCounter);
            orderManager.setCurrentDate(currentDateTime);
            orderManager.setCurrentBalance(new BigDecimal(placeOrder.getTotal()));//TODO order total must be set here

            orderManager = foodOrderingServiceRepository.updateOrderManager(orderManager, placeOrder.getShopId(), currentDateTime);
            logger.info("**** Updating Order Manager Success *****"+orderManager.toString());

        }else{

            orderNumberRef =  getLastThreeCharacters(placeOrder.getShopId()) + currentDateTime +"-"+ LEADING_ZEROS + currentCounter;
            orderNumber = LEADING_ZEROS + currentCounter;

            //creates the 1st record on mongo
            orderManager = new OrderManager();
            orderManager.setShopId(placeOrder.getShopId());
            orderManager.setCurrentCounter(ONE);
            orderManager.setCurrentDate(currentDateTime);
            orderManager.setCurrentBalance(new BigDecimal(placeOrder.getTotal()));

            foodOrderingServiceRepository.saveOrderManager(orderManager);
            logger.info("**** saveOrderManager Success  *****" );
        }

        placeOrder.setDate(orderDate);//getCurrentDateTimeFormatter());
        placeOrder.setOrderNumberRef(orderNumberRef);
        placeOrder.setOrderNumber(orderNumber);
        placeOrder.setOrderStatus(OrderStatusEnum.NEW.name());


        try {
            foodOrderingServiceRepository.findShopById(placeOrder.getShopId()).orElseThrow();
            boolean isNoCategoryFound = foodOrderingServiceRepository.findMenuItemByCategoryId(placeOrder.getCategoryId()).isEmpty();
            //description
            if(isNoCategoryFound){
                throw new FailedToPlaceOrderException("Failed to place order please try again later!");
            }
        } catch (ShopNotFoundException e) {
            throw new FailedToPlaceOrderException(e.getMessage());
        }
        logger.info("*** performAccountSettlements: started");

        //perform calc and sttlements (customer,partner,appmanager)
        performAccountSettlements(placeOrder);
        logger.info("*** performAccountSettlements: completed");

        return foodOrderingServiceRepository.placeOrder(placeOrder);

    }

    private void customerSettlement(String accountNumber, BigDecimal orderTotalAmount){
        Account account = findAccountByAccountNumber(accountNumber);

        if(account != null){

            BigDecimal customerAccountNewCurrentBalance = account.getBalance().subtract(orderTotalAmount);

            account.setBalance(customerAccountNewCurrentBalance);

            logger.info("*** customerAccountNewCurrentBalance: "+customerAccountNewCurrentBalance);

            updateAccount(account);

            logger.info("*** customer updateAccount: completed");
        }

    }

    private void courierSettlement(String accountNumber, BigDecimal deliveryTotalAmount){
        Account account = findAccountByAccountNumber(accountNumber);

        if(account != null){
            BigDecimal courierAccountNewCurrentBalance = account.getBalance().subtract(deliveryTotalAmount);

            account.setBalance(courierAccountNewCurrentBalance);

            logger.info("*** courierAccountNewCurrentBalance: "+courierAccountNewCurrentBalance);

            updateAccount(account);

            logger.info("*** courier updateAccount: completed");
        }

    }

    private void partnerSettlement(String accountNumber, BigDecimal orderTotalAmount ){
        Account account = findAccountByAccountNumber(accountNumber);

        if(account != null){
            BigDecimal courierAccountNewCurrentBalance = account.getBalance().add(orderTotalAmount);

            account.setBalance(courierAccountNewCurrentBalance);

            logger.info("*** partnerAccountNewCurrentBalance: "+courierAccountNewCurrentBalance);

            updateAccount(account);

            logger.info("*** partner updateAccount: completed");
        }
    }
    private void appManagerSettlement(BigDecimal deliveryFee, BigDecimal customerServiceFee, BigDecimal partnerServiceFee){


        Account account = findAllAccountByUserType(UserType.OWNER_APP_MANAGER.name()).get(FIRST_INDEX);

        if(account != null){
            BigDecimal appManagerAccountNewCurrentBalance = account.getBalance().add(deliveryFee).add(customerServiceFee).add(partnerServiceFee);

            account.setBalance(appManagerAccountNewCurrentBalance);

            logger.info("*** appManagerAccountNewCurrentBalance: "+appManagerAccountNewCurrentBalance);

            updateAccount(account);

            logger.info("*** app-manager updateAccount: completed");
        }
    }

    private void performAccountSettlements(PlaceOrder placeOrder){
        double itemTotal = Double.parseDouble(placeOrder.getItemsTotal());
        double total = Double.parseDouble(placeOrder.getTotal());
        double deliveryFee = Double.parseDouble(placeOrder.getDeliveryFee());
        double serviceFee = Double.parseDouble(placeOrder.getServiceFee());

        Account account = null;
        try {
            Shop shop = findShopById(placeOrder.getShopId()).get();
            account =  findAccountById(shop.getAccountId());

            if(placeOrder.getPaymentType().equals(PAYMENT_TYPE_CASH)){
                //settlement for CUSTOMER
                customerSettlement(placeOrder.getCustomerAccountNumber(), BigDecimal.ZERO);
                logger.info("customerSettlement completed: "+total);
            } else if (placeOrder.getPaymentType().equals(PAYMENT_TYPE_WALLET)) {
                //settlement for CUSTOMER
                customerSettlement(placeOrder.getCustomerAccountNumber(), new BigDecimal(total));
                logger.info("customerSettlement completed: "+total);
            }


            //settlement for PARTNER
            if(account != null) {
                partnerSettlement(account.getAccNumber(), new BigDecimal(total));
                logger.info("partnerSettlement completed: "+total);

            }
            //settlement for APP-MANAGER
            appManagerSettlement(new BigDecimal(deliveryFee), new BigDecimal(serviceFee), PARTNER_SERVICE_FEE);
            logger.info("appManagerSettlement completed: "+(deliveryFee + serviceFee + PARTNER_SERVICE_FEE.doubleValue()));

        } catch (ShopNotFoundException e) {
            logger.info("ShopNotFoundException "+e.getMessage());
            throw new RuntimeException(e);
        }

    }

    @Override
    public PlaceOrder findOrdersByOrderNumberAndStatus(String orderNumber, String status,String shopId) {
        //todo if status is completed do m=something

        logger.info("findOrdersByOrderNumberAndStatus() => "+status);
        switch(status){
            case "NEW":
                logger.info("Order Number: "+orderNumber+" Changed to "+status);
                return foodOrderingServiceRepository.findOrdersByOrderNumberAndStatus(orderNumber, status, shopId);
            case "IN_PROGRESS":
                logger.info("Order Number: "+orderNumber+" Changed to InProgress");
                return foodOrderingServiceRepository.findOrdersByOrderNumberAndStatus(orderNumber, status, shopId);

            case "DELIVERY_ACCEPTED" :
                logger.info("Order Number: "+orderNumber+" Changed to Delivery accepted");
                return foodOrderingServiceRepository.findOrdersByOrderNumberAndStatus(orderNumber,"WAITING_DELIVERY_PICKUP", shopId);

            case "ORDER_COMPLETED":
                //DETERMINE THE DELIVERY METHOD
                logger.info("Order Number: "+orderNumber+" Changed to Completed");

                List<PlaceOrder> orderList = foodOrderingServiceRepository.findOrdersByOrderNumber(orderNumber, shopId);
                boolean isDeliveryIncluded = false;

                for (PlaceOrder placeOrder : orderList ){
                    isDeliveryIncluded = placeOrder.isDeliveryIncluded();
                    logger.info(" isDeliveryIncluded: "+isDeliveryIncluded+" for order number "+orderNumber);
                }

                if(isDeliveryIncluded){
                   status = OrderStatusEnum.AWAITING_DELIVERY_COLLECTION.name();
                }else{
                    status = OrderStatusEnum.AWAITING_CUSTOMER_COLLECTION.name();
                }

                return foodOrderingServiceRepository.findOrdersByOrderNumberAndStatus(orderNumber,status, shopId);
            case "ORDER_CANCELLED":
                logger.info("##ORDER_CANCELLED for order number "+orderNumber);
                return foodOrderingServiceRepository.findOrdersByOrderNumberAndStatus(orderNumber,status, shopId);

            case "AWAITING_DELIVERY_COLLECTION":
                status = OrderStatusEnum.AWAITING_DELIVERY_COLLECTION.name();
                logger.info("##AWAITING_DELIVERY_COLLECTION for order number "+orderNumber);

                return foodOrderingServiceRepository.findOrdersByOrderNumberAndStatus(orderNumber,status, shopId);

            /*case "AWAITING_CUSTOMER_COLLECTION":
                status = OrderStatusEnum.AWAITING_DELIVERY_COLLECTION.name();
                return foodOrderingServiceRepository.findOrdersByOrderNumberAndStatus(orderNumber,status);



            case "DELIVERY_IN_PROGRESS":
                status = OrderStatusEnum.AWAITING_DELIVERY_COLLECTION.name();
                return foodOrderingServiceRepository.findOrdersByOrderNumberAndStatus(orderNumber,status);

            case "DELIVERY_CANCELLED":
                status = OrderStatusEnum.AWAITING_DELIVERY_COLLECTION.name();
                return foodOrderingServiceRepository.findOrdersByOrderNumberAndStatus(orderNumber,status);

            case "DELIVERY_RECEIVED":
                status = OrderStatusEnum.AWAITING_DELIVERY_COLLECTION.name();
                return foodOrderingServiceRepository.findOrdersByOrderNumberAndStatus(orderNumber,status);

            case "CUSTOMER_COLLECTED":
                status = OrderStatusEnum.AWAITING_DELIVERY_COLLECTION.name();
                return foodOrderingServiceRepository.findOrdersByOrderNumberAndStatus(orderNumber,status);

            case "ORDER_CLOSED":
                status = OrderStatusEnum.ORDER_CLOSED.name();
                return foodOrderingServiceRepository.findOrdersByOrderNumberAndStatus(orderNumber,status);
*/
        }
        return foodOrderingServiceRepository.findOrdersByOrderNumberAndStatus(orderNumber,status,shopId);
    }

    @Override
    public Shop findShopByName(String name) {
        Optional<Shop> listOfShops = foodOrderingServiceRepository.findShopByName(name);

        return listOfShops.get();
    }

    public String getShopName(String shopId){

        try {
           return foodOrderingServiceRepository.findShopById(shopId).get().getShopName();
        } catch (ShopNotFoundException e) {
            //throw new RuntimeException(e);
            return "N/A";
        }

    }

    public Binary getShopImage(String categoryId){

       MenuCategory menuCategory = foodOrderingServiceRepository.findMenuCategoryById(categoryId);
       if(menuCategory != null){
           return menuCategory.getImage();
       }
       return null;
    }

    @Override
    public void verifyStore(Shop verifyShop){
        verifyShop.setActive(true);
        verifyShop.setVerificationCode(null);//Note:this will remove the field in mongodb
        verifyShop.setDateModified(getCurrentDateTimeFormatter());
        foodOrderingServiceRepository.saveShop(verifyShop);
    }

    @Override
    public void verifyCourier(Courier verifyCourier) {
        verifyCourier.setActive(true);
        verifyCourier.setVerificationCode(null);//Note:this will remove the field in mongodb
        verifyCourier.setDateModified(getCurrentDateTimeFormatter());
        foodOrderingServiceRepository.createCourier(verifyCourier);
    }

    @Override
    public void verifyCustomer(Customer verifyCustomer) {
        verifyCustomer.setActive(true);
        verifyCustomer.setVerificationCode(null);//Note:this will remove the field in mongodb
        verifyCustomer.setDateModified(getCurrentDateTimeFormatter());
        foodOrderingServiceRepository.createCustomer(verifyCustomer);
    }

    private void saveStoreOwner(StoreOwner storeOwner){
        foodOrderingServiceRepository.saveStoreOwner(storeOwner);
    }


    private void saveCustomerOwner(CustomerOwner customerOwner){
        foodOrderingServiceRepository.saveCustomerOwner(customerOwner);
    }


    @Override
    public List<Order> findAllOrders() {



/*        SimpleDateFormat sdf = new SimpleDateFormat("yyyy MMM EEE dd hh:mm a", Locale.ENGLISH);

        Collections.sort(partnerBankInfoDtoList, (o1, o2) -> {
            try {
                Date d1 = sdf.parse(o1.getDateCreated());
                Date d2 = sdf.parse(o2.getDateCreated());
                return d2.compareTo(d1); // Descending (latest first)
            } catch (ParseException e) {
                e.printStackTrace();
                return 0;
            }
        });       */
        return foodOrderingServiceRepository.findAllOrders();
    }




    @Override
    public List<PlaceOrder> findOrdersByOrderNumber(String orderNumber, String shopId) {
        return foodOrderingServiceRepository.findOrdersByOrderNumber(orderNumber, shopId);
    }

    @Override
    public List<PlaceOrder> findAllOrdersByStatus(String status) {

        List<PlaceOrder> listOfPlacedOrders = foodOrderingServiceRepository.findAllOrdersByStatus(status);

        SimpleDateFormat sdf = new SimpleDateFormat("EEE MMM dd HH:mm:ss z yyyy", Locale.ENGLISH);

        Collections.sort(listOfPlacedOrders, (o1, o2) -> {
                Date d1 = o1.getDate();
                Date d2 = o2.getDate();
                return d2.compareTo(d1); // Descending (latest first)

        });

        //todo sort by date
        return listOfPlacedOrders;
    }

    @Override
    public List<PlaceOrder> findAllLastThirtyOrdersByStatus(String status) {

        List<PlaceOrder> listOfPlacedOrders = foodOrderingServiceRepository.findAllLastThirtyOrdersByStatus(status);


        Collections.sort(listOfPlacedOrders, (o1, o2) -> {

                Date d1 = o1.getDate();
                Date d2 = o2.getDate();
                return d2.compareTo(d1); // Descending (latest first)

        });

        return listOfPlacedOrders;
    }

    @Override
    public List<MenuItem> findMenuItemByShopId(String shopId,String categoryId) {
        return foodOrderingServiceRepository.findMenuItemByShopId(shopId, categoryId);
    }

    @Override
    public List<MenuItem> findMenuItemByCategoryId(String categoryId) {
        return foodOrderingServiceRepository.findMenuItemByCategoryId(categoryId);
    }

    @Override
    public MenuItem findMenuItemById(String menuItemId) {
        return foodOrderingServiceRepository.findMenuItemNameById(menuItemId);
    }

    @Override
    public long findOrderCountByShopId(String shopId,String orderStatus) {
        return foodOrderingServiceRepository.findOrderCountByShopId(shopId,orderStatus);
    }

    @Override
    public OrderManager saveOrderManager(OrderManager orderManager) {
        return foodOrderingServiceRepository.saveOrderManager(orderManager);
    }

    @Override
    public OrderManager updateOrderManager(OrderManager orderManager) {
        //todo orderManager.setDateModified(getCurrentDateTimeFormatter());
        return foodOrderingServiceRepository.updateOrderManager(orderManager);
    }

    @Override
    public OrderManager findByShopIdAndDate(String shopId, String date) {
        return foodOrderingServiceRepository.findByShopIdAndDate(shopId, date);
    }

    @Override
    public Account updateAccount(Account account) {
        account.setDateModified(getCurrentDateTimeFormatter());
        return foodOrderingServiceRepository.updateAccount(account);
    }

    @Override
    public Account createAccount(Account account) {
        Account existingAccount = foodOrderingServiceRepository.findAccountByAccountNumber(account.getAccNumber());
        //if no account is found we create account
        if(existingAccount == null) {
            return foodOrderingServiceRepository.createAccount(account);
        }
        return null;
    }

    @Override
    public List<Account> findAllAccounts() {
        return foodOrderingServiceRepository.findAllAccounts();
    }

    @Override
    public Account findAccountByUserType(String userType) {
        return foodOrderingServiceRepository.findAccountByUserType(userType);
    }

    @Override
    public List<Account> findAllAccountByUserType(String userType) {
        return foodOrderingServiceRepository.findAllAccountByUserType(userType);
    }

    @Override
    public Courier verifyCourierByVerificationCode(String verificationCode) {
        return foodOrderingServiceRepository.verifyCourierByVerificationCode(verificationCode);
    }

    @Override
    public Customer verifyCustomerByVerificationCode(String verificationCode) {
        return foodOrderingServiceRepository.verifyCustomerByVerificationCode(verificationCode);
    }

    @Override
    public Account findAccountByUserId(String userId) {
        return foodOrderingServiceRepository.findAccountByUserId(userId);
    }

    @Override
    public Account findAccountById(String id) {
        return foodOrderingServiceRepository.findAccountById(id);
    }

    @Override
    public Account findAccountByAccountNumber(String accountNumber) {
        return foodOrderingServiceRepository.findAccountByAccountNumber(accountNumber);
    }

    @Override
    public Customer updateCustomer(Customer customer) {
        return foodOrderingServiceRepository.updateCustomer(customer,null);
    }

    @Override
    public Customer createCustomer(Customer customer, InputStream inputStream) {
        //  customer.setCustomerId(customer.getIdNo());

        Customer existingCustomer = foodOrderingServiceRepository.findCustomerByUsername(customer.getEmail());

        if(existingCustomer == null) {
            String encryptedStoreKey = FoodEncrypter.getInstance().encryptPasswordCode(customer.getSecret());
            customer.setShopLogo(new Binary(BsonBinarySubType.BINARY, getImage(inputStream)));
            customer.setActive(false);
            customer.setVerificationCode(generateVerificationCode("#"+customer.getFirstname() + customer.getCustomerId()));
            CustomerOwner customerOwner = CustomerOwner.builder().encodedStoreKey(encryptedStoreKey).email(customer.getEmail()).build();

            saveCustomerOwner(customerOwner);
            customer.setCustomerOwner(customerOwner);
            customer.setAccountId(null);

            Customer newCustomer = foodOrderingServiceRepository.createCustomer(customer);

            Account account = createAccount(buildAccount(false, newCustomer.getId(), UserType.CUSTOMER ));
            customer.setAccountId(account.getId());

            //update db
            updateCustomer(customer, customer.getId(), null);


            return newCustomer;
        }
        return null;
    }

    @Override
    public Courier createCourier(Courier courier, InputStream inputStream) {
        Courier existingCourier = foodOrderingServiceRepository.findCourierByIdNumber(courier.getCourierId());
        if(existingCourier == null) {
            String encryptedStoreKey = FoodEncrypter.getInstance().encryptPasswordCode(courier.getSecret());
            courier.setShopLogo(new Binary(BsonBinarySubType.BINARY, getImage(inputStream)));
            courier.setActive(false);
            courier.setVerificationCode(generateVerificationCode("#"+courier.getFirstname() + courier.getCourierId()));
            StoreOwner storeOwner = StoreOwner.builder().encodedStoreKey(encryptedStoreKey).email(courier.getEmail()).build();

            saveStoreOwner(storeOwner);
            courier.setStoreOwner(storeOwner);
            courier.setAccountId(null);

            Courier newCourier= foodOrderingServiceRepository.createCourier(courier);

            Account account = createAccount(buildAccount(false, newCourier.getId(), UserType.COURIER ));
            courier.setAccountId(account.getId());

            //update db
            updateCourier(courier, courier.getId(), null);


            return newCourier;
        }
        return null;
    }

    @Override
    public Courier updateCourier(Courier courier) {
        return foodOrderingServiceRepository.updateCourier(courier,null);
    }

    @Override
    public List<Courier> findAllCouriers() {
        return foodOrderingServiceRepository.findAllCouriers();
    }

    @Override
    public Courier findCourierByFirstLastName(String firstName, String lastName) {
        return foodOrderingServiceRepository.findCourierByFirstLastName(firstName, lastName);
    }

    @Override
    public Courier findCourierById(String id) {
        return foodOrderingServiceRepository.findCourierById(id);
    }

    @Override
    public Courier findCourierByIdNumber(String idNumber) {
        return foodOrderingServiceRepository.findCourierByIdNumber(idNumber);
    }

    @Override
    public AppManager updateAppManager(AppManager appManager,String id) {
        return foodOrderingServiceRepository.updateAppManager(appManager,id);
    }

    @Override
    public AppManager createAppManager(AppManager appManager,InputStream inputStream) {
        AppManager existingCourier = foodOrderingServiceRepository.findAppManagerByIdNumber(appManager.getManagerId());
        if(existingCourier == null) {
            String encryptedStoreKey = FoodEncrypter.getInstance().encryptPasswordCode(appManager.getSecret());
            appManager.setShopLogo(new Binary(BsonBinarySubType.BINARY, getImage(inputStream)));

            StoreOwner storeOwner = StoreOwner.builder().encodedStoreKey(encryptedStoreKey).email(appManager.getEmail()).build();

            saveStoreOwner(storeOwner);
            appManager.setStoreOwner(storeOwner);
            appManager.setAccountId(null);

            AppManager newAppManager= foodOrderingServiceRepository.createAppManager(appManager);

            Account account = createAccount(buildAccount(true, newAppManager.getId(), UserType.OWNER_APP_MANAGER ));
            appManager.setAccountId(account.getId());

            //update db
            updateAppManager(appManager, appManager.getId(), null);


            return newAppManager;
        }
        return null;
    }

    public AppManager updateAppManager(AppManager  appManager, String id, InputStream incomingImageData) {
        if (appManager != null) {
            //shop.setImage(new Binary(BsonBinarySubType.BINARY, getImage(incomingImageData)));

            return foodOrderingServiceRepository.updateAppManager(appManager, id);
        }
        return null;

    }
    @Override
    public List<AppManager> findAllAppManagers() {
        return foodOrderingServiceRepository.findAllAppManagers();
    }

    @Override
    public AppManager findAppManagerByAccountId(String accountId) {
        return foodOrderingServiceRepository.findAppManagerByAccountId(accountId);
    }

    @Override
    public AppManager findAppManagerById(String id) {
        return foodOrderingServiceRepository.findAppManagerById(id);
    }

    @Override
    public AppManager findAppManagerByIdNumber(String idNumber) {
        return foodOrderingServiceRepository.findAppManagerByIdNumber(idNumber);
    }

    @Override
    public double findAppManagerBalance(String appManagerId) {
        String balanceStr = foodOrderingServiceRepository.findAppManagerBalance(appManagerId);
        if(balanceStr!=null){
            return formatCashAmount(balanceStr);
        }
        return formatCashAmount("0.00");
    }

    @Override
    public List<Customer> findAllCustomers() {
        return foodOrderingServiceRepository.findAllCustomers();
    }

    @Override
    public List<UnVerifiedProfileDto> findUnVerifiedProfiles(String clientType) {

        //partner or customer
        switch (clientType){
            case "partner":
                List<Shop> listOfShops = foodOrderingServiceRepository.findAllUnVerifiedShops();
                return buildUnVerifiedProfileDtoListForShops(listOfShops);
            case "customer" :
                List<Customer> listOfCustomers = foodOrderingServiceRepository.findAllUnVerifiedCustomers();
                return buildUnVerifiedProfileDtoListForCustomers( listOfCustomers);

        }

        return null;
    }

    @Override
    public ProfileInfoDto findProfileInfo(String clientType, String email) {
        //partner or customer
        switch (clientType){
            case "partner":
                Shop shop = foodOrderingServiceRepository.findShopByEmail(email);
                if(shop !=null) {
                    return buildProfileDtoListForShops(shop);
                }
                break;
            case "customer" :
                Customer customer = foodOrderingServiceRepository.findCustomerByEmail(email);
                if(customer != null) {
                    return buildProfileDtoListForCustomers(customer);
                }
                break;

        }
        return null;
    }

    private ProfileInfoDto buildProfileDtoListForCustomers(Customer customer) {

        ProfileInfoDto dto = new ProfileInfoDto();
        dto.setId(customer.getId());
        dto.setActive(customer.isActive());
        dto.setAccountId(customer.getAccountId());
        dto.setEmail(customer.getEmail());
        dto.setFirstname(customer.getFirstname());
        dto.setDateCreated(customer.getDateCreated());
        dto.setLastname(customer.getLastname());
        dto.setVerificationCode(customer.getVerificationCode());
        dto.setPhone(customer.getPhone());

        return dto;
    }

    private ProfileInfoDto buildProfileDtoListForShops(Shop shop) {

        ProfileInfoDto dto = new ProfileInfoDto();
        dto.setId(shop.getId());
        dto.setActive(shop.isActive());
        dto.setAccountId(shop.getAccountId());
        dto.setEmail(shop.getOwnerEmail());
        dto.setFirstname(shop.getOwnerName());
        dto.setDateCreated(shop.getDateCreated());
        dto.setLastname(shop.getOwnerLastname());
        dto.setVerificationCode(shop.getVerificationCode());
        dto.setPhone(shop.getPhone());

        return dto;
    }

    private List<UnVerifiedProfileDto> buildUnVerifiedProfileDtoListForShops(List<Shop> listOfShops){
        List<UnVerifiedProfileDto> list = new ArrayList<>();

        for(Shop shop : listOfShops){
            UnVerifiedProfileDto dto = new UnVerifiedProfileDto();
            dto.setId(shop.getId());
            dto.setActive(shop.isActive());
            dto.setAccountId(shop.getAccountId());
            dto.setEmail(shop.getOwnerEmail());
            dto.setFirstname(shop.getOwnerName());
            dto.setDateCreated(shop.getDateCreated());
            dto.setLastname(shop.getOwnerLastname());
            dto.setVerificationCode(shop.getVerificationCode());
            dto.setPhone("To be fixed");
            list.add(dto);
        }
        return list;
    }

    private List<UnVerifiedProfileDto> buildUnVerifiedProfileDtoListForCustomers(List<Customer> listOfCustomers){
        List<UnVerifiedProfileDto> list = new ArrayList<>();

        for(Customer customer : listOfCustomers){
            UnVerifiedProfileDto dto = new UnVerifiedProfileDto();
            dto.setId(customer.getId());
            dto.setActive(customer.isActive());
            dto.setAccountId(customer.getAccountId());
            dto.setEmail(customer.getEmail());
            dto.setFirstname(customer.getFirstname());
            dto.setDateCreated(customer.getDateCreated());
            dto.setLastname(customer.getLastname());
            dto.setVerificationCode(customer.getVerificationCode());
            dto.setPhone("To be fixed");
            list.add(dto);
        }

        return list;
    }

    @Override
    public Customer findCustomerByFirstLastName(String firstName, String lastName) {
        return foodOrderingServiceRepository.findCustomerByFirstLastName(firstName, lastName);
    }

    @Override
    public Customer findCustomerById(String id) {
        return foodOrderingServiceRepository.findCustomerById(id);
    }

    @Override
    public Customer findCustomerByIdNumber(String idNumber) {
        return foodOrderingServiceRepository.findCustomerByIdNumber(idNumber);
    }

    private OrderManager findOrderManagerByShopIdAndDate(String shopId, String date){
        return foodOrderingServiceRepository.findByShopIdAndDate(shopId,date);
    }

    @Override
    public Optional<Shop> findShopById(String shopId) throws ShopNotFoundException {
        return foodOrderingServiceRepository.findShopById(shopId);
    }

    @Override
    public List<PlaceOrder> findAllPlacedOrdersByShopId(String shopId ) {
        return foodOrderingServiceRepository.findAllPlacedOrdersByShopId(shopId );
    }

    @Override
    public List<PlaceOrder> findAllPlacedOrdersByShopIdAndStatus(String shopId, String status) {
        return foodOrderingServiceRepository.findAllPlacedOrdersByShopIdAndStatus(shopId,status);
    }

    @Override
    public List<OrderAvailableForDeliveryDto> findAllAvailableDeliveries() throws ShopNotFoundException {


        List<PlaceOrder> pendingOrders = foodOrderingServiceRepository.findOrdersWaitingDelivery();
        List<OrderAvailableForDeliveryDto> listOfOrdersAvailable = new ArrayList<>();
        OrderAvailableForDeliveryDto orderAvailableForDeliveryDto = null;
        Customer customer = null;
        Optional<Shop> shopOptional = null;
        for(PlaceOrder eachPendingOrder : pendingOrders){
            customer = foodOrderingServiceRepository.findCustomerById(eachPendingOrder.getUserId());
            shopOptional = foodOrderingServiceRepository.findShopById(eachPendingOrder.getShopId());//to find shop info
            orderAvailableForDeliveryDto = new OrderAvailableForDeliveryDto();

            orderAvailableForDeliveryDto.setId(eachPendingOrder.getId());
            orderAvailableForDeliveryDto.setOrderNumber(eachPendingOrder.getOrderNumber());
            orderAvailableForDeliveryDto.setShopLatitude(shopOptional.get().getLat());
            orderAvailableForDeliveryDto.setShopLongitude(shopOptional.get().getLon());
            orderAvailableForDeliveryDto.setShopDistance("Pending");
            orderAvailableForDeliveryDto.setShopAddress(shopOptional.get().getCoordinatesAddress());
            orderAvailableForDeliveryDto.setDeliveryLatitude(eachPendingOrder.getLatitude());
            orderAvailableForDeliveryDto.setDeliveryLongitude(eachPendingOrder.getLongitude());
            orderAvailableForDeliveryDto.setDeliveryDistance("N/A");
            orderAvailableForDeliveryDto.setDeliveryAddress(eachPendingOrder.getDeliveryAddress());

            orderAvailableForDeliveryDto.setDeliveryRecipient(customer.getFirstname() + " "+ customer.getLastname());
            orderAvailableForDeliveryDto.setDeliverySender(shopOptional.get().getShopName());
            orderAvailableForDeliveryDto.setDeliveryFee(eachPendingOrder.getDeliveryFee());

            listOfOrdersAvailable.add(orderAvailableForDeliveryDto);
        }


        return listOfOrdersAvailable;
    }

    @Override
    public LoginResponseDto findCourierByUsername(String username) {
        LoginResponseDto response = new LoginResponseDto();
        Courier courier = foodOrderingServiceRepository.findCourierByUsername(username);

        if(courier != null){
            if(courier.isActive()){
                Account account = findAccountById(courier.getAccountId());
                response.setAccountNumber(account.getAccNumber());
                response.setAuthenticated(true);
                response.setSessionId(courier.getId());//TODO courierId as sessionId
                response.setUsername(courier.getFirstname());
                response.setMessage("You are are loggedIn to your account "+username+" !");
            }else {
                response.setUsername(courier.getFirstname());
                response.setMessage(courier.getEmail()+" is not activated please find email sent and activate first!");
            }
        }else{
            response.setMessage("Uhh i hope you are not in the wrong account "+username+" !");
        }
        return response;
    }

    @Override
    public LoginResponseDto findCustomerByUsername(String username) {
        LoginResponseDto response = new LoginResponseDto();
        Customer customer = foodOrderingServiceRepository.findCustomerByUsername(username);

        if(customer != null){
            if(customer.isActive()){
                Account account = findAccountById(customer.getAccountId());
                response.setAccountNumber(account.getAccNumber());
                response.setAuthenticated(true);
                response.setSessionId(customer.getId());//TODO shopId as sessionId
                response.setUsername(customer.getFirstname());
                response.setMessage("You are are loggedIn to your account "+username+" !");
            }else {
                response.setUsername(customer.getFirstname());
                response.setMessage(customer.getEmail()+" is not activated please find email sent and activate first!");
            }
        }else{
            response.setMessage("Uhh i hope you are not in the wrong account "+username+" !");
        }
        return response;
    }

    @Override
    public LoginResponseDto findCustomerByCredentials(String username, String password) {
        LoginResponseDto response = new LoginResponseDto();
        Customer customer = foodOrderingServiceRepository.findCustomerByCredentials(username, password);

        if(customer != null){
            if(customer.isActive()){
                Account account = findAccountById(customer.getAccountId());
                response.setAccountNumber(account.getAccNumber());
                response.setAuthenticated(true);
                response.setSessionId(customer.getId());//TODO shopId as sessionId
                response.setUsername(customer.getFirstname());
                response.setMessage("You are are loggedIn to your account "+username+" !");
            }else {
                response.setUsername(customer.getFirstname());
                response.setMessage(customer.getEmail()+" is not activated please find email sent and activate first!");
            }
        }else{
            response.setMessage("Uhh i hope you are not in the wrong account "+username+" !");
        }
        return response;
    }

    @Override
    public boolean creditAccount(String accountNumber, BigDecimal amount) {
        Account account = foodOrderingServiceRepository.findAccountByAccountNumber(accountNumber);
        if(account != null){
           /* Double dAmount = Double.parseDouble(amount);
            String trimmedAmount = account.getBalance().replaceAll(" ","");
            double currentBalanceAmount = formatCashAmount(trimmedAmount);
            String newBalance = String.valueOf(currentBalanceAmount + dAmount);
            account.setBalance(newBalance);
            */

            BigDecimal newBalance = account.getBalance().add(amount);
            account.setBalance(newBalance);
            logger.info("**** creditAccount *** updating account");
            updateAccount(account);
            logger.info("**** creditAccount *** updated account");

            return true;


        }
        return false;
    }

    @Override
    public boolean debitAccount(String accountNumber, BigDecimal amount) {
        Account account = foodOrderingServiceRepository.findAccountByAccountNumber(accountNumber);
        if(account != null){
            //Double dAmount = Double.parseDouble(amount);
            //String trimmedAmount = account.getBalance().replaceAll(" ","");
            //double currentBalanceAmount = formatCashAmount(trimmedAmount);
            //String newBalance = String.valueOf(currentBalanceAmount - amount.);
            //DecimalFormat df = new DecimalFormat("#.00");
            //account.setBalance(df.format(Double.parseDouble(newBalance)));

            BigDecimal newBalance = account.getBalance().subtract(amount);
            account.setBalance(newBalance);

            logger.info("**** debitAccount *** updating account");
            updateAccount(account);
            logger.info("**** debitAccount *** updated account");

            return true;
        }
        return false;
    }

    @Override
    public boolean addWithdrawalAccount(PartnerBankInfoDto partnerBankInfoDto) {

        List<PartnerBankInfo> withdrawalAccounts = foodOrderingServiceRepository.findWithdrawalBankInfoByShop(partnerBankInfoDto.getShopId());
        logger.info("**** Existing account count "+withdrawalAccounts.size());
        if(withdrawalAccounts.size() > 0){
            return false;
        }
        try {
           Optional<Shop> optionalShop = foodOrderingServiceRepository.findShopById(partnerBankInfoDto.getShopId());

           if(optionalShop.isPresent()) {
               PartnerBankInfo partnerBankInfo = PartnerBankInfo.builder().id(partnerBankInfoDto.getId())
                       .shopId(partnerBankInfoDto.getShopId())
                       .bankName(partnerBankInfoDto.getBankName())
                       .bankAcc(partnerBankInfoDto.getBankAcc())
                       .bankBranch(partnerBankInfoDto.getBankBranch())
                       .bankAccType(partnerBankInfoDto.getBankAccType())
                       .bankAccHolder(partnerBankInfoDto.getBankAccHolder())
                       .bankRefNo("KasiFoodies-" + optionalShop.get().getShopName())
                       .isActive(true)
                       .dateCreated(getCurrentDateTimeFormatter())
                       .dateExpired(null)
                       .dateModified(null)
                       .build();
               foodOrderingServiceRepository.addWithdrawalAccount(partnerBankInfo);
               logger.info("Added account");
               return true;
           }
           throw new ShopNotFoundException("Shop not found ");
        } catch (ShopNotFoundException e) {
            logger.error(e.getMessage());
            return false;
        }

    }

    @Override
    public List<Customer> findActiveCstomers(String active) {
        return foodOrderingServiceRepository.findCustomerByStatus(active);
    }

    @Override
    public List<PartnerBankInfoDto> findAllWithdrawalBankInfo() {

        List<PartnerBankInfoDto> partnerBankInfoDtoList = new ArrayList<>();

        for(PartnerBankInfo partnerBankInfo : foodOrderingServiceRepository.findAllWithdrawalBankInfo()){

            PartnerBankInfoDto partnerBankInfoDto = PartnerBankInfoDto.builder()
                    .id(partnerBankInfo.getId())
                    .shopId(partnerBankInfo.getShopId())
                    .bankName(partnerBankInfo.getBankName())
                    .bankAcc(partnerBankInfo.getBankAcc())
                    .bankBranch(partnerBankInfo.getBankBranch())
                    .bankRefNo(partnerBankInfo.getBankRefNo())
                    .isActive(partnerBankInfo.isActive())
                    .bankAccHolder(partnerBankInfo.getBankAccHolder())
                    .bankAccType(partnerBankInfo.getBankAccType())
                    .dateCreated(partnerBankInfo.getDateCreated())
                    .dateExpired(partnerBankInfo.getDateExpired())
                    .dateModified(partnerBankInfo.getDateModified())
                    .build();

            partnerBankInfoDtoList.add(partnerBankInfoDto);
        }

        SimpleDateFormat sdf = new SimpleDateFormat("EEE MMM dd HH:mm:ss z yyyy", Locale.ENGLISH);

        Collections.sort(partnerBankInfoDtoList, (o1, o2) -> {
            try {
                Date d1 = sdf.parse(o1.getDateCreated());
                Date d2 = sdf.parse(o2.getDateCreated());
                return d2.compareTo(d1); // Descending (latest first)
            } catch (ParseException e) {
                e.printStackTrace();
                return 0;
            }
        });

        return partnerBankInfoDtoList;
    }

    @Override
    public List<PartnerBankInfoDto> findWithdrawalBankInfoByShop(String shopId) {
       List<PartnerBankInfo> partnerBankInfoList = foodOrderingServiceRepository.findWithdrawalBankInfoByShop(shopId);
        List<PartnerBankInfoDto> bankInfoDtoList = new ArrayList<>();


       for(PartnerBankInfo partnerBankInfo : partnerBankInfoList) {
           PartnerBankInfoDto partnerBankInfoDto = PartnerBankInfoDto.builder()
                   .id(partnerBankInfo.getId())
                   .shopId(partnerBankInfo.getShopId())
                   .bankName(partnerBankInfo.getBankName())
                   .bankAcc(partnerBankInfo.getBankAcc())
                   .bankBranch(partnerBankInfo.getBankBranch())
                   .bankRefNo(partnerBankInfo.getBankRefNo())
                   .isActive(partnerBankInfo.isActive())
                   .dateCreated(partnerBankInfo.getDateCreated())
                   .bankAccHolder(partnerBankInfo.getBankAccHolder())
                   .bankAccType(partnerBankInfo.getBankAccType())
                   .dateExpired(partnerBankInfo.getDateExpired())
                   .dateModified(partnerBankInfo.getDateModified())
                   .build();

           bankInfoDtoList.add(partnerBankInfoDto);
       }

       return bankInfoDtoList;
    }

    @Override
    public PartnerBankInfoDto findWithdrawalBankInfoByShopId(String shopId) {
        PartnerBankInfo partnerBankInfo = foodOrderingServiceRepository.findWithdrawalBankInfoByShopId(shopId);
        if(partnerBankInfo != null){

            PartnerBankInfoDto partnerBankInfoDto = PartnerBankInfoDto.builder()
                    .id(partnerBankInfo.getId())
                    .shopId(partnerBankInfo.getShopId())
                    .bankName(partnerBankInfo.getBankName())
                    .bankAcc(partnerBankInfo.getBankAcc())
                    .bankBranch(partnerBankInfo.getBankBranch())
                    .bankRefNo(partnerBankInfo.getBankRefNo())
                    .isActive(partnerBankInfo.isActive())
                    .dateCreated(partnerBankInfo.getDateCreated())
                    .bankAccHolder(partnerBankInfo.getBankAccHolder())
                    .bankAccType(partnerBankInfo.getBankAccType())
                    .dateExpired(partnerBankInfo.getDateExpired())
                    .dateModified(partnerBankInfo.getDateModified())
                    .build();


            return partnerBankInfoDto;
        }

        return new PartnerBankInfoDto();
    }

    @Override
    public List<WithdrawalRequestDto> findWithdrawalsLogInfoByShop(String shopId) {
        List<WithdrawalRequest> listOfWithdrawalRequest = foodOrderingServiceRepository.findWithdrawalsLogInfoByShop(shopId);
        List<WithdrawalRequestDto> withdrawalRequestDtoList = new ArrayList<>();
        WithdrawalRequestDto withdrawalRequestDto = null;

        for(WithdrawalRequest withdrawalRequest : listOfWithdrawalRequest){
            withdrawalRequestDto = WithdrawalRequestDto.builder()
                    .accountNumber(withdrawalRequest.getAccountNumber())
                    .balance(withdrawalRequest.getBalance())
                    .currentStatus(withdrawalRequest.getCurrentStatus())
                    .dateCreated(withdrawalRequest.getDateCreated())
                    .dateExpired(withdrawalRequest.getDateExpired())
                    .dateModified(withdrawalRequest.getDateModified())
                    .shopId(withdrawalRequest.getShopId())
                    .isDebited(withdrawalRequest.isDebited())
                    .isProcessed(withdrawalRequest.isProcessed())
                    .reference(withdrawalRequest.getReference())
                    .withdrawalAmount(withdrawalRequest.getWithdrawalAmount())
                    .build();


            withdrawalRequestDtoList.add(withdrawalRequestDto);


        }

        return withdrawalRequestDtoList;
    }

    @Override
    public boolean createWithdrawalRequest(WithdrawalRequestDto withdrawalRequestDto) {


       boolean isAccountDebited = debitAccount(withdrawalRequestDto.getAccountNumber(), withdrawalRequestDto.getWithdrawalAmount());

        withdrawalRequestDto.setDebited(isAccountDebited);
        withdrawalRequestDto.setDateCreated(getCurrentDateTimeFormatter());
        withdrawalRequestDto.setDateModified(getCurrentDateTimeFormatter());

        WithdrawalRequest withdrawalRequest = WithdrawalRequest.builder()
                .isDebited(withdrawalRequestDto.isDebited())
                .withdrawalAmount(withdrawalRequestDto.getWithdrawalAmount())
                .accountNumber(withdrawalRequestDto.getAccountNumber())
                .balance(withdrawalRequestDto.getBalance())
                .dateCreated(withdrawalRequestDto.getDateCreated())
                .dateExpired(withdrawalRequestDto.getDateExpired())
                .dateModified(withdrawalRequestDto.getDateModified())
                .shopId(withdrawalRequestDto.getShopId())
                .currentStatus(WithdrawalStatus.REQUESTED.name())
                .reference(withdrawalRequestDto.getReference())
                .build();


        boolean isWithdrawalRequestSucessful = foodOrderingServiceRepository.saveWithdrawalRequest(withdrawalRequest);

        return isWithdrawalRequestSucessful;

    }

    @Override
    public LoginResponseDto findShopByUsername(String username) {
        LoginResponseDto response = new LoginResponseDto();
        Shop shop = foodOrderingServiceRepository.findShopByUsername(username);

        if(shop != null){
            if(shop.isActive()){
                Account account = findAccountById(shop.getAccountId());
                if(account != null) {
                    response.setAccountNumber(account.getAccNumber());
                    response.setAuthenticated(true);
                    response.setSessionId(shop.getId());//TODO shopId as sessionId
                    response.setUsername(shop.getOwnerEmail());
                    response.setShopName(shop.getShopName());
                    response.setWithdrawalAccountSet(checkBankInfo(shop.getId()));//todo determine if partner have withdrawal acc set
                    response.setMessage("You are are loggedIn to your store " + username + " !");
                }
            }else {
                response.setUsername(shop.getShopName());
                response.setMessage(shop.getShopName()+" is not activated please find email sent and activate first!");
            }
        }else{
            response.setMessage("Uhh i hope you are not in the wrong store "+username+" !");
        }
        return response;
    }


    private boolean checkBankInfo(String shopId){
        PartnerBankInfoDto partnerBankInfoDto= findWithdrawalBankInfoByShopId(shopId);
        if(partnerBankInfoDto != null && partnerBankInfoDto.getId() != null){
            return true;
        }
        return false;
    }

    public List<ClientMenuView> getClientViewMenu(){
        List<ClientMenuView> listOfClientMenuView = new ArrayList<>();
        List<MenuItem> listOfMenuItems = findAllMenu();
        ClientMenuView clientMenuView = null;

        for(MenuItem menuItem : listOfMenuItems){
            clientMenuView = new ClientMenuView(menuItem.getId(), menuItem.getName(), menuItem.getDescription(), menuItem.getIsActive(),new ArrayList<>());

            listOfClientMenuView.add(clientMenuView);
        }

        System.out.println("listOfClientMenuView "+listOfClientMenuView.size());
        return listOfClientMenuView;
    }

    private byte[] getImage(InputStream inputStream){
        if(inputStream != null) {
            StringBuilder sb = new StringBuilder();

            BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));

            String line = null;
            try {
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
                String data = sb.toString();
                return Base64.getDecoder().decode(data);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return new byte[]{};

    }


    void SendMail(){

    }

    @Override
    public List<OrderHistoryDto> getOrderHistory(String customerId) {

        List<OrderHistory> orderHistoryList = foodOrderingServiceRepository.findOrderHistory(customerId);

        OrderHistoryDto orderHistoryDto = null;
        List<OrderHistoryDto> orderHistoryDtoList = new ArrayList<>();
//todo here
        for(OrderHistory orderHistory : orderHistoryList){
            orderHistoryDto = new OrderHistoryDto();

            orderHistoryDto.setId(orderHistory.getId());
            orderHistoryDto.setOrderDate(GET_DISPLAY_TIME_DAY(orderHistory.getPlaceOrder().getDate()));
            orderHistoryDto.setStoreName(getShopName(orderHistory.getPlaceOrder().getShopId()));

            MenuItem menuItem = null;
            MenuCategory menuCategory = null;

            for(Order order : orderHistory.getPlaceOrder().getListOfOrdersObj()){
                menuItem = findMenuItemById(order.getMenuItemId());
                menuCategory = findMenuCategoryById(menuItem.getCategoryId());

                orderHistoryDto.setMenuCategoryNames(menuCategory.getName());
                orderHistoryDto.setMenuDescriptions((menuItem.getDescription()));
                orderHistoryDto.setMenuNames(menuItem.getName());
                orderHistoryDto.setImage(menuItem.getImage());
            }


            orderHistoryDto.setUserId(orderHistory.getUserId());
            orderHistoryDto.setTotalMenuPrice(orderHistory.getPlaceOrder().getTotal());
            //todo might have to remove below obj from the payload
            orderHistoryDto.setPlaceOrder(orderHistory.getPlaceOrder());
            orderHistoryDto.setImage(getShopImage(orderHistory.getPlaceOrder().getCategoryId()));


            orderHistoryDtoList.add(orderHistoryDto);
        }

        SimpleDateFormat sdf = new SimpleDateFormat("EEE MMM dd HH:mm:ss z yyyy",Locale.ENGLISH);//"yyyy MMM EEE dd hh:mm a", Locale.ENGLISH);

        Collections.sort(orderHistoryDtoList, (o1, o2) -> {
            try {
                Date d1 = sdf.parse(o1.getOrderDate());
                Date d2 = sdf.parse(o2.getOrderDate());
                return d2.compareTo(d1); // Descending (latest first)
            } catch (ParseException e) {
                e.printStackTrace();
                return 0;
            }
        });

        return orderHistoryDtoList;
    }

    @Override
    public List<OrderStatusDetailsDto>  getOrderStatus(String customerId) {
        List<PlaceOrder> placeOrderList = foodOrderingServiceRepository.findAllOrdersByCustomerId(customerId);
        List<OrderStatusDetailsDto> orderStatusDetailsDtos = new ArrayList<>();
        OrderStatusDetailsDto orderStatusDto = null;


        for(PlaceOrder placeOrder : placeOrderList){
            orderStatusDto = new OrderStatusDetailsDto();
            orderStatusDto.setId(placeOrder.getId());
            try {
                //find shop info
               Shop shop = findShopById(placeOrder.getShopId()).get();
                orderStatusDto.setStoreName(shop.getShopName());
                orderStatusDto.setShopImage(shop.getImageDataLogoBin());
                orderStatusDto.setOrderStatus(placeOrder.getOrderStatus());
                MenuCategory menuCategory = findMenuCategoryById(placeOrder.getCategoryId());
                if(menuCategory != null) {
                    orderStatusDto.setCategoryName(menuCategory.getName());
                }else{
                    orderStatusDto.setCategoryName("N/A");
                }


                if(placeOrder.getOrderStatus() == null) {
                    orderStatusDto.setOrderStatus("Invalid");
                }
                //todo fix display date
                orderStatusDto.setOrderDate(GET_DISPLAY_TIME_DAY(placeOrder.getDate()));
                orderStatusDto.setOrderNumber(placeOrder.getOrderNumber());

            } catch (ShopNotFoundException e) {
                orderStatusDto.setOrderMessage("Shop not found");
            }

            orderStatusDetailsDtos.add(orderStatusDto);

        }

   /*     Collections.sort(orderStatusDetailsDtos, (o1, o2) -> {
            int num1 = extractOrderNumber(o1.getOrderNumber());
            int num2 = extractOrderNumber(o2.getOrderNumber());
            return Integer.compare(num2, num1); // Descending order
        });*/

        SimpleDateFormat sdf = new SimpleDateFormat("EEE MMM dd HH:mm:ss z yyyy", Locale.ENGLISH);

        Collections.sort(orderStatusDetailsDtos, (o1, o2) -> {
            try {
                Date d1 = sdf.parse(o1.getOrderDate());
                Date d2 = sdf.parse(o2.getOrderDate());
                return d2.compareTo(d1); // Descending (latest first)
            } catch (ParseException e) {
                e.printStackTrace();
                return 0;
            }
        });

        return orderStatusDetailsDtos;
    }

    @Override
    public OrderHistory createOrderHistory(OrderHistory orderHistory) {
        return foodOrderingServiceRepository.saveOrderHistory(orderHistory);
    }

    private String getCategoryMenuName(String catId){
        MenuCategory menuCategory = findMenuCategoryById(catId);
        if(menuCategory != null){
            return menuCategory.getName();
        }
        return "default name";
    }

    private MenuItem getMenuItem(String menuItemId){
        MenuItem menuItem =  findMenuItemById(menuItemId);
        if(menuItem!=null){
            return menuItem;
        }
        return menuItem;
    }
}