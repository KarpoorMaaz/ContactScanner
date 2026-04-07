import pytesseract
import cv2
import re
from pdf2image import convert_from_path
import os

# ================================
# CONFIGURATION (uses env vars with fallback defaults)
# ================================

TESSERACT_PATH = os.environ.get(
    "TESSERACT_PATH",
    r"C:\Users\maaz_karpoor\AppData\Local\Programs\Tesseract-OCR\tesseract.exe"
)
POPPLER_PATH = os.environ.get(
    "POPPLER_PATH",
    r"C:\Users\maaz_karpoor\poppler\poppler-25.12.0\Library\bin"
)

pytesseract.pytesseract.tesseract_cmd = TESSERACT_PATH

# ================================
# IMAGE OCR
# ================================

def extract_text_from_image(image_path):
    img = cv2.imread(image_path)

    if img is None:
        raise ValueError("Unable to read image file")

    text = pytesseract.image_to_string(img)
    return text

# ================================
# PDF OCR
# ================================

def extract_text_from_pdf(pdf_path):
    pages = convert_from_path(
        pdf_path,
        poppler_path=POPPLER_PATH
    )

    full_text = ""

    for index, page in enumerate(pages):
        temp_image = f"temp_page_{index}.png"
        page.save(temp_image, "PNG")

        img = cv2.imread(temp_image)
        full_text += pytesseract.image_to_string(img)

        os.remove(temp_image)

    return full_text

# ================================
# CONTACT EXTRACTION
# ================================


def extract_name_from_text(text):
    lines = [line.strip() for line in text.split("\n") if line.strip()]

    # Heuristic 1: First non-email, non-phone, short line
    for line in lines:
        if (
            len(line.split()) <= 4
            and not any(char.isdigit() for char in line)
            and "@" not in line
        ):
            return line

    return None


def extract_organization_from_text(text):
    ORG_KEYWORDS = [
        "University", "Institute", "College", "School",
        "Ltd", "Limited", "LLP", "Pvt", "Private",
        "Inc", "Corporation", "Company", "Technologies",
        "Systems", "Solutions"
    ]

    lines = [line.strip() for line in text.split("\n") if line.strip()]

    for line in lines:
        for keyword in ORG_KEYWORDS:
            if keyword.lower() in line.lower():
                return line

    return None


def extract_contacts(text):
    emails = re.findall(
        r"[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}", text
    )

    phones = re.findall(
        r"\+?\d[\d \-]{8,}\d", text
    )

    name = extract_name_from_text(text)
    organization = extract_organization_from_text(text)

    return {
        "name": name,
        "organization": organization,
        "emails": list(set(emails)),
        "phones": list(set(phones))
    }
