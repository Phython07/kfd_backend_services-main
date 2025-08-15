package za.co.cyber.systems.food.ordering.foodorderingservice.repo;

import com.mongodb.client.result.DeleteResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Repository;
import za.co.cyber.systems.food.ordering.foodorderingservice.exceptions.ShopNotFoundException;
import za.co.cyber.systems.food.ordering.foodorderingservice.model.*;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static com.mongodb.client.model.Filters.gte;
import static java.util.Optional.ofNullable;
import static org.springframework.data.mongodb.core.query.Criteria.where;
import static org.springframework.data.mongodb.core.query.Query.query;
import static org.springframework.data.mongodb.core.query.Update.update;

@Repository
public class FoodOrderingServiceRepository implements IFoodOrderingServiceRepository {

    private final MongoTemplate mongoTemplate;
    private static final String MENU_ITEM_COLLECTION = "menuitem";
    private static final String MENU_CATEGORY_COLLECTION = "menucategory";
    private static final String SHOP_COLLECTION = "shop";
    private static final String STORE_OWNER_COLLECTION = "storeowner";
    private static final String CUSTOMER_OWNER_COLLECTION = "customerowner";
    private static final String SUB_MENU_COLLECTION = "submenu";
    private static final String ORDER_COLLECTION = "order";

    private static final String PLACE_ORDER_COLLECTION = "placeorder";
    private static final String ORDER_MANAGER_COLLECTION = "ordermanager";
    private static final String PARTNER_BANK_INFO_COLLECTION = "partnerbankinfo";
    private static final String ACCOUNT_COLLECTION = "account";
    private static final String CUSTOMER_COLLECTION = "customer";
    private static final String COURIER_COLLECTION = "courier";
    private static final String APP_MANAGER_COLLECTION = "appmanager";

    private static final String ORDER_HISTORY_COLLECTION = "orderhistory";

    private static final String ORDER_STATUS_INFO_COLLECTION = "orderstatusinfo";
    private static final String WITHDRAWAL_REQUEST_COLLECTION = "withdrawalrequest";

    //private final Clock clock;

    @Autowired
    public FoodOrderingServiceRepository(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
        //this.clock = clock;
    }


    @Override
    public MenuItem saveMenu(MenuItem menuItem) {
        return mongoTemplate.save(menuItem, MENU_ITEM_COLLECTION);
    }

    @Override
    public MenuCategory saveMenuCategory(MenuCategory menuCategory) {
        return mongoTemplate.save(menuCategory, MENU_CATEGORY_COLLECTION);
    }


    @Override
    public Shop saveShop(Shop shop) {
        return mongoTemplate.save(shop, SHOP_COLLECTION);
    }

    @Override
    public StoreOwner saveStoreOwner(StoreOwner storeOwner) {
        return mongoTemplate.save(storeOwner, STORE_OWNER_COLLECTION);
    }

    @Override
    public CustomerOwner saveCustomerOwner(CustomerOwner customerOwner) {
        return mongoTemplate.save(customerOwner, CUSTOMER_OWNER_COLLECTION);
    }

    @Override
    public List<Order> findAllOrders() {
        return mongoTemplate.findAll(Order.class, ORDER_COLLECTION);
    }

    @Override
    public Shop findVerificationCodeByShopName(String verificationCode) {
        return mongoTemplate.findOne(query(where("verificationCode").is(verificationCode)), Shop.class, SHOP_COLLECTION);
    }

    @Override
    public List<PlaceOrder> findAllOrdersByStatus(String status) {
        LocalDateTime todayStart = LocalDateTime.now();
        // Define the formatter
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        // Format the date
        String currentDate = todayStart.format(formatter);

        Criteria criteria1 = where("orderStatus").is(status).and("checkdate").is(currentDate);
        return mongoTemplate.find(query(criteria1),PlaceOrder.class, PLACE_ORDER_COLLECTION);
    }

