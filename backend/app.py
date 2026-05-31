"""
MediPredict — Flask ML Backend
================================
Run with:
    pip install flask scikit-learn numpy pandas
    python app.py

The server listens on  http://0.0.0.0:5000
Android emulator reaches it at  http://10.0.2.2:5000
Physical device: replace with your machine's LAN IP, e.g. http://192.168.1.x:5000
"""

from flask import Flask, request, jsonify
import numpy as np
import json, os, traceback

app = Flask(__name__)

# ─────────────────────────────────────────────────────────────────────────────
#  Disease knowledge base
#  Each entry maps a disease name → symptom list, medicines, diet, precautions
# ─────────────────────────────────────────────────────────────────────────────
DISEASE_DB = {
    "Influenza (Flu)": {
        "symptoms": [
            "High fever", "Chills", "Headache", "Muscle aches", "Fatigue",
            "Cough", "Sore throat", "Runny nose", "Nasal congestion",
            "Loss of appetite", "Weakness"
        ],
        "medicines": [
            "Paracetamol / Acetaminophen — fever & pain relief",
            "Ibuprofen — inflammation & fever",
            "Oseltamivir (Tamiflu) — antiviral (if prescribed)",
            "Dextromethorphan — cough suppressant",
            "Saline nasal spray — congestion relief"
        ],
        "diet": [
            "Drink 8–10 glasses of water or clear fluids daily",
            "Warm soups and broths to stay nourished",
            "Honey and ginger tea to soothe the throat",
            "Fresh fruits rich in Vitamin C (oranges, kiwi)",
            "Avoid alcohol and caffeine — they dehydrate you",
            "Light, easily digestible meals"
        ],
        "precautions": [
            "Rest at home — avoid school, work, and public spaces",
            "Wash hands frequently with soap for at least 20 seconds",
            "Cover mouth and nose when coughing or sneezing",
            "Wear a mask to prevent spreading infection",
            "Disinfect commonly touched surfaces",
            "Seek medical help if symptoms worsen after 5 days"
        ]
    },
    "Common Cold": {
        "symptoms": [
            "Runny nose", "Nasal congestion", "Sneezing", "Sore throat",
            "Cough", "Low-grade fever", "Mild headache", "Fatigue", "Weakness"
        ],
        "medicines": [
            "Cetirizine / Loratadine — antihistamine for runny nose",
            "Pseudoephedrine — nasal decongestant",
            "Paracetamol — mild fever & pain",
            "Throat lozenges — sore throat relief",
            "Vitamin C supplements"
        ],
        "diet": [
            "Warm liquids — herbal teas, soups, warm water with lemon",
            "Honey to soothe throat irritation",
            "Foods rich in zinc: pumpkin seeds, lentils",
            "Garlic and ginger — natural antimicrobials",
            "Avoid cold drinks and dairy that can thicken mucus"
        ],
        "precautions": [
            "Rest and sleep adequately",
            "Avoid touching eyes, nose, and mouth",
            "Use disposable tissues and discard immediately",
            "Steam inhalation twice a day for congestion",
            "Maintain good hand hygiene",
            "Keep warm and avoid cold air"
        ]
    },
    "Typhoid Fever": {
        "symptoms": [
            "High fever", "Weakness", "Abdominal pain", "Headache",
            "Diarrhea", "Constipation", "Fatigue", "Loss of appetite",
            "Malaise", "Nausea"
        ],
        "medicines": [
            "Ciprofloxacin — first-line antibiotic (prescription)",
            "Azithromycin — alternative antibiotic (prescription)",
            "Paracetamol — fever management",
            "ORS (Oral Rehydration Salts) — prevent dehydration",
            "Probiotics — restore gut flora after antibiotics"
        ],
        "diet": [
            "High-calorie, easily digestible foods: boiled rice, bananas",
            "Drink only boiled or purified water",
            "Coconut water for electrolyte replacement",
            "Avoid raw vegetables and salads",
            "Avoid spicy, fried, and oily foods",
            "Small frequent meals instead of large ones"
        ],
        "precautions": [
            "Complete the full antibiotic course even if feeling better",
            "Strict personal hygiene — wash hands before eating",
            "Avoid street food and uncooked food",
            "Get Typhoid vaccination for prevention",
            "Isolate patient's utensils to prevent spread",
            "Consult a doctor immediately — Typhoid requires medical supervision"
        ]
    },
    "Dengue Fever": {
        "symptoms": [
            "High fever", "Severe headache", "Muscle aches", "Joint pain",
            "Rash", "Fatigue", "Nausea", "Vomiting", "Eye pain",
            "Loss of appetite"
        ],
        "medicines": [
            "Paracetamol — ONLY for fever (avoid aspirin & ibuprofen)",
            "ORS — oral rehydration therapy",
            "Papaya leaf extract — may help raise platelet count",
            "IV fluids if hospitalised",
            "Antiemetics for nausea (prescription)"
        ],
        "diet": [
            "Papaya leaf juice — natural platelet booster",
            "Pomegranate juice — iron-rich, boosts immunity",
            "Kiwi and orange juice — Vitamin C",
            "Coconut water — electrolytes",
            "Turmeric milk — anti-inflammatory",
            "Avoid spicy and oily foods"
        ],
        "precautions": [
            "Use mosquito repellent creams and sprays",
            "Wear full-sleeved clothing",
            "Use mosquito nets, especially at night",
            "Eliminate standing water (flower pots, coolers, tyres)",
            "Monitor platelet count regularly",
            "Seek hospital care if bleeding or severe pain occurs"
        ]
    },
    "Malaria": {
        "symptoms": [
            "High fever", "Chills", "Headache", "Muscle aches",
            "Fatigue", "Nausea", "Vomiting", "Sweating",
            "Malaise", "Weakness"
        ],
        "medicines": [
            "Artemisinin-based combination therapy (ACT) — prescription",
            "Chloroquine — for sensitive strains (prescription)",
            "Primaquine — prevents relapse (prescription)",
            "Paracetamol — fever management",
            "ORS — hydration support"
        ],
        "diet": [
            "Easily digestible foods: khichdi, dal, boiled vegetables",
            "High fluid intake — coconut water, fruit juices",
            "Foods rich in iron: spinach, beetroot (combat anaemia)",
            "Vitamin C-rich foods to boost absorption of iron",
            "Avoid junk food, alcohol, and tobacco"
        ],
        "precautions": [
            "Take full prescribed course of antimalarials",
            "Use DEET-based mosquito repellents",
            "Sleep under insecticide-treated mosquito nets",
            "Drain stagnant water around the home",
            "Consult a doctor before travelling to endemic areas",
            "Report immediately if symptoms return"
        ]
    },
    "COVID-19": {
        "symptoms": [
            "High fever", "Dry cough", "Fatigue", "Shortness of breath",
            "Loss of appetite", "Muscle aches", "Headache",
            "Sore throat", "Chills", "Breathing difficulty"
        ],
        "medicines": [
            "Paracetamol — fever and pain",
            "Vitamin D, C, and Zinc supplements — immune support",
            "Steam inhalation — respiratory relief",
            "Anticoagulants if prescribed for high-risk patients",
            "Antiviral medications (Molnupiravir / Paxlovid) — prescription only"
        ],
        "diet": [
            "High protein diet: eggs, legumes, dairy, chicken",
            "Vitamin C: citrus fruits, bell peppers, strawberries",
            "Zinc-rich foods: pumpkin seeds, nuts, lentils",
            "Turmeric and ginger — anti-inflammatory",
            "Stay well hydrated with warm water and herbal teas",
            "Avoid alcohol and sugary drinks"
        ],
        "precautions": [
            "Self-isolate immediately for at least 7 days",
            "Wear a well-fitted N95 mask indoors",
            "Monitor oxygen saturation with a pulse oximeter",
            "Seek emergency care if SpO2 drops below 94%",
            "Ventilate rooms and maintain fresh airflow",
            "Get vaccinated and stay updated on boosters"
        ]
    },
    "Pneumonia": {
        "symptoms": [
            "Cough", "Productive cough", "High fever", "Chills",
            "Shortness of breath", "Chest tightness", "Fatigue",
            "Rapid breathing", "Breathing difficulty", "Weakness"
        ],
        "medicines": [
            "Amoxicillin — first-line antibiotic (prescription)",
            "Azithromycin — for atypical pneumonia (prescription)",
            "Paracetamol — fever control",
            "Bronchodilators (Salbutamol) — if wheeze present",
            "Expectorants — to loosen mucus"
        ],
        "diet": [
            "High-protein foods to support immune recovery",
            "Warm soups — chicken broth, lentil soup",
            "Adequate fluid intake: 8–10 glasses daily",
            "Fruits rich in antioxidants: berries, pomegranate",
            "Avoid dairy if it worsens mucus",
            "Small frequent meals to conserve energy"
        ],
        "precautions": [
            "Complete full antibiotic course",
            "Rest completely — avoid exertion",
            "Elevate head while sleeping for easier breathing",
            "Deep breathing exercises after fever subsides",
            "Avoid smoking and secondhand smoke",
            "Pneumococcal vaccine recommended for prevention"
        ]
    },
    "Gastroenteritis": {
        "symptoms": [
            "Nausea", "Vomiting", "Diarrhea", "Abdominal pain",
            "Stomach cramps", "Low-grade fever", "Fatigue",
            "Dehydration", "Loss of appetite", "Weakness"
        ],
        "medicines": [
            "ORS (Oral Rehydration Salts) — essential for hydration",
            "Loperamide (Imodium) — anti-diarrheal (adults only)",
            "Ondansetron — anti-nausea (prescription)",
            "Metronidazole — if bacterial infection suspected",
            "Probiotics — restore healthy gut bacteria"
        ],
        "diet": [
            "BRAT diet: Bananas, Rice, Applesauce, Toast",
            "Clear fluids: water, coconut water, clear broth",
            "Avoid dairy, fatty, and spicy foods",
            "Gradually reintroduce normal foods after 24–48 hours",
            "Avoid raw vegetables and fruits until recovery",
            "Electrolyte drinks to replenish lost minerals"
        ],
        "precautions": [
            "Wash hands thoroughly after toilet use",
            "Avoid food from unhygienic sources",
            "Drink only purified or boiled water",
            "Avoid sharing utensils during illness",
            "Seek medical help if vomiting persists > 24 hours",
            "Watch for signs of severe dehydration in children"
        ]
    },
    "Migraine": {
        "symptoms": [
            "Migraine", "Severe headache", "Nausea", "Vomiting",
            "Sensitivity to light", "Sensitivity to sound",
            "Vision changes", "Dizziness", "Fatigue"
        ],
        "medicines": [
            "Sumatriptan (Imitrex) — migraine-specific (prescription)",
            "Ibuprofen or Naproxen — for mild migraines",
            "Paracetamol + Caffeine combination",
            "Antiemetics: Metoclopramide (prescription)",
            "Propranolol — preventive therapy (prescription)"
        ],
        "diet": [
            "Stay well hydrated throughout the day",
            "Avoid triggers: alcohol, caffeine, aged cheese",
            "Eat regular meals — skipping meals can trigger attacks",
            "Magnesium-rich foods: nuts, seeds, leafy greens",
            "Ginger tea — natural nausea relief",
            "Avoid MSG, nitrates, and artificial sweeteners"
        ],
        "precautions": [
            "Rest in a dark, quiet room during attack",
            "Apply a cold or warm compress to the forehead",
            "Maintain a migraine diary to identify triggers",
            "Ensure 7–8 hours of regular sleep",
            "Manage stress through yoga and meditation",
            "Consult a neurologist for frequent attacks"
        ]
    },
    "Urinary Tract Infection (UTI)": {
        "symptoms": [
            "Frequent urination", "Painful urination", "Blood in urine",
            "Dark urine", "Cloudy urine", "Lower abdominal pain",
            "Urinary incontinence", "Low-grade fever", "Fatigue"
        ],
        "medicines": [
            "Nitrofurantoin — first-line antibiotic (prescription)",
            "Trimethoprim-Sulfamethoxazole (prescription)",
            "Ciprofloxacin — for complicated UTI (prescription)",
            "Paracetamol — pain relief",
            "Cranberry extract supplements — preventive"
        ],
        "diet": [
            "Drink at least 2–3 litres of water daily",
            "Unsweetened cranberry juice — prevents bacterial adhesion",
            "Probiotic yoghurt — restore healthy bacteria",
            "Vitamin C-rich foods — acidify urine",
            "Avoid alcohol, caffeine, and spicy foods",
            "Avoid sugary drinks"
        ],
        "precautions": [
            "Complete the full course of antibiotics",
            "Urinate frequently — do not hold urine",
            "Wipe front to back after using the toilet (women)",
            "Urinate after sexual intercourse",
            "Wear breathable cotton underwear",
            "Avoid scented feminine products"
        ]
    },
    "Hypertension": {
        "symptoms": [
            "Headache", "Dizziness", "Chest pain", "Rapid heartbeat",
            "Shortness of breath", "Vision changes", "Fatigue",
            "Palpitations", "High blood pressure"
        ],
        "medicines": [
            "Amlodipine — calcium channel blocker (prescription)",
            "Losartan — ARB (prescription)",
            "Atenolol — beta-blocker (prescription)",
            "Hydrochlorothiazide — diuretic (prescription)",
            "Aspirin — if cardiovascular risk present (prescription)"
        ],
        "diet": [
            "DASH diet: fruits, vegetables, whole grains, low-fat dairy",
            "Reduce sodium intake to < 2,300 mg/day",
            "Potassium-rich foods: bananas, sweet potatoes, spinach",
            "Limit alcohol to < 1 drink/day",
            "Avoid processed and packaged foods",
            "Limit caffeine intake"
        ],
        "precautions": [
            "Monitor blood pressure at home twice daily",
            "Take medications exactly as prescribed",
            "Exercise 30 minutes daily — walking, swimming",
            "Maintain a healthy BMI",
            "Quit smoking immediately",
            "Manage stress with deep breathing and yoga"
        ]
    },
    "Diabetes": {
        "symptoms": [
            "Frequent urination", "Excessive sweating", "Fatigue",
            "Weakness", "Blurred vision", "Unexplained weight loss",
            "Dehydration", "Headache", "Tingling", "Numbness"
        ],
        "medicines": [
            "Metformin — first-line for Type 2 (prescription)",
            "Insulin therapy — for Type 1 and advanced Type 2",
            "Glipizide / Glibenclamide — sulfonylureas (prescription)",
            "Empagliflozin — SGLT2 inhibitor (prescription)",
            "Vitamin D and B12 supplements"
        ],
        "diet": [
            "Low glycaemic index (GI) foods: oats, legumes, vegetables",
            "Avoid refined carbohydrates: white rice, white bread",
            "Eat small meals every 3–4 hours",
            "Include healthy fats: avocado, nuts, olive oil",
            "Limit fruit juice — eat whole fruits instead",
            "Avoid sugary beverages and sweets"
        ],
        "precautions": [
            "Monitor blood glucose levels as advised",
            "Never skip meals",
            "Inspect feet daily for cuts or sores",
            "Exercise regularly — minimum 150 minutes/week",
            "Annual eye exam and kidney function tests",
            "Carry emergency glucose tablets"
        ]
    },
    "Asthma": {
        "symptoms": [
            "Wheezing", "Shortness of breath", "Chest tightness",
            "Cough", "Breathing difficulty", "Rapid breathing",
            "Fatigue", "Nasal congestion"
        ],
        "medicines": [
            "Salbutamol inhaler (Ventolin) — quick-relief bronchodilator",
            "Budesonide inhaler — inhaled corticosteroid (preventer)",
            "Montelukast — leukotriene modifier (prescription)",
            "Ipratropium bromide — anticholinergic inhaler",
            "Prednisolone — oral steroid for acute attacks (prescription)"
        ],
        "diet": [
            "Vitamin D-rich foods: fatty fish, egg yolks, fortified milk",
            "Fruits rich in antioxidants: apples, oranges, berries",
            "Ginger and turmeric — anti-inflammatory",
            "Avoid sulphite-containing foods: wine, dried fruits",
            "Avoid cold drinks and ice cream",
            "Maintain a healthy weight — obesity worsens asthma"
        ],
        "precautions": [
            "Always carry your rescue inhaler",
            "Identify and avoid triggers: dust, pollen, smoke, pets",
            "Use air purifier at home",
            "Cover mouth during cold or windy weather",
            "Follow your asthma action plan",
            "Seek emergency care for severe attacks"
        ]
    }
}

