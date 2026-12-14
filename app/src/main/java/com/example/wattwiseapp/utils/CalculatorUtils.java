package com.example.wattwiseapp.utils;

import com.example.wattwiseapp.models.Appliance;

import java.util.List;

public class CalculatorUtils {

    public static float calculateTotalMonthlyUnits(List<Appliance> appliances) {
        float totalUnits = 0;
        if (appliances != null) {
            for (Appliance app : appliances) {
                totalUnits += app.getMonthlyUnits();
            }
        }
        return totalUnits;
    }

    public static float calculateEstimatedBill(float totalUnits, float tariffRate, float additionalCharges) {
        return (totalUnits * tariffRate) + additionalCharges;
    }

    public static Appliance getHighestConsumingAppliance(List<Appliance> appliances) {
        if (appliances == null || appliances.isEmpty()) {
            return null;
        }
        Appliance highest = appliances.get(0);
        for (Appliance app : appliances) {
            if (app.getMonthlyUnits() > highest.getMonthlyUnits()) {
                highest = app;
            }
        }
        return highest;
    }
}
