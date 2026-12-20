package com.example.wattwiseapp;

import org.junit.Test;

import java.io.File;

import static org.junit.Assert.*;

public class ElectricityPredictorTest {

    @Test
    public void testTFLiteModelFileExistsInAssets() {
        File modelFile = new File("src/main/assets/electricity_predictor.tflite");
        assertTrue("Model file electricity_predictor.tflite must exist in app/src/main/assets/", modelFile.exists());
        assertTrue("Model file size should be greater than 500 bytes", modelFile.length() > 500);
        System.out.println("Verified TFLite model file exists in assets with size: " + modelFile.length() + " bytes");
    }

    @Test
    public void testMultipleLinearRegressionCalculation() {
        // Model weights from training:
        // prev_month: +0.6035, hist_avg: +0.3151, daily_avg: -0.3734, app_count: +1.1121, trend: +1.9202, bias: +2.7241
        float prevMonth = 250.0f;
        float histAvg = 240.0f;
        float dailyAvg = 8.33f;
        float appCount = 8.0f;
        float trend = 1.04f;

        float prediction = (0.6035f * prevMonth) + (0.3151f * histAvg) + (-0.3734f * dailyAvg) + (1.1121f * appCount) + (1.9202f * trend) + 2.7241f;

        assertTrue("Prediction should be positive", prediction > 0);
        assertTrue("Prediction should be reasonable", prediction > 150 && prediction < 400);
        System.out.println("Multiple Linear Regression test prediction: " + prediction + " kWh");
    }
}
