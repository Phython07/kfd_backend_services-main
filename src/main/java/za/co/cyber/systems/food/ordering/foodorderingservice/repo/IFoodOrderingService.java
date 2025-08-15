package za.co.cyber.systems.food.ordering.foodorderingservice.repo;

import za.co.cyber.systems.food.ordering.foodorderingservice.dto.*;
import za.co.cyber.systems.food.ordering.foodorderingservice.exceptions.FailedToPlaceOrderException;
import za.co.cyber.systems.food.ordering.foodorderingservice.exceptions.ShopNotFoundException;
import za.co.cyber.systems.food.ordering.foodorderingservice.model.*;

import java.io.InputStream;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Optional;

public interface IFoodOrderingService {
    public MenuItem saveMenu(MenuItem menuItem, InputStream inputStream);
     public Shop saveShop(Shop shop, InputStream incomingLogoData,InputStream incomingOwnerData);
    public Shop findVerificationCodeByShopName(String shopName);
    public Optional<MenuItem> findMenuByName(String menuName);
    public List<MenuItem> findAllMenu();
    public Order saveOrder(Order order);
    public List<Order> findAllOrders();
    public List<Shop> findAllShop();
    public MenuItem updateMenu(MenuItem updatedMenuItem, String menuId, InputStream incomingImageData);
    public MenuItem updateMenuImage(MenuItem updatedMenuItem, String menuId, InputStream incomingImageData);

    public PlaceOrder updatePlacedOrder(String orderStatus, String orderNumber, Date date);

    public List<PlaceOrder> findOrdersByOrderNumber(String orderNumber,String shopId);
    public List<PlaceOrder> findAllOrdersByStatus(String status);
    public List<PlaceOrder> findAllLastThirtyOrdersByStatus(String status);

    public PlaceOrder placeOrder(PlaceOrder placeOrder) throws FailedToPlaceOrderException;
    public PlaceOrder findOrdersByOrderNumberAndStatus(String orderNumber, String status, String shopId);

    public Shop findShopByName(String name);
    public void verifyStore(Shop verifyShop);
    public void verifyCustomer(Customer verifyCustomer);
    public void verifyCourier(Courier verifyCourier);

    public List<MenuCategory> findAllMenuCategory();
    public MenuCategory saveMenuCategory(List<MenuCategory> menuCategoryList, InputStream inputStream);

    public MenuCategory findMenuCategoryById(String id);

        public List<MenuItem> findMenuItemByShopId(String shopId, String categoryId);
    public List<MenuItem> findMenuItemByCategoryId(String categoryId);

    public Optional<Shop> findShopById(String shopId) throws ShopNotFoundException;
    public List<PlaceOrder> findAllPlacedOrdersByShopId(String shopId);
    public List<PlaceOrder> findAllPlacedOrdersByShopIdAndStatus(String shopId,String status);
    public List<OrderAvailableForDeliveryDto> findAllAvailableDeliveries() throws ShopNotFoundException;
    public LoginResponseDto findShopByUsername(String username);
    public MenuItem findMenuItemById(String menuItemId);
    public long findOrderCountByShopId(String shopId,String orderStatus);

    public OrderManager saveOrderManager(OrderManager orderManager);
    public OrderManager updateOrderManager(OrderManager orderManager);

    public OrderManager findByShopIdAndDate(String shopId, String date);



    public Account updateAccount(Account account);

    public Account createAccount(Account account);

    List<Account> findAllAccounts();

    Account findAccountByUserType(String userType);

    Account findAccountByUserId(String userId);
    Account findAccountById(String id);
    Account findAccountByAccountNumber(String accountNumber);

    public Customer updateCustomer(Customer customer);

    public Customer createCustomer(Customer customer,InputStream inputStream);
    List<Customer> findAllCustomers();
    List<UnVerifiedProfileDto> findUnVerifiedProfiles(String clientType);
    ProfileInfoDto findProfileInfo(String clientType, String email);

    Customer findCustomerByFirstLastName(String firstName,String lastName);

    Customer findCustomerById(String id);
    Customer findCustomerByIdNumber(String idNumber);

    public Courier createCourier(Courier courier, InputStream inputStream);

    public Courier updateCourier(Courier courier);

    List<Courier> findAllCouriers();

    Courier findCourierByFirstLastName(String firstName,String lastName);

    Courier findCourierById(String id);
    Courier findCourierByIdNumber(String idNumber);


    /////

    public AppManager updateAppManager(AppManager appManager,String id);
    public AppManager createAppManager(AppManager appManager, InputStream inputStream);

    List<AppManager> findAllAppManagers();

    AppManager findAppManagerByAccountId(String accountId);

    AppManager findAppManagerById(String id);
    AppManager findAppManagerByIdNumber(String idNumber);
    double findAppManagerBalance(String appManagerId);

    public List<Account> findAllAccountByUserType(String userType);

    public Courier verifyCourierByVerificationCode(String verificationCode);
    public Customer verifyCustomerByVerificationCode(String verificationCode);


    public LoginResponseDto findCourierByUsername(String username);
    public LoginResponseDto findCustomerByUsername(String username);
    public LoginResponseDto findCustomerByCredentials(String username, String password);

   public boolean creditAccount(String accountNumber,BigDecimal amount);
   public boolean debitAccount(String accountNumber, BigDecimal amount);
   public boolean addWithdrawalAccount(PartnerBankInfoDto partnerBankInfoDto);


    List<Customer> findActiveCstomers(String active);
    List<PartnerBankInfoDto> findWithdrawalBankInfoByShop(String shopId);
    PartnerBankInfoDto findWithdrawalBankInfoByShopId(String shopId);
    List<WithdrawalRequestDto> findWithdrawalsLogInfoByShop(String shopId);
    List<PartnerBankInfoDto> findAllWithdrawalBankInfo();



    boolean removeAccount(String idNumber);

    List<OrderHistoryDto> getOrderHistory(String customerId);
    List<OrderStatusDetailsDto> getOrderStatus(String customerId);

     OrderHistory createOrderHistory(OrderHistory orderHistory);

    boolean createWithdrawalRequest(WithdrawalRequestDto withdrawalRequestDto);
}
