package com.example.wattwiseapp.utils;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;

import com.example.wattwiseapp.R;
import com.example.wattwiseapp.database.DatabaseHelper;
import com.example.wattwiseapp.models.Appliance;

import java.util.List;
import java.util.Locale;

public class NotificationHelper {

    private static final String CHANNEL_ID = "wattwise_notifications";
    private static final String CHANNEL_NAME = "WattWise Reminders & Alerts";
    private static final String CHANNEL_DESC = "Notifications for bill reviews, consumption alerts, and energy saving tips.";

    public static void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, CHANNEL_NAME, NotificationManager.IMPORTANCE_DEFAULT
            );
            channel.setDescription(CHANNEL_DESC);

            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    public static void sendNotification(Context context, String title, String message, int notificationId) {
        PreferencesManager prefs = new PreferencesManager(context);
        if (!prefs.isNotificationsEnabled()) {
            return;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                return;
            }
        }

        createNotificationChannel(context);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(message)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true);

        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null) {
            manager.notify(notificationId, builder.build());
        }
    }

    public static void triggerReminders(Context context, DatabaseHelper db, PreferencesManager prefs) {
        if (!prefs.isNotificationsEnabled()) {
            return;
        }

        List<Appliance> appliances = db.getAllAppliances();
        float totalUnits = CalculatorUtils.calculateTotalMonthlyUnits(appliances);

        // 1. Monthly Bill Review Reminder
        sendNotification(context, "⚡ Monthly Bill Review Reminder",
                "Review your estimated monthly bill calculation in WattWise to stay on budget.", 1001);

        // 2. Consumption Review Reminder
        sendNotification(context, "📊 Consumption Review",
                String.format(Locale.getDefault(), "Total household consumption is currently %.1f kWh across %d appliances.", totalUnits, appliances.size()), 1002);

        // 3. High Electricity Consumption Alert
        if (totalUnits > 250.0f) {
            Appliance highest = CalculatorUtils.getHighestConsumingAppliance(appliances);
            String highestName = highest != null ? highest.getName() : "heavy appliances";
            sendNotification(context, "⚠️ High Energy Consumption Alert",
                    String.format(Locale.getDefault(), "Total usage (%.1f kWh) is above baseline. High consumer: %s.", totalUnits, highestName), 1003);
        }

        // 4. Energy-Saving Tip Suggestion
        sendNotification(context, "🌱 Energy-Saving Suggestion",
                "Tip: Set your Air Conditioner to 26°C and clean refrigerator coils to reduce monthly electricity usage.", 1004);
    }
}
