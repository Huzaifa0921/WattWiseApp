package com.example.wattwiseapp.utils;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.util.Log;

import com.example.wattwiseapp.database.DatabaseHelper;
import com.example.wattwiseapp.models.Appliance;
import com.example.wattwiseapp.models.BillHistoryRecord;

import org.tensorflow.lite.Interpreter;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.util.List;
import java.util.Locale;

/**
 * Utility class for TensorFlow Lite Multiple Linear Regression inference.
 * Predicts next month's household electricity consumption (in kWh)
 * based on historical bill records and active registered appliances.
 */
public class ElectricityPredictor {

    private static final String TAG = "ElectricityPredictor";
    private static final String MODEL_FILE_NAME = "electricity_predictor.tflite";

    private Interpreter interpreter;
    private boolean isModelLoaded = false;
    private String initErrorMessage = null;

    /**
     * Data holder class for AI Prediction results and insights.
     */
    public static class PredictionResult {
        private final boolean success;
        private final float predictedUnits;
        private final float predictedBill;
        private final float previousUnits;
        private final float historicalAvgUnits;
        private final float avgDailyUnits;
        private final int applianceCount;
        private final float trendRatio;
        private final float percentageChange;
        private final boolean isIncrease;
        private final String recommendation;
        private final String statusMessage;

        public PredictionResult(boolean success, float predictedUnits, float predictedBill,
                                float previousUnits, float historicalAvgUnits, float avgDailyUnits,
                                int applianceCount, float trendRatio, float percentageChange,
                                boolean isIncrease, String recommendation, String statusMessage) {
            this.success = success;
            this.predictedUnits = predictedUnits;
            this.predictedBill = predictedBill;
            this.previousUnits = previousUnits;
            this.historicalAvgUnits = historicalAvgUnits;
            this.avgDailyUnits = avgDailyUnits;
            this.applianceCount = applianceCount;
            this.trendRatio = trendRatio;
            this.percentageChange = percentageChange;
            this.isIncrease = isIncrease;
            this.recommendation = recommendation;
            this.statusMessage = statusMessage;
        }

        public static PredictionResult error(String errorMessage) {
            return new PredictionResult(false, 0f, 0f, 0f, 0f, 0f, 0, 1.0f, 0f, false, "", errorMessage);
        }

        public boolean isSuccess() { return success; }
        public float getPredictedUnits() { return predictedUnits; }
        public float getPredictedBill() { return predictedBill; }
        public float getPreviousUnits() { return previousUnits; }
        public float getHistoricalAvgUnits() { return historicalAvgUnits; }
        public float getAvgDailyUnits() { return avgDailyUnits; }
        public int getApplianceCount() { return applianceCount; }
        public float getTrendRatio() { return trendRatio; }
        public float getPercentageChange() { return percentageChange; }
        public boolean isIncrease() { return isIncrease; }
        public String getRecommendation() { return recommendation; }
        public String getStatusMessage() { return statusMessage; }
    }

    public ElectricityPredictor(Context context) {
        initModel(context);
    }

    /**
     * Initializes the TensorFlow Lite interpreter by loading the model from assets.
     */
    private void initModel(Context context) {
        try {
            MappedByteBuffer modelBuffer = loadModelFile(context, MODEL_FILE_NAME);
            Interpreter.Options options = new Interpreter.Options();
            options.setNumThreads(2);
            interpreter = new Interpreter(modelBuffer, options);

            // Verify input and output tensor dimensions
            int[] inputShape = interpreter.getInputTensor(0).shape(); // Expected: [1, 5]
            int[] outputShape = interpreter.getOutputTensor(0).shape(); // Expected: [1, 1]

            Log.d(TAG, String.format("TFLite Model Loaded Successfully. Input shape: [%d, %d], Output shape: [%d, %d]",
                    inputShape[0], inputShape[1], outputShape[0], outputShape[1]));

            isModelLoaded = true;
        } catch (IOException e) {
            Log.e(TAG, "Error loading model file from assets: " + e.getMessage(), e);
            initErrorMessage = "TensorFlow Lite model file '" + MODEL_FILE_NAME + "' could not be loaded from assets.";
            isModelLoaded = false;
        } catch (Exception e) {
            Log.e(TAG, "Error initializing TensorFlow Lite Interpreter: " + e.getMessage(), e);
            initErrorMessage = "Failed to initialize TensorFlow Lite Interpreter: " + e.getMessage();
            isModelLoaded = false;
        }
    }

