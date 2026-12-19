package com.example.wattwiseapp.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.wattwiseapp.models.Appliance;
import com.example.wattwiseapp.models.BillHistoryRecord;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "WattWiseDB";
    private static final int DATABASE_VERSION = 2;

    public static final String TABLE_APPLIANCES = "appliances";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_NAME = "name";
    public static final String COLUMN_CATEGORY = "category";
    public static final String COLUMN_WATTS = "watts";
    public static final String COLUMN_QUANTITY = "quantity";
    public static final String COLUMN_HOURS_PER_DAY = "hoursPerDay";
    public static final String COLUMN_DAYS_PER_MONTH = "daysPerMonth";

    private static final String CREATE_TABLE_APPLIANCES = "CREATE TABLE " + TABLE_APPLIANCES + "("
            + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
            + COLUMN_NAME + " TEXT, "
            + COLUMN_CATEGORY + " TEXT, "
            + COLUMN_WATTS + " REAL, "
            + COLUMN_QUANTITY + " INTEGER, "
            + COLUMN_HOURS_PER_DAY + " REAL, "
            + COLUMN_DAYS_PER_MONTH + " INTEGER"
            + ")";

    // Bill History Table
    public static final String TABLE_BILL_HISTORY = "bill_history";
    public static final String COL_HIST_ID = "id";
    public static final String COL_HIST_DATE = "calc_date";
    public static final String COL_HIST_PERIOD = "billing_period";
    public static final String COL_HIST_UNITS = "total_units";
    public static final String COL_HIST_BILL = "estimated_bill";
    public static final String COL_HIST_TARIFF_MODE = "tariff_mode";
    public static final String COL_HIST_TARIFF_RATE = "tariff_rate";
    public static final String COL_HIST_FIXED = "fixed_charges";
    public static final String COL_HIST_ADDITIONAL = "additional_charges";
    public static final String COL_HIST_CUSTOM = "custom_charges";
    public static final String COL_HIST_TAX = "tax_amount";
    public static final String COL_HIST_APP_COUNT = "appliance_count";
    public static final String COL_HIST_SNAPSHOT = "snapshot_details";

    private static final String CREATE_TABLE_BILL_HISTORY = "CREATE TABLE " + TABLE_BILL_HISTORY + "("
            + COL_HIST_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
            + COL_HIST_DATE + " TEXT, "
            + COL_HIST_PERIOD + " TEXT, "
            + COL_HIST_UNITS + " REAL, "
            + COL_HIST_BILL + " REAL, "
            + COL_HIST_TARIFF_MODE + " TEXT, "
            + COL_HIST_TARIFF_RATE + " REAL, "
            + COL_HIST_FIXED + " REAL, "
            + COL_HIST_ADDITIONAL + " REAL, "
            + COL_HIST_CUSTOM + " REAL, "
            + COL_HIST_TAX + " REAL, "
            + COL_HIST_APP_COUNT + " INTEGER, "
            + COL_HIST_SNAPSHOT + " TEXT"
            + ")";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_APPLIANCES);
        db.execSQL(CREATE_TABLE_BILL_HISTORY);
        insertDefaultAppliances(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL(CREATE_TABLE_BILL_HISTORY);
        } else {
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_APPLIANCES);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_BILL_HISTORY);
            onCreate(db);
        }
    }

    private void insertDefaultAppliances(SQLiteDatabase db) {
        addApplianceDirect(db, new Appliance("LED Bulb", "Lighting", 15, 5, 6, 30));
        addApplianceDirect(db, new Appliance("Fan", "Cooling", 80, 3, 10, 30));
        addApplianceDirect(db, new Appliance("Refrigerator", "Kitchen", 200, 1, 24, 30));
        addApplianceDirect(db, new Appliance("Television", "Entertainment", 120, 1, 5, 30));
        addApplianceDirect(db, new Appliance("Air Conditioner", "Cooling", 1500, 1, 6, 30));
        addApplianceDirect(db, new Appliance("Washing Machine", "Other", 500, 1, 2, 12));
        addApplianceDirect(db, new Appliance("Water Pump", "Other", 750, 1, 1, 30));
        addApplianceDirect(db, new Appliance("Iron", "Other", 1000, 1, 1, 20));
    }

    private long addApplianceDirect(SQLiteDatabase db, Appliance appliance) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, appliance.getName());
        values.put(COLUMN_CATEGORY, appliance.getCategory());
        values.put(COLUMN_WATTS, appliance.getWatts());
        values.put(COLUMN_QUANTITY, appliance.getQuantity());
        values.put(COLUMN_HOURS_PER_DAY, appliance.getHoursPerDay());
        values.put(COLUMN_DAYS_PER_MONTH, appliance.getDaysPerMonth());
        return db.insert(TABLE_APPLIANCES, null, values);
    }

    public long insertAppliance(Appliance appliance) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, appliance.getName());
        values.put(COLUMN_CATEGORY, appliance.getCategory());
        values.put(COLUMN_WATTS, appliance.getWatts());
        values.put(COLUMN_QUANTITY, appliance.getQuantity());
        values.put(COLUMN_HOURS_PER_DAY, appliance.getHoursPerDay());
        values.put(COLUMN_DAYS_PER_MONTH, appliance.getDaysPerMonth());
        long id = db.insert(TABLE_APPLIANCES, null, values);
        db.close();
        return id;
    }

    public List<Appliance> getAllAppliances() {
        List<Appliance> applianceList = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_APPLIANCES;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME));
                String category = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY));
                float watts = cursor.getFloat(cursor.getColumnIndexOrThrow(COLUMN_WATTS));
                int quantity = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_QUANTITY));
                float hoursPerDay = cursor.getFloat(cursor.getColumnIndexOrThrow(COLUMN_HOURS_PER_DAY));
                int daysPerMonth = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_DAYS_PER_MONTH));

                Appliance appliance = new Appliance(id, name, category, watts, quantity, hoursPerDay, daysPerMonth);
                applianceList.add(appliance);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return applianceList;
    }

    public int updateAppliance(Appliance appliance) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, appliance.getName());
        values.put(COLUMN_CATEGORY, appliance.getCategory());
        values.put(COLUMN_WATTS, appliance.getWatts());
        values.put(COLUMN_QUANTITY, appliance.getQuantity());
        values.put(COLUMN_HOURS_PER_DAY, appliance.getHoursPerDay());
        values.put(COLUMN_DAYS_PER_MONTH, appliance.getDaysPerMonth());

        int rows = db.update(TABLE_APPLIANCES, values, COLUMN_ID + " = ?", new String[]{String.valueOf(appliance.getId())});
        db.close();
        return rows;
    }

    public void deleteAppliance(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_APPLIANCES, COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
    }

    // --- BILL HISTORY DATABASE OPERATIONS ---

    public long insertBillHistory(BillHistoryRecord record) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_HIST_DATE, record.getCalcDate());
        values.put(COL_HIST_PERIOD, record.getBillingPeriod());
        values.put(COL_HIST_UNITS, record.getTotalUnits());
        values.put(COL_HIST_BILL, record.getEstimatedBill());
        values.put(COL_HIST_TARIFF_MODE, record.getTariffMode());
        values.put(COL_HIST_TARIFF_RATE, record.getTariffRate());
        values.put(COL_HIST_FIXED, record.getFixedCharges());
        values.put(COL_HIST_ADDITIONAL, record.getAdditionalCharges());
        values.put(COL_HIST_CUSTOM, record.getCustomCharges());
        values.put(COL_HIST_TAX, record.getTaxAmount());
        values.put(COL_HIST_APP_COUNT, record.getApplianceCount());
        values.put(COL_HIST_SNAPSHOT, record.getSnapshotDetails());

        long id = db.insert(TABLE_BILL_HISTORY, null, values);
        db.close();
        return id;
    }

    public List<BillHistoryRecord> getAllBillHistory() {
        List<BillHistoryRecord> list = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_BILL_HISTORY + " ORDER BY " + COL_HIST_ID + " DESC";
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_HIST_ID));
                String date = cursor.getString(cursor.getColumnIndexOrThrow(COL_HIST_DATE));
                String period = cursor.getString(cursor.getColumnIndexOrThrow(COL_HIST_PERIOD));
                float units = cursor.getFloat(cursor.getColumnIndexOrThrow(COL_HIST_UNITS));
                float bill = cursor.getFloat(cursor.getColumnIndexOrThrow(COL_HIST_BILL));
                String mode = cursor.getString(cursor.getColumnIndexOrThrow(COL_HIST_TARIFF_MODE));
                float rate = cursor.getFloat(cursor.getColumnIndexOrThrow(COL_HIST_TARIFF_RATE));
                float fixed = cursor.getFloat(cursor.getColumnIndexOrThrow(COL_HIST_FIXED));
                float additional = cursor.getFloat(cursor.getColumnIndexOrThrow(COL_HIST_ADDITIONAL));
                float custom = cursor.getFloat(cursor.getColumnIndexOrThrow(COL_HIST_CUSTOM));
                float tax = cursor.getFloat(cursor.getColumnIndexOrThrow(COL_HIST_TAX));
                int appCount = cursor.getInt(cursor.getColumnIndexOrThrow(COL_HIST_APP_COUNT));
                String snapshot = cursor.getString(cursor.getColumnIndexOrThrow(COL_HIST_SNAPSHOT));

                list.add(new BillHistoryRecord(id, date, period, units, bill, mode, rate, fixed, additional, custom, tax, appCount, snapshot));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    public void deleteBillHistory(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_BILL_HISTORY, COL_HIST_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
    }

    public void deleteAllBillHistory() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_BILL_HISTORY, null, null);
        db.close();
    }
}
