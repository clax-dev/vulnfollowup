"""Genera memoria-hito-seguimiento-v0.6.pdf a partir de memoria.md.

Uso (desde la raíz del repositorio):
    pip install markdown
    python docs/memoria/build_pdf.py
Necesita Google Chrome o Chromium para imprimir el HTML a PDF.
"""
import pathlib, re, shutil, subprocess, sys, tempfile
import markdown

HERE = pathlib.Path(__file__).resolve().parent
CSS = """
@page{size:A4;margin:18mm 16mm 18mm 16mm}
body{font-family:"DejaVu Sans",Arial,sans-serif;font-size:10pt;line-height:1.45;color:#1f2933}
h1{font-size:28pt;color:#0f3d5e;margin:0 0 4mm}
h2{font-size:15pt;color:#0f3d5e;border-bottom:2px solid #0f3d5e;padding-bottom:1.5mm;margin-top:9mm;page-break-after:avoid}
h3{font-size:12pt;color:#1d5f8a;margin-top:6mm;page-break-after:avoid}
table{border-collapse:collapse;width:100%;margin:3mm 0;font-size:9pt;page-break-inside:auto}
tr{page-break-inside:avoid}
th,td{border:1px solid #c7d0d9;padding:1.6mm 2.2mm;vertical-align:top;text-align:left}
th{background:#e8eff5}
code{font-family:"DejaVu Sans Mono",monospace;font-size:8.5pt;background:#f1f4f7;padding:0 1mm;border-radius:2px}
pre{background:#f1f4f7;padding:3mm;border-radius:3px;font-size:8.5pt;page-break-inside:avoid}
pre code{background:none;padding:0}
img{max-width:100%;display:block;margin:3mm auto;page-break-inside:avoid}
p:has(img){page-break-inside:avoid}
.portada{height:250mm;display:flex;flex-direction:column;justify-content:center;page-break-after:always}
.portada h2{border:none;font-size:16pt;color:#1d5f8a;font-weight:normal}
.portada table td{border:none;border-bottom:1px solid #e1e6eb;font-size:10.5pt}
.portada table th{display:none}
.grid{display:grid;grid-template-columns:1fr 1fr;gap:4mm}
.grid3{display:grid;grid-template-columns:1fr 1fr 1fr;gap:4mm}
.grid img,.grid3 img{border:1px solid #c7d0d9;max-height:110mm;object-fit:contain}

.pb{page-break-before:always}
.diag img{max-height:215mm;width:auto;max-width:100%}
img{max-height:200mm;object-fit:contain}
ol,ul{margin:1mm 0 2mm;padding-left:6mm} li{margin:0.6mm 0}
.portada h1{font-size:34pt}
thead:not(:has(th:not(:empty))){display:none}
"""

md = (HERE / "memoria.md").read_text(encoding="utf-8")
md = re.sub(r"\]\((\.\./[^)]+\.png)\)", lambda m: "](" + (HERE / m.group(1)).resolve().as_uri() + ")", md)
html = markdown.markdown(md, extensions=["tables", "fenced_code", "md_in_html"])
html = re.sub(r'<p>(<img [^>]*cu\d[^>]*>)</p>', r'<p class="diag">\1</p>', html)
doc = f'<!DOCTYPE html><html lang="es"><head><meta charset="utf-8"><title>Memoria VulnFollowUp v0.6</title><style>{CSS}</style></head><body>{html}</body></html>'

chrome = next((c for c in ("google-chrome", "chromium", "chromium-browser", "chrome") if shutil.which(c)), None)
if not chrome:
    sys.exit("No se encuentra Chrome/Chromium")
with tempfile.TemporaryDirectory() as tmp:
    page = pathlib.Path(tmp) / "memoria.html"
    page.write_text(doc, encoding="utf-8")
    out = HERE / "memoria-hito-seguimiento-v0.6.pdf"
    subprocess.run([chrome, "--headless=new", "--no-sandbox", "--disable-gpu", "--allow-file-access-from-files",
                    "--no-pdf-header-footer", f"--print-to-pdf={out}", page.as_uri()], check=True,
                   stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
print("PDF generado:", out)
