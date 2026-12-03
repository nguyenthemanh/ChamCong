from PIL import Image, ImageDraw, ImageFont
from pathlib import Path

src_dir = Path(r"C:\Users\Dell\.cursor\projects\c-Users-Dell-Projects-ChamCong\assets")
out_dir = Path(r"C:\Users\Dell\Projects\ChamCong\assets\play-screenshots")
out_dir.mkdir(parents=True, exist_ok=True)

paper = (247, 244, 238)
ink = (28, 27, 25)
muted = (92, 87, 79)

FILES = {
    "01-bang-cong-daydu.jpg": "24307bf3-a875-452c-9b39-439ec1b6cb40-2b098101-86c9-4147-9eb4-af368842eaee.jpg",
    "02-bang-cong-gon.jpg": "80816c61-a035-4e50-b1ef-34d8d385fc58-70800cc2-371e-4750-8dce-e38ce796a781.jpg",
    "03-thiet-lap-ngon-ngu.jpg": "dad5f630-e5a5-4945-a60a-ff957efa5f9a-90ff2c95-ec31-4272-8abd-6e30e8d57204.jpg",
    "04-tablet-bang-cong.jpg": "b704bdf9-b78e-4c98-b1ea-8df092373a08-0d3a9d6a-8e3e-4079-ae67-702eaa610f40.jpg",
}


def font(size: int):
    for name in ("C:/Windows/Fonts/segoeui.ttf", "C:/Windows/Fonts/arial.ttf"):
        try:
            return ImageFont.truetype(name, size)
        except Exception:
            pass
    return ImageFont.load_default()


def crop_real_status(im: Image.Image, frac=0.055) -> Image.Image:
    w, h = im.size
    return im.crop((0, int(h * frac), w, h))


def to_phone_canvas(content: Image.Image, tw=1080, th=1920, status_h=64) -> Image.Image:
    content_h = th - status_h
    cw, ch = content.size
    scale = tw / cw
    nh = int(ch * scale)
    content = content.resize((tw, nh), Image.Resampling.LANCZOS)
    if nh >= content_h:
        content = content.crop((0, 0, tw, content_h))
    else:
        pad = Image.new("RGB", (tw, content_h), paper)
        pad.paste(content, (0, 0))
        content = pad

    canvas = Image.new("RGB", (tw, th), paper)
    draw = ImageDraw.Draw(canvas)
    draw.rectangle((0, 0, tw, status_h), fill=paper)
    f = font(22)
    draw.text((18, 18), "9:41", fill=ink, font=f)
    right = "● ● ●   Wi‑Fi   100%"
    bbox = draw.textbbox((0, 0), right, font=f)
    draw.text((tw - (bbox[2] - bbox[0]) - 18, 18), right, fill=muted, font=f)
    canvas.paste(content, (0, status_h))
    return canvas


def process_phone(out_name: str, src_name: str):
    im = Image.open(src_dir / src_name).convert("RGB")
    im = crop_real_status(im, 0.055)
    im = to_phone_canvas(im)
    out = out_dir / out_name
    im.save(out, "JPEG", quality=93, optimize=True)
    print(f"{out_name}: {im.size}")


def process_tablet(out_name: str, src_name: str):
    im = Image.open(src_dir / src_name).convert("RGB")
    im = crop_real_status(im, 0.06)
    w, h = im.size
    bar = 40
    canvas = Image.new("RGB", (w, h + bar), paper)
    draw = ImageDraw.Draw(canvas)
    draw.rectangle((0, 0, w, bar), fill=paper)
    f = font(18)
    draw.text((14, 10), "9:41", fill=ink, font=f)
    draw.text((w - 130, 10), "Wi‑Fi  100%", fill=muted, font=f)
    canvas.paste(im, (0, bar))
    tw, th = canvas.size
    scale = max(720 / min(tw, th), 1.0)
    canvas = canvas.resize((int(tw * scale), int(th * scale)), Image.Resampling.LANCZOS)
    out = out_dir / out_name
    canvas.save(out, "JPEG", quality=93, optimize=True)
    print(f"{out_name}: {canvas.size}")


process_phone("01-bang-cong-daydu.jpg", FILES["01-bang-cong-daydu.jpg"])
process_phone("02-bang-cong-gon.jpg", FILES["02-bang-cong-gon.jpg"])
process_phone("03-thiet-lap-ngon-ngu.jpg", FILES["03-thiet-lap-ngon-ngu.jpg"])
process_tablet("04-tablet-bang-cong.jpg", FILES["04-tablet-bang-cong.jpg"])
print("DONE")
