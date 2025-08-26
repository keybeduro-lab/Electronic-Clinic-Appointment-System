/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Clinic;

/**
 *
 * @author USER
 */
public class Validation {

    public static boolean isValidPassword(String password){
        return password.length() >= 8;
    }

    public static boolean isValidPhNumber(String contactNumber){
        return contactNumber.matches("^09\\d{9}$");
    }

    public static String capitalizeWords(String input) {
        String[] words = input.split("\\s+");
        StringBuilder capitalized = new StringBuilder();
        for (String word : words) {
            if (!word.isEmpty()) {
                capitalized.append(Character.toUpperCase(word.charAt(0)))
                           .append(word.substring(1).toLowerCase())
                           .append(" ");
            }
        }
        return capitalized.toString().trim();
    }

    public static void handleError(String message) {
        System.out.println("Error: " + message);
    }
}