    @Override
    public List<PlaceOrder> findAllOrdersByCustomerId(String customerId) {
        LocalDate todayStart = LocalDate.now();

        // Start and end of that day
        LocalDateTime startOfDay = todayStart.atStartOfDay();
        LocalDateTime endOfDay = todayStart.atTime(LocalTime.MAX);

        // Convert to java.util.Date for MongoDB
        Date startDate = Date.from(startOfDay.atZone(ZoneId.systemDefault()).toInstant());
        Date endDate = Date.from(endOfDay.atZone(ZoneId.systemDefault()).toInstant());

        Criteria criteria1 = where("userId").is(customerId)
                .and("orderStatus")
                .nin("ORDER_COMPLETED_FINAL")
                .and("checkdate").gte(startDate).lte(endDate);

        List<PlaceOrder> listOfOrders = mongoTemplate.find(query(criteria1),PlaceOrder.class, PLACE_ORDER_COLLECTION);
        return listOfOrders;
    }




    @Override
    public List<PlaceOrder> findAllLastThirtyOrdersByStatus(String status) {
        LocalDate todayStart = LocalDate.now();
        LocalDate thirtyDaysAgo = todayStart.minus(30, ChronoUnit.DAYS);

        LocalDateTime startOfDay = thirtyDaysAgo.atStartOfDay(); // 00:00:00
        LocalDateTime endOfDay = todayStart.atTime(LocalTime.MAX); // 23:59:59.999999999

        Date startDate = Date.from(startOfDay.atZone(ZoneId.systemDefault()).toInstant());
        Date endDate = Date.from(endOfDay.atZone(ZoneId.systemDefault()).toInstant());


        Criteria criteria1 = Criteria.where("orderStatus").in(status,"CUSTOMER_DELIVERY_COMPLETED","CUSTOMER_COLLECTED").and("checkdate").gte(startDate).lte(endDate);
        Query query = new Query(criteria1);
        return mongoTemplate.find(query, PlaceOrder.class, PLACE_ORDER_COLLECTION);
    }

    @Override
    public PlaceOrder placeOrder(PlaceOrder placeOrder) {
        return mongoTemplate.save(placeOrder, PLACE_ORDER_COLLECTION);
    }


    private String getCurrentDate(){
        LocalDateTime todayStart = LocalDateTime.now();
        // Define the formatter
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        // Format the date
        String currentDate = todayStart.format(formatter);

        return currentDate;
    }
    @Override
    public List<PlaceOrder> findAllPlacedOrdersByShopId(String shopId) {

        Criteria criteria1 = where("shopId").is(shopId).and("checkdate").gte(getCurrentDate());
        return mongoTemplate.find(query(criteria1),PlaceOrder.class, PLACE_ORDER_COLLECTION);

    }

    @Override
    public List<PlaceOrder> findOrdersWaitingDelivery() {
        //todo disply orders by radius
        LocalDate todayStart = LocalDate.now();

        // Start and end of that day
        LocalDateTime startOfDay = todayStart.atStartOfDay(); // 2025-07-07T00:00:00
        LocalDateTime endOfDay = todayStart.atTime(LocalTime.MAX);

        // Convert to java.util.Date for MongoDB
        Date startDate = Date.from(startOfDay.atZone(ZoneId.systemDefault()).toInstant());
        Date endDate = Date.from(endOfDay.atZone(ZoneId.systemDefault()).toInstant());



        Criteria criteria1 = where("checkdate").gte(startDate).lte(endDate).and("orderStatus").is("WAITING_DELIVERY_PICKUP");
        return mongoTemplate.find(query(criteria1),PlaceOrder.class, PLACE_ORDER_COLLECTION);
    }

