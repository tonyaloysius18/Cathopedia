#!/usr/bin/env python3
"""Re-encode the app's WebP art at a smaller size (2026-12-16, for 0.1.2).

The art in shared/src/commonMain/composeResources/drawable was encoded at a high quality that
the phone screen cannot show. Re-encoding at quality 70 (sharp YUV, lossless alpha) roughly
halves it with no visible difference at the sizes the app draws it.

    python3 tools/shrink_images.py            # re-encode in place
    python3 tools/shrink_images.py --dry-run  # only report the saving

Rules:
- small interface icons (ic_, nav_) and files under 30 KB are left alone: tiny gain, sharp edges;
- a file is replaced only when the new one is at least 10% smaller, so running it twice
  changes nothing (it never re-compresses its own output again).
Needs cwebp/dwebp (brew install webp). New art should be added at q70 to begin with.
"""
import argparse
import os
import subprocess
import tempfile
from concurrent.futures import ThreadPoolExecutor

ROOT = os.path.join(os.path.dirname(__file__), "..", "shared/src/commonMain/composeResources/drawable")
SKIP_PREFIXES = ("ic_", "nav_")
MIN_BYTES = 30_000
QUALITY = "70"


def shrink(path: str, tmp: str, dry: bool) -> tuple[int, int]:
    old = os.path.getsize(path)
    name = os.path.basename(path)
    if name.startswith(SKIP_PREFIXES) or old < MIN_BYTES:
        return old, old
    png = os.path.join(tmp, name + ".png")
    out = os.path.join(tmp, name)
    subprocess.run(["dwebp", "-quiet", path, "-o", png], check=True)
    subprocess.run(["cwebp", "-quiet", "-q", QUALITY, "-m", "6", "-sharp_yuv", "-alpha_q", "100",
                    png, "-o", out], check=True)
    new = os.path.getsize(out)
    os.remove(png)
    if new <= old * 0.9:
        if not dry:
            os.replace(out, path)
        return old, new
    return old, old


def main() -> None:
    ap = argparse.ArgumentParser()
    ap.add_argument("--dry-run", action="store_true")
    args = ap.parse_args()
    files = sorted(os.path.join(ROOT, f) for f in os.listdir(ROOT) if f.endswith(".webp"))
    with tempfile.TemporaryDirectory() as tmp, ThreadPoolExecutor(os.cpu_count()) as pool:
        results = list(pool.map(lambda p: shrink(p, tmp, args.dry_run), files))
    before = sum(o for o, _ in results)
    after = sum(n for _, n in results)
    changed = sum(1 for o, n in results if n < o)
    print(f"{changed}/{len(files)} images re-encoded: {before / 1e6:.0f} MB -> {after / 1e6:.0f} MB "
          f"(saves {(before - after) / 1e6:.0f} MB){' [dry run]' if args.dry_run else ''}")


if __name__ == "__main__":
    main()
