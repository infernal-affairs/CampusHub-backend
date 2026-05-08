"""
Re-OCR the 张芳芳 paper using RapidOCR (PaddleOCR ONNX backend).
PyMuPDF renders each page to a high-res image, then RapidOCR extracts Chinese text.
"""
import os
import fitz  # PyMuPDF
from rapidocr_onnxruntime import RapidOCR

PDF_PATH = r"f:\Google\高校活动报名系统的设计与实现_张芳芳.pdf"
OUT_PATH = r"e:\JavaHnist\CampusHub-backend\temp_ref_高校活动报名系统的设计与实现_张芳芳.txt"

# Initialize OCR engine
ocr = RapidOCR()

doc = fitz.open(PDF_PATH)
full_text = ""

for page_num in range(len(doc)):
    page = doc[page_num]
    # Render page at 300 DPI for good OCR quality
    mat = fitz.Matrix(300/72, 300/72)  # 72 DPI -> 300 DPI
    pix = page.get_pixmap(matrix=mat)
    
    # Save to temp image
    img_path = f"temp_ocr_page_{page_num+1}.png"
    pix.save(img_path)
    
    # Run OCR
    result, _ = ocr(img_path)
    
    page_text = ""
    if result:
        for line in result:
            # Each line: [box_coords, text, confidence]
            page_text += line[1] + "\n"
    
    full_text += f"\n{'='*60}\n第 {page_num+1} 页\n{'='*60}\n"
    full_text += page_text
    
    # Clean up temp image
    os.remove(img_path)
    
    print(f"Page {page_num+1}: {len(page_text)} chars extracted")
    # Preview first 200 chars
    preview = page_text[:200].replace('\n', ' | ')
    print(f"  Preview: {preview}")

doc.close()

with open(OUT_PATH, "w", encoding="utf-8") as f:
    f.write(full_text)

print(f"\nTotal: {len(full_text)} chars written to {OUT_PATH}")