    @Override
    public List<PlaceOrder> findAllPlacedOrdersByShopIdAndStatus(String shopId, String status) {
        LocalDate todayStart = LocalDate.now();

        // Start and end of that day
        LocalDateTime startOfDay = todayStart.atStartOfDay(); // 2025-07-07T00:00:00
        LocalDateTime endOfDay = todayStart.atTime(LocalTime.MAX);

        // Convert to java.util.Date for MongoDB
        Date startDate = Date.from(startOfDay.atZone(ZoneId.systemDefault()).toInstant());
        Date endDate = Date.from(endOfDay.atZone(ZoneId.systemDefault()).toInstant());

        Criteria criteria1 = where("shopId").is(shopId).and("orderStatus").is(status).and("checkdate").gte(startDate).lte(endDate);

        if(status.equalsIgnoreCase("AWAITING_PICKUP")){
           /* Criteria awaitingCriteria = where("orderStatus").is("AWAITING_DELIVERY_COLLECTION")
                    .orOperator(Criteria.where("orderStatus").is("WAITING_DELIVERY_PICKUP"));*/
            criteria1 = where("shopId").is(shopId).and("checkdate").gte(startDate).lte(endDate).
                    orOperator(Criteria.where("orderStatus").is("WAITING_DELIVERY_PICKUP"),
                               Criteria.where("orderStatus").is("WAITING_CUSTOMER_PICKUP"),
                               Criteria.where("orderStatus").is("DELIVERY_IN_PROGRESS"));

            Query q = new Query();
            q.addCriteria(criteria1);
            List<PlaceOrder> placeOrderList = mongoTemplate.find(q, PlaceOrder.class, PLACE_ORDER_COLLECTION);
            return placeOrderList;

        }else if(status.equalsIgnoreCase("ORDER_COMPLETED")){
            //when shop owner press Done tab then we must orders status where CUSTOMER_COLLECTED and

            criteria1 = Criteria.where("shopId").is(shopId).and("checkdate").gte(startDate).lte(endDate)
                    .and("orderStatus")
                    .in("ORDER_COMPLETED_FINAL","CUSTOMER_DELIVERY_COMPLETED","CUSTOMER_COLLECTED");

        }
        List<PlaceOrder> placeOrderList = mongoTemplate.find(query(criteria1), PlaceOrder.class, PLACE_ORDER_COLLECTION);
        return placeOrderList;
    }

    @Override
    public MenuItem findMenuItemNameById(String menuItemId) {
        return mongoTemplate.findOne(query(where("id").is(menuItemId)), MenuItem.class, MENU_ITEM_COLLECTION);
    }

    @Override
    public List<PlaceOrder> findOrdersByOrderNumber(String orderNumber, String shopId) {
        return mongoTemplate.find(query(where("orderNumber").is(orderNumber).and("shopId").is(shopId)), PlaceOrder.class, PLACE_ORDER_COLLECTION);
    }

    @Override
    public long findOrderCountByShopId(String shopId, String orderStatus) {
        // Prepare today's date at start of day and end of day
        LocalDateTime todayStart = LocalDateTime.now();
        // Define the formatter
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        // Format the date
        String currentDate = todayStart.format(formatter);

        return mongoTemplate.count(query(where("shopId").is(shopId).and("orderStatus").is("NEW").and("checkdate").is(currentDate)), PlaceOrder.class, PLACE_ORDER_COLLECTION);
    }

    @Override
    public OrderManager saveOrderManager(OrderManager orderManager) {
        return mongoTemplate.save(orderManager, ORDER_MANAGER_COLLECTION);
    }

    @Override
    public PartnerBankInfo addWithdrawalAccount(PartnerBankInfo partnerBankInfo) {
        return mongoTemplate.save(partnerBankInfo, PARTNER_BANK_INFO_COLLECTION);
    }

    @Override
    public OrderManager updateOrderManager(OrderManager orderManager, String shopId, String currentDate) {

        Update currentCounterUpdate = update("currentCounter", orderManager.getCurrentCounter()).set("currentBalance", orderManager.getCurrentBalance());

        return mongoTemplate.findAndModify(query(where("shopId").is(shopId).and("currentDate").is(currentDate)), currentCounterUpdate, OrderManager.class, ORDER_MANAGER_COLLECTION);

    }

    @Override
    public OrderManager updateOrderManager(OrderManager orderManager) {
        Update currentCounterUpdate = update("currentCounter", orderManager.getCurrentCounter()).set("currentBalance", orderManager.getCurrentBalance());

        return mongoTemplate.findAndModify(query(where("shopId").is("").and("currentDate").is("currentDate")), currentCounterUpdate, OrderManager.class, ORDER_MANAGER_COLLECTION);
    }

