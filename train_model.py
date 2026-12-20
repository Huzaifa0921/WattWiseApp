"""
WattWise App - Multiple Linear Regression Model Training Script
Algorithm: Multiple Linear Regression (TensorFlow / Keras single Dense layer)
Target: Predicted Household Electricity Consumption in kWh (Next Month)
Features:
  1. previous_month_consumption (kWh)
  2. avg_historical_consumption (kWh)
  3. avg_daily_consumption (kWh/day)
  4. appliance_count (integer count)
  5. consumption_trend (ratio: previous_month / avg_historical)
"""

import os
import numpy as np
import pandas as pd
import tensorflow as tf
from sklearn.model_selection import train_test_split
from sklearn.metrics import mean_absolute_error, mean_squared_error, r2_score

# Set seed for reproducibility
np.random.seed(42)
tf.random.set_seed(42)

# Generate realistic synthetic dataset based on household electricity usage patterns
def generate_dataset(num_samples=1200):
    # Historical base consumption per household (150 to 500 kWh)
    base_consumption = np.random.uniform(150, 480, num_samples)

    # Appliance count (3 to 18 appliances)
    appliance_count = np.random.randint(3, 19, num_samples)

    # Average historical monthly consumption (kWh)
    avg_hist = base_consumption + (appliance_count * np.random.uniform(5, 12, num_samples))

    # Trend factor (seasonal variation / behavior change between 0.8 and 1.25)
    trend_factor = np.random.uniform(0.85, 1.20, num_samples)

    # Previous month consumption (kWh)
    prev_month = avg_hist * trend_factor + np.random.normal(0, 10, num_samples)
    prev_month = np.maximum(prev_month, 50.0) # Ensure positive

    # Average daily consumption (kWh/day)
    avg_daily = prev_month / 30.0

    # Consumption trend ratio
    consumption_trend = prev_month / np.maximum(avg_hist, 1.0)

    # Target: Next month consumption (kWh) with seasonal/linear regression ground truth
    # Next month depends on previous month (0.5), historical avg (0.35), daily usage (1.5), appliance count (1.2), trend (10.0)
    next_month = (0.52 * prev_month) + (0.32 * avg_hist) + (1.80 * avg_daily) + (1.10 * appliance_count) + (8.5 * consumption_trend) + np.random.normal(0, 8, num_samples)
    next_month = np.maximum(next_month, 40.0)

    df = pd.DataFrame({
        'previous_month_consumption': prev_month.astype(np.float32),
        'avg_historical_consumption': avg_hist.astype(np.float32),
        'avg_daily_consumption': avg_daily.astype(np.float32),
        'appliance_count': appliance_count.astype(np.float32),
        'consumption_trend': consumption_trend.astype(np.float32),
        'next_month_consumption': next_month.astype(np.float32)
    })
    return df

print("Generating synthetic household electricity consumption dataset...")
df = generate_dataset(1500)

X = df[['previous_month_consumption', 'avg_historical_consumption', 'avg_daily_consumption', 'appliance_count', 'consumption_trend']].values
y = df['next_month_consumption'].values

# Split dataset chronologically / train-test split (80% train, 20% test)
X_train, X_test, y_train, y_test = train_test_split(X, y, test_size=0.2, shuffle=False)

print(f"Dataset shape: {df.shape}")
print(f"Training samples: {len(X_train)}, Testing samples: {len(X_test)}")

# Build Multiple Linear Regression Model using Keras single Dense layer (linear activation)
model = tf.keras.Sequential([
    tf.keras.layers.Dense(units=1, input_shape=(5,), activation='linear')
])

model.compile(
    optimizer=tf.keras.optimizers.Adam(learning_rate=0.01),
    loss='mean_squared_error',
    metrics=['mae', 'mse']
)

print("\nTraining Multiple Linear Regression Model...")
history = model.fit(
    X_train, y_train,
    epochs=150,
    batch_size=32,
    validation_split=0.1,
    verbose=0
)

# Evaluate model
y_pred = model.predict(X_test, verbose=0).flatten()

mae = mean_absolute_error(y_test, y_pred)
mse = mean_squared_error(y_test, y_pred)
rmse = np.sqrt(mse)
r2 = r2_score(y_test, y_pred)

print("\n--- Model Evaluation Metrics ---")
print(f"Mean Absolute Error (MAE) : {mae:.4f} kWh")
print(f"Mean Squared Error (MSE)  : {mse:.4f}")
print(f"Root Mean Sq Error (RMSE) : {rmse:.4f} kWh")
print(f"R² Score                  : {r2:.4f}")

# Retrieve learned weights and bias
weights, bias = model.layers[0].get_weights()
print("\n--- Learned Regression Coefficients ---")
feature_names = ['Previous Month (kWh)', 'Historical Avg (kWh)', 'Daily Avg (kWh/day)', 'Appliance Count', 'Consumption Trend']
for name, w in zip(feature_names, weights.flatten()):
    print(f"  {name:25s}: {w:+.4f}")
print(f"  {'Intercept (Bias)':25s}: {bias[0]:+.4f}")

# Convert model to TensorFlow Lite (.tflite)
print("\nConverting model to TensorFlow Lite (.tflite)...")
converter = tf.lite.TFLiteConverter.from_keras_model(model)
tflite_model = converter.convert()

# Ensure assets directory exists
assets_dir = os.path.join('app', 'src', 'main', 'assets')
os.makedirs(assets_dir, exist_ok=True)

output_tflite_path = os.path.join(assets_dir, 'electricity_predictor.tflite')
with open(output_tflite_path, 'wb') as f:
    f.write(tflite_model)

print(f"Successfully saved TFLite model to: {output_tflite_path}")
print(f"Model file size: {len(tflite_model)} bytes")

# Test TFLite interpreter locally
interpreter = tf.lite.Interpreter(model_path=output_tflite_path)
interpreter.allocate_tensors()

input_details = interpreter.get_input_details()
output_details = interpreter.get_output_details()

print("\n--- TFLite Tensor Details ---")
print(f"Input Shape : {input_details[0]['shape']}, Type: {input_details[0]['dtype']}")
print(f"Output Shape: {output_details[0]['shape']}, Type: {output_details[0]['dtype']}")

# Verify inference with a sample test input
sample_input = np.array([[250.0, 240.0, 8.33, 8.0, 1.04]], dtype=np.float32)
interpreter.set_tensor(input_details[0]['index'], sample_input)
interpreter.invoke()
sample_output = interpreter.get_tensor(output_details[0]['index'])

print(f"\nSample Input : {sample_input[0]}")
print(f"Keras Pred   : {model.predict(sample_input, verbose=0)[0][0]:.2f} kWh")
print(f"TFLite Pred  : {sample_output[0][0]:.2f} kWh")
