"""Build English Google Play art from Android screenshot and video captures."""

import argparse
import math
import os
import subprocess
import wave
from functools import lru_cache
from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw, ImageFont, ImageOps

ROOT = Path(__file__).resolve().parents[1]
RAW = ROOT / ".capture"
DEST = ROOT / "play-store/en-US"
FONTS = Path(os.environ.get("WINDIR", "C:/Windows")) / "Fonts"

INK = "#131E34"
NAVY = "#111C33"
BLUE = "#294BD5"
ICE = "#B6CBFF"
MUTED = "#475777"
WHITE = "#F7FAFF"

SCREENS = {
    "tune": ("Build your setup", "Match your screen, play style, and game sliders."),
    "result": ("Tune all six values", "Adjust each sensitivity value and copy the setup."),
    "profiles": ("Keep your profiles", "Save your own setups or open a starter profile."),
    "guide": ("Test one change at a time", "Use the in-app guide to fine-tune your setup."),
}

FOLDABLE = {
    "fold-square": ((1920, 1920), "Book-style foldable", "See inputs and results on the inner display."),
    "fold-wide": ((1920, 1440), "Wide inner display", "Tune and compare values side by side."),
    "fold-cover": ((1200, 1920), "Folded cover screen", "Keep all six values within reach."),
}


@lru_cache
def font(size, face="heading"):
    if face == "mono":
        return ImageFont.truetype(FONTS / "consolab.ttf", size)
    if face == "body":
        return ImageFont.truetype(FONTS / "segoeui.ttf", size)
    heading = ImageFont.truetype(FONTS / "bahnschrift.ttf", size)
    heading.set_variation_by_axes([700, 92])
    return heading


def text(draw, at, value, size, color, face="heading", anchor="lt"):
    draw.text(at, value, fill=color, font=font(size, face), anchor=anchor)


def art(size, night=False):
    width, height = size
    color = "#152343" if night else "#E7EEFE"
    background = Image.new("RGB", size, color)
    drawing = ImageDraw.Draw(background)
    center_x, center_y = int(width * 0.80), int(height * 0.63)
    line = "#233453" if night else "#D4DFF7"
    for radius in range(int(min(size) * .24), int(max(size) * .96), int(min(size) * .14)):
        drawing.ellipse(
            (center_x - radius, center_y - radius, center_x + radius, center_y + radius),
            outline=line, width=2,
        )
    grain = np.random.default_rng(731).integers(-2, 3, (height, width, 1), dtype=np.int16)
    return Image.fromarray(np.clip(np.asarray(background).astype(np.int16) + grain, 0, 255).astype("uint8"))


def dial(draw, x, y, r):
    def polar(angle, radius):
        return (x + math.cos(angle) * radius, y + math.sin(angle) * radius)

    for ratio, stroke, color in [
        (1.24, 1, "#283B62"), (1.14, 1, "#2E426C"), (1.03, 1, "#3B5485"),
        (.90, 2, "#5975AB"), (.67, 2, "#354D77"), (.51, 1, "#3B5689"),
    ]:
        radius = r * ratio
        draw.ellipse((x - radius, y - radius, x + radius, y + radius), outline=color, width=stroke)
    for step in range(72):
        angle = step * math.tau / 72
        major = step % 6 == 0
        draw.line(
            [polar(angle, r * (.78 if major else .85)), polar(angle, r * .96)],
            fill="#A5B9E8" if major else "#5A73A5", width=3 if major else 1,
        )
    radius = r * 1.04
    draw.arc((x - radius, y - radius, x + radius, y + radius), 196, 311, fill="#7798FF", width=4)
    end = polar(-math.pi * .28, r * .63)
    draw.line([(x, y), end], fill=WHITE, width=max(4, int(r * .045)))
    hub = r * .065
    draw.ellipse((x - hub, y - hub, x + hub, y + hub), fill=WHITE)


