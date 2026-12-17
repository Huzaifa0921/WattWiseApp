package com.example.wattwiseapp.utils;

import com.example.wattwiseapp.models.Appliance;
import com.example.wattwiseapp.models.SlabBreakdownItem;
import com.example.wattwiseapp.models.TariffSlab;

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

    public static float calculateBaseCost(float totalUnits, float tariffRate) {
        return totalUnits * tariffRate;
    }

    public static float calculateBaseCostFromPrefs(PreferencesManager prefs, float totalUnits, List<SlabBreakdownItem> breakdownOut) {
        String mode = prefs.getTariffMode();
        if ("FLAT".equalsIgnoreCase(mode)) {
            float flatRate = prefs.getTariffRate();
            float cost = totalUnits * flatRate;
            if (breakdownOut != null) {
                breakdownOut.add(new SlabBreakdownItem("Flat Rate", Math.round(totalUnits), flatRate, cost));
            }
            return cost;
        } else {
            List<TariffSlab> slabs = prefs.getSlabList();
            float totalBaseCost = 0;
            float remainingUnits = totalUnits;

            for (TariffSlab slab : slabs) {
                if (remainingUnits <= 0) break;

                int slabCapacity;
                if (slab.isUnlimited()) {
                    slabCapacity = (int) Math.ceil(remainingUnits);
                } else {
                    slabCapacity = slab.getToUnit() - slab.getFromUnit() + 1;
                }

                int unitsInSlab = (int) Math.min(remainingUnits, slabCapacity);
                if (unitsInSlab > 0) {
                    float slabCost = unitsInSlab * slab.getRate();
                    totalBaseCost += slabCost;
                    remainingUnits -= unitsInSlab;

                    if (breakdownOut != null) {
                        breakdownOut.add(new SlabBreakdownItem("Slab (" + slab.getRangeLabel() + ")", unitsInSlab, slab.getRate(), slabCost));
                    }
                }
            }
            return totalBaseCost;
        }
    }

    public static float calculateTotalEstimatedBillFromPrefs(PreferencesManager prefs, float totalUnits, List<SlabBreakdownItem> breakdownOut) {
        float baseCost = calculateBaseCostFromPrefs(prefs, totalUnits, breakdownOut);
        float fixed = prefs.getFixedCharges();
        float additional = prefs.getAdditionalCharges();
        float custom = prefs.getCustomCharges();
        float taxPercent = prefs.getTaxPercentage();

        float subtotal = baseCost + fixed + additional + custom;
        float taxAmount = (taxPercent / 100.0f) * subtotal;

        return subtotal + taxAmount;
    }

    public static float calculateEstimatedBill(float totalUnits, float tariffRate, float additionalCharges) {
        return (totalUnits * tariffRate) + additionalCharges;
    }

    public static float calculateDailyCost(float monthlyBill) {
        return monthlyBill / 30.0f;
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

    public static Appliance getLowestConsumingAppliance(List<Appliance> appliances) {
        if (appliances == null || appliances.isEmpty()) {
            return null;
        }
        Appliance lowest = appliances.get(0);
        for (Appliance app : appliances) {
            if (app.getMonthlyUnits() < lowest.getMonthlyUnits()) {
                lowest = app;
            }
        }
        return lowest;
    }

    public static String validateSlabs(List<TariffSlab> slabs) {
        if (slabs == null || slabs.isEmpty()) {
            return "At least one tariff slab must be defined.";
        }

        for (int i = 0; i < slabs.size(); i++) {
            TariffSlab slab = slabs.get(i);
            if (slab.getRate() < 0) {
                return "Slab rate cannot be negative.";
            }

            if (!slab.isUnlimited() && slab.getFromUnit() > slab.getToUnit()) {
                return "Slab 'From' unit (" + slab.getFromUnit() + ") cannot be greater than 'To' unit (" + slab.getToUnit() + ").";
            }

            if (i == 0 && slab.getFromUnit() != 1) {
                return "The first tariff slab must start at unit 1.";
            }

            if (i > 0) {
                TariffSlab prev = slabs.get(i - 1);
                if (prev.isUnlimited()) {
                    return "Only the last tariff slab can be unlimited (" + prev.getFromUnit() + "+).";
                }
                if (slab.getFromUnit() != prev.getToUnit() + 1) {
                    return "Gap or overlap detected between Slab " + i + " and Slab " + (i + 1) + ".";
                }
            }
        }
        return null;
    }
}