    @Override
    public OrderManager findByShopIdAndDate(String shopId, String date) {
        Query findByShopIdAndDateQuery = query(where("shopId").is(shopId).and("currentDate").is(date));
        return mongoTemplate.findOne(findByShopIdAndDateQuery, OrderManager.class, ORDER_MANAGER_COLLECTION);
    }

    @Override
    public boolean removeAccount(String idNumber) {
        DeleteResult deleteResult = mongoTemplate.remove(query(where("idNo").is(idNumber)), Customer.class, CUSTOMER_COLLECTION);
        return deleteResult.wasAcknowledged();
    }

    @Override
    public Account updateAccount(Account account) {
        Update balanceUpdate = update("balance", account.getBalance()).set("dateModified", account.getDateModified());

        return mongoTemplate.findAndModify(query(where("accNumber").is(account.getAccNumber())), balanceUpdate, Account.class, ACCOUNT_COLLECTION);
    }

    @Override
    public Account createAccount(Account account) {
        return mongoTemplate.save(account, ACCOUNT_COLLECTION);
    }

    @Override
    public List<Account> findAllAccounts() {
        return mongoTemplate.findAll(Account.class, ACCOUNT_COLLECTION);
    }

    @Override
    public Account findAccountByUserType(String userType) {
        Query query = query(where("userType").is(userType));
        return mongoTemplate.findOne(query, Account.class, ACCOUNT_COLLECTION);
    }

    @Override
    public List<Account> findAllAccountByUserType(String userType) {
        Query query = query(where("userType").is(userType));
        return mongoTemplate.find(query, Account.class, ACCOUNT_COLLECTION);
    }

    @Override
    public Courier verifyCourierByVerificationCode(String verificationCode) {
        return mongoTemplate.findOne(query(where("verificationCode").is(verificationCode)), Courier.class, COURIER_COLLECTION);

    }

    @Override
    public Customer verifyCustomerByVerificationCode(String verificationCode) {
        return mongoTemplate.findOne(query(where("verificationCode").is(verificationCode)), Customer.class, CUSTOMER_COLLECTION);

    }

    @Override
    public Account findAccountByUserId(String userId) {
        Query query = query(where("userId").is(userId));
        return mongoTemplate.findOne(query, Account.class, ACCOUNT_COLLECTION);
    }

    @Override
    public Account findAccountById(String id) {
        Query query = query(where("id").is(id));
        return mongoTemplate.findOne(query, Account.class, ACCOUNT_COLLECTION);
    }

    @Override
    public Account findAccountByAccountNumber(String accountNumber) {
        Query query = query(where("accNumber").is(accountNumber));
        return mongoTemplate.findOne(query, Account.class, ACCOUNT_COLLECTION);
    }

    @Override
    public Customer updateCustomer(Customer customer, String id) {
        Query query = query(where("id").is(id));

        Update accountIdUpdate = update("accountId", customer.getAccountId()).set("dateModified", customer.getDateModified());

        Customer updatedCustomer = mongoTemplate.findAndModify(query, accountIdUpdate, Customer.class, CUSTOMER_COLLECTION);

        return updatedCustomer;
    }

    @Override
    public Courier updateCourier(Courier courier, String id) {
        Query query = query(where("id").is(id));

        Update accountIdUpdate = update("accountId", courier.getAccountId()).set("dateModified", courier.getDateModified());

        Courier updatedCourier = mongoTemplate.findAndModify(query, accountIdUpdate, Courier.class, COURIER_COLLECTION);

        return updatedCourier;
    }

    @Override
    public Courier createCourier(Courier courier) {
        return mongoTemplate.save(courier, COURIER_COLLECTION);
    }

    @Override
    public List<Courier> findAllCouriers() {
        return mongoTemplate.findAll(Courier.class, COURIER_COLLECTION);
    }

    @Override
    public Courier findCourierByFirstLastName(String firstName, String lastName) {
        Query query = query(where("firstname").is(firstName).and("lastname").is(lastName));
        return mongoTemplate.findOne(query, Courier.class, COURIER_COLLECTION);
    }

