package com.example.bankcards.util;

public class CardMaskUtil {
    public static String maskCardNumber(String cardNumber){
        if(cardNumber == null || cardNumber.length() < 4){
            return  "**** **** **** ****";
        }
        String lastFour = cardNumber.substring(cardNumber.length() - 4);
        return "**** **** **** " + lastFour;
    }

    public static String cleanCardNumber(String cardNumber){
        return cardNumber.replaceAll("[\\s-]", "");
    }
}
