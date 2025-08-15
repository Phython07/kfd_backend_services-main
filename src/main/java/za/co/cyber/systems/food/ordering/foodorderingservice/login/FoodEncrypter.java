package za.co.cyber.systems.food.ordering.foodorderingservice.login;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class FoodEncrypter {
    private static FoodEncrypter foodEncrypter = null;

    public static FoodEncrypter getInstance(){
    if(foodEncrypter == null){
        foodEncrypter = new FoodEncrypter();
    }
    return foodEncrypter;
    }

    private FoodEncrypter(){}


    public String encryptPasswordCode(String password){

        String encryptedpassword = null;
        password ="temppass";//TODO remove temp password
        try
        {
            /* MessageDigest instance for MD5. */
            MessageDigest m = MessageDigest.getInstance("MD5");

            /* Add plain-text password bytes to digest using MD5 update() method. */
            m.update(password.getBytes());

            /* Convert the hash value into bytes */
            byte[] bytes = m.digest();

            /* The bytes array has bytes in decimal form. Converting it into hexadecimal format. */
            StringBuilder converted = new StringBuilder();
            for(int i=0; i< bytes.length ;i++)
            {
                converted.append(Integer.toString((bytes[i] & 0xff) + 0x100, 16).substring(1));
            }

            /* Complete hashed password in hexadecimal format */
            encryptedpassword = converted.toString();
        }
        catch (NoSuchAlgorithmException e)
        {
            e.printStackTrace();
        }
        return encryptedpassword;
    }

}