    private MappedByteBuffer loadModelFile(Context context, String modelFilename) throws IOException {
        AssetFileDescriptor fileDescriptor = context.getAssets().openFd(modelFilename);
        FileInputStream inputStream = new FileInputStream(fileDescriptor.getFileDescriptor());
        FileChannel fileChannel = inputStream.getChannel();
        long startOffset = fileDescriptor.getStartOffset();
        long declaredLength = fileDescriptor.getDeclaredLength();
        MappedByteBuffer buffer = fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength);
        inputStream.close();
        fileDescriptor.close();
        return buffer;
    }

    public boolean isModelLoaded() {
        return isModelLoaded;
    }

    public String getInitErrorMessage() {
        return initErrorMessage;
    }

    /**
     * Runs Multiple Linear Regression inference using Float32 input tensor [1, 5].
     *
     * @param previousMonthUnits     Previous month's electricity consumption in kWh
     * @param avgHistoricalUnits     Average historical monthly consumption in kWh
     * @param avgDailyUnits          Average daily electricity consumption in kWh/day
     * @param applianceCount         Number of registered household appliances
     * @param consumptionTrend       Ratio of previous month to historical average
     * @return Predicted next month electricity consumption in kWh
     */
    public float predictNextMonthConsumption(float previousMonthUnits, float avgHistoricalUnits,
                                             float avgDailyUnits, float applianceCount,
                                             float consumptionTrend) {
        if (!isModelLoaded || interpreter == null) {
            Log.e(TAG, "Interpreter is not initialized. Cannot run prediction.");
            return -1.0f;
        }

        // Feature array order must match Python training order:
        // [previous_month_consumption, avg_historical_consumption, avg_daily_consumption, appliance_count, consumption_trend]
        float[][] input = new float[1][5];
        input[0][0] = Math.max(0.0f, previousMonthUnits);
        input[0][1] = Math.max(0.0f, avgHistoricalUnits);
        input[0][2] = Math.max(0.0f, avgDailyUnits);
        input[0][3] = Math.max(0.0f, applianceCount);
        input[0][4] = Math.max(0.0f, consumptionTrend);

        float[][] output = new float[1][1];

        try {
            interpreter.run(input, output);
            float rawPrediction = output[0][0];

            // Prevent negative consumption predictions
            float finalPrediction = Math.max(0.0f, rawPrediction);
            Log.d(TAG, String.format(Locale.getDefault(), "Inference successful. Raw: %.2f kWh, Clamped: %.2f kWh", rawPrediction, finalPrediction));
            return finalPrediction;

        } catch (Exception e) {
            Log.e(TAG, "Error executing model inference: " + e.getMessage(), e);
            return -1.0f;
        }
    }

    /**
     * Generates a complete AI prediction result using data from SQLite database and Preferences.
     */
    public static PredictionResult generatePrediction(Context context, DatabaseHelper dbHelper, PreferencesManager prefs) {
        ElectricityPredictor predictor = null;
        try {
            predictor = new ElectricityPredictor(context);
            if (!predictor.isModelLoaded()) {
                String errorMsg = predictor.getInitErrorMessage() != null ?
                        predictor.getInitErrorMessage() :
                        "Model file electricity_predictor.tflite is missing or corrupt in assets folder.";
                return PredictionResult.error(errorMsg);
            }

            List<BillHistoryRecord> historyList = dbHelper.getAllBillHistory();
            List<Appliance> applianceList = dbHelper.getAllAppliances();

            float previousUnits;
            float historicalAvgUnits;
            int applianceCount = applianceList != null ? applianceList.size() : 0;

            if (historyList != null && !historyList.isEmpty()) {
                // Use historical bill records
                previousUnits = historyList.get(0).getTotalUnits(); // Most recent record

                float totalHistUnits = 0.0f;
                for (BillHistoryRecord record : historyList) {
                    totalHistUnits += record.getTotalUnits();
                }
                historicalAvgUnits = totalHistUnits / historyList.size();
            } else if (applianceList != null && !applianceList.isEmpty()) {
                // Fallback to current appliance calculation if no historical records exist
                float currentTotal = CalculatorUtils.calculateTotalMonthlyUnits(applianceList);
                if (currentTotal <= 0) {
                    return PredictionResult.error("Not enough historical consumption data to generate an AI prediction. Save more monthly consumption records to enable this feature.");
                }
                previousUnits = currentTotal;
                historicalAvgUnits = currentTotal;
            } else {
                return PredictionResult.error("Not enough historical consumption data to generate an AI prediction. Save more monthly consumption records to enable this feature.");
            }

            float avgDailyUnits = previousUnits / 30.0f;
            float trendRatio = historicalAvgUnits > 0 ? (previousUnits / historicalAvgUnits) : 1.0f;

            // Execute TFLite model inference
            float predictedUnits = predictor.predictNextMonthConsumption(
                    previousUnits, historicalAvgUnits, avgDailyUnits, (float) applianceCount, trendRatio
            );

            if (predictedUnits < 0) {
                return PredictionResult.error("Failed to run AI prediction model inference.");
            }

            // Calculate estimated bill in PKR using existing CalculatorUtils & PreferencesManager
            float predictedBill = CalculatorUtils.calculateTotalEstimatedBillFromPrefs(prefs, predictedUnits, null);

            // Compute change metrics
            float diff = predictedUnits - previousUnits;
            float percentageChange = previousUnits > 0 ? ((diff / previousUnits) * 100.0f) : 0.0f;
            boolean isIncrease = diff > 0;

            String recommendation;
            if (isIncrease && percentageChange > 5.0f) {
                recommendation = String.format(Locale.getDefault(),
                        "Predicted usage is expected to rise by %.1f%%. Consider reducing high-power cooling or heating appliance usage to lower your upcoming bill.", Math.abs(percentageChange));
            } else if (!isIncrease && Math.abs(percentageChange) > 5.0f) {
                recommendation = String.format(Locale.getDefault(),
                        "Great job! Predicted usage shows a decrease of %.1f%%. Maintain your current energy conservation habits.", Math.abs(percentageChange));
            } else {
                recommendation = "Predicted usage remains steady and aligns with your historical electricity consumption patterns.";
            }

            return new PredictionResult(
                    true, predictedUnits, predictedBill, previousUnits,
                    historicalAvgUnits, avgDailyUnits, applianceCount, trendRatio,
                    percentageChange, isIncrease, recommendation, "AI Prediction Generated Successfully"
            );

        } catch (Exception e) {
            Log.e(TAG, "Unexpected error generating AI prediction: " + e.getMessage(), e);
            return PredictionResult.error("An unexpected error occurred while generating prediction: " + e.getMessage());
        } finally {
            if (predictor != null) {
                predictor.close();
            }
        }
    }

    /**
     * Releases TensorFlow Lite Interpreter resources.
     */
    public void close() {
        if (interpreter != null) {
            try {
                interpreter.close();
                interpreter = null;
                isModelLoaded = false;
                Log.d(TAG, "TensorFlow Lite Interpreter closed successfully.");
            } catch (Exception e) {
                Log.e(TAG, "Error closing interpreter: " + e.getMessage(), e);
            }
        }
    }
}
