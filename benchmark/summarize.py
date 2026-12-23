#!/usr/bin/env python3
"""Summarise the macrobenchmark JSON into one readable results file.

    python3 benchmark/summarize.py <label>

Writes benchmark/results/<label>.txt and prints the same text to stdout, so the numbers land in
the workflow log, in the job summary and next to the code that produced them.
"""
import json
import pathlib
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
OUTPUTS = ROOT / "macrobenchmark" / "build" / "outputs"


def benchmark_files():
    found = []
    for path in sorted(OUTPUTS.rglob("*.json")):
        try:
            data = json.loads(path.read_text())
        except (OSError, ValueError):
            continue
        if isinstance(data, dict) and data.get("benchmarks"):
            found.append((path, data))
    return found


def number(value):
    if isinstance(value, float):
        return f"{value:.1f}"
    return str(value)


def device_line(context):
    build = (context or {}).get("build") or {}
    model = build.get("model") or "unknown device"
    sdk = (build.get("version") or {}).get("sdk") or "?"
    fingerprint = build.get("fingerprint") or ""
    emulator = "emulator" if "generic" in fingerprint or "sdk_gphone" in fingerprint else "device"
    return f"{model} ({emulator}, API {sdk})"


def main():
    label = sys.argv[1] if len(sys.argv) > 1 else "run"
    safe = "".join(c if (c.isalnum() or c in "-._") else "-" for c in label)
    files = benchmark_files()

    lines = [f"NIDA benchmark: {label}", ""]
    if not files:
        lines.append("No macrobenchmark JSON was produced, so there are no numbers for this run.")
    for path, data in files:
        lines.append(f"source: {path.relative_to(ROOT)}")
        lines.append(f"device: {device_line(data.get('context'))}")
        for bench in data.get("benchmarks", []):
            class_name = (bench.get("className") or "?").split(".")[-1]
            name = bench.get("name") or "?"
            repeat = bench.get("repeatIterations")
            lines.append(f"  {class_name}.{name} (iterations={repeat})")
            metrics = bench.get("metrics") or {}
            for metric_name, values in metrics.items():
                if not isinstance(values, dict):
                    continue
                scalars = {
                    k: v for k, v in values.items()
                    if isinstance(v, (int, float)) and not isinstance(v, bool) and k != "runs"
                }
                if scalars:
                    rendered = ", ".join(f"{k}={number(v)}" for k, v in scalars.items())
                    lines.append(f"    {metric_name}: {rendered}")
                runs = values.get("runs")
                if isinstance(runs, list) and runs and all(isinstance(r, (int, float)) for r in runs):
                    lines.append("      per iteration: " + ", ".join(number(r) for r in runs))
        lines.append("")

    text = "\n".join(lines).rstrip() + "\n"
    target = ROOT / "benchmark" / "results" / f"{safe}.txt"
    target.parent.mkdir(parents=True, exist_ok=True)
    target.write_text(text)
    print(text)
    return 0 if files else 1


if __name__ == "__main__":
    sys.exit(main())
