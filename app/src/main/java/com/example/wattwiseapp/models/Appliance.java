package com.example.wattwiseapp.models;

public class Appliance {
    private int id;
    private String name;
    private String category;
    private float watts;
    private int quantity;
    private float hoursPerDay;
    private int daysPerMonth;

    public Appliance(int id, String name, String category, float watts, int quantity, float hoursPerDay, int daysPerMonth) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.watts = watts;
        this.quantity = quantity;
        this.hoursPerDay = hoursPerDay;
        this.daysPerMonth = daysPerMonth;
    }

    public Appliance(String name, String category, float watts, int quantity, float hoursPerDay, int daysPerMonth) {
        this.id = -1;
        this.name = name;
        this.category = category;
        this.watts = watts;
        this.quantity = quantity;
        this.hoursPerDay = hoursPerDay;
        this.daysPerMonth = daysPerMonth;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public float getWatts() { return watts; }
    public void setWatts(float watts) { this.watts = watts; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public float getHoursPerDay() { return hoursPerDay; }
    public void setHoursPerDay(float hoursPerDay) { this.hoursPerDay = hoursPerDay; }

    public int getDaysPerMonth() { return daysPerMonth; }
    public void setDaysPerMonth(int daysPerMonth) { this.daysPerMonth = daysPerMonth; }

    public float getMonthlyUnits() {
        // Formula: (Watts * Quantity * HoursPerDay / 1000) * DaysPerMonth
        float dailyUnits = (watts * quantity * hoursPerDay) / 1000.0f;
        return dailyUnits * daysPerMonth;
    }
}
