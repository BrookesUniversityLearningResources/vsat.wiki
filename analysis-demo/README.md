# VSAT Analysis Demo

This directory is a minimal proof-of-concept for a `Clay -> Quarto -> GFM`
pipeline.

## Files

- `deps.edn`: Clojure dependencies for the demo
- `assumptions.edn`: editable scenario inputs
- `notebooks/business_models_demo.clj`: the source notebook
- `scripts/render.clj`: render script
- `rendered/business_models_demo.md`: generated markdown output
- `rendered/images/business-models-revenue-mix.svg`: generated chart asset

## Render

From this directory:

```bash
clojure -M scripts/render.clj
```

## Current behavior

The render script asks Clay to produce Quarto GFM output, then normalizes the
result into a plain `.md` file and copies runtime-generated image assets into
the rendered output directory.

That extra normalization step is currently necessary because Clay/Quarto emit
`business_models_demo.html.md` and do not automatically copy images that are
generated during notebook execution.
