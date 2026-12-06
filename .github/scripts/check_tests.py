"""Fail if the unit-test run found no tests or skipped any (Gradle counts a skip as a pass)."""
import glob
import sys
import xml.etree.ElementTree as ET

files = glob.glob("app/build/test-results/testDebugUnitTest/*.xml")
tests = skipped = 0
names = []
for f in files:
    suite = ET.parse(f).getroot()
    tests += int(suite.get("tests", 0))
    s = int(suite.get("skipped", 0))
    skipped += s
    if s:
        names.append(suite.get("name"))
print(f"{tests} tests, {skipped} skipped, from {len(files)} result files")
if tests == 0:
    sys.exit("No test results found; the suite did not run.")
if skipped:
    sys.exit("Skipped here, where nothing may skip:\n  " + "\n  ".join(sorted(names)))
