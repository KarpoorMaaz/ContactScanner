import pytesseract
import cv2

pytesseract.pytesseract.tesseract_cmd = r"C:\Users\maaz_karpoor\AppData\Local\Programs\Tesseract-OCR\tesseract.exe"

img = cv2.imread("ocr/test_image.png") 
text = pytesseract.image_to_string(img)

print(text)     