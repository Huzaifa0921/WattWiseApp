# ⚡ WattWise – Smart Electricity Bill Calculator

<p align="center">
  <strong>Track. Calculate. Save Energy.</strong>
</p>

<p align="center">
  A smart Android application designed to calculate electricity bills, monitor household appliance consumption, and help users manage their electricity usage efficiently.
</p>

---

## 📱 About WattWise

**WattWise** is an Android-based electricity management application that helps users calculate estimated electricity bills based on their household appliances and daily usage.

Instead of manually calculating electricity consumption, users can add their appliances, configure electricity tariffs, monitor energy usage, and view detailed consumption reports.

WattWise also provides energy-saving recommendations to help users understand which appliances consume the most electricity and how they can potentially reduce their monthly bills.

The goal is to make electricity consumption tracking simple, convenient, and accessible.

---

## ✨ Features

### 🏠 1. Smart Home Dashboard
- Modern and user-friendly dashboard.
- Estimated monthly electricity bill.
- Total monthly electricity consumption.
- Average daily electricity usage.
- Total registered appliances.
- Highest energy-consuming appliance.
- Monthly consumption overview.
- Quick access to important features.
- Recent activity overview.

### 🔌 2. Appliance Management
- Add new household appliances.
- Edit existing appliance information.
- Delete appliances.
- View appliance details.
- Search appliances.
- Filter appliances by category.
- Track appliance-wise electricity consumption.
- Calculate individual appliance costs.

### 📚 3. Predefined Appliance Library

Choose from a collection of commonly used household appliances.

Available appliances include:

- Air Conditioner
- Refrigerator
- Ceiling Fan
- LED Bulb
- Television
- Washing Machine
- Electric Iron
- Water Pump
- Microwave
- Laptop
- Desktop Computer
- Water Heater
- Electric Kettle
- Exhaust Fan
- Custom Appliances

Additional functionality:
- Suggested appliance wattage.
- Editable power consumption.
- Appliance categories.
- Quick appliance selection.

### 🧮 4. Electricity Bill Calculator

Calculate estimated electricity bills using appliance power consumption and usage duration.

**Electricity consumption formula:**

```text
Monthly Units =
(Wattage × Quantity × Daily Hours × Days) / 1000
```

**Electricity cost formula:**

```text
Electricity Cost = Monthly Units × Unit Rate
```

Features:
- Automatic electricity consumption calculation.
- Monthly electricity cost estimation.
- Daily consumption estimation.
- Appliance-wise cost breakdown.
- Total electricity units.
- Fixed monthly charges.
- Additional charges and adjustments.
- Tax calculation.
- Detailed bill summary.

### 💰 5. Electricity Tariff Management
- Custom electricity unit rates.
- Configurable slab-based tariffs.
- Fixed monthly charges.
- Configurable taxes.
- Additional electricity adjustments.
- Custom tariff configuration.
- Detailed tariff breakdown.

Users can configure their electricity rates according to their applicable electricity provider and tariff structure.

### 📊 6. Analytics & Reports
- Daily electricity consumption.
- Weekly consumption overview.
- Monthly consumption reports.
- Yearly consumption overview.
- Appliance-wise consumption analysis.
- Appliance-wise cost comparison.
- Highest energy-consuming appliance.
- Lowest energy-consuming appliance.
- Monthly bill comparison.
- Interactive consumption charts.

### 📜 7. Bill History
- Save previous bill calculations.
- View previous electricity bills.
- Access detailed bill breakdowns.
- Track historical electricity consumption.
- Compare previous bills.
- Delete unwanted history entries.
- Persistent bill records.

### 🌱 8. Energy-Saving Recommendations

WattWise helps users understand their electricity usage and identify opportunities to save energy.

Features:
- Identify high-consuming appliances.
- Personalized electricity-saving suggestions.
- Appliance usage recommendations.
- Electricity consumption analysis.
- Practical energy-saving tips.

**Savings Calculator:**

Users can adjust their appliance usage hours to estimate:

- Previous electricity consumption.
- New electricity consumption.
- Units saved.
- Estimated monthly money saved.

### 📄 9. PDF Reports & Sharing
- Generate electricity consumption reports.
- Export bill calculations as PDF.
- Appliance-wise consumption details.
- Detailed electricity bill breakdown.
- Monthly consumption summaries.
- Save reports to device storage.
- Share reports using Android sharing functionality.

