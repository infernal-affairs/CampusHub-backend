import os
import fitz  # PyMuPDF

pdfs = [
    r"f:\Google\高校活动报名系统的设计与实现_张芳芳.pdf",
    r"f:\Google\高校校园活动管理系统设计——以厦门华厦学院为例_黄智霖.pdf",
    r"f:\Google\活动报名管理系统设计与实现_黄家常.pdf",
    r"f:\Google\基于SpringBoot+Vue的校园活动管理系统设计与实现_钟育伙.pdf",
]

outdir = r"e:\JavaHnist\CampusHub-backend"

for pdf_path in pdfs:
    name = os.path.splitext(os.path.basename(pdf_path))[0]
    out_path = os.path.join(outdir, f"temp_ref_{name}.txt")
    try:
        doc = fitz.open(pdf_path)
        text = ""
        for page_num, page in enumerate(doc):
            # Use "text" mode with sort=True for better reading order
            page_text = page.get_text("text", sort=True)
            if page_text:
                text += f"\n{'='*60}\n第 {page_num+1} 页\n{'='*60}\n"
                text += page_text
        page_count = len(doc)
        doc.close()
        with open(out_path, "w", encoding="utf-8") as f:
            f.write(text)
        print(f"OK: {name} -> {len(text)} chars, {page_count} pages")
        # Show first 300 chars as preview
        preview = text[:300].replace('\n', ' | ')
        print(f"  Preview: {preview}")
    except Exception as e:
        print(f"FAIL: {name} -> {e}")
