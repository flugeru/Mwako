"""Decode schema 1 with the standard JSON library; keep integer nanoseconds intact."""
import json
import sys

with open(sys.argv[1], encoding="utf-8") as stream:
    recording = json.load(stream)
meta = recording["meta"]
if meta["schema"] != 1:
    raise ValueError("Unsupported recording schema")
near = next((min(5, s["max"]) for s in meta["sensors"]
             if s["type"] == 8 and s["registered"]), 5)
print(meta["threshold"], meta["goal"], near)
for event in recording["events"]:
    if isinstance(event, list):
        kind, ns, _, _, values = event[:5]
        print(kind, ns, *(values + [0, 0])[:3], event[5] if kind == 1 else 0)
