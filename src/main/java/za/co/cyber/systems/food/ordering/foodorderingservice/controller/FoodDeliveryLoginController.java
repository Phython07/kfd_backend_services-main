package za.co.cyber.systems.food.ordering.foodorderingservice.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import za.co.cyber.systems.food.ordering.foodorderingservice.dto.ForgotStoreOwnerRequestDto;
import za.co.cyber.systems.food.ordering.foodorderingservice.dto.ForgotStoreOwnerResponse;
import za.co.cyber.systems.food.ordering.foodorderingservice.dto.LoginRequestDto;
import za.co.cyber.systems.food.ordering.foodorderingservice.dto.LoginResponseDto;
import za.co.cyber.systems.food.ordering.foodorderingservice.model.UserType;
import za.co.cyber.systems.food.ordering.foodorderingservice.service.FoodOrderingService;

import java.math.BigDecimal;

@RestController
@RequestMapping(value = "/food-delivery-service/api/v1")
public class FoodDeliveryLoginController {

    private Logger logger = LoggerFactory.getLogger(FoodDeliveryLoginController.class);
    private final FoodOrderingService foodOrderingService;

    public FoodDeliveryLoginController(FoodOrderingService foodOrderingService) {
        this.foodOrderingService = foodOrderingService;
    }


    @PostMapping(value = "/auth/partner/login",consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<LoginResponseDto> authenticatePartner(@RequestBody LoginRequestDto loginDto){

        LoginResponseDto response = foodOrderingService.findShopByUsername(loginDto.getUsername());//ownerEmail

         logger.info("partner login response "+response);
         return new ResponseEntity<>(response,HttpStatus.OK);
    }

    @PostMapping(value = "/auth/customer/login",consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<LoginResponseDto> authenticateCustomer(@RequestBody LoginRequestDto loginDto){

        LoginResponseDto response = foodOrderingService.findCustomerByCredentials(loginDto.getUsername(), loginDto.getPassword());//ownerEmail

        logger.info("customer login response "+response);
        return new ResponseEntity<>(response,HttpStatus.OK);
    }

    @PostMapping(value = "/auth/courier/login",consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<LoginResponseDto> authenticateCourier(@RequestBody LoginRequestDto loginDto){

        LoginResponseDto response = foodOrderingService.findCourierByUsername(loginDto.getUsername());//ownerEmail

        logger.info("courier login response "+response);
        return new ResponseEntity<>(response,HttpStatus.OK);
    }


    @PostMapping(value = "/forgot/password",consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ForgotStoreOwnerResponse> forgotStoreOwner(ForgotStoreOwnerRequestDto forgotStoreOwnerRequestDto){

        ForgotStoreOwnerResponse response = ForgotStoreOwnerResponse.builder().message("why did you forget ur pass hehehe, anyway check you email!").build();
        logger.info("forgot password response "+response);

        return new ResponseEntity<>(response,HttpStatus.OK);
    }





}
