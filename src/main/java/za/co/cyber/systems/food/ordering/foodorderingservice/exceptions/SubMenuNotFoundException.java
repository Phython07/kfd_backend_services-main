package za.co.cyber.systems.food.ordering.foodorderingservice.exceptions;

public class SubMenuNotFoundException extends RuntimeException{

    public SubMenuNotFoundException(String message){
        super(message);
    }
}
