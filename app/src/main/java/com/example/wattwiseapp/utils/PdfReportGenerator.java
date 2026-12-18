package com.example.wattwiseapp.utils;

import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Environment;
import android.widget.Toast;

import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.example.wattwiseapp.R;
import com.example.wattwiseapp.database.DatabaseHelper;
import com.example.wattwiseapp.models.Appliance;
import com.example.wattwiseapp.models.SlabBreakdownItem;

import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class PdfReportGenerator {

    public static File generatePdfReport(Context context, DatabaseHelper db, PreferencesManager prefs) {
        List<Appliance> applianceList = db.getAllAppliances();
        float totalUnits = CalculatorUtils.calculateTotalMonthlyUnits(applianceList);

        List<SlabBreakdownItem> slabBreakdown = new ArrayList<>();
        float finalBill = CalculatorUtils.calculateTotalEstimatedBillFromPrefs(prefs, totalUnits, slabBreakdown);
        float baseCost = CalculatorUtils.calculateBaseCostFromPrefs(prefs, totalUnits, null);

        float fixed = prefs.getFixedCharges();
        float additional = prefs.getAdditionalCharges();
        float custom = prefs.getCustomCharges();
        float taxPercent = prefs.getTaxPercentage();
        float subtotal = baseCost + fixed + additional + custom;
        float taxAmount = (taxPercent / 100.0f) * subtotal;

        SimpleDateFormat sdfDate = new SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.getDefault());
        SimpleDateFormat sdfFileDate = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault());
        SimpleDateFormat sdfPeriod = new SimpleDateFormat("MMMM yyyy", Locale.getDefault());
        Date now = new Date();

        String formattedDate = sdfDate.format(now);
        String periodName = sdfPeriod.format(now);
        String userName = prefs.getUserName();

        // Create PDF Document (A4 size: 595 x 842 points)
        PdfDocument pdfDocument = new PdfDocument();
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create();
        PdfDocument.Page page = pdfDocument.startPage(pageInfo);
        Canvas canvas = page.getCanvas();
        Paint paint = new Paint();

        int primaryGreen = ContextCompat.getColor(context, R.color.primary_green);
        int primaryDark = ContextCompat.getColor(context, R.color.primary_green_dark);
        int textDark = ContextCompat.getColor(context, R.color.text_primary);
        int textMuted = ContextCompat.getColor(context, R.color.text_secondary);
        int yellowAccent = ContextCompat.getColor(context, R.color.accent_yellow);
        int yellowDark = ContextCompat.getColor(context, R.color.accent_yellow_dark);
        int cardBg = ContextCompat.getColor(context, R.color.primary_green_light);
        int white = ContextCompat.getColor(context, R.color.white);

        // 1. Top Header Banner
        paint.setColor(primaryGreen);
        canvas.drawRect(0, 0, 595, 80, paint);

        paint.setColor(white);
        paint.setTextSize(22);
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        canvas.drawText("WattWise", 30, 42, paint);

        paint.setColor(yellowAccent);
        paint.setTextSize(12);
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.NORMAL));
        canvas.drawText("Smart Household Electricity Consumption & Bill Report", 30, 62, paint);

        // 2. Metadata Bar
        int y = 110;
        paint.setColor(textDark);
        paint.setTextSize(12);
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        canvas.drawText("Billing Period: " + periodName, 30, y, paint);

        paint.setColor(textMuted);
        paint.setTextSize(11);
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.NORMAL));
        canvas.drawText("Generated Date: " + formattedDate, 300, y, paint);

        y += 18;
        canvas.drawText("Prepared For: " + userName + " (BSCS Project Roll: 242201035)", 30, y, paint);

        // Divider Line
        y += 15;
        paint.setColor(primaryGreen);
        paint.setStrokeWidth(1.5f);
        canvas.drawLine(30, y, 565, y, paint);

        // 3. Summary Key Metrics Cards
        y += 20;
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(cardBg);
        canvas.drawRoundRect(30, y, 280, y + 65, 10, 10, paint);
        canvas.drawRoundRect(295, y, 565, y + 65, 10, 10, paint);

        paint.setColor(primaryDark);
        paint.setTextSize(11);
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        canvas.drawText("TOTAL MONTHLY CONSUMPTION", 45, y + 24, paint);
        canvas.drawText("ESTIMATED MONTHLY BILL", 310, y + 24, paint);

        paint.setTextSize(20);
        paint.setColor(primaryGreen);
        canvas.drawText(String.format(Locale.getDefault(), "%.1f kWh", totalUnits), 45, y + 52, paint);

        paint.setColor(yellowDark);
        canvas.drawText(String.format(Locale.getDefault(), "Rs. %.0f", finalBill), 310, y + 52, paint);

        // 4. Tariff & Charges Breakdown Section
        y += 90;
        paint.setColor(primaryGreen);
        paint.setTextSize(14);
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        canvas.drawText("Itemized Electricity Bill Breakdown", 30, y, paint);

        y += 12;
        paint.setColor(textMuted);
        paint.setTextSize(10);
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.NORMAL));
        String modeStr = "SLAB".equalsIgnoreCase(prefs.getTariffMode()) ? "Configurable Slab Tariff (Pakistan Standard)" : String.format(Locale.getDefault(), "Flat Tariff Rate (Rs. %.1f/unit)", prefs.getTariffRate());
        canvas.drawText("Tariff Mode: " + modeStr, 30, y, paint);

        y += 15;
        paint.setTextSize(11);
        paint.setColor(textDark);
        canvas.drawText("• Base Energy Cost:", 40, y, paint);
        canvas.drawText(String.format(Locale.getDefault(), "Rs. %.2f", baseCost), 450, y, paint);

        y += 16;
        canvas.drawText("• Fixed Monthly Charges (Meter/Line):", 40, y, paint);
        canvas.drawText(String.format(Locale.getDefault(), "Rs. %.2f", fixed), 450, y, paint);

        y += 16;
        canvas.drawText("• Fuel & Energy Adjustments (FPA):", 40, y, paint);
        canvas.drawText(String.format(Locale.getDefault(), "Rs. %.2f", additional), 450, y, paint);

        y += 16;
        canvas.drawText("• Other Custom Charges / Duty:", 40, y, paint);
        canvas.drawText(String.format(Locale.getDefault(), "Rs. %.2f", custom), 450, y, paint);

        y += 16;
        canvas.drawText(String.format(Locale.getDefault(), "• Sales Tax / GST (%.1f%%):", taxPercent), 40, y, paint);
        canvas.drawText(String.format(Locale.getDefault(), "Rs. %.2f", taxAmount), 450, y, paint);

        y += 10;
        paint.setColor(primaryGreen);
        paint.setStrokeWidth(1.0f);
        canvas.drawLine(40, y, 545, y, paint);

        y += 16;
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        paint.setTextSize(12);
        canvas.drawText("Final Total Estimated Bill:", 40, y, paint);
        canvas.drawText(String.format(Locale.getDefault(), "Rs. %.2f", finalBill), 450, y, paint);

        // 5. Appliance Consumption Table
        y += 35;
        paint.setColor(primaryGreen);
        paint.setTextSize(14);
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        canvas.drawText("Registered Household Appliances Breakdown", 30, y, paint);

        y += 15;
        // Table Header Fill
        paint.setColor(primaryGreen);
        canvas.drawRect(30, y, 565, y + 22, paint);

        paint.setColor(white);
        paint.setTextSize(10);
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        canvas.drawText("Appliance Name", 38, y + 15, paint);
        canvas.drawText("Category", 180, y + 15, paint);
        canvas.drawText("Power", 270, y + 15, paint);
        canvas.drawText("Qty", 335, y + 15, paint);
        canvas.drawText("Usage", 370, y + 15, paint);
        canvas.drawText("Monthly kWh", 440, y + 15, paint);
        canvas.drawText("Est. Cost", 515, y + 15, paint);

        y += 22;
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.NORMAL));
        paint.setTextSize(10);

        float effectiveRate = totalUnits > 0 ? (baseCost / totalUnits) : prefs.getTariffRate();

        if (applianceList.isEmpty()) {
            y += 20;
            paint.setColor(textMuted);
            canvas.drawText("No appliances registered in database.", 38, y, paint);
        } else {
            int rowHeight = 20;
            for (int i = 0; i < applianceList.size(); i++) {
                if (y > 750) break; // Keep within A4 page bounds

                Appliance app = applianceList.get(i);
                float appUnits = app.getMonthlyUnits();
                float appCost = appUnits * effectiveRate;

                if (i % 2 == 1) {
                    paint.setColor(cardBg);
                    canvas.drawRect(30, y, 565, y + rowHeight, paint);
                }

                paint.setColor(textDark);
                canvas.drawText(truncateText(app.getName(), 22), 38, y + 14, paint);
                canvas.drawText(truncateText(app.getCategory(), 14), 180, y + 14, paint);
                canvas.drawText(String.format(Locale.getDefault(), "%.0fW", app.getWatts()), 270, y + 14, paint);
                canvas.drawText(String.valueOf(app.getQuantity()), 335, y + 14, paint);
                canvas.drawText(String.format(Locale.getDefault(), "%.1fh/d", app.getHoursPerDay()), 370, y + 14, paint);
                canvas.drawText(String.format(Locale.getDefault(), "%.1f kWh", appUnits), 440, y + 14, paint);
                canvas.drawText(String.format(Locale.getDefault(), "Rs.%.0f", appCost), 515, y + 14, paint);

                y += rowHeight;
            }
        }

        // 6. Page Footer
        paint.setColor(primaryGreen);
        paint.setStrokeWidth(1.0f);
        canvas.drawLine(30, 800, 565, 800, paint);

        paint.setColor(textMuted);
        paint.setTextSize(9);
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.ITALIC));
        canvas.drawText("WattWise Android Application • Student: Mohammad Huzaifa (242201035)", 30, 815, paint);
        canvas.drawText("Note: Estimated electricity bill calculation for academic demonstration.", 300, 815, paint);

        pdfDocument.finishPage(page);

        // Save PDF to Documents Directory
        File pdfDir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS);
        if (pdfDir != null && !pdfDir.exists()) {
            pdfDir.mkdirs();
        }

        String fileName = "WattWise_Report_" + sdfFileDate.format(now) + ".pdf";
        File pdfFile = new File(pdfDir, fileName);

        try (FileOutputStream fos = new FileOutputStream(pdfFile)) {
            pdfDocument.writeTo(fos);
            pdfDocument.close();
            return pdfFile;
        } catch (Exception e) {
            pdfDocument.close();
            return null;
        }
    }

    public static void sharePdfReport(Context context, File pdfFile) {
        if (pdfFile == null || !pdfFile.exists()) {
            Toast.makeText(context, "PDF file not found. Please generate report first.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            Uri pdfUri = FileProvider.getUriForFile(context, context.getPackageName() + ".fileprovider", pdfFile);
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("application/pdf");
            shareIntent.putExtra(Intent.EXTRA_STREAM, pdfUri);
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "WattWise Electricity Report");
            shareIntent.putExtra(Intent.EXTRA_TEXT, "Attached is the WattWise Electricity Consumption & Bill Report.");
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            context.startActivity(Intent.createChooser(shareIntent, "Share WattWise Electricity Report PDF"));
        } catch (Exception e) {
            Toast.makeText(context, "Error sharing PDF: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private static String truncateText(String text, int maxLen) {
        if (text == null) return "";
        if (text.length() <= maxLen) return text;
        return text.substring(0, maxLen - 2) + "..";
    }
}
