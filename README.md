# BalineseCulinary
### Undergraduate Final Project

**BalineseCulinary** is an undergraduate final project focused on the classification of traditional Balinese cuisine using Convolutional Neural Networks (CNN) and Transfer Learning.

This project explores deep learning approaches to recognize traditional Balinese food, snacks, and beverages through image classification and implements the selected model into an Android application called **FoodLens**.

## Project Overview

Traditional Balinese cuisine is an important part of Bali's cultural heritage. However, recognizing various traditional dishes can be challenging, especially for people who are unfamiliar with their visual characteristics.

This project aims to develop an image classification system that can identify traditional Balinese cuisine using deep learning techniques.

The dataset consists of **21 traditional Balinese cuisine classes**, grouped into three main categories:

- **Makanan (Food)**
- **Jajanan (Traditional Snacks)**
- **Minuman (Beverages)**

## Research Objectives

- Develop an image classification model for traditional Balinese cuisine.
- Compare the performance of different CNN architectures and Transfer Learning models.
- Evaluate flat and hierarchical classification approaches.
- Implement the selected classification model into an Android application.

## Models

This research evaluates four deep learning architectures:

- Custom CNN
- MobileNetV2
- ResNet50
- EfficientNetB0

Based on the experimental results, **MobileNetV2 achieved the highest accuracy of 96.19% using the flat classification approach**.

The research also evaluates hierarchical classification to examine classification performance across different category levels.

*Note: The reported accuracy represents the model's performance on the research test dataset.*

## Dataset

The dataset contains 6,300 images distributed across 21 classes.

| Category | Number of Images |
|---|---:|
| Makanan | 4,200 |
| Jajanan | 1,500 |
| Minuman | 600 |
| **Total** | **6,300** |

Each class contains 300 images.

The original dataset is available on Kaggle:

**[DataKulinerTradisionalBali – Kaggle](https://www.kaggle.com/datasets/198341c18f6a72f75fb1eb0d84d917fbd1b42fd7a70cd56406850de2a11afd36)**

## FoodLens Android Application

The selected model is integrated into **FoodLens**, an Android application developed to recognize traditional Balinese cuisine.

### Application Preview

<p align="center">
  <img src="https://github.com/gitasriadnyani/BalineseCulinary/blob/main/app/screenshoot_apps/2.%20homescreen.png" width="160" />
  <img src="https://github.com/gitasriadnyani/BalineseCulinary/blob/main/app/screenshoot_apps/5.%20pustaka_kuliner_makanan.png" width="160" />
  <img src="https://github.com/gitasriadnyani/BalineseCulinary/blob/main/app/screenshoot_apps/7.%20pustaka_kuliner_hasil1.png" width="160" />
  <img src="https://github.com/gitasriadnyani/BalineseCulinary/blob/main/app/screenshoot_apps/12.%20Hasil%20Identifikasi.png" width="160" />
  <img src="https://github.com/gitasriadnyani/BalineseCulinary/blob/main/app/screenshoot_apps/13.%20Detail_kuliner1.png" width="160" />
</p>

### Application Features

- Image capture for cuisine recognition.
- Image-based traditional Balinese cuisine classification.
- Culinary library organized by category.
- Classification results and culinary information.

### Application Demo

[![FoodLens Demo](https://img.youtube.com/vi/ajrOwyvt0fA/0.jpg)](https://youtube.com/shorts/ajrOwyvt0fA)

[Watch FoodLens Demo on YouTube](https://youtube.com/shorts/ajrOwyvt0fA)

## Model Deployment

The initial Android prototype used a backend API to process image classification requests.

In the current FoodLens implementation, the TensorFlow Lite model is integrated directly into the Android application to perform on-device inference.

This approach supports:

- Offline model inference.
- Reduced network communication latency.
- Independence from an external classification API.
- Local image processing on the device.

## Technology Stack

### Machine Learning
- Python
- TensorFlow
- Keras
- CNN
- Transfer Learning
- MobileNetV2
- ResNet50
- EfficientNetB0

### Android Development
- Kotlin
- Android Studio
- Jetpack Compose
- TensorFlow Lite

## Repository Structure

```text
BalineseCulinary/
├── app/
│   ├── src/
│   ├── build.gradle.kts
│   └── ...
├── app/screenshoot_apps/
├── README.md
└── ...
```

*Note: This is a simplified overview of the repository structure.*

## Related Projects and Resources

This Android application is part of a broader research project that includes the original image dataset, trained machine learning models, experimental notebooks, and model outputs.

### 1. Original Image Dataset

The dataset used for model development and evaluation contains 6,300 images across 21 traditional Balinese culinary classes.

**Kaggle:** [DataKulinerTradisionalBali](https://www.kaggle.com/datasets/198341c18f6a72f75fb1eb0d84d917fbd1b42fd7a70cd56406850de2a11afd36)

### 2. Trained Model Outputs

A collection of trained model files generated from four CNN architectures:

- Custom CNN
- EfficientNetB0
- MobileNetV2
- ResNet50

The collection includes outputs from Flat and Hierarchical Classification experiments.

**Kaggle:** [KulinerTradisionalBali_Output](https://kaggle.com/datasets/01c8a531b298916989977d8a72603c09a716c0aca2a87397777b342654c34dcc)

### 3. Machine Learning Models and Notebooks

The GitHub repository contains the model development notebooks, training experiments, source code, and selected evaluation documentation, including confusion matrices, accuracy results, and classification reports.

**GitHub:** [BalineseCulinaryModels](https://github.com/gitasriadnyani/BalineseCulinaryModels)

## Installation

To install the FoodLens Android application:

1. Visit the [GitHub Releases](https://github.com/gitasriadnyani/BalineseCulinary/releases) page.
2. Download the latest APK file.
3. Install the APK on an Android device.
4. Open FoodLens to explore its features.

## Research Title

*Klasifikasi Kuliner Tradisional Bali Menggunakan Convolutional Neural Network dan Transfer Learning.*

This repository contains the implementation of the undergraduate final project, including the Android application developed as part of the research.

---

**BalineseCulinary — Preserving Balinese Culinary Heritage Through Artificial Intelligence.**
