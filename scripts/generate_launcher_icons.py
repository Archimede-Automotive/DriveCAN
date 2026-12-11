#!/usr/bin/env python3
"""Generate launcher resources from the exact approved PNG, without redrawing."""
from pathlib import Path
from PIL import Image, ImageDraw, ImageOps
root=Path(__file__).resolve().parents[1]
src=Image.open(root/"branding/drivecan-icon.png").convert("RGBA")
if src.width != src.height or src.width < 512:
    raise ValueError("Expected square high-resolution approved artwork")
res=root/"app/src/main/res"
for density, size in {"mdpi":48,"hdpi":72,"xhdpi":96,"xxhdpi":144,"xxxhdpi":192}.items():
    dest=res/("mipmap-"+density)
    dest.mkdir(parents=True,exist_ok=True)
    square=src.resize((size,size),Image.Resampling.LANCZOS)
    square.save(dest/"ic_launcher.png")
    # Preserve the entire approved square inside the circular mask.
    large=Image.new("RGBA",(size*4,size*4),(0,0,0,0))
    mask=Image.new("L",large.size,0)
    ImageDraw.Draw(mask).ellipse((0,0,size*4-1,size*4-1),fill=255)
    large.paste((12,14,18,255),(0,0,*large.size),mask)
    inner=round(size*4*.70)
    large.alpha_composite(src.resize((inner,inner),Image.Resampling.LANCZOS),((size*4-inner)//2,)*2)
    large.resize((size,size),Image.Resampling.LANCZOS).save(dest/"ic_launcher_round.png")
    # Adaptive icons: full artwork fits inside Android's central safe circle.
    layer_size=round(size*108/48)
    art_size=round(layer_size*0.42)
    layer=Image.new("RGBA",(layer_size,layer_size),(0,0,0,0))
    layer.alpha_composite(src.resize((art_size,art_size),Image.Resampling.LANCZOS),((layer_size-art_size)//2,)*2)
    layer.save(dest/"ic_launcher_foreground.png")
print("Generated 15 density-specific icons from approved artwork")