    @Override
    public Courier findCourierById(String id) {
        Query query = query(where("id").is(id));
        return mongoTemplate.findOne(query, Courier.class, COURIER_COLLECTION);
    }

    @Override
    public Courier findCourierByIdNumber(String idNumber) {
        Query query = query(where("courierId").is(idNumber));
        return mongoTemplate.findOne(query, Courier.class, COURIER_COLLECTION);
    }

    @Override
    public AppManager createAppManager(AppManager appManager) {
        return mongoTemplate.save(appManager, APP_MANAGER_COLLECTION);
    }

    @Override
    public AppManager updateAppManager(AppManager appManager, String id) {
        Query query = query(where("id").is(id));

        Update accountIdUpdate = update("accountId", appManager.getAccountId()).set("dateModified", appManager.getDateModified());

        AppManager updatedAppManager = mongoTemplate.findAndModify(query, accountIdUpdate, AppManager.class, APP_MANAGER_COLLECTION);

        return updatedAppManager;
    }

    @Override
    public List<AppManager> findAllAppManagers() {
        return mongoTemplate.findAll(AppManager.class, APP_MANAGER_COLLECTION);
    }

    @Override
    public AppManager findAppManagerByAccountId(String accountId) {
        Query query = query(where("accountId").is(accountId));
        return mongoTemplate.findOne(query, AppManager.class, APP_MANAGER_COLLECTION);
    }

    @Override
    public AppManager findAppManagerById(String id) {
        Query query = query(where("id").is(id));
        return mongoTemplate.findOne(query, AppManager.class, APP_MANAGER_COLLECTION);
    }

    @Override
    public AppManager findAppManagerByIdNumber(String managerId) {
        Query query = query(where("managerId").is(managerId));
        return mongoTemplate.findOne(query, AppManager.class, APP_MANAGER_COLLECTION);
    }

    @Override
    public String findAppManagerBalance(String appManagerId) {
        Query query = query(where("managerId").is(appManagerId));
        AppManager appManager = mongoTemplate.findOne(query, AppManager.class, APP_MANAGER_COLLECTION);
        if (appManager != null) {
            String accountId = appManager.getAccountId();
            Account account = findAccountById(accountId);

            if (account != null) {
                return account.getBalance().toString();
            }
        }
        return "-1";
    }

    @Override
    public Customer createCustomer(Customer customer) {
        return mongoTemplate.save(customer, CUSTOMER_COLLECTION);
    }

    @Override
    public List<Customer> findAllCustomers() {
        return mongoTemplate.findAll(Customer.class, CUSTOMER_COLLECTION);
    }


    @Override
    public List<Customer> findAllUnVerifiedCustomers() {
        Query query = query(where("verificationCode").ne(null));


        return mongoTemplate.find(query, Customer.class, CUSTOMER_COLLECTION);
    }

    @Override
    public List<Shop> findAllUnVerifiedShops() {
        Query query = query(where("verificationCode").ne(null));

        return mongoTemplate.find(query, Shop.class, SHOP_COLLECTION);
    }

    @Override
    public Customer findCustomerByEmail(String email) {
        Query query = query(where("email").is(email));
        return mongoTemplate.findOne(query, Customer.class, CUSTOMER_COLLECTION);
    }

    @Override
    public Shop findShopByEmail(String email) {
        Query query = query(where("ownerEmail").is(email));
        return mongoTemplate.findOne(query, Shop.class, SHOP_COLLECTION);
    }

    @Override
    public Customer findCustomerByFirstLastName(String firstname, String lastName) {
        Query query = query(where("firstname").is(firstname).and("lastname").is(lastName));

        return mongoTemplate.findOne(query, Customer.class, CUSTOMER_COLLECTION);
    }

    @Override
    public Customer findCustomerById(String id) {
        Query query = query(where("id").is(id));
        return mongoTemplate.findOne(query, Customer.class, CUSTOMER_COLLECTION);
    }

    @Override
    public Customer findCustomerByIdNumber(String idNumber) {
        Query query = query(where("customerId").is(idNumber));

        return mongoTemplate.findOne(query, Customer.class, CUSTOMER_COLLECTION);
    }

