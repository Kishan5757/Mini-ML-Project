package com.medipredict.utils

import com.medipredict.models.Symptom

/**
 * SymptomData — static catalogue of symptoms organised by medical category.
 * This mirrors the feature set expected by the ML backend model.
 */
object SymptomData {

    private val symptoms: List<Symptom> = listOf(

        // ── Respiratory ──────────────────────────────────────────────────────
        Symptom("Cough",                       "Respiratory"),
        Symptom("Dry cough",                   "Respiratory"),
        Symptom("Productive cough",            "Respiratory"),
        Symptom("Shortness of breath",         "Respiratory"),
        Symptom("Wheezing",                    "Respiratory"),
        Symptom("Chest tightness",             "Respiratory"),
        Symptom("Sore throat",                 "Respiratory"),
        Symptom("Runny nose",                  "Respiratory"),
        Symptom("Nasal congestion",            "Respiratory"),
        Symptom("Sneezing",                    "Respiratory"),
        Symptom("Hoarseness",                  "Respiratory"),
        Symptom("Rapid breathing",             "Respiratory"),
        Symptom("Breathing difficulty",        "Respiratory"),

        // ── Fever & General ──────────────────────────────────────────────────
        Symptom("High fever",                  "Fever & General"),
        Symptom("Low-grade fever",             "Fever & General"),
        Symptom("Chills",                      "Fever & General"),
        Symptom("Night sweats",                "Fever & General"),
        Symptom("Fatigue",                     "Fever & General"),
        Symptom("Malaise",                     "Fever & General"),
        Symptom("Unexplained weight loss",     "Fever & General"),
        Symptom("Loss of appetite",            "Fever & General"),
        Symptom("Excessive sweating",          "Fever & General"),
        Symptom("Dehydration",                 "Fever & General"),
        Symptom("Weakness",                    "Fever & General"),

        // ── Gastrointestinal ─────────────────────────────────────────────────
        Symptom("Nausea",                      "Gastrointestinal"),
        Symptom("Vomiting",                    "Gastrointestinal"),
        Symptom("Diarrhea",                    "Gastrointestinal"),
        Symptom("Constipation",                "Gastrointestinal"),
        Symptom("Abdominal pain",              "Gastrointestinal"),
        Symptom("Abdominal bloating",          "Gastrointestinal"),
        Symptom("Heartburn",                   "Gastrointestinal"),
        Symptom("Blood in stool",              "Gastrointestinal"),
        Symptom("Jaundice",                    "Gastrointestinal"),
        Symptom("Stomach cramps",              "Gastrointestinal"),
        Symptom("Indigestion",                 "Gastrointestinal"),
        Symptom("Loss of appetite",            "Gastrointestinal"),

        // ── Neurological ─────────────────────────────────────────────────────
        Symptom("Headache",                    "Neurological"),
        Symptom("Migraine",                    "Neurological"),
        Symptom("Dizziness",                   "Neurological"),
        Symptom("Confusion",                   "Neurological"),
        Symptom("Seizures",                    "Neurological"),
        Symptom("Numbness",                    "Neurological"),
        Symptom("Tingling",                    "Neurological"),
        Symptom("Memory loss",                 "Neurological"),
        Symptom("Vision changes",              "Neurological"),
        Symptom("Sensitivity to light",        "Neurological"),
        Symptom("Sensitivity to sound",        "Neurological"),
        Symptom("Stiff neck",                  "Neurological"),
        Symptom("Loss of balance",             "Neurological"),
        Symptom("Fainting",                    "Neurological"),

        // ── Musculoskeletal ──────────────────────────────────────────────────
        Symptom("Joint pain",                  "Musculoskeletal"),
        Symptom("Muscle aches",                "Musculoskeletal"),
        Symptom("Back pain",                   "Musculoskeletal"),
        Symptom("Neck pain",                   "Musculoskeletal"),
        Symptom("Swollen joints",              "Musculoskeletal"),
        Symptom("Muscle weakness",             "Musculoskeletal"),
        Symptom("Morning stiffness",           "Musculoskeletal"),
        Symptom("Muscle cramps",               "Musculoskeletal"),
        Symptom("Bone pain",                   "Musculoskeletal"),
        Symptom("Limited range of motion",     "Musculoskeletal"),

        // ── Skin ─────────────────────────────────────────────────────────────
        Symptom("Rash",                        "Skin"),
        Symptom("Itching",                     "Skin"),
        Symptom("Hives",                       "Skin"),
        Symptom("Skin discoloration",          "Skin"),
        Symptom("Swelling",                    "Skin"),
        Symptom("Blisters",                    "Skin"),
        Symptom("Dry skin",                    "Skin"),
        Symptom("Peeling skin",                "Skin"),
        Symptom("Redness",                     "Skin"),
        Symptom("Bruising",                    "Skin"),

        // ── Cardiovascular ───────────────────────────────────────────────────
        Symptom("Chest pain",                  "Cardiovascular"),
        Symptom("Palpitations",                "Cardiovascular"),
        Symptom("Rapid heartbeat",             "Cardiovascular"),
        Symptom("Irregular heartbeat",         "Cardiovascular"),
        Symptom("Leg swelling",                "Cardiovascular"),
        Symptom("Ankle swelling",              "Cardiovascular"),
        Symptom("Shortness of breath on exertion", "Cardiovascular"),
        Symptom("Cold hands and feet",         "Cardiovascular"),
        Symptom("High blood pressure",         "Cardiovascular"),

        // ── Urinary ──────────────────────────────────────────────────────────
        Symptom("Frequent urination",          "Urinary"),
        Symptom("Painful urination",           "Urinary"),
        Symptom("Blood in urine",              "Urinary"),
        Symptom("Dark urine",                  "Urinary"),
        Symptom("Urinary incontinence",        "Urinary"),
        Symptom("Reduced urine output",        "Urinary"),
        Symptom("Cloudy urine",                "Urinary"),
        Symptom("Lower abdominal pain",        "Urinary"),

        // ── ENT & Eyes ───────────────────────────────────────────────────────
        Symptom("Ear pain",                    "ENT & Eyes"),
        Symptom("Hearing loss",                "ENT & Eyes"),
        Symptom("Tinnitus",                    "ENT & Eyes"),
        Symptom("Discharge from ear",          "ENT & Eyes"),
        Symptom("Red eyes",                    "ENT & Eyes"),
        Symptom("Eye discharge",               "ENT & Eyes"),
        Symptom("Blurred vision",              "ENT & Eyes"),
        Symptom("Eye pain",                    "ENT & Eyes"),
        Symptom("Watery eyes",                 "ENT & Eyes"),
        Symptom("Swollen lymph nodes",         "ENT & Eyes"),
        Symptom("Mouth sores",                 "ENT & Eyes"),
        Symptom("Difficulty swallowing",       "ENT & Eyes")
    )

    fun getAllSymptoms(): List<Symptom> = symptoms.distinctBy { it.name }

    fun getCategories(): List<String> =
        symptoms.map { it.category }.distinct().sorted()
}
