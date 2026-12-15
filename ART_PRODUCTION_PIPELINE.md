# HEXBOUND Art Production Pipeline

Status: initial vector prototype; production renderer selection remains pending the A-08 same-vignette comparison. These files are original, hand-authored SVG. They are editable source assets and visual prototypes, not approved final character art or engine-integrated game assets.

## Current tools and workflow

- Source authoring: SVG 1.1, UTF-8, 512×512 icon viewBox; transparent outside the icon badge. Assets use explicit geometry and shapes, no external images, fonts, or linked resources.
- Preview / structure validation: Python 3 and `xml.etree.ElementTree` parse all SVGs. Check rendered appearance in a standards-compliant SVG viewer before approval.
- Raster export: when needed, use Inkscape CLI (`inkscape input.svg --export-filename=output.png --export-width=512`) or the selected engine's documented importer. Inkscape was not available/used in this pass; no raster files are claimed.
- Preserve source masters under `art/source/`; processed exports go in `art/processed/`, retaining the stable asset ID and version. Do not edit processed files by hand.
- Naming: `hb_{category}_{id}_{variant}_{state}_{size}_vNN.ext`; current icon IDs are `hb_icon_class_{knight|pyromancer|hunter}_v01.svg`.
- Transparency: SVG canvas is transparent except where a designed icon badge or mockup background is explicitly drawn. Confirm alpha on raster exports.
- Animation: current assets are static vector references. Character animation-ready sources require separate layered character poses, pivots, a chosen 2D rig or 3D pipeline, and engine integration after the A-08 renderer spike.
- Texture compression, atlas packing, resolution variants and import settings depend on the selected renderer and device budgets. No texture compression is applicable to these SVG prototypes.

## Production checks

1. Parse SVG XML; reject malformed documents and external resource references.
2. Render at intended target sizes; inspect cropping, stroke joins, contrast, line weight, and silhouette at 24–48 dp for icons.
3. Check palette plus grayscale and color-vision simulations; verify role remains readable by shape.
4. Review against `ART_BIBLE.md`: teen suitability, originality, legibility, restrained effects, and tactical readability.
5. Export only after renderer/import settings are agreed. Record source and processed filenames, dimensions, format, transparency and review state in `art/manifests/ART_ASSET_MANIFEST.md`.

## Reproduction

The three class emblems and battle screen mockup are self-contained SVGs. Open each SVG in Inkscape, Krita, a browser, or another SVG-capable editor. For PNG output, install/use an already-authorized SVG renderer and retain the SVG master. Do not treat the mockup's letter badges or simplified unit marks as final character assets.

## Next dependency

The Technical Lead and Art Director need to run the A-08 2.5D-vs-2D same-vignette renderer spike and agree on target device/cell scale. That choice gates final character sheets, animation source format, atlas sizing, compression and engine-ready exports. No design decision is made by this prototype.