    @Override
    public PlaceOrder findOrdersByOrderNumberAndStatus(String orderNumber, String status, String shopId) {
        LocalDate todayStart = LocalDate.now();

        // Start and end of that day
        LocalDateTime startOfDay = todayStart.atStartOfDay(); // 2025-07-07T00:00:00
        LocalDateTime endOfDay = todayStart.atTime(LocalTime.MAX);

        // Convert to java.util.Date for MongoDB
        Date startDate = Date.from(startOfDay.atZone(ZoneId.systemDefault()).toInstant());
        Date endDate = Date.from(endOfDay.atZone(ZoneId.systemDefault()).toInstant());
        PlaceOrder placeOrder = mongoTemplate.findAndModify(query(where("orderNumber").is(orderNumber).and("shopId").is(shopId).and("checkdate").gte(startDate).lte(endDate)),
                                 update("orderStatus", OrderStatusEnum.valueOf(status)), PlaceOrder.class, PLACE_ORDER_COLLECTION);
        return placeOrder;
    }


    @Override
    public List<MenuItem> findMenuItemByShopId(String shopId, String categoryId) {
        return mongoTemplate.find(query(where("shopId").is(shopId).and("categoryId").is(categoryId)), MenuItem.class, MENU_ITEM_COLLECTION);
    }

    @Override
    public List<MenuItem> findMenuItemByCategoryId(String categoryId) {
        return mongoTemplate.find(query(where("categoryId").is(categoryId)), MenuItem.class, MENU_ITEM_COLLECTION);

    }


    @Override
    public Optional<Shop> findShopById(String shopId) throws ShopNotFoundException {
        return ofNullable(mongoTemplate.findOne(query(where("id").is(shopId)), Shop.class, SHOP_COLLECTION));

    }

    @Override
    public List<PartnerBankInfo> findWithdrawalBankInfoByShop(String shopId) {
        return mongoTemplate.find(query(where("shopId").is(shopId)), PartnerBankInfo.class, PARTNER_BANK_INFO_COLLECTION);
    }

    @Override
    public PartnerBankInfo findWithdrawalBankInfoByShopId(String shopId) {
        return mongoTemplate.findOne(query(where("shopId").is(shopId)), PartnerBankInfo.class, PARTNER_BANK_INFO_COLLECTION);    }

    @Override
    public List<WithdrawalRequest> findWithdrawalsLogInfoByShop(String shopId) {
        return mongoTemplate.find(query(where("shopId").is(shopId)), WithdrawalRequest.class, WITHDRAWAL_REQUEST_COLLECTION);
    }

    @Override
    public List<PartnerBankInfo> findAllWithdrawalBankInfo() {
        return mongoTemplate.findAll(PartnerBankInfo.class, PARTNER_BANK_INFO_COLLECTION);
    }

    @Override
    public Shop findShopByUsername(String username) {
        return mongoTemplate.findOne(query(where("ownerEmail").is(username)), Shop.class, SHOP_COLLECTION);
    }

    @Override
    public Customer findCustomerByUsername(String username) {
        return mongoTemplate.findOne(query(where("email").is(username)), Customer.class, CUSTOMER_COLLECTION);
    }

    @Override
    public Customer findCustomerByCredentials(String username, String password) {
        return mongoTemplate.findOne(query(where("email").is(username).and("secret").is(password)), Customer.class, CUSTOMER_COLLECTION);

    }

    @Override
    public Courier findCourierByUsername(String username) {
        return mongoTemplate.findOne(query(where("email").is(username)), Courier.class, COURIER_COLLECTION);
    }

    @Override
    public Order saveOrder(Order order) {
        return mongoTemplate.save(order, ORDER_COLLECTION);
    }

    @Override
    public OrderHistory saveOrderHistory(OrderHistory orderHistory) {
        return mongoTemplate.save(orderHistory, ORDER_HISTORY_COLLECTION);
    }

    @Override
    public Optional<MenuItem> findMenuByName(String menuName) {
        return ofNullable(mongoTemplate.findOne(query(where("name").is(menuName)), MenuItem.class, MENU_ITEM_COLLECTION));
    }


