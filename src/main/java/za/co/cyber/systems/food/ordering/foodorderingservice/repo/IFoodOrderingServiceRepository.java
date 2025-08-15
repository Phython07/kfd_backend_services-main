package za.co.cyber.systems.food.ordering.foodorderingservice.repo;
import org.springframework.data.mongodb.core.query.Criteria;
import za.co.cyber.systems.food.ordering.foodorderingservice.dto.PartnerBankInfoDto;
import za.co.cyber.systems.food.ordering.foodorderingservice.dto.WithdrawalRequestDto;
import za.co.cyber.systems.food.ordering.foodorderingservice.exceptions.ShopNotFoundException;
import za.co.cyber.systems.food.ordering.foodorderingservice.model.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.springframework.data.mongodb.core.query.Criteria.where;

public interface IFoodOrderingServiceRepository{


    public MenuItem saveMenu(MenuItem menuItem);
    public Shop saveShop(Shop shop);
    public StoreOwner saveStoreOwner(StoreOwner storeOwner);
    public CustomerOwner saveCustomerOwner(CustomerOwner customerOwner);
    public List<Order> findAllOrders();

    public MenuCategory saveMenuCategory(MenuCategory menuCategory);
    public Optional<MenuCategory> findMenuCategoryByName(String menuName);
    public Optional<MenuItem> findMenuItemById(String id);

    public List<MenuCategory> findAllMenuCategory();

    public MenuCategory findMenuCategoryById(String id);
    public Shop findVerificationCodeByShopName(String shopName);

    public Optional<MenuItem> findMenuByName(String menuName);
    public Optional<Shop> findShopByName(String shopName);
    public Optional<MenuItem> findMenuById(String menuId);
    public List<PlaceOrder> findOrdersByOrderNumber(String orderNumber, String shopId);
    public List<PlaceOrder> findAllOrdersByStatus(String status);

    public List<PlaceOrder> findAllOrdersByCustomerId(String customerId);




    public List<PlaceOrder> findAllLastThirtyOrdersByStatus(String status);

    public PlaceOrder placeOrder(PlaceOrder placeOrder);

    public List<PlaceOrder> findAllPlacedOrdersByShopId(String shopId);
    public List<PlaceOrder> findAllPlacedOrdersByShopIdAndStatus(String shopId,String status);
    public List<PlaceOrder> findOrdersWaitingDelivery();
    public MenuItem findMenuItemNameById(String menuItemId) ;

    public List<MenuItem> findAllMenu();
    public List<Shop> findAllShop();

    public Order saveOrder(Order order);

    public OrderHistory saveOrderHistory(OrderHistory orderHistory);

    public PlaceOrder updatePlacedOrder(String orderStatus, String orderNumber, Date date);

    public MenuItem updateMenu(MenuItem updateMenuItem, String name);

    public MenuItem uploadMenuItemImage(String shopId, String categoryId,String menuItemId);

    public PlaceOrder findOrdersByOrderNumberAndStatus(String orderNumber, String status, String shopId);

    public List<MenuItem> findMenuItemByShopId(String shopId, String categoryId);
    public List<MenuItem> findMenuItemByCategoryId(String categoryId);

    public Optional<Shop> findShopById(String shopId) throws ShopNotFoundException;
    public Shop findShopByUsername(String username);

    public long findOrderCountByShopId(String shopId,String orderStatus);

    public OrderManager saveOrderManager(OrderManager orderManager);
    OrderManager updateOrderManager(OrderManager orderManager, String shopId, String date);
    OrderManager updateOrderManager(OrderManager orderManager);
    public OrderManager findByShopIdAndDate(String shopId, String date);



    public PartnerBankInfo addWithdrawalAccount(PartnerBankInfo partnerBankInfo);

    List<PartnerBankInfo> findWithdrawalBankInfoByShop(String shopId);
    PartnerBankInfo findWithdrawalBankInfoByShopId(String shopId);

    List<WithdrawalRequest> findWithdrawalsLogInfoByShop(String shopId);

    List<PartnerBankInfo> findAllWithdrawalBankInfo();


    public Account updateAccount(Account account);

    public Account createAccount(Account account);

    List<Account> findAllAccounts();

    Account findAccountByUserType(String userType);

    Account findAccountByUserId(String userId);
    Account findAccountById(String id);
    Account findAccountByAccountNumber(String accountNumber);


    public Customer updateCustomer(Customer customer, String id);

    public Customer createCustomer(Customer customer);

    List<Customer> findAllCustomers();
    List<Customer> findAllUnVerifiedCustomers();
    List<Shop> findAllUnVerifiedShops();

    Customer findCustomerByEmail(String email);
    Shop findShopByEmail(String email);


    Customer findCustomerByFirstLastName(String firstName,String lastName);

    Customer findCustomerById(String id);
    Customer findCustomerByIdNumber(String idNumber);

    public Courier updateCourier(Courier courier, String id);

    public Courier createCourier(Courier courier);

    List<Courier> findAllCouriers();

    Courier findCourierByFirstLastName(String firstName,String lastName);

    Courier findCourierById(String id);
    Courier findCourierByIdNumber(String idNumber);


    public AppManager createAppManager(AppManager appManager);

    public AppManager updateAppManager(AppManager appManager,String id);

    List<AppManager> findAllAppManagers();

    AppManager findAppManagerByAccountId(String accountId);

    AppManager findAppManagerById(String id);
    AppManager findAppManagerByIdNumber(String idNumber);
    String findAppManagerBalance(String appManagerId);

    public List<Account> findAllAccountByUserType(String userType);

    public Courier verifyCourierByVerificationCode(String verificationCode);
    public Customer verifyCustomerByVerificationCode(String verificationCode);

    public Courier findCourierByUsername(String username);
    public Customer findCustomerByUsername(String username);
    public Customer findCustomerByCredentials(String username,String password);


    List<Customer> findCustomerByStatus(String active);

    boolean removeAccount(String idNumber);

    List<OrderHistory> findOrderHistory(String customerId);
    List<OrderStatusDetails> findOrderStatus(String customerId);

    OrderHistory createOrderHistory(OrderHistory orderHistory);

    OrderStatusDetails createOrderStatusInfo(OrderStatusDetails info);

    boolean saveWithdrawalRequest(WithdrawalRequest withdrawalRequest);
}
