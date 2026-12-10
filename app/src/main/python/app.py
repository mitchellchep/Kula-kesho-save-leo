import json
import pandas as pd
import numpy as np

def classify_note(note: str) -> str:
    clean_note = str(note or "").strip().lower()
    if not clean_note:
        return json.dumps({"error": "Missing note"})

    # Keyword-based category classification
    category = "Other"
    if any(w in clean_note for w in ['lunch', 'dinner', 'breakfast', 'burger', 'pizza', 'restaurant', 'cafe', 'coffee', 'grocery', 'supermarket', 'food']):
        category = "Food"
    elif any(w in clean_note for w in ['biscuits', 'chips', 'chocolate', 'candy', 'ice cream', 'snack']):
        category = "Snacks"
    elif any(w in clean_note for w in ['doctor', 'medicine', 'pharmacy', 'pills', 'clinic', 'hospital', 'checkup', 'health']):
        category = "Medical"
    elif any(w in clean_note for w in ['laundry', 'detergent', 'washing', 'dry cleaning']):
        category = "Laundry"
    elif any(w in clean_note for w in ['pen', 'notebook', 'book', 'paper', 'pencil', 'stationery', 'printer', 'stationary']):
        category = "Stationary"
    elif any(w in clean_note for w in ['bus', 'train', 'taxi', 'uber', 'subway', 'flight', 'metro', 'transport', 'travel']):
        category = "Travel"

    return json.dumps({
        "note": note,
        "category": category,
        "confidence": 0.95
    })

def predict_overspend(
        age: float,
        monthly_income: float,
        financial_aid: float,
        tuition: float,
        gender: str,
        year_in_school: str,
        major: str,
        preferred_payment_method: str,
) -> str:
    row = {
        "age": float(age),
        "monthly_income": float(monthly_income),
        "financial_aid": float(financial_aid),
        "tuition": float(tuition),
        "gender": str(gender),
        "year_in_school": str(year_in_school),
        "major": str(major),
        "preferred_payment_method": str(preferred_payment_method),
    }

    df = pd.DataFrame([row])
    income_val = float(monthly_income)
    tuition_val = float(tuition)

    net_disposable = income_val - tuition_val
    overspend_risk = bool(net_disposable < 5000.0 or tuition_val > income_val * 0.7)
    probability = float(0.85 if overspend_risk else 0.20)

    response = {
        "overspend_risk": overspend_risk,
        "prediction": int(overspend_risk),
        "probability": probability
    }

    return json.dumps(response)
