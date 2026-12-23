#!/usr/bin/env python3
"""Format a problem's two files, run its spec suite, and judge the result.

    python3 .agents/skills/leetcode-red-specs/scripts/verify_red.py KidsWithTheGreatestNumberOfCandies
    python3 .../verify_red.py LongestIncreasingSubsequence --green   # already implemented

Exits 0 when every test fails with an UnsupportedOperationException thrown by
the solution file itself (or, with --green, when every test passes). Anything else is listed with its
message and line.

- Gradle runs on the JDK named in .sdkmanrc, whatever JAVA_HOME says, because
  the formatter crashes on newer JDKs.
- Spotless is restricted to the problem's own files, so other work in progress
  in the module is never reformatted.
- When the module does not compile because of somebody else's unfinished file,
  the suite runs in a temporary export of HEAD holding just these two files.
"""

from __future__ import annotations

import argparse
import os
import pathlib
import re
import subprocess
import sys
import tempfile
import xml.etree.ElementTree as ET

from problem_meta import repo_root

MAX_COLUMNS = 100


def gradle(root: pathlib.Path, *args: str) -> tuple[int, str]:
    env = dict(os.environ)
    sdkmanrc = root / ".sdkmanrc"
    pinned = re.search(r"^java=(\S+)", sdkmanrc.read_text(), re.M) if sdkmanrc.exists() else None
    if pinned:
        home = pathlib.Path.home() / ".sdkman/candidates/java" / pinned.group(1)
        if home.is_dir():
            env["JAVA_HOME"] = str(home)
        else:
            print(f"note: JDK {pinned.group(1)} from .sdkmanrc is not installed, using JAVA_HOME")
    run = subprocess.run(["./gradlew", "--console=plain", *args], cwd=root, env=env,
                         stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True)
    return run.returncode, run.stdout


def find_one(root: pathlib.Path, source_set: str, name: str) -> pathlib.Path:
    base = root / f"leetcode/src/{source_set}/java/leetcode"
    hits = sorted(base.rglob(f"{name}.java"))
    if len(hits) != 1:
        raise SystemExit(f"expected one {name}.java under {base}, found {len(hits)}")
    return hits[0]


def broken_files(output: str) -> set[str]:
    """Names of the files javac reported errors in."""
    return {pathlib.Path(path).name for path in re.findall(r"^(.+?\.java):\d+: error:", output, re.M)}


def run_suite(root: pathlib.Path, suite: str) -> tuple[ET.Element | None, str]:
    """Run one test class and return its JUnit report, or None when it never ran."""
    report = root / f"leetcode/build/test-results/test/TEST-{suite}.xml"
    report.unlink(missing_ok=True)
    # --rerun: after a cached green run Gradle would skip the task and write no report.
    _, output = gradle(root, ":leetcode:test", "--rerun", "--tests", suite)
    return (ET.parse(report).getroot() if report.exists() else None), output


def run_in_head_export(root: pathlib.Path, files: list[pathlib.Path], suite: str):
    with tempfile.TemporaryDirectory(prefix="red-specs-") as tmp:
        export = pathlib.Path(tmp)
        archive = subprocess.Popen(["git", "archive", "HEAD"], cwd=root, stdout=subprocess.PIPE)
        subprocess.run(["tar", "-x", "-C", tmp], stdin=archive.stdout, check=True)
        if archive.wait():
            raise SystemExit("git archive HEAD failed")
        for file in files:
            target = export / file.relative_to(root)
            target.parent.mkdir(parents=True, exist_ok=True)
            target.write_bytes(file.read_bytes())
        return run_suite(export, suite)


def errors_only(output: str) -> str:
    """The compiler errors when there are any, otherwise the tail of the log.

    Gradle repeats each error indented in its failure summary, hence the \\S.
    """
    blocks = re.findall(r"^\S.*?\.java:\d+: error:.*\n(?:.*\n){0,2}", output, re.M)
    return "".join(blocks[:15]) if blocks else "\n".join(output.splitlines()[-30:])