ALL_SYMPTOM_NAMES = list({
    symptom
    for disease_data in DISEASE_DB.values()
    for symptom in disease_data["symptoms"]
})


# ─────────────────────────────────────────────────────────────────────────────
#  Prediction logic  (cosine-similarity symptom matching)
# ─────────────────────────────────────────────────────────────────────────────

def predict_disease(input_symptoms: list[str]) -> dict:
    """
    Improved prediction logic using weighted symptom matching.
    Some symptoms are more 'defining' for certain diseases.
    """
    input_lower = {s.lower().strip() for s in input_symptoms}

    # Define characteristic symptoms that carry more weight for specific diseases
    WEIGHTED_SYMPTOMS = {
        "Dengue Fever": {"rash", "joint pain", "eye pain"},
        "Malaria": {"chills", "sweating"},
        "Typhoid Fever": {"abdominal pain", "diarrhea", "constipation"},
        "COVID-19": {"loss of appetite", "shortness of breath", "breathing difficulty"},
        "Asthma": {"wheezing", "chest tightness"},
        "Migraine": {"sensitivity to light", "sensitivity to sound", "vision changes"},
        "Urinary Tract Infection (UTI)": {"painful urination", "frequent urination", "blood in urine"}
    }

    best_disease, best_score = None, -1.0

    for disease, data in DISEASE_DB.items():
        disease_syms = {s.lower().strip() for s in data["symptoms"]}
        matched = input_lower & disease_syms

        if not matched:
            continue

        # Base recall: how many of the disease's symptoms did the user provide?
        recall = len(matched) / len(disease_syms)

        # Weighted score: boost if 'characteristic' symptoms are found
        boost = 0
        char_syms = WEIGHTED_SYMPTOMS.get(disease, set())
        char_matched = input_lower & char_syms
        if char_matched:
            boost = (len(char_matched) / len(char_syms)) * 0.5 if char_syms else 0

        # Penalize if user has many symptoms NOT in this disease (precision)
        precision = len(matched) / len(input_lower)

        # Combine recall, precision and boost
        score = (recall * 0.4) + (precision * 0.3) + (boost * 0.3)

        if score > best_score:
            best_score, best_disease = score, disease

    if best_disease is None or best_score < 0.2:
        return {
            "disease": "No specific condition matched",
            "confidence": 0.0,
            "medicines":   ["Please consult a physician for proper diagnosis."],
            "diet":        ["Maintain a balanced diet and stay hydrated."],
            "precautions": ["Seek professional medical advice."]
        }

    data = DISEASE_DB[best_disease]
    # Normalize confidence
    confidence = 0.40 + (best_score * 0.57)
    confidence = round(min(confidence, 0.98), 2)

    return {
        "disease":     best_disease,
        "confidence":  confidence,
        "medicines":   data["medicines"],
        "diet":        data["diet"],
        "precautions": data["precautions"]
    }


