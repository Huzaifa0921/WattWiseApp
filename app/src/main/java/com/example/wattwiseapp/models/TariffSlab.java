package com.example.wattwiseapp.models;

public class TariffSlab {
    private int fromUnit;
    private int toUnit; // -1 for unlimited (e.g. 301+)
    private float rate;

    public TariffSlab(int fromUnit, int toUnit, float rate) {
        this.fromUnit = fromUnit;
        this.toUnit = toUnit;
        this.rate = rate;
    }

    public int getFromUnit() { return fromUnit; }
    public void setFromUnit(int fromUnit) { this.fromUnit = fromUnit; }

    public int getToUnit() { return toUnit; }
    public void setToUnit(int toUnit) { this.toUnit = toUnit; }

    public float getRate() { return rate; }
    public void setRate(float rate) { this.rate = rate; }

    public boolean isUnlimited() {
        return toUnit <= 0 || toUnit == Integer.MAX_VALUE;
    }

    public String getRangeLabel() {
        if (isUnlimited()) {
            return fromUnit + "+ units";
        }
        return fromUnit + " - " + toUnit + " units";
    }

    public String getSerialized() {
        return fromUnit + "-" + (isUnlimited() ? "MAX" : toUnit) + ":" + rate;
    }

    public static TariffSlab parseSerialized(String str) {
        try {
            String[] parts = str.split(":");
            String[] range = parts[0].split("-");
            int from = Integer.parseInt(range[0].trim());
            int to = range[1].trim().equalsIgnoreCase("MAX") ? -1 : Integer.parseInt(range[1].trim());
            float rate = Float.parseFloat(parts[1].trim());
            return new TariffSlab(from, to, rate);
        } catch (Exception e) {
            return null;
        }
    }
}
