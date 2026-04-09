# app/ocr.py
# Lightweight extraction heuristics: extract name/org (best-effort), emails, phones from plain text
import re
from typing import List, Dict, Any

EMAIL_RE = re.compile(r"[a-zA-Z0-9_.+-]+@[a-zA-Z0-9-]+\.[a-zA-Z0-9-.]+")
PHONE_RE = re.compile(r"(?:\+?\d[\d\-\s().]{5,}\d)")

# If you want to use pytesseract for true OCR, uncomment imports below and install packages.
# from PIL import Image
# import pytesseract
# from pdf2image import convert_from_bytes

def extract_from_text(text: str) -> Dict[str, Any]:
    # Normalize whitespace and split lines
    lines = [l.strip() for l in text.splitlines() if l.strip()]
    text_lower = text.lower()

    emails = list({m.group(0) for m in EMAIL_RE.finditer(text)})
    phones = list({m.group(0) for m in PHONE_RE.finditer(text)})

    # Heuristic name: top line that has letters and spaces and not email/phone
    name = None
    organization = None
    if lines:
        # prefer first line with alphabetic characters not containing keywords like "Phone" or "Email"
        for i, line in enumerate(lines[:5]):  # examine first few lines
            if any(k in line.lower() for k in ("email", "e-mail", "phone", "tel", "@", "http", "www")):
                continue
            # if line is mostly words (no digits) and length > 2, likely a name/title line
            if re.search(r"[A-Za-z]", line) and not re.search(r"\d", line) and len(line) > 2:
                name = line
                # next lines might contain organization
                if i + 1 < len(lines):
                    next_line = lines[i + 1]
                    if not re.search(r"\@", next_line) and not re.search(r"\d", next_line):
                        organization = next_line
                break

        # fallback: look for keywords indicating organization
        if organization is None:
            for line in lines[:8]:
                if any(k in line.lower() for k in ("ltd", "inc", "company", "corp", "pvt", "university", "institute", "co.")):
                    organization = line
                    break

    return {
        "name": name,
        "organization": organization,
        "emails": emails,
        "phones": phones
    }

def extract_from_file_bytes(filename: str, file_bytes: bytes) -> Dict[str, Any]:
    """
    Attempts to extract text from file bytes.
    - If pytesseract/pdf2image are available, you can run OCR on images/PDFs.
    - Otherwise, this function will try to decode bytes as text (if the uploaded file is a .txt)
    and then run regex extraction.
    """
    text = ""

    # Lightweight handling: if file is .txt, decode; otherwise fallback to bytes -> empty
    if filename.lower().endswith(".txt"):
        try:
            text = file_bytes.decode("utf-8", errors="ignore")
        except Exception:
            text = ""
    # OPTIONAL: if you have pytesseract/pdf2image, add real OCR here.
    # elif filename.lower().endswith((".png", ".jpg", ".jpeg", ".tiff", ".bmp")):
    #     image = Image.open(io.BytesIO(file_bytes))
    #     text = pytesseract.image_to_string(image)
    # elif filename.lower().endswith(".pdf"):
    #     images = convert_from_bytes(file_bytes)
    #     text_parts = [pytesseract.image_to_string(im) for im in images]
    #     text = "\n".join(text_parts)

    # fallback: try to decode and hope for some embedded text
    if not text:
        try:
            text = file_bytes.decode("utf-8", errors="ignore")
        except Exception:
            text = ""

    return extract_from_text(text)