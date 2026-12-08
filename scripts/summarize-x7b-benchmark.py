"""Summarize local X7B benchmark samples without retaining unrelated log lines."""
import argparse
import re
from pathlib import Path
from statistics import median

SAMPLE = re.compile(
    r"\bX7B_SAMPLE fps=(\d+\.\d+) low=(\d+\.\d+) p95_ms=(\d+\.\d+)"
    r" heap_mib=(\d+) thermal=(-?\d+) cap=(\d+)"
    r"(?: pss_mib=(-?\d+) native_mib=(-?\d+) low_memory=(-?\d+))?(?=\s|$)"
)


def summarize(path, skip):
    with path.open(encoding="utf-8", errors="replace") as stream:
        samples = [sample.groups() for line in stream if (sample := SAMPLE.search(line))]
    samples = samples[skip:]
    if not samples:
        return None
    fps, low, p95, heap, thermal, cap, pss, native, pressure = zip(*samples)
    thermal_statuses = [int(value) for value in thermal if 0 <= int(value) <= 6]
    pss_values = [int(value) for value in pss if value is not None and int(value) >= 0]
    native_values = [int(value) for value in native if value is not None and int(value) >= 0]
    pressure_values = [value for value in pressure if value in {"0", "1"}]
    return {
        "Samples": len(samples),
        "Median FPS across windows": f"{median(map(float, fps)):.2f}",
        "Median 1% low FPS across windows": f"{median(map(float, low)):.2f}",
        "Median p95 frame time across windows (ms)": f"{median(map(float, p95)):.2f}",
        "Worst sampled p95 frame time (ms)": f"{max(map(float, p95)):.2f}",
        "Peak Java heap (MiB)": max(map(int, heap)),
        "Peak Android PSS (MiB)": max(pss_values, default="Unavailable"),
        "Peak native heap (MiB)": max(native_values, default="Unavailable"),
        "Peak Android thermal status (0–6)": max(thermal_statuses, default="Unavailable"),
        "Android low-memory windows": (
            f"{pressure_values.count('1')}/{len(pressure_values)}" if pressure_values else "Unavailable"
        ),
        "FPS caps observed": ", ".join(map(str, sorted(set(map(int, cap))))),
    }


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("log", type=Path, help="X7B game log from one test run")
    parser.add_argument("--skip", type=int, default=0, help="ignore this many initial warm-up samples")
    args = parser.parse_args()
    if args.skip < 0:
        parser.error("--skip must be nonnegative")
    try:
        report = summarize(args.log, args.skip)
    except OSError as error:
        parser.error(str(error))
    if report is None:
        parser.error("No benchmark samples found after warm-up")
    for name, value in report.items():
        print(f"{name}: {value}")


if __name__ == "__main__":
    main()
