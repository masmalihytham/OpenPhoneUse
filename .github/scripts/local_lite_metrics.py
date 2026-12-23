from pathlib import Path
import re
import sys
import xml.etree.ElementTree as ET

root = Path("app/build/test-results/testDebugUnitTest")

files = list(root.glob("*LocalLiteContextTest*.xml"))

if not files:
    print("METRICS_UNAVAILABLE: JUnit XML not found")
    sys.exit(0)

keys = (
    "TOOL_COUNT",
    "PROMPT_BYTES",
    "TOOLS_BYTES",
    "REQUEST_BYTES",
)

text = []

for path in files:
    tree = ET.parse(path)

    for node in tree.iter():
        if node.tag in ("system-out", "system-err"):
            text.append(node.text or "")

output = "\n".join(text)

print("LOCAL_LITE_CONTEXT_METRICS")

for key in keys:
    match = re.search(
        rf"(?m)^{key}=(\d+)\s*$",
        output
    )

    if match:
        print(f"{key}={match.group(1)}")
    else:
        print(f"{key}=NOT_CAPTURED")
