# MediPredict — AI Disease Prediction Android App

A complete Android + Flask ML project for disease prediction based on symptoms.

---

## Project Structure

```
MediPredict/
├── app/                              # Android application
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/medipredict/
│       │   ├── activities/
│       │   │   ├── SplashActivity.kt       # Launch screen (2.5s)
│       │   │   ├── MainActivity.kt         # Home / feature overview
│       │   │   ├── SymptomActivity.kt      # Symptom search & selection
│       │   │   └── ResultActivity.kt       # Prediction result display
│       │   ├── adapters/
│       │   │   └── SymptomAdapter.kt       # RecyclerView adapter
│       │   ├── models/
│       │   │   ├── Symptom.kt              # Symptom data class
│       │   │   └── PredictionResponse.kt   # API response model
│       │   ├── network/
│       │   │   ├── ApiService.kt           # Retrofit interface
│       │   │   └── ApiClient.kt            # OkHttp + Retrofit singleton
│       │   └── utils/
│       │       ├── SymptomData.kt          # 100+ symptoms catalogue
│       │       └── NetworkUtils.kt         # Connectivity helper
│       └── res/
│           ├── layout/                     # All XML screen layouts
│           ├── drawable/                   # Vector icons + shape drawables
│           ├── values/                     # Colors, strings, themes, dimens
│           ├── anim/                       # Slide/fade animations
│           └── raw/                        # Lottie animation JSON
│
├── backend/                          # Flask ML API
│   ├── app.py                        # Main Flask server + prediction logic
│   ├── requirements.txt
│   └── README.md
│
├── build.gradle
├── settings.gradle
└── gradle.properties
```

---

## Features

| Feature | Description |
|---------|-------------|
| Splash screen | Animated heartbeat logo, 2.5s delay |
| Home screen | Feature cards, hero CTA |
| Symptom selection | 100+ symptoms, category tabs, live search, multi-select |
| Disease prediction | F1-score similarity matching across 13 diseases |
| Results screen | Confidence bar, medicines, diet, precautions |
| Error handling | No-internet state, retry button, descriptive messages |
| Animations | Slide-in/out transitions, Lottie loading pulse |

---

## Supported Diseases

1. Influenza (Flu)
2. Common Cold
3. Typhoid Fever
4. Dengue Fever
5. Malaria
6. COVID-19
7. Pneumonia
8. Gastroenteritis
9. Migraine
10. Urinary Tract Infection (UTI)
11. Hypertension
12. Diabetes
13. Asthma

---

## Setup Instructions

### 1. Backend (Flask API)

```bash
# Navigate to backend folder
cd backend

# Install dependencies
pip install -r requirements.txt

# Start the server
python app.py
```

The server starts at `http://0.0.0.0:5000`

### 2. Android App

#### Configure the API URL

Open `app/src/main/java/com/medipredict/network/ApiClient.kt` and set:

```kotlin
// Android Emulator (default)
private const val BASE_URL = "http://10.0.2.2:5000/"

// Physical device on same WiFi — replace with your machine's IP
private const val BASE_URL = "http://192.168.1.x:5000/"

// Deployed to cloud
private const val BASE_URL = "https://your-api.example.com/"
```

#### Build & Run

1. Open the `MediPredict/` folder in **Android Studio Hedgehog** or newer
2. Let Gradle sync complete
3. Select an emulator (API 26+) or plug in a physical device
4. Click **Run ▶**

---

## API Reference

### POST `/predict`

```bash
curl -X POST http://localhost:5000/predict \
  -H "Content-Type: application/json" \
  -d '{"symptoms": ["High fever", "Chills", "Headache", "Muscle aches", "Fatigue"]}'
```

**Response:**
```json
{
  "disease": "Influenza (Flu)",
  "confidence": 0.85,
  "medicines": [
    "Paracetamol / Acetaminophen — fever & pain relief",
    "Ibuprofen — inflammation & fever"
  ],
  "diet": [
    "Drink 8–10 glasses of water or clear fluids daily",
    "Warm soups and broths to stay nourished"
  ],
  "precautions": [
    "Rest at home — avoid school, work, and public spaces",
    "Wash hands frequently with soap for at least 20 seconds"
  ]
}
```

---

## Tech Stack

| Layer | Technology |
|-------|------------|
| Android UI | Kotlin, Material Design 3, ViewBinding |
| Networking | Retrofit 2 + OkHttp 4 |
| Async | Kotlin Coroutines + Lifecycle |
| Animations | Lottie |
| Backend | Python 3.11 + Flask 3.0 |
| Prediction | F1-score symptom matching |

---

## Disclaimer

> MediPredict is a demonstration project for educational purposes.
> It does **not** replace professional medical diagnosis.
> Always consult a qualified healthcare provider for medical advice.
