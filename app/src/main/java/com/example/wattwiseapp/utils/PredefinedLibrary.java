package com.example.wattwiseapp.utils;

import java.util.ArrayList;
import java.util.List;

public class PredefinedLibrary {

    public static class PresetAppliance {
        private final String name;
        private final String category;
        private final float defaultWatts;

        public PresetAppliance(String name, String category, float defaultWatts) {
            this.name = name;
            this.category = category;
            this.defaultWatts = defaultWatts;
        }

        public String getName() { return name; }
        public String getCategory() { return category; }
        public float getDefaultWatts() { return defaultWatts; }

        @Override
        public String toString() {
            if (name.equals("Custom Appliance")) {
                return "Custom Appliance (Manual Entry)";
            }
            return name + " (" + (int) defaultWatts + "W - " + category + ")";
        }
    }

    public static List<PresetAppliance> getPredefinedAppliances() {
        List<PresetAppliance> list = new ArrayList<>();
        list.add(new PresetAppliance("Custom Appliance", "Other", 100));
        list.add(new PresetAppliance("Air Conditioner", "Cooling", 1500));
        list.add(new PresetAppliance("Refrigerator", "Kitchen", 200));
        list.add(new PresetAppliance("Ceiling Fan", "Cooling", 80));
        list.add(new PresetAppliance("LED Bulb", "Lighting", 10));
        list.add(new PresetAppliance("Television", "Entertainment", 120));
        list.add(new PresetAppliance("Washing Machine", "Other", 500));
        list.add(new PresetAppliance("Electric Iron", "Other", 1000));
        list.add(new PresetAppliance("Water Pump", "Other", 750));
        list.add(new PresetAppliance("Microwave", "Kitchen", 1200));
        list.add(new PresetAppliance("Laptop", "Entertainment", 65));
        list.add(new PresetAppliance("Desktop Computer", "Entertainment", 250));
        list.add(new PresetAppliance("Water Heater", "Kitchen", 2000));
        list.add(new PresetAppliance("Electric Kettle", "Kitchen", 1500));
        list.add(new PresetAppliance("Exhaust Fan", "Cooling", 40));
        return list;
    }
}
