package com.example.wattwiseapp.utils;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

import com.example.wattwiseapp.models.TariffSlab;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;

public class PreferencesManager {
    private static final String PREF_NAME = "WattWisePrefs";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_USER_NAME = "user_name";
    private static final String KEY_USER_EMAIL = "user_email";
    private static final String KEY_USER_PASSWORD_HASH = "user_password_hash";
    
    private static final String KEY_TARIFF_MODE = "tariff_mode"; // "FLAT" or "SLAB"
    private static final String KEY_TARIFF_RATE = "tariff_rate"; // Flat rate
    private static final String KEY_FIXED_CHARGES = "fixed_charges";
    private static final String KEY_ADDITIONAL_CHARGES = "additional_charges"; // Fuel Adjustments
    private static final String KEY_CUSTOM_CHARGES = "custom_charges"; // TV Fee / Duty
    private static final String KEY_TAX_PERCENTAGE = "tax_percentage"; // Sales Tax / GST %
    private static final String KEY_SLABS_DATA = "slabs_data";

    private static final String KEY_THEME_MODE = "theme_mode"; // 0 = SYSTEM, 1 = LIGHT, 2 = DARK
    private static final String KEY_CURRENCY_SYMBOL = "currency_symbol"; // Default "Rs."
    private static final String KEY_NOTIFICATIONS_ENABLED = "notifications_enabled";

    private static final String DEFAULT_SLABS_DATA = "1-100:18.0;101-200:24.0;201-300:32.0;301-700:42.0;701-MAX:50.0";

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

    public void setTariffMode(String mode) {
        editor.putString(KEY_TARIFF_MODE, mode);
        editor.apply();
    }

    public String getTariffMode() {
        return sharedPreferences.getString(KEY_TARIFF_MODE, "SLAB"); // Default SLAB for Pakistan tariffs
    }

    public void setTariffRate(float rate) {
        editor.putFloat(KEY_TARIFF_RATE, rate);
        editor.apply();
    }

    public float getTariffRate() {
        return sharedPreferences.getFloat(KEY_TARIFF_RATE, 35.0f); // Default Flat Rate
    }

    public void setFixedCharges(float charges) {
        editor.putFloat(KEY_FIXED_CHARGES, charges);
        editor.apply();
    }

    public float getFixedCharges() {
        return sharedPreferences.getFloat(KEY_FIXED_CHARGES, 150.0f);
    }

    public void setAdditionalCharges(float charges) {
        editor.putFloat(KEY_ADDITIONAL_CHARGES, charges);
        editor.apply();
    }

    public float getAdditionalCharges() {
        return sharedPreferences.getFloat(KEY_ADDITIONAL_CHARGES, 100.0f); // FPA
    }

    public void setCustomCharges(float charges) {
        editor.putFloat(KEY_CUSTOM_CHARGES, charges);
        editor.apply();
    }

    public float getCustomCharges() {
        return sharedPreferences.getFloat(KEY_CUSTOM_CHARGES, 50.0f); // TV Fee / Duty
    }

    public void setTaxPercentage(float percentage) {
        editor.putFloat(KEY_TAX_PERCENTAGE, percentage);
        editor.apply();
    }

    public float getTaxPercentage() {
        return sharedPreferences.getFloat(KEY_TAX_PERCENTAGE, 17.0f); // Default 17% GST
    }

    public void setSlabsData(String slabsData) {
        editor.putString(KEY_SLABS_DATA, slabsData);
        editor.apply();
    }

    public String getSlabsData() {
        return sharedPreferences.getString(KEY_SLABS_DATA, DEFAULT_SLABS_DATA);
    }

    public List<TariffSlab> getSlabList() {
        List<TariffSlab> list = new ArrayList<>();
        String data = getSlabsData();
        if (data != null && !data.isEmpty()) {
            String[] tokens = data.split(";");
            for (String token : tokens) {
                TariffSlab slab = TariffSlab.parseSerialized(token);
                if (slab != null) {
                    list.add(slab);
                }
            }
        }
        if (list.isEmpty()) {
            list.add(new TariffSlab(1, 100, 18.0f));
            list.add(new TariffSlab(101, 200, 24.0f));
            list.add(new TariffSlab(201, 300, 32.0f));
            list.add(new TariffSlab(301, 700, 42.0f));
            list.add(new TariffSlab(701, -1, 50.0f));
        }
        return list;
    }

    public void setSlabList(List<TariffSlab> list) {
        StringBuilder sb = new StringBuilder();
        if (list != null) {
            for (int i = 0; i < list.size(); i++) {
                sb.append(list.get(i).getSerialized());
                if (i < list.size() - 1) {
                    sb.append(";");
                }
            }
        }
        setSlabsData(sb.toString());
    }

    // --- THEME & CURRENCY PREFERENCES ---

    public void setThemeMode(int mode) {
        editor.putInt(KEY_THEME_MODE, mode);
        editor.apply();
        applyThemeMode(mode);
    }

    public int getThemeMode() {
        return sharedPreferences.getInt(KEY_THEME_MODE, 0); // 0 = SYSTEM, 1 = LIGHT, 2 = DARK
    }

    public static void applyThemeMode(int mode) {
        if (mode == 1) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        } else if (mode == 2) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        }
    }

    public void setCurrencySymbol(String symbol) {
        editor.putString(KEY_CURRENCY_SYMBOL, symbol);
        editor.apply();
    }

    public String getCurrencySymbol() {
        return sharedPreferences.getString(KEY_CURRENCY_SYMBOL, "Rs.");
    }

    public void setNotificationsEnabled(boolean enabled) {
        editor.putBoolean(KEY_NOTIFICATIONS_ENABLED, enabled);
        editor.apply();
    }

    public boolean isNotificationsEnabled() {
        return sharedPreferences.getBoolean(KEY_NOTIFICATIONS_ENABLED, true);
    }

    public void clearSession() {
        editor.clear();
        editor.apply();
    }
}