    @Override
    public Optional<MenuCategory> findMenuCategoryByName(String menuName) {
        return ofNullable(mongoTemplate.findOne(query(where("name").is(menuName)), MenuCategory.class, MENU_CATEGORY_COLLECTION));
    }

    @Override
    public Optional<MenuItem> findMenuItemById(String id) {
        return ofNullable(mongoTemplate.findOne(query(where("id").is(id)), MenuItem.class, MENU_ITEM_COLLECTION));
    }

    @Override
    public Optional<Shop> findShopByName(String shopName) {
        return ofNullable(mongoTemplate.findOne(query(where("shopName").is(shopName)), Shop.class, SHOP_COLLECTION));
    }

    @Override
    public Optional<MenuItem> findMenuById(String menuId) {
        return ofNullable(mongoTemplate.findOne(query(where("id").is(menuId)), MenuItem.class, MENU_ITEM_COLLECTION));
    }


    @Override
    public List<MenuItem> findAllMenu() {
        return mongoTemplate.findAll(MenuItem.class, MENU_ITEM_COLLECTION);
    }

    @Override
    public List<MenuCategory> findAllMenuCategory() {
        return mongoTemplate.findAll(MenuCategory.class, MENU_CATEGORY_COLLECTION);
    }

    @Override
    public MenuCategory findMenuCategoryById(String id) {
        return mongoTemplate.findOne(query(where("id").is(id)), MenuCategory.class, MENU_CATEGORY_COLLECTION);
    }

    @Override
    public List<Shop> findAllShop() {
        return mongoTemplate.findAll(Shop.class, SHOP_COLLECTION);
    }

    @Override
    public List<Customer> findCustomerByStatus(String active) {
        return mongoTemplate.find(query(where("isActive").is(active)), Customer.class, CUSTOMER_COLLECTION);
    }

    @Override
    public List<OrderHistory> findOrderHistory(String customerId) {

        ZoneId zone = ZoneId.systemDefault();
        ZonedDateTime now = ZonedDateTime.now(zone);
        ZonedDateTime sixDaysAgoStart = now.minusDays(6).toLocalDate().atStartOfDay(zone);

// Convert to java.util.Date for MongoDB
        Date startDate = Date.from(sixDaysAgoStart.toInstant());
        Date endDate = Date.from(now.toInstant()); // current time

        Criteria criteria = Criteria.where("checkdate").ne(null)
                .and("userId").is(customerId)
                .andOperator(
                        Criteria.where("checkdate").gte(startDate),
                        Criteria.where("checkdate").lte(endDate)
                );

        //Criteria criteria1 = where("shopId").is(shopId).and("orderStatus").is(status).and("checkdate").gte(startDate).lte(endDate);

       // Criteria criteria1 = Criteria.where("userId").is(customerId);//.and("checkdate").gte(startDate).lte(endDate);
                                      //.and("orderStatus")
                //.in("ORDER_COMPLETED_FINAL","CUSTOMER_DELIVERY_COMPLETED","CUSTOMER_COLLECTED");
        Query query = new Query(criteria);


        List<OrderHistory> listOfOrderHistory = mongoTemplate.find(query, OrderHistory.class, ORDER_HISTORY_COLLECTION);
        return listOfOrderHistory;

    }


    @Override
    public List<OrderStatusDetails> findOrderStatus(String customerId) {
        return mongoTemplate.find(query(where("userId").is(customerId)), OrderStatusDetails.class, ORDER_STATUS_INFO_COLLECTION);
    }

    @Override
    public MenuItem updateMenu(MenuItem updatedMenuItem, String menuId) {
        MenuItem menuItem = mongoTemplate.findOne(query(where("id").is(menuId)), MenuItem.class, MENU_ITEM_COLLECTION);
        assert menuItem != null;
        menuItem.setIsActive(updatedMenuItem.getIsActive());
        menuItem.setDescription(updatedMenuItem.getDescription());
        menuItem.setName(updatedMenuItem.getName());
        menuItem.setShopName(updatedMenuItem.getShopName());
        menuItem.setPrice(updatedMenuItem.getPrice());
        menuItem.setCategoryId(updatedMenuItem.getCategoryId());
        menuItem.setShopId(updatedMenuItem.getShopId());

        return mongoTemplate.save(menuItem, MENU_ITEM_COLLECTION);
    }

