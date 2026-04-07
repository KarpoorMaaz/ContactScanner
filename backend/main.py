from flask import Flask, request, jsonify
from db import get_db_connection

import os
from ocr.ocr_utils import (
    extract_text_from_image,
    extract_text_from_pdf,
    extract_contacts
)

app = Flask(__name__)

UPLOAD_FOLDER = "uploads"
os.makedirs(UPLOAD_FOLDER, exist_ok=True)

@app.route("/")
def home():
    return "Backend running"

@app.route("/upload", methods=["POST"])
def upload_file():
    if "file" not in request.files:
        return jsonify({"error": "No file uploaded"}), 400

    file = request.files["file"]
    filename = file.filename
    filepath = os.path.join(UPLOAD_FOLDER, filename)
    file.save(filepath)

    # OCR processing
    if filename.lower().endswith((".png", ".jpg", ".jpeg")):
        text = extract_text_from_image(filepath)
    elif filename.lower().endswith(".pdf"):
        text = extract_text_from_pdf(filepath)
    else:
        return jsonify({"error": "Unsupported file type"}), 400

    contacts = extract_contacts(text)

    return jsonify({
        "filename": filename,
        "extracted_text": text,
        "contacts": contacts
    })

if __name__ == "__main__":
    app.run(debug=True)
from db_utils import save_contact


@app.route("/save", methods=["POST"])
def save_contact():
    data = request.json

    name = data.get("name")
    organization = data.get("organization")
    email = data.get("email")
    phone = data.get("phone")

    conn = get_db_connection()
    cursor = conn.cursor()

    try:
        cursor.execute("""
            INSERT INTO resource_persons (name, organization, email, phone)
            VALUES (%s, %s, %s, %s)
        """, (name, organization, email, phone))

        conn.commit()
        return jsonify({"message": "Contact saved successfully"}), 200

    except mysql.connector.IntegrityError:
        return jsonify({"error": "Contact already exists"}), 400

    finally:
        cursor.close()
        conn.close()


@app.route("/contacts", methods=["GET"])
def get_contacts():
    conn = get_connection()
    cursor = conn.cursor(dictionary=True)

    cursor.execute("SELECT * FROM resource_persons")
    data = cursor.fetchall()

    cursor.close()
    conn.close()

    return jsonify(data)

@app.route("/contacts", methods=["GET"])
def get_contacts():
    conn = get_db_connection()
    cursor = conn.cursor(dictionary=True)

    cursor.execute("SELECT * FROM resource_persons")
    records = cursor.fetchall()

    cursor.close()
    conn.close()

    return jsonify(records)

@app.route("/delete/<int:contact_id>", methods=["DELETE"])
def delete_contact(contact_id):
    conn = get_db_connection()
    cursor = conn.cursor()

    cursor.execute("DELETE FROM resource_persons WHERE id = %s", (contact_id,))
    conn.commit()

    cursor.close()
    conn.close()

    return jsonify({"message": "Contact deleted successfully"})

@app.route("/upload", methods=["POST"])
def upload_file():
    if "file" not in request.files:
        return jsonify({"error": "No file uploaded"}), 400

    file = request.files["file"]
    filename = file.filename
    filepath = os.path.join(UPLOAD_FOLDER, filename)
    file.save(filepath)

    if filename.lower().endswith((".png", ".jpg", ".jpeg")):
        text = extract_text_from_image(filepath)
    elif filename.lower().endswith(".pdf"):
        text = extract_text_from_pdf(filepath)
    else:
        return jsonify({"error": "Unsupported file type"}), 400

    contacts = extract_contacts(text)

    # Save extracted contacts
    for email in contacts["emails"]:
        save_contact(
            name=None,
            email=email,
            phone=contacts["phones"][0] if contacts["phones"] else None,
            organization=None
        )

    return jsonify({
        "message": "Data extracted and stored",
        "contacts": contacts
    })