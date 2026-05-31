# MediPredict — Backend Setup

## Quick Start

```bash
cd backend
pip install -r requirements.txt
python app.py
```

Server runs at **http://0.0.0.0:5000**

- Android Emulator → `http://10.0.2.2:5000`
- Physical device  → `http://<your-LAN-IP>:5000`

## Endpoints

| Method | Path        | Description                        |
|--------|-------------|------------------------------------|
| GET    | `/`         | Health check                       |
| POST   | `/predict`  | Predict disease from symptoms      |
| GET    | `/symptoms` | List all supported symptoms        |
| GET    | `/diseases` | List all predictable diseases      |

## POST /predict — Example

**Request:**
```json
{
  "symptoms": ["High fever", "Chills", "Headache", "Muscle aches", "Fatigue"]
}
```

**Response:**
```json
{
  "disease": "Influenza (Flu)",
  "confidence": 0.85,
  "medicines": ["Paracetamol / Acetaminophen — fever & pain relief", "..."],
  "diet": ["Drink 8–10 glasses of water daily", "..."],
  "precautions": ["Rest at home", "..."]
}
```
