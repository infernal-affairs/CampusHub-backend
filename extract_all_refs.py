"""
High-quality PDF text extraction for all 4 reference papers.
- For text-based PDFs: PyMuPDF dict mode with column-aware reordering
- For scanned PDFs (张芳芳): RapidOCR on 300DPI rendered images
"""
import os
import fitz  # PyMuPDF

# ============================================================
# Column-aware text extraction for text-based PDFs
# ============================================================
def extract_text_column_aware(pdf_path):
    """Extract text from a text-based PDF with proper two-column handling."""
    doc = fitz.open(pdf_path)
    full_text = ""

    for page_num in range(len(doc)):
        page = doc[page_num]
        page_width = page.rect.width

        # Get text as dict for block-level position info
        data = page.get_text("dict", sort=True)
        blocks = data.get("blocks", [])

        # Collect text spans with their positions
        text_blocks = []
        for block in blocks:
            if block["type"] != 0:  # skip images
                continue
            # Calculate block center x and top y
            x0, y0, x1, y1 = block["bbox"]
            center_x = (x0 + x1) / 2
            # Collect all text from this block
            block_text = ""
            for line in block.get("lines", []):
                line_text = ""
                for span in line.get("spans", []):
                    line_text += span["text"]
                block_text += line_text.strip() + "\n"
            block_text = block_text.strip()
            if block_text:
                text_blocks.append({
                    "x0": x0, "y0": y0, "x1": x1, "y1": y1,
                    "center_x": center_x,
                    "text": block_text
                })

        if not text_blocks:
            full_text += f"\n{'='*60}\n第 {page_num+1} 页\n{'='*60}\n"
            continue

        # Detect if page is two-column layout
        # Heuristic: if many blocks have center_x < page_width*0.45
        # AND many have center_x > page_width*0.55, it's two-column
        mid = page_width / 2
        left_blocks = [b for b in text_blocks if b["center_x"] < mid * 0.95]
        right_blocks = [b for b in text_blocks if b["center_x"] > mid * 1.05]
        center_blocks = [b for b in text_blocks
                         if mid * 0.95 <= b["center_x"] <= mid * 1.05]

        is_two_column = len(left_blocks) >= 3 and len(right_blocks) >= 3

        if is_two_column:
            # Full-width blocks (spanning both columns): x0 < 0.2*width and x1 > 0.8*width
            full_width = []
            left_col = []
            right_col = []
            for b in text_blocks:
                if b["x0"] < page_width * 0.15 and b["x1"] > page_width * 0.85:
                    full_width.append(b)
                elif b["center_x"] < mid:
                    left_col.append(b)
                else:
                    right_col.append(b)

            # Sort each group by vertical position
            full_width.sort(key=lambda b: b["y0"])
            left_col.sort(key=lambda b: b["y0"])
            right_col.sort(key=lambda b: b["y0"])

            # Merge: full-width blocks first (header area), then left col, then right col
            # But we need to interleave: header blocks at top, then left+right, then footer
            # Simple approach: blocks with y0 < first column block go first
            header_blocks = []
            footer_blocks = []
            col_start_y = min(
                (left_col[0]["y0"] if left_col else 9999),
                (right_col[0]["y0"] if right_col else 9999)
            )
            col_end_y = max(
                (left_col[-1]["y1"] if left_col else 0),
                (right_col[-1]["y1"] if right_col else 0)
            )

            for b in full_width:
                if b["y0"] < col_start_y:
                    header_blocks.append(b)
                else:
                    footer_blocks.append(b)

            ordered = header_blocks + left_col + right_col + footer_blocks
        else:
            # Single column: just sort by y position
            ordered = sorted(text_blocks, key=lambda b: b["y0"])

        page_text = "\n".join(b["text"] for b in ordered)
        full_text += f"\n{'='*60}\n第 {page_num+1} 页\n{'='*60}\n"
        full_text += page_text + "\n"

    page_count = len(doc)
    doc.close()
    return full_text, page_count


# ============================================================
# OCR-based extraction for scanned PDFs
# ============================================================
def extract_text_ocr(pdf_path):
    """Extract text from a scanned PDF using RapidOCR."""
    from rapidocr_onnxruntime import RapidOCR
    ocr = RapidOCR()
    doc = fitz.open(pdf_path)
    full_text = ""

    for page_num in range(len(doc)):
        page = doc[page_num]
        # Render at 300 DPI
        mat = fitz.Matrix(300/72, 300/72)
        pix = page.get_pixmap(matrix=mat)
        img_path = f"_temp_ocr_p{page_num+1}.png"
        pix.save(img_path)

        result, _ = ocr(img_path)
        page_text = ""
        if result:
            for line in result:
                page_text += line[1] + "\n"

        full_text += f"\n{'='*60}\n第 {page_num+1} 页\n{'='*60}\n"
        full_text += page_text
        os.remove(img_path)
        print(f"  OCR Page {page_num+1}: {len(page_text)} chars")

    page_count = len(doc)
    doc.close()
    return full_text, page_count


# ============================================================
# Main: process all 4 papers
# ============================================================
OUTDIR = r"e:\JavaHnist\CampusHub-backend"

papers = [
    {
        "path": r"f:\Google\基于SpringBoot+Vue的校园活动管理系统设计与实现_钟育伙.pdf",
        "method": "text",  # text-based PDF
    },
    {
        "path": r"f:\Google\高校校园活动管理系统设计——以厦门华厦学院为例_黄智霖.pdf",
        "method": "text",
    },
    {
        "path": r"f:\Google\活动报名管理系统设计与实现_黄家常.pdf",
        "method": "text",
    },
    {
        "path": r"f:\Google\高校活动报名系统的设计与实现_张芳芳.pdf",
        "method": "ocr",  # scanned PDF, needs OCR
    },
]

for paper in papers:
    name = os.path.splitext(os.path.basename(paper["path"]))[0]
    out_path = os.path.join(OUTDIR, f"temp_ref_{name}.txt")
    print(f"\nProcessing: {name}")
    print(f"  Method: {paper['method']}")

    try:
        if paper["method"] == "ocr":
            text, pages = extract_text_ocr(paper["path"])
        else:
            text, pages = extract_text_column_aware(paper["path"])

        with open(out_path, "w", encoding="utf-8") as f:
            f.write(text)
        print(f"  OK: {len(text)} chars, {pages} pages -> {out_path}")
        # Preview
        preview = text[:300].replace('\n', ' | ')
        print(f"  Preview: {preview[:200]}...")
    except Exception as e:
        print(f"  FAIL: {e}")
        import traceback
        traceback.print_exc()

print("\n=== All done ===")
