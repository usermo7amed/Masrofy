# Export design audit - K17

## What changed
- PDF export redesigned as a print-friendly expense report with a consistent header, summary block, table header, alternating rows, footer/page numbers, and explicit total spending.
- PDF now follows the selected app language: Arabic uses RTL labels and EGP notation; English uses LTR labels and EGP notation.
- CSV export now writes UTF-8 BOM for reliable Arabic/Excel handling.
- CSV headers follow the selected language while preserving import compatibility; the importer accepts Arabic and English headers.
- CSV remains strictly tabular so it stays safe for spreadsheet analysis and re-import. No decorative or summary rows were inserted into the CSV.
- Export filenames were kept ASCII-safe for cross-platform compatibility.

## Deliberate design decisions
- JSON backup remains machine-oriented rather than visually decorated because it is a restore format, not a human report.
- PDF is the human-facing, branded/structured export.
- CSV is the analysis/interchange format.

## Validation
- Static structure checks from previous stages were rerun.
- Export-specific source review checked PDF layout constants, localized labels, CSV BOM handling, Arabic/English header aliases, and call sites.