    @Override
    public MenuItem uploadMenuItemImage(String shopId, String categoryId,String menuItemId) {
        MenuItem menuItem = mongoTemplate.findOne(query(where("shopId").is(shopId).and("categoryId").is(categoryId).and("id").is(menuItemId)), MenuItem.class, MENU_ITEM_COLLECTION);
        if (menuItem != null) {
            menuItem.setIsActive(menuItem.getIsActive());
            menuItem.setDescription(menuItem.getDescription());
            menuItem.setName(menuItem.getName());
            menuItem.setShopName(menuItem.getShopName());
            menuItem.setPrice(menuItem.getPrice());
            menuItem.setCategoryId(menuItem.getCategoryId());
            menuItem.setShopId(menuItem.getShopId());
            return mongoTemplate.save(menuItem, MENU_ITEM_COLLECTION);
        }

        return null;
    }

    public Shop updateShop(Shop updatedShop, String shopId){
        Query query = query(where("id").is(shopId));

        Update accountIdUpdate = update("accountId", updatedShop.getAccountId());

        return mongoTemplate.findAndModify(query, accountIdUpdate, Shop.class, SHOP_COLLECTION);
    }

    @Override
    public PlaceOrder updatePlacedOrder(String orderStatus, String id, Date date) {

        LocalDate todayStart = LocalDate.now();

        // Start and end of that day
        LocalDateTime startOfDay = todayStart.atStartOfDay(); // 2025-07-07T00:00:00
        LocalDateTime endOfDay = todayStart.atTime(LocalTime.MAX);

        // Convert to java.util.Date for MongoDB
        Date startDate = Date.from(startOfDay.atZone(ZoneId.systemDefault()).toInstant());
        Date endDate = Date.from(endOfDay.atZone(ZoneId.systemDefault()).toInstant());

        Query query = query(where("id").is(id).and("checkdate").is(date));

        Update accountIdUpdate = update("orderStatus", orderStatus);

        return mongoTemplate.findAndModify(query, accountIdUpdate, PlaceOrder.class, PLACE_ORDER_COLLECTION);
    }

    @Override
    public OrderHistory createOrderHistory(OrderHistory orderHistory) {
        return mongoTemplate.save(orderHistory, ORDER_HISTORY_COLLECTION);

    }

    @Override
    public OrderStatusDetails createOrderStatusInfo(OrderStatusDetails info) {
        return mongoTemplate.save(info, ORDER_STATUS_INFO_COLLECTION);
    }

    @Override
    public boolean saveWithdrawalRequest(WithdrawalRequest withdrawalRequest) {
        WithdrawalRequest wr = mongoTemplate.save(withdrawalRequest, WITHDRAWAL_REQUEST_COLLECTION);
        if(wr!=null){
            return true;
        }
        return false;
    }

    /*
    Update currentCounterUpdate = update("currentCounter", orderManager.getCurrentCounter()).set("currentBalance", orderManager.getCurrentBalance());
        return mongoTemplate.findAndModify(query(where("shopId").is("").and("currentDate").is("currentDate")), currentCounterUpdate,OrderManager.class,ORDER_MANAGER_COLLECTION);
   @Override
    public SubMenu updateSubMenu(SubMenu updateSubMenu,String id){
        SubMenu subMenu = mongoTemplate.findOne(query(where("id").is(id)), SubMenu.class, SUB_MENU_COLLECTION);
        subMenu.setId(subMenu.getId());
        subMenu.setActive(updateSubMenu.isActive());
        subMenu.setDescription(updateSubMenu.getDescription());
        subMenu.setName(updateSubMenu.getName());
        subMenu.setPrice(updateSubMenu.getPrice());
        return mongoTemplate.save(subMenu, SUB_MENU_COLLECTION);
    }*/

}
