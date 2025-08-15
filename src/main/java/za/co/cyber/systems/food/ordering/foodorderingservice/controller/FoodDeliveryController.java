package za.co.cyber.systems.food.ordering.foodorderingservice.controller;



import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;
import org.bson.BsonBinarySubType;
import org.bson.types.Binary;
import org.slf4j.LoggerFactory;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.data.repository.query.Param;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.Model;
import org.springframework.util.FileCopyUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import za.co.cyber.systems.food.ordering.foodorderingservice.dto.*;
import za.co.cyber.systems.food.ordering.foodorderingservice.exceptions.FailedToPlaceOrderException;
import za.co.cyber.systems.food.ordering.foodorderingservice.exceptions.ShopNotFoundException;
import za.co.cyber.systems.food.ordering.foodorderingservice.model.*;
import za.co.cyber.systems.food.ordering.foodorderingservice.service.FoodOrderingService;
import za.co.cyber.systems.food.ordering.foodorderingservice.service.PhotoService;
import za.co.cyber.systems.food.ordering.foodorderingservice.service.ShopValidatorService;
import za.co.cyber.systems.food.ordering.foodorderingservice.service.VideoService;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Optional;

import static za.co.cyber.systems.food.ordering.foodorderingservice.util.ConstantUtil.getCurrentDateTimeFormatter;

@RestController
@RequestMapping(value = "/food-ordering-service-api/v1")
public class FoodDeliveryController {

    private Logger logger = LoggerFactory.getLogger(FoodDeliveryController.class);
    private final FoodOrderingService foodOrderingService;

    @Autowired
    private PhotoService photoService;

    @Autowired
    private VideoService videoService;

    @Value("classpath:pizza1.jpeg")
    private Resource pizza1Resource;

    @Value("classpath:pizza2.jpeg")
    private Resource pizza2Resource2;

    @Autowired
    private ShopValidatorService shopValidatorService;

    @Autowired
    public FoodDeliveryController(FoodOrderingService foodOrderingService) {
        this.foodOrderingService = foodOrderingService;
        logger.info("*** FoodDeliveryController  Init ***");
        initAppManagerAccount();
    }


    private static void openReadWriteToAFile(String message) {
        String filename = "/Users/cyberwonderdev/development/learn-dev/java/food-ordering-service/Tests Java InputStream";
        try {

            System.out.println("openReadWriteToAFile invoked!");

            FileReader fileReader = new FileReader(filename);
            BufferedReader bufferedReader = new BufferedReader(fileReader);
            StringBuffer sb = new StringBuffer();

            String line = null;

            while((line = bufferedReader.readLine()) != null ){
                sb.append(line);
                ;                System.out.println("reading ");
            }
            System.out.println("Done "+sb);

            System.out.println("Now writing to a file ");

            OutputStream os = new FileOutputStream(filename);
            os.write(message.getBytes(StandardCharsets.ISO_8859_1));
            os.close();
            System.out.println("Done writing to a file ");

        }catch (IOException e ){
            System.out.println("Opps " + e.getMessage());
        }catch (Exception e){}
    }

    private void initAppManagerAccount(){

        AppManager createAppManager = AppManager.builder()
                .firstname("Cyber")
                .lastname("Systems")
                .email("rotshi.ludzulu@gmail.com")
                .phone("0763658367")
                .secret("**********")
                .managerId("191919212121")
                .isActive(true)
                .ownerAddress("CyberSystems Pty")
                .dateCreated(getCurrentDateTimeFormatter())
                .dateExpired(null)
                .dateModified(getCurrentDateTimeFormatter())
                .build();


        AppManager existingAppManager = foodOrderingService.findAppManagerByIdNumber(createAppManager.getManagerId());


        if(existingAppManager != null){
            double currentBalance = foodOrderingService.findAppManagerBalance(existingAppManager.getManagerId());
            logger.info("*** App Manager setup successfully! ***");
            logger.info("*** App Manager Name: *** "+existingAppManager.getFirstname()+" "+existingAppManager.getLastname());
            logger.info("*** App Manager Balance *** "+currentBalance);
            logger.info("*** successfully! ***");

        }else{
            logger.error("*** App Manager not initiated AppManager account  Init ***");
            AppManager newAppManager = foodOrderingService.createAppManager(createAppManager,null);
            double currentBalance = foodOrderingService.findAppManagerBalance(newAppManager.getManagerId());

            logger.info("*** App Manager setup successfully! ***");
            logger.info("*** App Manager Name: *** "+newAppManager.getFirstname()+" "+newAppManager.getLastname());
            logger.info("*** App Manager Balance *** "+currentBalance);
            logger.info("*** successfully! ***");

        }
    }