### 🌙 10. Dark Mode
- Light theme.
- Dark theme.
- System default theme.
- Saved appearance preferences.
- Consistent interface across themes.

### 👤 11. Profile & Settings
- User profile management.
- Edit profile information.
- Electricity tariff configuration.
- Currency preferences.
- Theme customization.
- Data backup and restore.
- Clear bill history.
- Application information.

### 🔔 12. Notifications & Reminders
- Monthly bill reminders.
- Electricity consumption reminders.
- High consumption alerts.
- Energy-saving suggestions.
- Customizable notification preferences.

---

## 🎨 User Interface

WattWise focuses on a clean and modern user experience.

Design highlights:

- Green and white color scheme.
- Modern typography.
- Rounded cards and buttons.
- Consistent icons.
- Easy navigation.
- Interactive charts.
- Responsive layouts.
- Light and dark themes.

---

## 🧮 How Electricity Consumption Is Calculated

WattWise uses appliance power ratings and usage duration to estimate electricity consumption.

**Example:**

Suppose a ceiling fan has the following specifications:

| Property | Value |
|---|---:|
| Power | 80 Watts |
| Quantity | 2 |
| Daily Usage | 10 Hours |
| Monthly Usage | 30 Days |

Calculation:

```text
(80 × 2 × 10 × 30) / 1000

= 48 kWh per month
```

If the electricity rate is Rs. 10 per unit:

```text
48 × 10 = Rs. 480
```

Estimated monthly electricity cost: **Rs. 480**

*This is an illustrative calculation and excludes additional charges and taxes.*

---

## 📂 Main Application Modules

| Module | Description |
|---|---|
| Dashboard | Electricity usage overview |
| Appliances | Household appliance management |
| Appliance Library | Predefined appliance selection |
| Calculator | Electricity bill calculation |
| Tariffs | Electricity rate configuration |
| Analytics | Consumption graphs and reports |
| Bill History | Previous bill calculations |
| Energy Saving | Electricity-saving recommendations |
| PDF Reports | Generate and share reports |
| Settings | Profile and application preferences |

---

## 🚀 Getting Started

Follow these steps to run WattWise locally.

### Prerequisites

- Android Studio
- Android SDK
- Java Development Kit (JDK) compatible with the project
- Android Emulator or physical Android device
- Git

### Installation

**1. Clone the repository**

```bash
git clone YOUR_GITHUB_REPOSITORY_URL
```

**2. Open the project**

- Launch Android Studio.
- Select Open Project.
- Choose the cloned WattWise project folder.

**3. Sync Gradle**

Allow Android Studio to download the required dependencies and synchronize the project.

**4. Run the application**

- Connect an Android device or start an emulator.
- Select the application configuration.
- Click the Run button.

---

## 📸 Screenshots

Add screenshots of your application here.

| Home Dashboard | Appliance Management |
|---|---|
| Add Dashboard Screenshot | Add Appliances Screenshot |

| Bill Calculator | Analytics |
|---|---|
| Add Calculator Screenshot | Add Analytics Screenshot |

| Energy Saving | Settings |
|---|---|
| Add Energy Saving Screenshot | Add Settings Screenshot |

---

## 🔮 Future Improvements

Potential future enhancements include:

- Smart electricity consumption predictions.
- Advanced household energy monitoring.
- More detailed electricity tariff support.
- Improved monthly consumption forecasting.
- Additional appliance categories.
- Cloud-based data synchronization.
- Multi-household management.
- More advanced energy-saving analytics.

---

## 🎯 Project Objectives

The main objectives of WattWise are:

1. Simplify household electricity bill calculations.
2. Help users understand appliance-wise electricity consumption.
3. Provide a convenient way to manage household appliances.
4. Improve awareness of electricity usage.
5. Help users identify opportunities to reduce electricity expenses.
6. Provide organized electricity consumption reports.

---

## ⚠️ Disclaimer

WattWise provides estimated electricity consumption and bill calculations based on user-entered appliance information and configured tariff settings.

Actual electricity bills may differ depending on electricity provider rates, taxes, adjustments, meter readings, and other applicable charges.

---

## 👨‍💻 Developer

**Project:** WattWise – Smart Electricity Bill Calculator

**Developer:** Mohammad Huzaifa

**Roll Number:** 242201035

**Program:** BS Computer Science (BSCS 5A)

---

<p align="center">
  <strong>⚡ WattWise</strong>
  <br/>
  <em>Track Your Energy. Understand Your Usage. Save More.</em>
</p>
