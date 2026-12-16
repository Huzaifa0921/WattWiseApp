package com.example.wattwiseapp.models;

public class SlabBreakdownItem {
    private final String slabLabel;
    private final int unitsInSlab;
    private final float rate;
    private final float cost;

    public SlabBreakdownItem(String slabLabel, int unitsInSlab, float rate, float cost) {
        this.slabLabel = slabLabel;
        this.unitsInSlab = unitsInSlab;
        this.rate = rate;
        this.cost = cost;
    }

    public String getSlabLabel() { return slabLabel; }
    public int getUnitsInSlab() { return unitsInSlab; }
    public float getRate() { return rate; }
    public float getCost() { return cost; }
}
