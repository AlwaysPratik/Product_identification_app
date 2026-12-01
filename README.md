# 🛡️ Product Identification & Anti-Counterfeiting App

[![Build Android APK](https://github.com/AlwaysPratik/Product_identification_app/actions/workflows/build-apk.yml/badge.svg)](https://github.com/AlwaysPratik/Product_identification_app/actions/workflows/build-apk.yml)
[![Release](https://img.shields.io/github/v/release/AlwaysPratik/Product_identification_app?include_prereleases&label=Latest%20Release&color=blue)](https://github.com/AlwaysPratik/Product_identification_app/releases)
[![Platform](https://img.shields.io/badge/Platform-Android%205.0%2B%20(API%2021--33)-3DDC84?logo=android&logoColor=white)](https://developer.android.com)
[![Languages](https://img.shields.io/badge/Languages-Kotlin%20%7C%20Java-purple)](https://kotlinlang.org)
[![Machine Learning](https://img.shields.io/badge/AI%2FML-TensorFlow%20Lite-FF6F00?logo=tensorflow&logoColor=white)](https://www.tensorflow.org/lite)
[![Database](https://img.shields.io/badge/Backend-Firebase%20Realtime%20DB-FFA611?logo=firebase&logoColor=white)](https://firebase.google.com)
[![License](https://img.shields.io/badge/License-Academic%20%2F%20Open-lightgrey)]()

An intelligent Android application engineered for **product authenticity verification**, **counterfeit detection**, and **secure brand supply chain tracking**. The platform combines **on-device Machine Learning (TensorFlow Lite)** image classification and **cryptographic QR Code verification** to empower both consumers and manufacturers in the fight against counterfeit goods.

---

## 📑 Table of Contents

- [Overview](#-overview)
- [Key Features](#-key-features)
- [System Architecture](#-system-architecture)
- [User & Enterprise Workflows](#-user--enterprise-workflows)
- [Technology Stack](#-technology-stack)
- [Repository Structure](#-repository-structure)
- [Getting Started & Installation](#-getting-started--installation)
  - [Prerequisites](#prerequisites)
  - [Clone & Setup](#clone--setup)
  - [Build APK Locally](#build-apk-locally)
  - [Deploy to Device](#deploy-to-device)
- [Download Release Packages](#-download-release-packages)
- [CI/CD Automation](#-cicd-automation)
- [Contributing & License](#-contributing--license)

---

## 🌟 Overview

Counterfeit goods pose severe safety hazards, intellectual property theft, and billions of dollars in global economic loss. This application tackles these challenges with a dual-layer verification paradigm:

1. **Computer Vision & ML Layer**: Uses a deep learning model packaged with TensorFlow Lite (`product.tflite`) running directly on the edge (the user's device). It visually inspects physical products, computes classification confidence, and flags counterfeit probability in real time without requiring heavy server-side processing.
2. **Cryptographic QR Code & Database Layer**: Manufacturers register verified products and generate tamper-proof QR codes. Consumers can scan product codes using the integrated ZXing scanner to cross-reference authenticity against the live Firebase Realtime Database.

---

## 🚀 Key Features

### 🧠 On-Device AI / ML Product Identification
- **Edge Inference**: Utilizes TensorFlow Lite (`product.tflite`) for fast, offline-capable image classification.
- **Counterfeit Probability Calculation**: Estimates fake/anomaly risk percentages alongside classification confidence (e.g., Dairy Milk, Jam, Maggi, Milk, Tea).
- **Flexible Image Input**: Seamless capture via device camera with runtime permission handling or selection from the system photo gallery.

### 📲 QR Code Scanning & Authenticity Verification
- **High-Performance Scanner**: Embedded ZXing scanner for rapid barcode and QR code decoding.
- **Instant Product Lookup**: Retrieves manufacturer details, specifications, expiry/batch details, and genuine certification.

### 🏢 Enterprise / Brand Portal
- **Company Verification**: Multi-step registration validating enterprise credentials and business license numbers.
- **Product Management**: Intuitive interface for brands to register products, enter pricing, description, and specifications.
- **Automated QR Generation**: Generates unique, high-resolution QR codes mapped to database records for direct application onto product packaging.
- **Order Tracking**: Real-time dashboard showing orders placed by consumers.

### 🛒 Consumer Portal & Ordering
- **Intuitive Dashboard**: Clean, modern UI for quick access to camera scanning and AI image analysis.
- **In-App Purchasing**: Direct order submission for authentic products.
- **Automated Email Dispatch**: Automated order confirmations sent to customers and vendors using the JavaMail API.

### 🔐 Security & Reliability
- **Firebase Authentication**: Robust user authentication with separate user and enterprise authorization flows.
- **Secure Data Storage**: Realtime sync and queries backed by Firebase Realtime Database rules.
- **Edge Case Hardening**: Safe null handling, permission checks, and background thread execution to prevent UI freezes.

---

## 🏛️ System Architecture

```mermaid
flowchart TD
    subgraph Client ["Android Client (Kotlin + Java)"]
        UI["User / Company Interface"]
        Scan["ZXing QR Scanner"]
        ML["TFLite Inference Engine (product.tflite)"]
        MailService["JavaMail Dispatcher"]
    end

    subgraph EdgeML ["Edge AI"]
        Cam["Camera / Gallery Image"] --> ML
        ML --> Verdict["Classification & Counterfeit Risk"]
    end

    subgraph CloudServices ["Firebase Cloud Platform"]
        Auth["Firebase Authentication"]
        DB[("Firebase Realtime Database")]
    end

    subgraph SMTP ["Mail Server"]
        SMTPGateway["Gmail / SMTP Gateway"]
    end

    UI --> Scan
    Scan --> DB
    UI --> Auth
    UI --> DB
    MailService --> SMTPGateway
    DB --> UI
```

---

## 🔄 User & Enterprise Workflows

### 1. Consumer Authenticity Check
```mermaid
sequenceDiagram
    autonumber
    actor Consumer
    participant App as Mobile App
    participant TFLite as TFLite Model
    participant Firebase as Firebase Realtime DB

    Consumer->>App: Choose "Detection" or "Scan QR"
    alt Image Analysis
        Consumer->>App: Take Photo or Select from Gallery
        App->>TFLite: Normalize and Feed Tensor (32x32x3)
        TFLite-->>App: Output Class Confidence and Fake %
        App-->>Consumer: Display Authenticity Report
    else QR Code Scan
        Consumer->>App: Scan Product QR Code
        App->>Firebase: Query Product Details by ID
        Firebase-->>App: Return Authenticity and Product Specs
        App-->>Consumer: Display Verified Product Info
        Consumer->>App: Click "Buy Now"
        App->>Firebase: Save Purchase Order
        App->>Consumer: Send Email Confirmation
    end
```

### 2. Company Registration and Product Publishing
```mermaid
sequenceDiagram
    autonumber
    actor Company
    participant App as Mobile App
    participant Firebase as Firebase Database
    participant ZXing as ZXing QR Engine

    Company->>App: Register and Submit License Number
    App->>Firebase: Create Account and Store Verification
    Company->>App: Login to Company Dashboard
    Company->>App: Enter Product Specs (Name, Price, Size)
    App->>Firebase: Store Product in Database
    App->>ZXing: Generate Product QR Code
    ZXing-->>App: Return QR Code Bitmap
    App-->>Company: Display / Export QR Code for Packaging
```

---

## 🛠️ Technology Stack

| Category | Technology | Description |
|---|---|---|
| **Platform** | Android | Minimum SDK 21 (Lollipop), Target SDK 33 (Android 13) |
| **Languages** | Kotlin (1.6+) & Java (8+) | Hybrid modern Kotlin architecture with Java utility modules |
| **Machine Learning** | TensorFlow Lite Support 0.1.0 | `product.tflite` model running on-device for visual classification |
| **Barcode / QR** | ZXing Core 3.4.0 + JourneyApps Embedded 4.3.0 | Real-time QR capture and bitmap generation |
| **Backend & Auth** | Google Firebase | Firebase Auth 21.0.7 & Firebase Realtime Database 20.0.5 |
| **Email Protocol** | JavaMail API (`javax.mail`) | In-app order receipt dispatch over SMTP |
| **Build System** | Gradle 7.5.1 + Android Gradle Plugin 7.2.2 | Automated dependency resolution and APK assembly |
| **CI / CD** | GitHub Actions | Automated build, testing, and release artifact packaging |

---

## 📂 Repository Structure

```
Product_identification_app/
├── .github/
│   └── workflows/
│       ├── build-apk.yml           # CI workflow building Debug APK on push/PR
│       └── release.yml             # CD workflow creating GitHub Releases on tags
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/product_identification_app/
│   │   │   │   ├── MainActivity.kt         # Entry login & role router
│   │   │   │   ├── Userdash.kt             # Consumer navigation hub
│   │   │   │   ├── company_dash.kt         # Enterprise portal hub
│   │   │   │   ├── detection.java          # TFLite image inference & counterfeit check
│   │   │   │   ├── scancode.java           # ZXing camera scanner activity
│   │   │   │   ├── generateqrcode.kt       # Dynamic QR code generation
│   │   │   │   ├── Addproduct.kt           # Add product to inventory
│   │   │   │   ├── buyproduct.kt           # Purchase form & order submission
│   │   │   │   ├── showorder.kt            # Order listing screen
│   │   │   │   ├── ShowPostAdapter.java    # RecyclerView adapter for orders
│   │   │   │   ├── verification.java       # Company licensing verification
│   │   │   │   ├── register.kt             # Consumer registration
│   │   │   │   ├── company_register.kt     # Enterprise registration
│   │   │   │   ├── company_login.kt        # Enterprise login
│   │   │   │   ├── splashscreen.kt         # Animated splash screen
│   │   │   │   ├── send.java & service.java# JavaMail email sender helpers
│   │   │   │   └── order.java              # Order entity model
│   │   │   ├── ml/
│   │   │   │   └── product.tflite          # Embedded TensorFlow Lite model
│   │   │   ├── res/                        # Layouts, drawables, values, colors
│   │   │   └── AndroidManifest.xml         # App permissions & activity declarations
│   │   └── libs/                           # JavaMail JAR dependencies
│   ├── build.gradle                        # App-level build configurations & dependencies
│   └── google-services.json                # Firebase configuration descriptor
├── gradle/wrapper/                         # Gradle wrapper binaries & properties
├── build.gradle                            # Project-level Gradle build file
├── settings.gradle                         # Project module inclusion
└── README.md                               # Project documentation
```

---

## ⚡ Getting Started & Installation

### Prerequisites
- **Android Studio**: Android Studio Dolphin / Flamingo / Electric Eel or newer.
- **Java Development Kit**: JDK 11 (recommended for Android Gradle Plugin 7.2.2).
- **Android SDK**: Build Tools 30.0.3+ and SDK Platform 33.
- **Physical Device or Emulator**: Running Android 5.0 (API level 21) or higher with camera support.

### Clone & Setup
```bash
# Clone the repository
git clone https://github.com/AlwaysPratik/Product_identification_app.git

# Navigate into the project folder
cd Product_identification_app
```

### Build APK Locally
Run the Gradle wrapper to build the debug APK:

**On Windows (PowerShell / Command Prompt):**
```powershell
.\gradlew.bat assembleDebug
```

**On macOS / Linux:**
```bash
chmod +x gradlew
./gradlew assembleDebug
```

The compiled APK will be generated at:
```
app/build/outputs/apk/debug/app-debug.apk
```

### Deploy to Device
Connect an Android device with USB Debugging enabled, or boot an emulator:
```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

---

## 📦 Download Release Packages

You can download ready-to-install Android packages (`.apk`) directly without compiling from source:

- 📥 **[Latest GitHub Release Packages](https://github.com/AlwaysPratik/Product_identification_app/releases)**
- Direct Download: Look for `Product-Identification-App-v1.0.0.apk` under the Assets section of each release.

### Sideloading Instructions:
1. Download the `.apk` file to your Android phone.
2. Open the downloaded file.
3. If prompted, allow "Install from Unknown Sources" in your Android Settings.
4. Tap **Install** and launch the application.

---

## 🤖 CI/CD Automation

This repository includes automated GitHub Actions pipelines:

1. **Continuous Integration (`build-apk.yml`)**:
   - Triggers on every `push` and `pull_request` to `main`.
   - Sets up Temurin JDK 11 and caches Gradle dependencies.
   - Builds `app-debug.apk` and uploads it as a downloadable CI artifact retained for 14 days.
2. **Release Pipeline (`release.yml`)**:
   - Triggers on tags matching `v*` (e.g. `v1.0.0`).
   - Automatically builds the APK, renames it with the tag version, and publishes a new GitHub Release with attached binaries.

---

## 👥 Authors & Academic Credits

- **Author**: [AlwaysPratik](https://github.com/AlwaysPratik)
- **Project**: Final Year Engineering Project — Product Identification & Anti-Counterfeiting Application

---

## 📄 License

This project is developed for educational and academic demonstration purposes. All rights reserved by the respective contributors.

The in-app easing curves are from [Android Open Source Project](https://github.com/aosp-mirror/platform_frameworks_base/tree/android-14.0.0_r1/core/res/res/interpolator) and retain their upstream Apache 2.0 notices.
