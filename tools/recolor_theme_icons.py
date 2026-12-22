#!/usr/bin/env python3
"""Makes the liturgical-colour versions of the app's gilded medallion icons.

Every icon is a green enamel disc with gold work. The green and the gold are far
apart in hue (green 120-170 deg, gold 10-60 deg), so only the green pixels are
remapped to the new enamel; the gold, the painted figures and the alpha are kept.
Brightness inside the enamel is kept as shading: a darker green becomes the darker
end of the new enamel, and the reflections stay as reflections.

    python3 tools/recolor_theme_icons.py                 # all icons, all colours
    python3 tools/recolor_theme_icons.py --only nav_home 07 --colors violet white
    python3 tools/recolor_theme_icons.py --out /tmp/x    # write somewhere else

Output: <drawable>/<name>_<colour>.webp (WebP q82, 512 px by default). Brief and palettes:
docs/image-prompts/theme-icons/theme-icon-prompts.md
"""
import argparse
from pathlib import Path

import numpy as np
from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
DRAWABLE = ROOT / "shared/src/commonMain/composeResources/drawable"

APP_ACTION_ICONS = [
    "ic_readings", "ic_morning_offering", "ic_rosary", "ic_find_mass", "ic_clock",
    "ic_my_location", "ic_directions", "ic_open_link", "ic_group_join", "ic_public_pilgrimages",
    "ic_edit", "ic_copy", "ic_paste", "ic_history", "ic_mass_parts",
    "ic_news_journey", "ic_news_mission", "ic_news_document", "ic_news", "ic_bug",
    "ic_idea", "ic_send", "ic_add_photo", "ic_offline", "ic_privacy",
    "ic_code", "ic_email", "ic_play", "ic_pause", "ic_previous",
    "ic_next",
]

ICONS = (
    [f"{n:02d}" for n in range(1, 16)]
    + ["nav_home", "nav_explore", "nav_prayers", "nav_search", "nav_settings"]
    + ["back_arrow", "info", "connected_person"]
    + ["ic_about", "ic_appearance", "ic_check", "ic_feedback", "ic_language", "ic_notification", "ic_saved", "ic_profile"]
    + ["ic_filter", "ic_share", "ic_related", "ic_source"]
    + ["ic_text_smaller", "ic_text_larger", "ic_keep_screen_on"]
    + APP_ACTION_ICONS
    + [
        "bible_icon", "apostles_icon", "biblical_characters_icon", "catechism_icon",
        "churches_shrines_icon", "eucharistic_miracles_icon", "holy_mass_icon", "holy_see_icon",
        "liturgical_feasts_icon", "feast_calendar_icon", "liturgical_vestments_icon", "marian_apparitions_icon",
        "mass_calendar_icon", "popes_icon", "priesthood_icon", "religious_order_icon",
        "sacred_symbols_icon", "saints_icon", "quizzes_icon", "pilgrimage_icon",
    ]
    + [
        "prayer_category_eucharistic", "prayer_category_everyday", "prayer_category_favorites",
        "prayer_category_holy_spirit", "prayer_category_marian", "prayer_category_occasional",
        "prayer_category_penitential", "prayer_category_saints", "prayer_category_sequences",
    ]
)


def hex_rgb(h: str) -> np.ndarray:
    h = h.lstrip("#")
    return np.array([int(h[i:i + 2], 16) for i in (0, 2, 4)], dtype=float) / 255


# enamel: (shadow, body, light) colours the green's darkest / typical / brightest map to.
# gold: (value scale, saturation scale) applied to the gold so it reads on that enamel.
PALETTES = {
    "violet": dict(enamel=("#1C0424", "#3A0C48", "#6A2A7E"), gold=(1.0, 1.0)),
    "rose": dict(enamel=("#62202E", "#B04A62", "#DC8296"), gold=(0.96, 0.92)),
    "red": dict(enamel=("#2C0205", "#5E0A10", "#962028"), gold=(1.0, 1.0)),
    "white": dict(enamel=("#BDB2A0", "#E6DDCC", "#FBF7EE"), gold=(0.76, 1.15), soft_shadows=True),
    "gold": dict(enamel=("#301804", "#6E3E0C", "#AE6E2A"), gold=(1.06, 0.92)),
}

LITURGICAL = list(PALETTES)

# Extra palettes that are not liturgical colours, used for a single screen's own theme.
# Make one with:  python3 tools/recolor_theme_icons.py --only back_arrow --colors blue
# Light theme: the same medallions on a pale enamel of each liturgical colour, so they sit on
# the parchment page instead of reading as dark coins. Gold is deepened to read on the pale glaze.
LIGHT_PALETTES = {
    "light_green": dict(enamel=("#B5C9B1", "#DAE6D3", "#F4F8F0"), gold=(0.76, 1.15), soft_shadows=True),
    "light_violet": dict(enamel=("#C3B0CC", "#E2D5E9", "#F7F1FA"), gold=(0.76, 1.15), soft_shadows=True),
    "light_rose": dict(enamel=("#DCB3BC", "#F0D7DD", "#FBF1F3"), gold=(0.76, 1.15), soft_shadows=True),
    "light_red": dict(enamel=("#D6ABAB", "#ECD3D1", "#FAF0EE"), gold=(0.76, 1.15), soft_shadows=True),
    "light_gold": dict(enamel=("#D8C199", "#EEDFC0", "#FAF4E6"), gold=(0.76, 1.15), soft_shadows=True),
}
PALETTES.update(LIGHT_PALETTES)
LIGHT = list(LIGHT_PALETTES)

