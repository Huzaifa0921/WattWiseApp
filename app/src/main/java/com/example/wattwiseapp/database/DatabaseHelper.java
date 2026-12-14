package com.example.wattwiseapp.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.wattwiseapp.models.Appliance;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "WattWiseDB";
    private static final int DATABASE_VERSION = 1;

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

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_APPLIANCES);
        insertDefaultAppliances(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_APPLIANCES);
        onCreate(db);
    }

    private void insertDefaultAppliances(SQLiteDatabase db) {
        // Predefined appliances as requested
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
}