def mark(draw, x, y, side, tile=True):
    if tile:
        draw.rounded_rectangle((x, y, x + side, y + side), radius=round(side * .21), fill="#112357")
    scale = side / 108

    def pt(a, b):
        return x + a * scale, y + b * scale

    draw.arc((*pt(23, 23), *pt(85, 85)), 0, 270, fill=ICE, width=max(1, round(4 * scale)))
    for start, end in [((30, 56), (41, 56)), ((54, 67), (54, 79)), ((36, 37), (43, 44))]:
        draw.line([pt(*start), pt(*end)], fill="#6385E5", width=max(1, round(3 * scale)))
    draw.line([pt(54, 54), pt(75, 34)], fill=WHITE, width=max(1, round(7 * scale)))
    draw.ellipse((*pt(48, 48), *pt(60, 60)), fill=WHITE)


def brand(draw, x, y, side, night):
    mark(draw, x, y, side)
    text(draw, (x + side + int(side * .24), y + side // 2), "SENSI FF PRO", int(side * .52),
         ICE if night else BLUE, "mono", "lm")


def device_geometry(image_size, area, device):
    width, height = image_size
    left, top, box_width, box_height = area
    fit = min(box_width / width, box_height / height)
    width, height = round(width * fit), round(height * fit)
    border = {"desktop": 16, "fold": 19, "cover": 22}.get(device, 17)
    radius = {"desktop": 18, "tablet": 24, "fold": 32, "cover": 37}.get(device, 46)
    x = left + (box_width - width) // 2
    y = top + (box_height - height) // 2
    return x, y, width, height, border, radius


def device_shell(canvas, geometry, device, night):
    x, y, w, h, border, radius = geometry
    left, top, right, bottom = x - border, y - border, x + w + border, y + h + border
    draw = ImageDraw.Draw(canvas)
    draw.rounded_rectangle((left - 2, top + 9, right + 2, bottom + 16),
                           radius=radius + 3, fill="#0B1429" if night else "#BECCEA")
    if device == "cover":
        draw.rounded_rectangle((left - 15, top + 4, right - 4, bottom + 3),
                               radius=radius, fill="#344668", outline="#6579A2", width=2)
    draw.rounded_rectangle((left, top, right, bottom), radius=radius,
                           fill="#101827", outline="#566887", width=3)
    draw.rounded_rectangle((left + 4, top + 4, right - 4, bottom - 4),
                           radius=radius - 4, outline="#2B3850", width=2)
    if device in {"phone", "cover"}:
        draw.rounded_rectangle((right, top + h * .20, right + 5, top + h * .28),
                               radius=2, fill="#4D5E7D")
        draw.rounded_rectangle((right, top + h * .32, right + 5, top + h * .42),
                               radius=2, fill="#4D5E7D")
    if device == "fold":
        for y_edge in (top, bottom - 7):
            draw.rounded_rectangle((x + w // 2 - 12, y_edge, x + w // 2 + 12, y_edge + 7),
                                   radius=2, fill="#5C7099")
    if device == "desktop":
        draw.rounded_rectangle((x + w // 2 - 37, bottom - 4, x + w // 2 + 37, bottom + 40),
                               radius=5, fill="#364767")
        draw.rounded_rectangle((x + w // 2 - 148, bottom + 31, x + w // 2 + 148, bottom + 43),
                               radius=5, fill="#101827")


def paste_screen(canvas, screen, geometry):
    x, y, width, height, border, radius = geometry
    mask = Image.new("L", (width, height))
    ImageDraw.Draw(mask).rounded_rectangle((0, 0, width - 1, height - 1),
                                          radius=max(5, radius - border), fill=255)
    canvas.paste(screen.resize((width, height), Image.Resampling.LANCZOS), (x, y), mask)


def load_screen(name):
    return Image.open(RAW / f"{name}.png").convert("RGB")


def write_image(image, path):
    path.parent.mkdir(parents=True, exist_ok=True)
    if path.suffix == ".jpg":
        image.save(path, format="JPEG", quality=93, subsampling=0, optimize=True)
    else:
        image.save(path, format="PNG", optimize=True)
    print(path.relative_to(ROOT), flush=True)


def feature_and_icon():
    icon = Image.new("RGBA", (512, 512), "#112357")
    mark(ImageDraw.Draw(icon), 0, 0, 512, tile=False)
    write_image(icon, DEST / "app-icon.png")
    feature = art((1024, 500), night=True)
    draw = ImageDraw.Draw(feature)
    dial(draw, 808, 254, 163)
    brand(draw, 74, 76, 49, True)
    text(draw, (73, 165), "Sensitivity", 80, WHITE)
    text(draw, (72, 246), "generator", 80, WHITE)
    text(draw, (76, 357), "Tune and save Free Fire setups.", 25, ICE, "body")
    write_image(feature, DEST / "feature-graphic.png")


def poster(size, title, subtitle, raw_name, device, night):
    width, height = size
    canvas = art(size, night)
    draw = ImageDraw.Draw(canvas)
    headline = WHITE if night else INK
    secondary = ICE if night else MUTED
    screen = load_screen(raw_name)
    portrait = height > width
    if portrait:
        brand(draw, 85, 63, 53, night)
        title_size = 82 if len(title) < 23 else 70
        text(draw, (85, 150), title, title_size, headline)
        text(draw, (87, 250), subtitle, 31, secondary, "body")
        area = (106, 342, width - 212, height - 423)
    else:
        brand(draw, 84, 45, 35, night)
        text(draw, (84, 94), title, 62 if height == 1080 else 74, headline)
        text(draw, (86, 168 if height == 1080 else 185), subtitle, 27 if height == 1080 else 31,
             secondary, "body")
        area = (88, 240, width - 176, height - (321 if device == "desktop" else 287))
        if width == height:
            area = (145, 307, width - 290, height - 400)
    geometry = device_geometry(screen.size, area, device)
    device_shell(canvas, geometry, device, night)
    paste_screen(canvas, screen, geometry)
    return canvas


def stills():
    feature_and_icon()
    families = {
        "phone": ((1080, 1920), "phone"),
        "tablet7": ((1920, 1080), "tablet"),
        "tablet10": ((1920, 1080), "tablet"),
        "desktop": ((1920, 1080), "desktop"),
    }
    for family, (size, device) in families.items():
        for index, (name, (title, subtitle)) in enumerate(SCREENS.items(), 1):
            image = poster(size, title, subtitle, f"{family}-{name}", device, night=index in {2, 4})
            write_image(image, DEST / "screenshots" / family / f"{index:02d}-{name}.jpg")
    for index, (family, (size, title, subtitle)) in enumerate(FOLDABLE.items(), 1):
        device = "cover" if family == "fold-cover" else "fold"
        image = poster(size, title, subtitle, family, device, night=index in {1, 3})
        write_image(image, DEST / "screenshots" / "foldable" / f"{index:02d}-{family}.jpg")


def soundtrack(target, duration):
    rate = 48000
    audio = np.zeros(round(rate * duration))
    scale = [130.81, 164.81, 196, 246.94, 293.66, 329.63]
    sequence = [0, 2, 3, 4, 1, 3, 5, 4, 0, 2, 4, 3, 1, 3, 4, 2]
    for index, note in enumerate(sequence * 3):
        offset = round(rate * (index * .56 + .32))
        count = min(round(rate * 1.05), len(audio) - offset)
        if count <= 0:
            break
        time = np.arange(count) / rate
        pitch = scale[note]
        envelope = np.minimum(time / .032, 1) * np.exp(-4.4 * time)
        tone = np.sin(2 * np.pi * pitch * time) + .20 * np.sin(4 * np.pi * pitch * time)
        audio[offset:offset + count] += (.11 if index % 4 == 0 else .065) * envelope * tone
    fade = int(rate * .8)
    audio[-fade:] *= np.linspace(1, 0, fade)
    stereo = np.repeat((audio * 32767).astype("<i2")[:, None], 2, axis=1)
    with wave.open(str(target), "wb") as writer:
        writer.setparams((2, 2, rate, 0, "NONE", "not compressed"))
        writer.writeframes(stereo.tobytes())


def render_video(ffmpeg):
    canvas = art((1920, 1080), night=True)
    geometry = device_geometry((540, 1104), (1012, 90, 745, 902), "phone")
    device_shell(canvas, geometry, "phone", night=True)
    captions = [
        ("BUILD A SETUP", ("Find your", "starting point."),
         "Choose a screen size, play style, and slider range."),
        ("FINE-TUNE VALUES", ("Tune all", "six values."),
         "Tap any value to adjust it before playing."),
        ("SAVE PROFILES", ("Keep the setups", "you use."),
         "Save named profiles and open a starter preset."),
        ("TUNING GUIDE", ("Test one change", "at a time."),
         "Find a simple practice routine in the guide."),
    ]
    # Screenrecord emits frames on UI updates, so normalize its variable frame rate before cutting.
    normalized = RAW / "phone-walkthrough-cfr.mp4"
    subprocess.run([
        ffmpeg, "-hide_banner", "-loglevel", "error", "-y", "-i", RAW / "phone-walkthrough.mp4",
        "-map", "0:v:0", "-vf", "fps=30,tpad=stop_mode=clone:stop_duration=3",
        "-c:v", "libx264", "-preset", "ultrafast", "-crf", "17", "-threads", "3", normalized,
    ], check=True)
    # Cut points follow the visible screen changes in the store recording.
    cuts = [(0, None, 3.4), (0, 0, 1.85), (1, 2.05, 8.3), (2, 11.05, 3.2), (3, 16.03, 4.1)]
    listing = []
    x, y, w, h, _, _ = geometry
    for index, (chapter, start, length) in enumerate(cuts):
        label, title, subtitle = captions[chapter]
        frame = canvas.copy()
        draw = ImageDraw.Draw(frame)
        brand(draw, 140, 185, 62, True)
        text(draw, (141, 344), label, 28, ICE, "mono")
        text(draw, (135, 406), title[0], 97, WHITE)
        text(draw, (135, 509), title[1], 97, WHITE)
        text(draw, (142, 653), subtitle, 29, ICE, "body")
        for part in range(len(captions)):
            left = 142 + part * 58
            draw.rounded_rectangle((left, 782, left + 44, 788), radius=3,
                                   fill=ICE if part == chapter else "#43587E")
        frame_path = RAW / f"video-plate-{index}.png"
        frame.save(frame_path)
        part_path = RAW / f"video-scene-{index}.mp4"
        source = (
            ["-loop", "1", "-i", RAW / "phone-tune.png"]
            if start is None else ["-ss", str(start), "-i", normalized]
        )
        subprocess.run([
            ffmpeg, "-hide_banner", "-loglevel", "error", "-y", "-loop", "1", "-i", frame_path,
            *source, "-t", str(length), "-filter_complex_threads", "2",
            "-filter_complex", f"[1:v]fps=30,scale={w}:{h}:flags=lanczos,setsar=1[v];"
            f"[0:v][v]overlay={x}:{y},fps=30,format=yuv420p",
            "-an", "-c:v", "libx264", "-crf", "19", "-preset", "fast", "-threads", "4", part_path,
        ], check=True)
        listing.append(f"file '{part_path.name}'")
    concat = RAW / "video-concat.txt"
    concat.write_text("\n".join(listing) + "\n", encoding="utf-8")
    audio = RAW / "sensi-original-audio.wav"
    soundtrack(audio, sum(length for _, _, length in cuts))
    target = DEST / "preview-video.mp4"
    subprocess.run([
        ffmpeg, "-hide_banner", "-loglevel", "error", "-y", "-f", "concat", "-safe", "1",
        "-i", concat, "-i", audio, "-map", "0:v:0", "-map", "1:a:0", "-c:v", "copy",
        "-c:a", "aac", "-b:a", "128k", "-shortest", "-movflags", "+faststart", target,
    ], check=True)
    print(target.relative_to(ROOT), flush=True)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--identity-only", action="store_true")
    parser.add_argument("--video", action="store_true")
    parser.add_argument("--ffmpeg", default="ffmpeg")
    options = parser.parse_args()
    if options.video:
        render_video(options.ffmpeg)
    elif options.identity_only:
        feature_and_icon()
    else:
        stills()


if __name__ == "__main__":
    main()