# ─────────────────────────────────────────────────────────────────────────────
#  API routes
# ─────────────────────────────────────────────────────────────────────────────

@app.route("/", methods=["GET"])
def health_check():
    return jsonify({"status": "MediPredict API is running", "version": "1.0"})


@app.route("/predict", methods=["POST"])
def predict():
    try:
        body = request.get_json(force=True)
        if not body or "symptoms" not in body:
            return jsonify({"error": "Request body must include 'symptoms' list"}), 400

        symptoms = body["symptoms"]
        if not isinstance(symptoms, list) or len(symptoms) == 0:
            return jsonify({"error": "'symptoms' must be a non-empty list of strings"}), 400
        if len(symptoms) < 3:
            return jsonify({"error": "Please provide at least 3 symptoms for accurate prediction"}), 400

        result = predict_disease(symptoms)
        return jsonify(result), 200

    except Exception as e:
        traceback.print_exc()
        return jsonify({"error": "Internal server error", "detail": str(e)}), 500


@app.route("/symptoms", methods=["GET"])
def get_symptoms():
    """Returns the full list of supported symptoms (useful for autocomplete)."""
    return jsonify({"symptoms": sorted(ALL_SYMPTOM_NAMES)})


@app.route("/diseases", methods=["GET"])
def get_diseases():
    """Returns the list of diseases the model can predict."""
    return jsonify({"diseases": list(DISEASE_DB.keys())})


# ─────────────────────────────────────────────────────────────────────────────
if __name__ == "__main__":
    print("=" * 55)
    print("  MediPredict ML Backend")
    print("  http://0.0.0.0:5000")
    print("  Android emulator → http://10.0.2.2:5000")
    print("=" * 55)
    app.run(host="0.0.0.0", port=5000, debug=True)
