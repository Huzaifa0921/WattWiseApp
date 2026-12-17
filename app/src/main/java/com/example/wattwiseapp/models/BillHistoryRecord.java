package com.example.wattwiseapp.models;

public class BillHistoryRecord {
    private int id;
    private String calcDate;
    private String billingPeriod;
    private float totalUnits;
    private float estimatedBill;
    private String tariffMode;
    private float tariffRate;
    private float fixedCharges;
    private float additionalCharges;
    private float customCharges;
    private float taxAmount;
    private int applianceCount;
    private String snapshotDetails;

    public BillHistoryRecord(int id, String calcDate, String billingPeriod, float totalUnits, float estimatedBill,
                             String tariffMode, float tariffRate, float fixedCharges, float additionalCharges,
                             float customCharges, float taxAmount, int applianceCount, String snapshotDetails) {
        this.id = id;
        this.calcDate = calcDate;
        this.billingPeriod = billingPeriod;
        this.totalUnits = totalUnits;
        this.estimatedBill = estimatedBill;
        this.tariffMode = tariffMode;
        this.tariffRate = tariffRate;
        this.fixedCharges = fixedCharges;
        this.additionalCharges = additionalCharges;
        this.customCharges = customCharges;
        this.taxAmount = taxAmount;
        this.applianceCount = applianceCount;
        this.snapshotDetails = snapshotDetails;
    }

    public BillHistoryRecord(String calcDate, String billingPeriod, float totalUnits, float estimatedBill,
                             String tariffMode, float tariffRate, float fixedCharges, float additionalCharges,
                             float customCharges, float taxAmount, int applianceCount, String snapshotDetails) {
        this(-1, calcDate, billingPeriod, totalUnits, estimatedBill, tariffMode, tariffRate, fixedCharges, additionalCharges, customCharges, taxAmount, applianceCount, snapshotDetails);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCalcDate() { return calcDate; }
    public void setCalcDate(String calcDate) { this.calcDate = calcDate; }

    public String getBillingPeriod() { return billingPeriod; }
    public void setBillingPeriod(String billingPeriod) { this.billingPeriod = billingPeriod; }

    public float getTotalUnits() { return totalUnits; }
    public void setTotalUnits(float totalUnits) { this.totalUnits = totalUnits; }

    public float getEstimatedBill() { return estimatedBill; }
    public void setEstimatedBill(float estimatedBill) { this.estimatedBill = estimatedBill; }

    public String getTariffMode() { return tariffMode; }
    public void setTariffMode(String tariffMode) { this.tariffMode = tariffMode; }

    public float getTariffRate() { return tariffRate; }
    public void setTariffRate(float tariffRate) { this.tariffRate = tariffRate; }

    public float getFixedCharges() { return fixedCharges; }
    public void setFixedCharges(float fixedCharges) { this.fixedCharges = fixedCharges; }

    public float getAdditionalCharges() { return additionalCharges; }
    public void setAdditionalCharges(float additionalCharges) { this.additionalCharges = additionalCharges; }

    public float getCustomCharges() { return customCharges; }
    public void setCustomCharges(float customCharges) { this.customCharges = customCharges; }

    public float getTaxAmount() { return taxAmount; }
    public void setTaxAmount(float taxAmount) { this.taxAmount = taxAmount; }

    public int getApplianceCount() { return applianceCount; }
    public void setApplianceCount(int applianceCount) { this.applianceCount = applianceCount; }

    public String getSnapshotDetails() { return snapshotDetails; }
    public void setSnapshotDetails(String snapshotDetails) { this.snapshotDetails = snapshotDetails; }
}