PALETTES["blue"] = dict(enamel=("#081A33", "#143A6A", "#3A6FAA"), gold=(1.0, 1.0))  # Rosary (Marian blue)
PALETTES["light_blue"] = dict(enamel=("#ABBDD5", "#D4E0EE", "#F1F6FB"), gold=(0.76, 1.15), soft_shadows=True)


def rgb_to_hsv(rgb):
    mx = rgb.max(-1)
    mn = rgb.min(-1)
    d = mx - mn
    r, g, b = rgb[..., 0], rgb[..., 1], rgb[..., 2]
    safe = np.where(d == 0, 1, d)
    h = np.where(mx == r, ((g - b) / safe) % 6, np.where(mx == g, (b - r) / safe + 2, (r - g) / safe + 4)) * 60
    s = np.where(mx == 0, 0, d / np.where(mx == 0, 1, mx))
    return h, s, mx, d


def hsv_to_rgb(h, s, v):
    c = v * s
    x = c * (1 - np.abs((h / 60) % 2 - 1))
    m = v - c
    z = np.zeros_like(h)
    k = (h // 60).astype(int) % 6
    r = np.choose(k, [c, x, z, z, x, c])
    g = np.choose(k, [x, c, c, x, z, z])
    b = np.choose(k, [z, z, x, c, c, x])
    return np.stack([r + m, g + m, b + m], -1)


def ramp(x, a, b):
    return np.clip((x - a) / (b - a), 0, 1)


def recolor(src: Image.Image, palette: dict) -> Image.Image:
    arr = np.asarray(src.convert("RGBA")).astype(float) / 255
    rgb, alpha = arr[..., :3], arr[..., 3:]
    h, s, v, chroma = rgb_to_hsv(rgb)

    # How "green enamel" a pixel is: full inside 118-172 deg, fading out towards the
    # olive edge where gold anti-aliases into green. Very grey pixels carry no hue.
    green = np.minimum(ramp(h, 62, 105), 1 - ramp(h, 172, 195)) * ramp(chroma, 0.015, 0.05)
    if palette.get("soft_shadows"):
        # On a light enamel the relief's near-black drop shadows would read as hard
        # halos, so very dark grey pixels count as enamel too (they become its shadow tone).
        dark_grey = (1 - ramp(chroma, 0.03, 0.08)) * (1 - ramp(v, 0.10, 0.22))
        green = np.maximum(green, dark_grey)
    # How "gold" a pixel is.
    gold = np.minimum(ramp(h, 0, 12), 1 - ramp(h, 62, 80)) * ramp(s, 0.25, 0.45) * (1 - green)

    # Enamel: map the green's brightness onto the new enamel's shadow → body → light.
    shadow, body, light = (hex_rgb(c) for c in palette["enamel"])
    t = np.clip(v / 0.42, 0, 1)[..., None]  # the green field sits around v 0.1-0.4
    lower = shadow + (body - shadow) * np.clip(t / 0.45, 0, 1)
    upper = body + (light - body) * np.clip((t - 0.45) / 0.55, 0, 1)
    enamel = np.where(t < 0.45, lower, upper)
    # Bright reflections on the glaze stay bright: blend toward white above v 0.42.
    spec = ramp(v, 0.42, 0.95)[..., None]
    enamel = enamel + (1 - enamel) * spec * 0.85

    # Gold: optional value/saturation tweak so it reads on light enamels.
    vs, ss = palette["gold"]
    gold_rgb = hsv_to_rgb(h, np.clip(s * ss, 0, 1), np.clip(v * vs, 0, 1))

    g = green[..., None]
    gd = gold[..., None]
    out = rgb * (1 - g) + enamel * g
    out = out * (1 - gd) + gold_rgb * gd
    return Image.fromarray((np.concatenate([np.clip(out, 0, 1), alpha], -1) * 255).round().astype(np.uint8), "RGBA")


KOTLIN = ROOT / "shared/src/commonMain/kotlin/com/ynotlabs/cathopedia/ui/theme/ThemedIcons.kt"
KOTLIN_COLORS = {"violet": "VIOLET", "rose": "ROSE", "red": "RED", "white": "WHITE", "gold": "GOLD"}


def accessor(name: str) -> str:
    # Compose resources prefix names that start with a digit with "_" (01.webp -> _01).
    return f"_{name}" if name[0].isdigit() else name


LIGHT_KOTLIN = {"GREEN": "light_green", "VIOLET": "light_violet", "ROSE": "light_rose", "RED": "light_red",
                "WHITE": "white", "GOLD": "light_gold"}


def write_kotlin():
    """ThemedIcons.kt: each base icon -> its variant per LiturgicalColor, for the dark and light themes."""
    imports = sorted({accessor(n) for n in ICONS}
                     | {accessor(f"{n}_{c}") for n in ICONS for c in KOTLIN_COLORS}
                     | {accessor(f"{n}_{c}") for n in ICONS for c in LIGHT_KOTLIN.values()})
    dark, light = [], []
    for n in ICONS:
        variants = ", ".join(f"{KOTLIN_COLORS[c]} to Res.drawable.{accessor(f'{n}_{c}')}" for c in KOTLIN_COLORS)
        dark.append(f"            Res.drawable.{accessor(n)} to mapOf({variants}),")
        lv = ", ".join(f"{k} to Res.drawable.{accessor(f'{n}_{c}')}" for k, c in LIGHT_KOTLIN.items())
        light.append(f"            Res.drawable.{accessor(n)} to mapOf({lv}),")
    KOTLIN.write_text(
        "// GENERATED by tools/recolor_theme_icons.py: do not edit by hand.\n"
        "package com.ynotlabs.cathopedia.ui.theme\n\n"
        "import androidx.compose.runtime.Composable\n"
        "import androidx.compose.ui.graphics.painter.Painter\n"
        "import com.ynotlabs.cathopedia.liturgical.LiturgicalColor\n"
        "import com.ynotlabs.cathopedia.liturgical.LiturgicalColor.GOLD\n"
        "import com.ynotlabs.cathopedia.liturgical.LiturgicalColor.GREEN\n"
        "import com.ynotlabs.cathopedia.liturgical.LiturgicalColor.RED\n"
        "import com.ynotlabs.cathopedia.liturgical.LiturgicalColor.ROSE\n"
        "import com.ynotlabs.cathopedia.liturgical.LiturgicalColor.VIOLET\n"
        "import com.ynotlabs.cathopedia.liturgical.LiturgicalColor.WHITE\n"
        "import com.ynotlabs.cathopedia.resources.Res\n"
        + "".join(f"import com.ynotlabs.cathopedia.resources.{i}\n" for i in imports)
        + "import org.jetbrains.compose.resources.DrawableResource\n"
        "import org.jetbrains.compose.resources.painterResource\n\n"
        "/**\n"
        " * The gilded medallion icons in the colour of the day's Mass. The dark theme uses deep enamels\n"
        " * (green days get the original); the light theme uses pale enamels of the same colour.\n"
        " * Any image that is not one of these icons is returned unchanged.\n"
        " */\n"
        "object ThemedIcons {\n"
        "    private val dark: Map<DrawableResource, Map<LiturgicalColor, DrawableResource>> by lazy {\n"
        "        mapOf(\n"
        + "\n".join(dark)
        + "\n        )\n    }\n\n"
        "    private val light: Map<DrawableResource, Map<LiturgicalColor, DrawableResource>> by lazy {\n"
        "        mapOf(\n"
        + "\n".join(light)
        + "\n        )\n    }\n\n"
        "    fun forColor(base: DrawableResource, color: LiturgicalColor, isDark: Boolean = true): DrawableResource =\n"
        "        (if (isDark) dark else light)[base]?.get(color) ?: base\n"
        "}\n\n"
        "/** [painterResource] that follows the day's liturgical colour and the light/dark theme for the medallion icons. */\n"
        "@Composable\n"
        "fun themedPainter(resource: DrawableResource): Painter =\n"
        "    painterResource(ThemedIcons.forColor(resource, LiturgicalTint.color, LocalIsDarkTheme.current))\n"
    )


def main():
    p = argparse.ArgumentParser()
    p.add_argument("--only", nargs="*", help="icon names (default: all registered icons)")
    p.add_argument("--colors", nargs="*", default=LITURGICAL)
    p.add_argument("--out", type=Path, default=DRAWABLE)
    # The app shows these icons at 90 dp at most; 512 px covers that on any screen
    # and keeps the 265 files near 10 MB instead of 52 MB at the originals' 1254 px.
    p.add_argument("--size", type=int, default=512)
    p.add_argument("--kotlin-only", action="store_true", help="only regenerate ThemedIcons.kt")
    p.add_argument("--kotlin-after", action="store_true", help="regenerate ThemedIcons.kt after --only/--colors")
    args = p.parse_args()
    if args.kotlin_only:
        write_kotlin()
        print(f"wrote {KOTLIN}")
        return
    args.out.mkdir(parents=True, exist_ok=True)
    names = args.only or ICONS
    for name in names:
        src = Image.open(DRAWABLE / f"{name}.webp").convert("RGBA")
        if args.size and max(src.size) > args.size:
            scale = args.size / max(src.size)  # keep the aspect ratio (back_arrow is not square)
            src = src.resize((round(src.width * scale), round(src.height * scale)), Image.LANCZOS)
        for color in args.colors:
            recolor(src, PALETTES[color]).save(args.out / f"{name}_{color}.webp", "WEBP", quality=82, method=5)
    print(f"{len(names)} icons x {len(args.colors)} colours -> {args.out}")
    if args.out == DRAWABLE and (not args.only or args.kotlin_after):
        write_kotlin()


if __name__ == "__main__":
    main()
