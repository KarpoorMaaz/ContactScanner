# app/routes.py
import os
import tempfile
from flask import Blueprint, request, jsonify, current_app, send_file
from werkzeug.utils import secure_filename
from .ocr import extract_from_file_bytes
from .models import Contact
from . import db
from sqlalchemy import func

bp = Blueprint("routes", __name__)

ALLOWED_EXTENSIONS = {"png", "jpg", "jpeg", "bmp", "tiff", "pdf", "txt"}

def allowed_filename(filename: str) -> bool:
    if not filename:
        return False
    ext = filename.rsplit(".", 1)[-1].lower() if "." in filename else ""
    return ext in ALLOWED_EXTENSIONS

@bp.route("/health", methods=["GET"])
def health():
    return jsonify({"status": "ok"}), 200

@bp.route("/upload", methods=["POST"])
def upload():
    """
    Accepts multipart/form-data with 'file' key.
    Returns normalized {"message": "...", "contacts": [ {name, organization, email, phone}, ... ] }
    """
    if "file" not in request.files:
        return jsonify({"message": "No file provided"}), 400

    f = request.files["file"]
    filename = secure_filename(f.filename or "upload")

    if not allowed_filename(filename):
        return jsonify({"message": "File type not supported"}), 400

    data = f.read()
    # Use temporary file if needed; our extract function accepts bytes.
    try:
        extracted = extract_from_file_bytes(filename, data)
    except Exception as e:
        current_app.logger.exception("Extraction failed")
        return jsonify({"message": "Extraction failed", "error": str(e)}), 500

    # Build normalized list of contacts (pair emails & phones by index when possible)
    emails = extracted.get("emails") or []
    phones = extracted.get("phones") or []
    name = extracted.get("name")
    org = extracted.get("organization")

    contacts = []
    if emails or phones:
        max_len = max(len(emails), len(phones))
        for i in range(max_len):
            e = emails[i] if i < len(emails) else None
            p = phones[i] if i < len(phones) else None
            contacts.append({"name": name, "organization": org, "email": e, "phone": p})
    else:
        # keep at least one fallback contact (so frontend shows something)
        contacts.append({"name": name, "organization": org, "email": None, "phone": None})

    return jsonify({"message": "Data extracted", "contacts": contacts}), 200

@bp.route("/contacts", methods=["POST"])
def create_contact():
    """
    JSON body: {name, organization, email, phone}
    Dedupe by email if provided (case-insensitive).
    Returns 201 with id or 409 if duplicate exists.
    """
    data = request.get_json(force=True, silent=True) or {}
    name = data.get("name")
    org = data.get("organization")
    email = data.get("email")
    phone = data.get("phone")

    if not any([name, email, phone]):
        return jsonify({"message": "At least one of name/email/phone required"}), 400

    # dedupe by email (case-insensitive). Works with SQLite/Postgres using lower()
    if email:
        existing = Contact.query.filter(func.lower(Contact.email) == email.lower()).first()
        if existing:
            return jsonify({"message": "Already exists", "id": existing.id}), 409

    # Optionally dedupe by phone - uncomment if desired
    # if phone:
    #     existing = Contact.query.filter(Contact.phone == phone).first()
    #     if existing:
    #         return jsonify({"message":"Already exists","id": existing.id}), 409

    new = Contact(name=name, organization=org, email=email, phone=phone)
    db.session.add(new)
    db.session.commit()
    return jsonify({"id": new.id, "message": "Created"}), 201

@bp.route("/contacts", methods=["GET"])
def list_contacts():
    # Simple list endpoint with optional pagination: ?page=1&per_page=50
    page = int(request.args.get("page", 1))
    per_page = int(request.args.get("per_page", 100))
    q = Contact.query.order_by(Contact.created_at.desc())
    items = q.paginate(page=page, per_page=per_page, error_out=False)
    return jsonify({
        "page": page,
        "per_page": per_page,
        "total": items.total,
        "contacts": [c.to_dict() for c in items.items]
    }), 200

@bp.route("/contacts/<int:contact_id>", methods=["DELETE"])
def delete_contact(contact_id: int):
    c = Contact.query.get(contact_id)
    if not c:
        return jsonify({"message": "Not found"}), 404
    db.session.delete(c)
    db.session.commit()
    return jsonify({"message": "Deleted"}), 200