def wrap_comments(source: str) -> str:
    """Wrap overlong // lines, pushing the overflow into the next line of the same comment.

    The formatter breaks them too, but it strands the overflow on a line of its
    own and loses the alignment under the text of a "// Step N:" comment. Lines
    that already fit keep their breaks.
    """
    lines = source.split("\n")
    i = 0
    while i < len(lines):
        line = lines[i]
        comment = re.match(r"( *//)( *(?:Step \d+: *)?)", line)
        cut = line.rfind(" ", 0, MAX_COLUMNS + 1)
        if not comment or len(line) <= MAX_COLUMNS or cut <= comment.end():
            i += 1
            continue
        prefix = comment.group(1) + " " * len(comment.group(2))
        overflow = line[cut:].strip()
        lines[i] = line[:cut].rstrip()
        following = lines[i + 1] if i + 1 < len(lines) else ""
        if re.match(re.escape(prefix) + r"[^ =]", following):
            lines[i + 1] = f"{prefix}{overflow} {following[len(prefix):]}"
        else:
            lines.insert(i + 1, prefix + overflow)
        i += 1
    return "\n".join(lines)


def lint(file: pathlib.Path) -> list[str]:
    """Problems that formatting leaves alone."""
    found = []
    for number, line in enumerate(file.read_text().splitlines(), 1):
        if len(line) > MAX_COLUMNS:
            found.append(f"{file.name}:{number}: {len(line)} columns, the limit is {MAX_COLUMNS}")
        if re.match(r"\s*//.*;\s*$", line):
            found.append(f"{file.name}:{number}: comment ends in a semicolon, reads as code (S125)")
    return found


def judge(report: ET.Element, solution: str, green: bool) -> list[str]:
    """Describe every test whose outcome is not the expected one.

    The exception has to come out of the solution file: a spec that mutates a
    List.of(...) also dies on UnsupportedOperationException, without the stub.
    """
    wrong = []
    for case in report.iter("testcase"):
        failure = case.find("failure")
        if failure is None:
            if not green:
                wrong.append(f"{case.get('name')}: passed, so it never reached the stub")
            continue
        message = failure.get("message") or failure.get("type") or ""
        top_frame = re.search(r"^\s+at .*\(([^:)]*)", failure.text or "", re.M)
        from_stub = top_frame and top_frame.group(1) == solution
        if not green and from_stub and "UnsupportedOperationException" in (failure.get("type") or ""):
            continue
        at = re.search(rf"\(({re.escape(case.get('classname').split('.')[-1])}\.java:\d+)\)",
                       failure.text or "")
        wrong.append(f"{case.get('name')} ({at.group(1) if at else '?'}): "
                     + " ".join(message.split())[:300])
    return wrong


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__,
                                     formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("name", help="solution class name, without Test")
    parser.add_argument("--green", action="store_true", help="expect every test to pass")
    args = parser.parse_args()

    root = repo_root()
    main_file = find_one(root, "main", args.name)
    test_file = find_one(root, "test", f"{args.name}Test")
    files = [main_file, test_file]
    suite = f"leetcode.{test_file.parent.name}.{test_file.stem}"

    # A solution that already existed is not ours to reformat.
    ours = [test_file] if args.green else files
    before = {file: file.read_bytes() for file in ours}
    test_file.write_text(wrap_comments(test_file.read_text()))
    pattern = ",".join(".*/" + re.escape(str(file.relative_to(root))) for file in ours)
    code, output = gradle(root, ":leetcode:spotlessJavaApply", f"-PspotlessFiles={pattern}")
    if code:
        print("FORMAT FAILED\n" + errors_only(output))
        return 1
    for file, old in before.items():
        if file.read_bytes() != old:
            print(f"formatted: {file.relative_to(root)} (changed on disk)")

    report, output = run_suite(root, suite)
    broken = broken_files(output)
    if report is None and broken and not broken & {file.name for file in files}:
        print(f"note: the module does not compile because of {', '.join(sorted(broken))}, "
              "which is not part of this problem. Running in a clean export of HEAD instead.")
        report, output = run_in_head_export(root, files, suite)
    if report is None:
        print("SUITE DID NOT RUN\n" + errors_only(output))
        return 1

    wrong = judge(report, main_file.name, args.green)
    total = int(report.get("tests"))
    for problem in lint(test_file):
        print(f"lint: {problem}")
    expected = "passed" if args.green else "failed with the stub's UnsupportedOperationException"
    print(f"{'GREEN' if args.green else 'RED'} {'NOT OK' if wrong or not total else 'OK'}: "
          f"{total - len(wrong)} of {total} tests {expected}")
    for line in wrong:
        print(f"  {line}")
    return 1 if wrong or not total else 0


if __name__ == "__main__":
    sys.exit(main())
