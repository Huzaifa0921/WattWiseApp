package com.example.wattwiseapp.utils;

import android.content.Context;
import android.content.SharedPreferences;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

public class PreferencesManager {
    private static final String PREF_NAME = "WattWisePrefs";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_USER_NAME = "user_name";
    private static final String KEY_USER_EMAIL = "user_email";
    private static final String KEY_USER_PASSWORD_HASH = "user_password_hash";
    private static final String KEY_TARIFF_RATE = "tariff_rate";
    private static final String KEY_FIXED_CHARGES = "fixed_charges";
    private static final String KEY_ADDITIONAL_CHARGES = "additional_charges";
    private static final String KEY_TAX_CHARGES = "tax_charges";

    private final SharedPreferences sharedPreferences;
    private final SharedPreferences.Editor editor;

    public PreferencesManager(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = sharedPreferences.edit();
    }

    public void setLoggedIn(boolean isLoggedIn) {
        editor.putBoolean(KEY_IS_LOGGED_IN, isLoggedIn);
        editor.apply();
    }

    public boolean isLoggedIn() {
        return sharedPreferences.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public void setUserName(String name) {
        editor.putString(KEY_USER_NAME, name);
        editor.apply();
    }

    public String getUserName() {
        return sharedPreferences.getString(KEY_USER_NAME, "Mohammad Huzaifa");
    }

    public void setUserEmail(String email) {
        editor.putString(KEY_USER_EMAIL, email);
        editor.apply();
    }

    public String getUserEmail() {
        return sharedPreferences.getString(KEY_USER_EMAIL, "huzaifa@example.com");
    }

    public static String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            return password;
        }
    }

    public void setUserPassword(String password) {
        editor.putString(KEY_USER_PASSWORD_HASH, hashPassword(password));
        editor.apply();
    }

    public boolean verifyPassword(String inputPassword) {
        String savedHash = sharedPreferences.getString(KEY_USER_PASSWORD_HASH, hashPassword("password123"));
        return hashPassword(inputPassword).equals(savedHash);
    }

    public void setTariffRate(float rate) {
        editor.putFloat(KEY_TARIFF_RATE, rate);
        editor.apply();
    }

    public float getTariffRate() {
        return sharedPreferences.getFloat(KEY_TARIFF_RATE, 35.0f); // Default Rs. 35 per unit
    }

    public void setFixedCharges(float charges) {
        editor.putFloat(KEY_FIXED_CHARGES, charges);
        editor.apply();
    }

    public float getFixedCharges() {
        return sharedPreferences.getFloat(KEY_FIXED_CHARGES, 150.0f); // Default Rs. 150 fixed charges
    }

    public void setAdditionalCharges(float charges) {
        editor.putFloat(KEY_ADDITIONAL_CHARGES, charges);
        editor.apply();
    }

    public float getAdditionalCharges() {
        return sharedPreferences.getFloat(KEY_ADDITIONAL_CHARGES, 100.0f); // Default Rs. 100 additional charges
    }

    public void setTaxCharges(float tax) {
        editor.putFloat(KEY_TAX_CHARGES, tax);
        editor.apply();
    }

    public float getTaxCharges() {
        return sharedPreferences.getFloat(KEY_TAX_CHARGES, 200.0f); // Default Rs. 200 taxes & adjustments
    }

    public void clearSession() {
        editor.clear();
        editor.apply();
    }
}