    @PostMapping(value = "/fetch-account-details", consumes = {MediaType.APPLICATION_JSON_VALUE})//,MediaType.APPLICATION_OCTET_STREAM_VALUE})
    public ResponseEntity<AccountResponse> fecthAccountDetails(@RequestBody@NonNull AccountRequest accountRequest) {//InputStream incomingLogoData, @Param("shopRegNo") String shopRegNo, @Param("lat") long lat, @Param("lon") long lon, @Param("ownerName") String ownerName, @Param("ownerLastname") String ownerLastname, @Param("ownerEmail") String ownerEmail, @Param("ownerAddress") String ownerAddress, @Param("ownerIdType") String ownerIdType, @Param("idNumber") String idNumber, @Param("passportNo") String passportNo, @Param("isForeign") boolean isForeign, @Param("isActive") boolean isActive) throws IOException {

        Account account = null;
        if (accountRequest.isSearchUserId()){
            account = foodOrderingService.findAccountByUserId(accountRequest.getUserid());
        }else{
            account = foodOrderingService.findAccountByAccountNumber(accountRequest.getSessionId());
        }

        if(account != null) {
            AccountResponse accountResponse = AccountResponse.builder()
                    .balance(account.getBalance())
                    .cashin(account.getCashin())
                    .accNumber(account.getAccNumber())
                    .dateCreated(account.getDateCreated())
                    .dateExpired(account.getDateExpired())
                    .dateModified(account.getDateModified())
                    .message("successful").build();
            return new ResponseEntity<AccountResponse>(accountResponse, HttpStatus.OK);
        }else{
            String message = "Failed to fetch account details, please try again!";
            AccountResponse accountResponse = AccountResponse.builder().message(message).build();
            return new ResponseEntity<AccountResponse>(accountResponse, HttpStatus.OK);
        }
    }

