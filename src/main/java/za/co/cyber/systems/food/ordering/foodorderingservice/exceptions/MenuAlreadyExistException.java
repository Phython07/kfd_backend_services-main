package za.co.cyber.systems.food.ordering.foodorderingservice.exceptions;

public class MenuAlreadyExistException extends Exception{

    public MenuAlreadyExistException(String message){
        super(message);
    }
}
