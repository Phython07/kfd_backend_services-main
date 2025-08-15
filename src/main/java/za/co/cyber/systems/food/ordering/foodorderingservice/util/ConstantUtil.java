package za.co.cyber.systems.food.ordering.foodorderingservice.util;

import lombok.NonNull;
import za.co.cyber.systems.food.ordering.foodorderingservice.dto.OrderStatusDetailsDto;


import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.SimpleDateFormat;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class ConstantUtil {

public static final String DATE_TIME_FORMAT = "yyyy-MM-dd HH:mm:ss";
public static final String ORDER_NUMBER_DATE_FORMAT = "yyyy-MM-dd";
public static final String DATE_FORMAT = "yyyy-MM-dd";

public static final int ONE = 1;
public static final int FOUR = 1;
public static final String LEADING_ZEROS = "100";
    public static final BigDecimal PARTNER_SERVICE_FEE = new BigDecimal(2.20);
    public static final int FIRST_INDEX = 0;
    public static final String PAYMENT_TYPE_CASH ="CASH" ;
    public static final String PAYMENT_TYPE_WALLET = "WALLET";


    public static final String getCurrentDateTimeFormatter(){
        SimpleDateFormat dateFormat = new SimpleDateFormat(DATE_TIME_FORMAT);
        Calendar calendar = Calendar.getInstance();
        String date = dateFormat.format(calendar.getTime());
        return date;
    }

    public static final String getCurrentDateFormatter(String dateToFormat){

        SimpleDateFormat dateFormat = new SimpleDateFormat(ORDER_NUMBER_DATE_FORMAT);
        Calendar calendar = Calendar.getInstance();
        String dates = dateFormat.format(calendar.getTime());

        return dates;

    }

    public static String getLastThreeCharacters(@NonNull String dataStr){
        int  length = dataStr.length();
        //testmy23d4sc
       return dataStr.substring(18);
    }


    public static final String SIX_DECIMAL_FORMAT = "%.6f";



    public static String formatCashAmount(BigDecimal amount){
        DecimalFormatSymbols decimalFormatSymbols = new DecimalFormatSymbols();
        decimalFormatSymbols.setDecimalSeparator('.');
        decimalFormatSymbols.setGroupingSeparator(' ');
        String strWalletBal = new DecimalFormat("0.00", decimalFormatSymbols).format(amount);
        return  strWalletBal;
    }
    public static double formatCashAmount(String amount){
        DecimalFormatSymbols decimalFormatSymbols = new DecimalFormatSymbols();
        decimalFormatSymbols.setDecimalSeparator('.');
        decimalFormatSymbols.setGroupingSeparator(' ');
        String trimmed = amount.trim();
        //String strWalletBal = new DecimalFormat("#,##0.00", decimalFormatSymbols).format((amount));

        System.out.println("Trimmed Amount: "+trimmed);
       return Double.valueOf(amount.replaceAll("\\s", ""));

    }


    public String coordinateFormatter(double coordinate){
        return String.format(Locale.ROOT, SIX_DECIMAL_FORMAT, coordinate);
    }

    public static String GET_DISPLAY_TIME_DATE(String date){
        DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("yyyy MMMM EEEE HH:mm a", Locale.ENGLISH);
        LocalDateTime dateTime = LocalDateTime.parse(date, inputFormatter);
        return dateTime.format(outputFormatter);

    }
    public static String GET_DISPLAY_TIME_DAY(Date date){
        DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("yyyy MMM EEE dd HH:mm a", Locale.ENGLISH);
        //LocalDateTime dateTime = LocalDateTime.parse(date, inputFormatter);
        return ""+date;//dateTime.format(outputFormatter);

    }

    public static int extractOrderNumber(String orderNumber) {
        try {
            return Integer.parseInt(orderNumber.replaceAll("[^\\d]", ""));
        } catch (NumberFormatException e) {
            return 0;
        }
    }




/*    public static final String getCurrentDate(String dFormat, String dateToFormat){
        SimpleDateFormat dateFormat = new SimpleDateFormat(dFormat);
        Calendar calendar = Calendar.getInstance();
        String date = dateFormat.format(calendar.getTime());
        return date;
    }

    public String generateOrderNumber(String dateString, String shopIdString, int shopCounter){

        getCurrentDate(ORDER_NUMBER_DATE_FORMAT,dateString);


        return shopIdString + dateString + shopCounter ;
    }
    public static InputStream bitmap2InputStream(Bitmap bm) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        bm.compress(Bitmap.CompressFormat.JPEG, 100, baos);
        InputStream is = new ByteArrayInputStream(baos.toByteArray());
        return is;
    }

    public static InputStream bitmap2InputStream(Bitmap bm, int quality) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        bm.compress(Bitmap.CompressFormat.PNG, quality, baos);
        InputStream is = new ByteArrayInputStream(baos.toByteArray());
        return is;
    }
*/}