    @GetMapping("/photos/{id}")
    public Photo getPhoto(@PathVariable String id,Model model){
        Photo photo = photoService.getPhoto(id);
        model.addAttribute("title",photo.getTitle());
        model.addAttribute("image", Base64.getEncoder().encodeToString(photo.getImage().getData()));
        return photo;
    }
    @PostMapping(value = "/photos/add",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public String addPhoto(@RequestParam("title") String title,@RequestPart MultipartFile image){
        logger.info("******* add photo");
        String id = photoService.addPhoto(title,image);
        return "redirect:/photos/"+id;
    }

    @GetMapping("/videos/{id}")
    public Video getVideo(@PathVariable String id,Model model){
        Video video = videoService.getVideo(id);
        model.addAttribute("title",video.getTitle());
        model.addAttribute("url", "/videos/stream/"+id);
        return video;
    }

    @GetMapping("/videos/stream/{id}")
    public void streamVideo(@PathVariable String id, HttpServletResponse response){
        Video video = videoService.getVideo(id);

        try {
            FileCopyUtils.copy(video.getInputStream(), response.getOutputStream());
        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }

    }

    @PostMapping("/videos/add")
    public String addVideo(@RequestParam("title") String title, MultipartFile image, Model model){
        String id = videoService.addVideo(title,image);
        return "redirect:/videos/"+id;
    }





    @PostMapping(value = "/fetch-user-account-details", consumes = {MediaType.APPLICATION_JSON_VALUE})//,MediaType.APPLICATION_OCTET_STREAM_VALUE})
    public ResponseEntity<AccountResponse> fecthAccountDetailForUser(@RequestBody@NonNull AccountRequest accountRequest) {//InputStream incomingLogoData, @Param("shopRegNo") String shopRegNo, @Param("lat") long lat, @Param("lon") long lon, @Param("ownerName") String ownerName, @Param("ownerLastname") String ownerLastname, @Param("ownerEmail") String ownerEmail, @Param("ownerAddress") String ownerAddress, @Param("ownerIdType") String ownerIdType, @Param("idNumber") String idNumber, @Param("passportNo") String passportNo, @Param("isForeign") boolean isForeign, @Param("isActive") boolean isActive) throws IOException {

        Account account = foodOrderingService.findAccountByUserId(accountRequest.getUserid());
        if(account != null) {
            AccountResponse accountResponse = AccountResponse.builder()
                    .balance(account.getBalance())
                    .cashin(account.getCashin())
                    .accNumber(account.getAccNumber())
                    .dateCreated(account.getDateCreated())
                    .dateExpired(account.getDateExpired())
                    .dateModified(account.getDateModified())
                    .message("successful").build();
            return new ResponseEntity<AccountResponse>(accountResponse, HttpStatus.OK);
        }else{
            String message = "Failed to fetch account details, please try again!";
            AccountResponse accountResponse = AccountResponse.builder().message(message).build();
            return new ResponseEntity<AccountResponse>(accountResponse, HttpStatus.OK);
        }
    }

    @PostMapping(value = "/setup-store", consumes = {MediaType.APPLICATION_JSON_VALUE})//,MediaType.APPLICATION_OCTET_STREAM_VALUE})
    public ResponseEntity<ShopSignupResponse> registerStore(@RequestBody@NonNull Shop shop, InputStream incomingLogoData,InputStream incomingOwnerData) throws IOException {

        loadImageFromResource();
        if(incomingLogoData != null){
            logger.info("*** Got some incomingLogoImageData ***");

        }
        if(incomingOwnerData != null){
            logger.info("*** Got some incomingOwnerImageData ***");

        }


        Shop newShop = foodOrderingService.saveShop(shop, incomingLogoData, incomingOwnerData);
        logger.info("registerShop "+ newShop);
        String message ="";

        if(newShop != null) {
            message = "You have signed up successfully Please check your email to verify your account.";

            return new ResponseEntity<ShopSignupResponse>(new ShopSignupResponse(newShop.getShopName(), newShop.getVerificationCode(),message), HttpStatus.OK);
        }else{
            message = "Failed to sign up, please try again!";
            return new ResponseEntity<ShopSignupResponse>(new ShopSignupResponse("", "",message),HttpStatus.OK);
        }
    }

    @PostMapping(value = "/setup-customer", consumes = {MediaType.APPLICATION_JSON_VALUE})//,MediaType.APPLICATION_OCTET_STREAM_VALUE})
    public ResponseEntity<CustomerSignupResponse> registerCustomer(@RequestBody@NonNull Customer customer){//InputStream incomingLogoData, @Param("shopRegNo") String shopRegNo, @Param("lat") long lat, @Param("lon") long lon, @Param("ownerName") String ownerName, @Param("ownerLastname") String ownerLastname, @Param("ownerEmail") String ownerEmail, @Param("ownerAddress") String ownerAddress, @Param("ownerIdType") String ownerIdType, @Param("idNumber") String idNumber, @Param("passportNo") String passportNo, @Param("isForeign") boolean isForeign, @Param("isActive") boolean isActive) throws IOException {

        Customer newCustomer = foodOrderingService.createCustomer(customer, null);
        logger.info("registerCustomer "+ customer);
        String message ="";

        if(newCustomer != null) {
            message = "You have signed up successfully Please check your email to verify your account.";

            return new ResponseEntity<CustomerSignupResponse>(new CustomerSignupResponse(newCustomer.getFirstname() +" "+customer.getLastname() , newCustomer.getVerificationCode(),message), HttpStatus.OK);
        }else{
            message = "Failed to sign up, please try again!";
            return new ResponseEntity<CustomerSignupResponse>(new CustomerSignupResponse("", "",message),HttpStatus.OK);
        }
    }

    @PostMapping(value = "/setup-courier", consumes = {MediaType.APPLICATION_JSON_VALUE})//,MediaType.APPLICATION_OCTET_STREAM_VALUE})
    public ResponseEntity<CourierSignupResponse> registerCourier(@RequestBody@NonNull Courier courier) {//InputStream incomingLogoData, @Param("shopRegNo") String shopRegNo, @Param("lat") long lat, @Param("lon") long lon, @Param("ownerName") String ownerName, @Param("ownerLastname") String ownerLastname, @Param("ownerEmail") String ownerEmail, @Param("ownerAddress") String ownerAddress, @Param("ownerIdType") String ownerIdType, @Param("idNumber") String idNumber, @Param("passportNo") String passportNo, @Param("isForeign") boolean isForeign, @Param("isActive") boolean isActive) throws IOException {
        Courier newCourier = foodOrderingService.createCourier(courier, null);
        logger.info("registerCourier  {0}", newCourier);
        String message ="";

        if(newCourier != null) {
            message = "You have signed up successfully Please check your email to verify your account.";

            return new ResponseEntity<CourierSignupResponse>(new CourierSignupResponse(newCourier.getFirstname() +" "+newCourier.getLastname() , newCourier.getVerificationCode(),message), HttpStatus.OK);
        }else{
            message = "Failed to sign up, please try again!";
            return new ResponseEntity<CourierSignupResponse>(new CourierSignupResponse("", "",message),HttpStatus.OK);
        }
    }

    @GetMapping("/verify-store")
    public ResponseEntity<String> verifyStore(@Param("verificationCode") String verificationCode){
        Shop verifyShop = foodOrderingService.findVerificationCodeByShopName(verificationCode);
        if(verifyShop != null) {
            foodOrderingService.verifyStore(verifyShop);//updateShop();
            return new ResponseEntity<String>("Congratulations, your account has been verified.\n", HttpStatus.OK);
        }else{
            return new ResponseEntity<String>("Sorry, we could not verify account. It maybe already verified,\n" +
                    "or verification code is incorrect.", HttpStatus.OK);
        }
    }

    @GetMapping("/fetch-order-history/{customerId}")
    public ResponseEntity<List<OrderHistoryDto>> fetchOrderHistory(@PathVariable("customerId") String customerId){
        logger.info("fetching customer order history for "+customerId);
        List<OrderHistoryDto> orderHistoryDtoList = foodOrderingService.getOrderHistory(customerId);

        return new ResponseEntity<>(orderHistoryDtoList, HttpStatus.OK);
    }

    @GetMapping("/fetch-order-status-details/{customerId}")
    public ResponseEntity<List<OrderStatusDetailsDto>> fetchOrderStatus(@PathVariable("customerId") String customerId){
        logger.info("fetching customer order status for "+customerId);
        List<OrderStatusDetailsDto> orderHistoryDtoList = foodOrderingService.getOrderStatus(customerId);

        return new ResponseEntity<>(orderHistoryDtoList, HttpStatus.OK);
    }
    @GetMapping("/verify-customer")
    public ResponseEntity<String> verifyCustomer(@Param("verificationCode") String verificationCode){
        Customer verifyCustomer = foodOrderingService.verifyCustomerByVerificationCode(verificationCode);
        if(verifyCustomer != null) {
            foodOrderingService.verifyCustomer(verifyCustomer);//updateShop();
            return new ResponseEntity<String>("Congratulations, your account has been verified.\n", HttpStatus.OK);
        }else{
            return new ResponseEntity<String>("Sorry, we could not verify account. It maybe already verified,\n" +
                    "or verification code is incorrect.", HttpStatus.OK);
        }
    }

    @GetMapping("/get-time")
    public ResponseEntity<String> getTime(){
        String currentTime = getCurrentDateTimeFormatter();
        return new ResponseEntity<String>("current Time: "+currentTime, HttpStatus.OK);
    }
    @GetMapping("/verify-courier")
    public ResponseEntity<String> verifyCourier(@Param("verificationCode") String verificationCode){
        //TODO to complete verifyCourier
        Courier verifyCourier = foodOrderingService.verifyCourierByVerificationCode(verificationCode);
        if(verifyCourier != null) {
            foodOrderingService.verifyCourier(verifyCourier);//updateShop();
            return new ResponseEntity<String>("Congratulations, your account has been verified.\n", HttpStatus.OK);
        }else{
            return new ResponseEntity<String>("Sorry, we could not verify account. It maybe already verified,\n" +
                    "or verification code is incorrect.", HttpStatus.OK);
        }
    }
    @GetMapping("/test-validation/{message}")
    public ResponseEntity<String> testValidation(@PathVariable("message") String message) throws IOException {
        //openReadWriteToAFile(message);
        logger.info("testValidation()!");
        return new ResponseEntity<>("Order 123 not found", HttpStatus.OK);
    }

    @GetMapping("/view-place-order")
    public ResponseEntity<List<PlaceOrder>> findAllPlacedOrders(){
        List<PlaceOrder> orderList = foodOrderingService.findAllOrdersByStatus("NEW");
        logger.info("findAllPlacedOrders found "+orderList.size());
        return new ResponseEntity<>(orderList, HttpStatus.OK);
    }

    @GetMapping("/view-placed-order/{status}")
    public ResponseEntity<List<PlaceOrder>> findAllPlacedOrdersByStatus(@PathVariable("status") String orderStatus){
        List<PlaceOrder> orderList = foodOrderingService.findAllOrdersByStatus(orderStatus);
        logger.info("findAllPlacedOrdersByStatus found "+orderList.size());
        return new ResponseEntity<>(orderList, HttpStatus.OK);
    }

    @GetMapping("/view-accounts")
    public ResponseEntity<List<Account>> findAllAccounts(){
        List<Account> accountList = foodOrderingService.findAllAccounts();
        logger.info("findAllAccounts found {0}",accountList.size());
        return new ResponseEntity<>(accountList, HttpStatus.OK);
    }

    @GetMapping("/view-accounts/{userType}")
    public ResponseEntity<List<Account>> findAllAccountsByStatus(@PathVariable("userType") String userType){
        List<Account> accountList = foodOrderingService.findAllAccountByUserType(userType);
        logger.info("findAllAccountsByStatus found {0}",accountList.size());
        return new ResponseEntity<>(accountList, HttpStatus.OK);
    }

    @GetMapping("/view/placed/order/{shopId}/{status}")
    public ResponseEntity<List<PlacedOrders>> findAllPlacedOrdersByShopId(@PathVariable("shopId") String shopId, @PathVariable("status") String status){
        List<PlaceOrder> placedOrdersList = foodOrderingService.findAllPlacedOrdersByShopIdAndStatus(shopId, status);
        List<PlacedOrders> placedOrders = buildPlacedOrder(placedOrdersList);
        logger.info("findAllPlacedOrdersByShopNStatus found " + placedOrders.size());
        return new ResponseEntity<>(placedOrders, HttpStatus.OK);
    }
    @GetMapping("/view/available/deliveries")
    public ResponseEntity<List<OrderAvailableForDeliveryDto>> findAllAvailableDeliveries() throws ShopNotFoundException {

        List<OrderAvailableForDeliveryDto> listOfAllAvailableDeliveries = foodOrderingService.findAllAvailableDeliveries();
        logger.info("findAllAvailableDeliveries found " + listOfAllAvailableDeliveries.size());
        return new ResponseEntity<>(listOfAllAvailableDeliveries, HttpStatus.OK);
    }

    @PostMapping("/upload-menu-item-image/{shopId}/{categoryId}/{menuItemId}")
    public ResponseEntity<MenuItem> uploadMenuItemImage(@PathVariable("shopId") String shopId, @PathVariable("categoryId") String categoryId,@PathVariable("menuItemId") String menuItemId,@RequestPart("image") MultipartFile image){
        MenuItem menuItem = foodOrderingService.uploadMenuItemImage(shopId, categoryId,menuItemId,image);
        logger.info("uploadMenuItemImage Incoming request.ShopId: "+shopId +" categoryID: "+categoryId);
        return new ResponseEntity<>(menuItem, HttpStatus.OK);
    }
    /*
    @PostMapping(value = "/photos/add",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
        public String addPhoto(@RequestParam("title") String title,@RequestPart MultipartFile image){
             logger.info("******* add photo");
              String id = photoService.addPhoto(title,image);
            return "redirect:/photos/"+id;
        }
     */
    private String getCategoryMenuName(String catId){
        MenuCategory menuCategory = foodOrderingService.findMenuCategoryById(catId);
        if(menuCategory != null){
            return menuCategory.getName();
        }
        return "default name";
    }

    private MenuItem getMenuItem(String menuItemId){
        MenuItem menuItem =  foodOrderingService.findMenuItemById(menuItemId);
        if(menuItem!=null){
            return menuItem;
        }
        return menuItem;
    }
    private List<PlacedOrders> buildPlacedOrder(List<PlaceOrder> placedOrdersList) {
        List<PlacedOrders> list = new ArrayList<>();
        for(PlaceOrder po: placedOrdersList){
            PlacedOrders placedOrder = new PlacedOrders();
            placedOrder.setOrderNumber(po.getOrderNumber());
            placedOrder.setOrderStatus(po.getOrderStatus());
            placedOrder.setDate(po.getDate());
            placedOrder.setDeliveryIncluded(Boolean.valueOf(po.getCollectOrDeliver()));
            for(Order order : po.getListOfOrdersObj()) {
                Order ord = new Order();
                ord.setPrice(""+order.getPrice());
                ord.setQuantity(""+order.getQuantity());
                ord.setMenuItemDescription(getMenuItem(order.getMenuItemId()).getDescription());
                ord.setMenuItemName(getMenuItem(order.getMenuItemId()).getName());
                ord.setMenuCategoryName(getCategoryMenuName(po.getCategoryId()));

                placedOrder.getListOfOrders().add(ord);
            }

            list.add(placedOrder);
        }
        return list;
    }



    @GetMapping("/view-shop/{name}")
    public ResponseEntity<Shop> findShopByName(@PathVariable("name") String name){
        Shop shop = foodOrderingService.findShopByName(name);
        logger.info("findShopByName found {0}", shop);
        return new ResponseEntity<>(shop, HttpStatus.OK);
    }

    @GetMapping("/view-stores")
    public ResponseEntity<List<Shop>> findAllStores(){
        List<Shop> stores = foodOrderingService.findAllShop();
        logger.info("findShopByName found {0}", stores);
        return new ResponseEntity<>(stores, HttpStatus.OK);
    }

    @GetMapping("/store-account-removal")
    public ResponseEntity<String> removeStoreAccount(String storeOwnerId){

        logger.info("removeStoreAccount  ");
        return new ResponseEntity<>("account have been removed", HttpStatus.OK);
    }

    @GetMapping("/customer-account-removal")
    public ResponseEntity<String> removeCustomerAccount(String customerEmail){
        logger.info("removeCustomerAccount  ");
        return new ResponseEntity<>("", HttpStatus.OK);
    }


    @PutMapping("/update-placed-order/{orderNumber}/{status}/{shopId}")
    public ResponseEntity<PlaceOrder> findUpdatePlacedOrders(@PathVariable("orderNumber") String orderNumber, @PathVariable("status") String orderStatus,@PathVariable("shopId") String shopId){
        logger.info("findUpdatePlacedOrders "+orderNumber+" update to status "+orderStatus);
        PlaceOrder updatedPlaceOrder = foodOrderingService.findOrdersByOrderNumberAndStatus(orderNumber,orderStatus, shopId);
        logger.info(" UpdatePlacedOrders completed");

        return new ResponseEntity<>(updatedPlaceOrder, HttpStatus.OK);
    }

    @GetMapping("/find-order/{orderNumber}/{shopId}")
    public ResponseEntity<List<PlaceOrder>> findOrder(@PathVariable("orderNumber") String orderNumber, @PathVariable("shopId") String shopId){
        List<PlaceOrder> orderList = foodOrderingService.findOrdersByOrderNumber(orderNumber,shopId);
        return new ResponseEntity<>(orderList, HttpStatus.OK);
    }

    @GetMapping("/view-menu-item")
    public ResponseEntity<List<MenuItem>> getViewMenuItem(){
        List<MenuItem> menuItems = foodOrderingService.findAllMenu();
        logger.info("view-menu-item found: " + menuItems.size());
        return new ResponseEntity<>(menuItems, HttpStatus.OK);
    }

    @GetMapping("/view-menu-item/{shopId}/{categoryId}")
    public ResponseEntity<List<MenuItem>> getViewMenuItemByShopId(@PathVariable("shopId") String shopId,@PathVariable("categoryId") String categoryId){
        List<MenuItem> menuItems = foodOrderingService.findMenuItemByShopId(shopId, categoryId);
        logger.info("view-menu-item found: " + menuItems.size());
        return new ResponseEntity<>(menuItems, HttpStatus.OK);
    }

    @GetMapping("/view-menu-category")
    public ResponseEntity<List<MenuCategory>> viewMenuCategory(){
        List<MenuCategory> menuCategories = foodOrderingService.findAllMenuCategory();
        logger.info("findAllMenuCategory found: " + menuCategories.size());
        return new ResponseEntity<>(menuCategories, HttpStatus.OK);
    }

    @GetMapping("/view-shops")
    public ResponseEntity<List<Shop>> getShops(){
        List<Shop> listOfShops = foodOrderingService.findAllShop();
        logger.info("getShops found: " + listOfShops.size());
        return new ResponseEntity<>(listOfShops, HttpStatus.OK);
    }

    @GetMapping(value = "/client-view-menu")
    public ResponseEntity<List<ClientMenuView>> getClientDisplayMenu(){
        List<ClientMenuView> listOfClientMenuView = foodOrderingService.getClientViewMenu();
        logger.info("getClientDisplayMenu found: " + listOfClientMenuView.size());
        return new ResponseEntity<>(listOfClientMenuView, HttpStatus.OK);
    }


    @GetMapping(value = "/view-menu/{name}")
    public ResponseEntity<MenuItem> getDisplayMenuById(@PathVariable("name") String name){
        MenuItem menuItem = foodOrderingService.findMenuByName(name).orElseThrow();
        logger.info("getDisplayMenuById found: ", menuItem);

        return new ResponseEntity<>(menuItem, HttpStatus.OK);
    }

    @GetMapping(value = "/view-shop-order/count/{shopId}/{orderStatus}")
    public ResponseEntity<String> getOrderCountByshopId(@PathVariable("shopId") String shopId, @PathVariable("orderStatus") String orderStatus){

        long numberOfOrders = foodOrderingService.findOrderCountByShopId(shopId, orderStatus);

        logger.info("getOrderCountByshopId found: "+numberOfOrders);
        logger.info("shopId found: "+shopId);
        logger.info("orderStatus found: "+orderStatus);

        return new ResponseEntity<>(""+numberOfOrders, HttpStatus.OK);
    }


    private void loadImageFromResource(){
        logger.info("*** loadImageFromResource  Init ***");

    }

    @PostMapping(value = "/add-menu-item", consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_OCTET_STREAM_VALUE})
    public ResponseEntity<MenuItem> addMenuItem(@RequestBody MenuItem newMenuItem) {//InputStream incomingImageData, @RequestBody Menu newMenu) throws IOException {
        MenuItem menuItem = foodOrderingService.saveMenu(newMenuItem,null);
        logger.info("addMenu found "+ menuItem);
        return new ResponseEntity<>(menuItem,HttpStatus.OK);
    }

    @PostMapping(value = "/add-menu-category", consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_OCTET_STREAM_VALUE})
    public ResponseEntity<MenuCategory> addMenuCategory(@RequestBody List<MenuCategory> newMenuCategory) {//InputStream incomingImageData, @RequestBody Menu newMenu) throws IOException {
        MenuCategory menuCategory = foodOrderingService.saveMenuCategory(newMenuCategory,null);
        logger.info("addMenuCategory found {0}"+menuCategory );
        return new ResponseEntity<>(menuCategory,HttpStatus.OK);
    }



    @PutMapping("/update-menu/{menuId}")
    public ResponseEntity<MenuItem> updateMenu(InputStream incomingImageData, @RequestBody MenuItem updateMenuItem, @PathVariable("menuId")String menuId){
        MenuItem menuItem = foodOrderingService.updateMenu(updateMenuItem, menuId,incomingImageData);
        logger.debug("updateMenu  {0}", menuItem);
        return new ResponseEntity<>(menuItem,HttpStatus.OK);
    }

    @PutMapping("/update-menu-image/{menuId}")
    public ResponseEntity<MenuItem> updateMenuItemImage(InputStream incomingImageData, @RequestBody MenuItem updateMenuItem, @PathVariable("menuId")String menuId){
        MenuItem menuItem = foodOrderingService.updateMenuImage(updateMenuItem, menuId,incomingImageData);
        logger.debug("updated Menu Item Image {0}"+ menuItem.toString());
        return new ResponseEntity<>(menuItem,HttpStatus.OK);
    }


    @GetMapping("/findCategoryAndShop/{categoryId}")
    public ResponseEntity<List<MenuItem>> findCategoryById(@PathVariable("categoryId") String categoryId ) throws ShopNotFoundException {
        List<MenuItem> menuItemList = foodOrderingService.findMenuItemByCategoryId(categoryId);
        String shopName = "";

        if(menuItemList.isEmpty()) {
            logger.info("MenuList list size? " +menuItemList.size());
        }

        for(MenuItem menuItem : menuItemList){
            try {
                logger.info("####");
                logger.info("menuItem Name: "+menuItem.getName());
                logger.info("menuItem ID: "+menuItem.getId());
                logger.info("menuItem Shop ID: "+menuItem.getShopId());
                logger.info("menuItem Shop Name: "+menuItem.getShopName());
                logger.info("####");

                Optional<Shop> shop = foodOrderingService.findShopById(menuItem.getShopId());

                if(shop.isPresent()) {
                    menuItem.setShopName(shop.get().getShopName());
                    logger.info("for Shop : " + menuItem.getName());
                }else {
                    throw new ShopNotFoundException("This shop is not available check if it exists on the db");
                }
            } catch (ShopNotFoundException e) {
                logger.error("### "+e.getMessage());
                return new ResponseEntity<>(new ArrayList<>(), HttpStatus.OK);
            }
        }
        logger.info("findCategoryAndShop  {0}", menuItemList.size());
        return new ResponseEntity<>(menuItemList, HttpStatus.OK);
    }

    @GetMapping("/findShop/{shopId}")
    public ResponseEntity<Shop> findShopById(@PathVariable("shopId") String shopId ) throws ShopNotFoundException {
        Shop shop = foodOrderingService.findShopById(shopId).get();
        logger.info("findShopById  {0}" + shop);
        return new ResponseEntity<>(shop, HttpStatus.OK);
    }

    @GetMapping("/find/shop/menu/category/{shopId}")
    public ResponseEntity<List<ShopMenuCategory>> findShopMenuCategory(@PathVariable("shopId") String shopId ) throws ShopNotFoundException {
        Shop shop = foodOrderingService.findShopById(shopId).get();
        List<ShopMenuCategory> shopMenuCategories =  findShopMenuCategoryById(shop);

        logger.info("findShopMenuCategory  {0}" + shop);
        return new ResponseEntity<>(new ArrayList<>(shopMenuCategories), HttpStatus.OK);
    }

    private List<ShopMenuCategory> findShopMenuCategoryById(Shop shop) {
        List<ShopMenuCategory> shopMenuCategories = new ArrayList<>();

        for(MenuCategoryID menuCategoryID : shop.getListOfMenuCategoryId()){
            MenuCategory menuCat =  foodOrderingService.findMenuCategoryById(menuCategoryID.getId());
            ShopMenuCategory shopMenuCategory = new ShopMenuCategory();
            shopMenuCategory.setShopName(shop.getShopName());
            if(menuCat !=null) {
                shopMenuCategory.setName(menuCat.getName());
                shopMenuCategory.setDescription(menuCat.getDescription());
                shopMenuCategory.setIsActive(menuCat.getIsActive());
            }
            shopMenuCategory.setId(menuCategoryID.getId());
            shopMenuCategories.add(shopMenuCategory);

        }
        return shopMenuCategories;
    }


    @PostMapping("/place-order")
    public ResponseEntity<PlaceOrder> placeOrder(@RequestBody@NonNull PlaceOrder placeOrder)  {
        PlaceOrder newlyplacedOrder = null;
        placeOrder.setListOfOrdersObj(convertJsonToObject(placeOrder.getListOfOrders().toString()));
        placeOrder.setListOfOrders(null);
        logger.info("**** incoming new place order  {0}" + placeOrder);

        try {
            newlyplacedOrder = foodOrderingService.placeOrder(placeOrder);
            logger.info("**** new placed order  " + newlyplacedOrder);
        } catch (FailedToPlaceOrderException e) {
            logger.info("fail to place order  " + newlyplacedOrder.getErrorMessage());
            return new ResponseEntity<>(new PlaceOrder(e.getMessage()),HttpStatus.OK);
        }
        logger.info("new place order " + newlyplacedOrder);
        return new ResponseEntity<>(newlyplacedOrder,HttpStatus.OK);
    }

    @PostMapping("/deposit")
    public ResponseEntity<String> deposit(@RequestBody AccountRequest accountRequest)  {
        logger.info("**** deposit init ***" + accountRequest);
        boolean result = foodOrderingService.creditAccount(accountRequest.getAccNumber(), accountRequest.getDepositAmount());
        logger.info("**** deposited completed ***"+accountRequest.getDepositAmount()+ " To:"+accountRequest.getAccNumber() +" results:"+ result);

        return new ResponseEntity<>(String.valueOf(result), HttpStatus.OK);
    }

    @PostMapping("/withdraw")
    public ResponseEntity<String> withdraw(@RequestBody AccountRequest accountRequest)  {
        logger.info("**** withdrawal init ***" + accountRequest);
        boolean result = foodOrderingService.debitAccount(accountRequest.getAccNumber(), accountRequest.getDebitAmount());
        logger.info("**** withdraw completed***"+accountRequest.getDepositAmount()+ " From:"+accountRequest.getAccNumber() +" results:"+ result);
        return new ResponseEntity<>(String.valueOf(result), HttpStatus.OK);
    }

    @PostMapping("/add/withdrawal/account")
    public ResponseEntity<String> addWithdrawalAccount(@RequestBody@NonNull PartnerBankInfoDto partnerBankInfoDto)  {
        logger.info("**** addWithdrawalAccount init ***" + partnerBankInfoDto);
        boolean result = foodOrderingService.addWithdrawalAccount(partnerBankInfoDto);
        logger.info("**** addWithdrawalAccount completed*** "+ result);
        return new ResponseEntity<>(String.valueOf(result), HttpStatus.OK);
    }

    @GetMapping("/view/withdrawal/bank/info")
    public ResponseEntity<List<PartnerBankInfoDto>> findAllWithdrawalBankInfo() {
        List<PartnerBankInfoDto> listOfPartnerBankInfoDtos = foodOrderingService.findAllWithdrawalBankInfo();
        logger.info("findAllWithdrawalBankInfo  {0}" + listOfPartnerBankInfoDtos);
        return new ResponseEntity<>(listOfPartnerBankInfoDtos, HttpStatus.OK);
    }

    @GetMapping("/view/withdrawal/bank/info/{shopId}")
    public ResponseEntity<List<PartnerBankInfoDto>> findWithdrawalBankInfoByShop(@PathVariable("shopId") String shopId) {
        List<PartnerBankInfoDto> partnerBankInfoDto = foodOrderingService.findWithdrawalBankInfoByShop(shopId);
        logger.info("findWithdrawalBankInfoByShop  {0}" + partnerBankInfoDto);
        return new ResponseEntity<>(partnerBankInfoDto, HttpStatus.OK);
    }

    @PostMapping("/create/withdrawal/request")
    public ResponseEntity<Boolean> createWithdrawalRequest(@RequestBody WithdrawalRequestDto withdrawalRequestDto) {
        boolean requestCreated = foodOrderingService.createWithdrawalRequest(withdrawalRequestDto);
        logger.info("createWithdrawalRequest  {0}" + requestCreated);
        return new ResponseEntity<>(requestCreated, HttpStatus.OK);
    }

    @GetMapping("/view/withdrawal/transactions/info/{shopId}")
    public ResponseEntity<List<WithdrawalRequestDto>> findWithdrawalTransactionsInfoByShop(@PathVariable("shopId") String shopId) {
        List<WithdrawalRequestDto> withdrawalRequestDto = foodOrderingService.findWithdrawalsLogInfoByShop(shopId);
        logger.info("findWithdrawalTransactionsInfoByShop  {0}" + withdrawalRequestDto);
        return new ResponseEntity<>(withdrawalRequestDto, HttpStatus.OK);
    }



    @GetMapping("/view-customers")
    public ResponseEntity<List<Customer>> findCustomers() {
        List<Customer> listOfCustomers = foodOrderingService.findAllCustomers();
        logger.info("findShopById  {0}" + listOfCustomers);
        return new ResponseEntity<>(listOfCustomers, HttpStatus.OK);
    }

    @GetMapping("/view-verification-list/{clientType}")
    public ResponseEntity<List<UnVerifiedProfileDto>> findUnVerifiedProfiles(@PathVariable("clientType") String clientType) {
        List<UnVerifiedProfileDto> listOfUnVerifiedProfiles = foodOrderingService.findUnVerifiedProfiles(clientType);
        logger.info("findUnVerifiedProfiles " + listOfUnVerifiedProfiles);
        return new ResponseEntity<>(listOfUnVerifiedProfiles, HttpStatus.OK);
    }

    @GetMapping("/view-profile-info/{clientType}/{email}")
    public ResponseEntity<ProfileInfoDto> findProfilesByEmailId(@PathVariable("clientType") String clientType,@PathVariable("email") String email) {
        ProfileInfoDto profileInfo = foodOrderingService.findProfileInfo(clientType, email);
        logger.info("findProfilesByEmailId Email: " + email +" Client-Type: "+clientType);
        return new ResponseEntity<>(profileInfo, HttpStatus.OK);
    }

    @GetMapping("/view-all-customers/{active}")
    public ResponseEntity<List<Customer>> findActiveCustomers(@PathVariable("active") String active ) {
        List<Customer> listOfCustomers = foodOrderingService.findActiveCstomers(active);
        logger.info("getAllCustomers  {0}" + listOfCustomers);
        return new ResponseEntity<>(listOfCustomers, HttpStatus.OK);
    }


    @PostMapping("/remove-account/{idNumber}")
    public ResponseEntity<String> removeAccount(@PathVariable String idNumber)  {
        logger.info("**** removeAccount ***" + idNumber);
        boolean result = foodOrderingService.removeAccount(idNumber);
        logger.info("**** removedAccount *** "+idNumber+" results:"+ result);

        return new ResponseEntity<>(String.valueOf(result), HttpStatus.OK);
    }



    @GetMapping("/findShops/{shopId}")
    public ResponseEntity<Shop> findShopOrderByShopId(@PathVariable("shopId") String shopId ) throws ShopNotFoundException {
        Shop shop = foodOrderingService.findShopById(shopId).get();
        logger.info("findShopById  {0}" + shop);
        return new ResponseEntity<>(shop, HttpStatus.OK);
    }

    private List<Order> convertJsonToObject(String jsonData)   {
        List<Order> orderList;
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            orderList = objectMapper.readValue(jsonData, List.class);

        }catch (JsonProcessingException jpe){
            orderList = new ArrayList<>();
        }
        return orderList;
    }

    @GetMapping("/download")
    public void downloadFile(HttpServletResponse response) throws IOException {
        // Set the content type and attachment header.
        response.setContentType("application/octet-stream");
        response.setHeader("Content-Disposition", "attachment; filename=\"example.txt\"");

        // Write some content to the response output stream.
        String content = "This is an example file content.";
        response.getOutputStream().write(content.getBytes());

        // Flush the output stream and close the response.
        response.getOutputStream().flush();
    }




}