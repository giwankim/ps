#!/usr/bin/env python3
"""Resolve a LeetCode problem number to everything a stub needs.

    python3 .agents/skills/leetcode-red-specs/scripts/problem_meta.py 1431
    python3 .../problem_meta.py 1431 --write-stub   # also create the stub file
    python3 .../problem_meta.py --slug two-sum

Prints the number, title, slug, difficulty, paid-only flag, the target package
and file paths per docs/leetcode-package-layout.md, a stub built from the Java
signature LeetCode hands the solver -- so the signature is copied rather than
guessed -- and the statement with its examples, constraints, and hints.

One public endpoint backs this, reachable without a login:
``https://leetcode.com/graphql``. A ``questionList`` search maps the number to
its slug, and a ``question`` query returns the metadata and ``codeSnippets``.
The REST index at ``/api/problems/all/`` is deliberately not used: it sits
behind a Cloudflare bot challenge and answers 403 to a plain HTTP client.

``content`` (the statement) comes back only for free problems. When
``isPaidOnly`` is true it is null, which is exactly the case the signed-in
Chrome session exists to cover -- read the page there instead.
"""

from __future__ import annotations

import argparse
import html
import json
import pathlib
import re
import sys
import urllib.request

GRAPHQL_API = "https://leetcode.com/graphql"
UA = "Mozilla/5.0"
SEARCH_PAGE_SIZE = 50

SEARCH_QUERY = """
query search($skip: Int, $limit: Int, $filters: QuestionListFilterInput) {
  questionList(categorySlug: "", skip: $skip, limit: $limit, filters: $filters) {
    totalNum
    data { questionFrontendId titleSlug }
  }
}
"""

QUESTION_QUERY = """
query question($titleSlug: String!) {
  question(titleSlug: $titleSlug) {
    questionFrontendId
    title
    titleSlug
    difficulty
    isPaidOnly
    content
    exampleTestcases
    topicTags { name }
    hints
    codeSnippets { langSlug code }
  }
}
"""


def repo_root() -> pathlib.Path:
    """Walk up from this file to the directory holding settings.gradle.kts."""
    here = pathlib.Path(__file__).resolve()
    for candidate in [*here.parents, *pathlib.Path.cwd().resolve().parents]:
        if (candidate / "settings.gradle.kts").exists():
            return candidate
    return pathlib.Path.cwd()


def graphql(query: str, variables: dict, referer: str) -> dict:
    body = json.dumps({"query": query, "variables": variables}).encode()
    request = urllib.request.Request(
        GRAPHQL_API,
        data=body,
        headers={"Content-Type": "application/json", "User-Agent": UA, "Referer": referer},
    )
    with urllib.request.urlopen(request, timeout=60) as response:
        return json.load(response).get("data") or {}


def resolve_slug(number: int) -> str | None:
    """Return the slug of the problem shown on the site as ``number``, or None.

    The search matches the keyword against titles as well as numbers ("1" also
    finds "1-bit and 2-bit Characters"), so page through the hits and keep the
    one whose frontend id is exactly the number.
    """
    skip = 0
    while True:
        variables = {
            "skip": skip,
            "limit": SEARCH_PAGE_SIZE,
            "filters": {"searchKeywords": str(number)},
        }
        page = graphql(SEARCH_QUERY, variables, "https://leetcode.com/problemset/")
        listing = page.get("questionList") or {}
        questions = listing.get("data") or []
        for question in questions:
            if question["questionFrontendId"] == str(number):
                return question["titleSlug"]
        skip += len(questions)
        if not questions or skip >= (listing.get("totalNum") or 0):
            return None


def fetch_question(slug: str) -> dict:
    data = graphql(QUESTION_QUERY, {"titleSlug": slug}, f"https://leetcode.com/problems/{slug}/")
    question = data.get("question")
    if not question:
        raise SystemExit(f"leetcode.com/graphql returned no question for slug {slug!r}")
    return question


def package_of(number: int) -> str:
    lo = (number - 1) // 100 * 100 + 1
    return f"p{lo:04d}_{lo + 99:04d}"


def class_name_of(title: str) -> str:
    """PascalCase the title, preserving existing capitalization inside words.

    'Kids With the Greatest Number of Candies' -> KidsWithTheGreatestNumberOfCandies
    'GCD of Odd and Even Sums'                 -> GCDOfOddAndEvenSums
    """
    words = re.split(r"[^A-Za-z0-9]+", title)
    return "".join(word[:1].upper() + word[1:] for word in words if word)


def java_snippet(question: dict) -> str | None:
    for snippet in question.get("codeSnippets") or []:
        if snippet["langSlug"] == "java":
            return snippet["code"]
    return None


def stub_body(snippet: str) -> tuple[str, list[str]]:
    """Re-indent the members of the snippet's class to the repo's 2 spaces.

    Returns (class name, member lines). Design problems (LRUCache and friends)
    declare a constructor plus several methods under their own class name; those
    come through here too, since every member is stubbed the same way, and
    main() nests them inside the title-derived class.
    """
    body = re.search(r"^class (\w+)[^\n]*\{\n(.*?)\n\}$", snippet, re.S | re.M)
    if not body:
        return "", []
    signatures = re.findall(r"^\s{4}(public [^\n{]*)\{", body.group(2), re.M)
    lines = []
    for signature in signatures:
        if lines:
            lines.append("")
        lines.append(f"  {signature.strip()} {{")
        lines.append('    throw new UnsupportedOperationException("Not implemented yet");')
        lines.append("  }")
    return body.group(1), lines


def nested(snippet_class: str, lines: list[str]) -> list[str]:
    """Wrap a design problem's members in a static nested class named as the judge names it.

    The test imports the nested class, so its body reads `new Cashier(...)`
    exactly as on the judge.
    """
    return [f"  public static class {snippet_class} {{", *(f"  {line}" if line else "" for line in lines), "  }"]


JAVA_UTIL = ["List", "Map", "Set", "Deque", "Queue", "TreeMap", "TreeSet"]
SUPPORT = ["TreeNode", "ListNode", "Node"]


def imports_for(signatures: list[str]) -> list[str]:
    """Guess the imports the signature needs: java.util for collections, leetcode.support for nodes.

    A guess is enough because compileJava is the arbiter -- an import that is
    wrong or missing shows up as a compile error within seconds.
    """
    joined = " ".join(signatures)
    java_util = [f"import java.util.{name};" for name in JAVA_UTIL if re.search(rf"\b{name}\b", joined)]
    support = [f"import leetcode.support.{name};" for name in SUPPORT if re.search(rf"\b{name}\b", joined)]
    return sorted(java_util) + sorted(support)


def to_text(content: str) -> str:
    """Flatten the statement HTML into readable text, keeping example blocks."""
    text = re.sub(r"<sup>(.*?)</sup>", r"^\1", content, flags=re.S)
    text = re.sub(r"<sub>(.*?)</sub>", r"_\1", text, flags=re.S)
    text = re.sub(r'<img[^>]*?src="([^"]*)"[^>]*>', r"[image: \1]", text)
    text = re.sub(r"</(p|div|li|pre|ul|ol|h[1-6])>", "\n", text)
    text = re.sub(r"<li>", "- ", text)
    text = re.sub(r"<br\s*/?>", "\n", text)
    text = re.sub(r"<[^>]+>", "", text)
    text = html.unescape(text).replace(" ", " ")
    return re.sub(r"\n{3,}", "\n\n", text).strip()


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("number", nargs="?", type=int, help="LeetCode problem number")
    parser.add_argument("--slug", help="resolve by slug instead of number")
    parser.add_argument("--write-stub", action="store_true",
                        help="create the stub file unless the class already exists")
    args = parser.parse_args()

    if not args.number and not args.slug:
        parser.error("give a problem number or --slug")

    slug = args.slug
    if not slug:
        slug = resolve_slug(args.number)
        if not slug:
            raise SystemExit(
                f"LeetCode's search found no problem numbered {args.number}. "
                f"Pass --slug if you know it."
            )

    question = fetch_question(slug)
    number = int(question["questionFrontendId"])
    title = question["title"]
    package = package_of(number)
    class_name = class_name_of(title)
    root = repo_root()
    main_path = root / f"leetcode/src/main/java/leetcode/{package}/{class_name}.java"
    test_path = root / f"leetcode/src/test/java/leetcode/{package}/{class_name}Test.java"

    print(f"number      {number}")
    print(f"title       {title}")
    print(f"slug        {slug}")
    print(f"difficulty  {question['difficulty']}")
    print(f"paid only   {question['isPaidOnly']}")
    print(f"url         https://leetcode.com/problems/{slug}/description/")
    print(f"topics      {', '.join(tag['name'] for tag in question.get('topicTags') or []) or '-'}")
    print()
    print(f"package     leetcode.{package}")
    print(f"class       {class_name}" + ("  <-- starts with a digit, rename by hand"
                                         if class_name[:1].isdigit() else ""))
    print(f"main        {main_path.relative_to(root)}" + ("  (EXISTS)" if main_path.exists() else ""))
    print(f"test        {test_path.relative_to(root)}" + ("  (EXISTS)" if test_path.exists() else ""))
    print()

    print_stub(question, package, class_name, main_path, root, args.write_stub)
    print_statement(question)
    return 0


def print_stub(question: dict, package: str, class_name: str, main_path: pathlib.Path,
               root: pathlib.Path, write: bool) -> None:
    snippet = java_snippet(question)
    if not snippet:
        print("No Java code snippet -- read the signature off the page in Chrome.\n")
        return

    snippet_class, lines = stub_body(snippet)
    if not lines:
        print("Could not parse the snippet -- write the stub from it by hand:")
        print(snippet)
        return
    design = snippet_class not in ("Solution", class_name)
    if snippet_class == class_name:
        # Java forbids a nested class named like its enclosing class, so when the
        # title and the judge agree (LRU Cache -> LRUCache) the class stays top-level.
        print(f"Design problem -- the judge's class {snippet_class} matches the title, so it")
        print("stays a top-level class. Nesting would not compile.")
        print()
    if design:
        # A design problem: LeetCode names the class itself and instantiates it.
        # The file keeps the title-derived name like every other solution, and
        # the judge's class is nested inside it under the judge's own name.
        print(f"Design problem -- the judge instantiates {snippet_class}, nested as a static")
        print(f"class inside {class_name}. Import it in the test:")
        print(f"  import leetcode.{package}.{class_name}.{snippet_class};")
        legacy = root / f"leetcode/src/main/java/leetcode/{package}/{snippet_class}.java"
        if legacy.exists():
            print(f"NOTE: {legacy.relative_to(root)} EXISTS in the older top-level layout.")
        print()

    stub = [f"package leetcode.{package};", ""]
    imports = imports_for([line for line in lines if line.lstrip().startswith("public")])
    if imports:
        stub += [*imports, ""]
    slug, number, title = question["titleSlug"], question["questionFrontendId"], question["title"]
    stub.append(f'/** <a href="https://leetcode.com/problems/{slug}/">{number}. {title}</a> */')
    stub.append(f"public class {class_name} {{")
    stub += nested(snippet_class, lines) if design else lines
    stub.append("}")

    print("--- stub ---")
    print("\n".join(stub))
    print()
    if not write:
        return
    if main_path.exists():
        print("stub NOT written: the class already exists.")
    elif class_name[:1].isdigit():
        print("stub NOT written: a Java class name cannot start with a digit.")
    else:
        main_path.parent.mkdir(parents=True, exist_ok=True)
        main_path.write_text("\n".join(stub) + "\n")
        print(f"stub written: {main_path.relative_to(root)}")
    print()


def print_statement(question: dict) -> None:
    print("--- statement ---")
    content = question.get("content")
    if not content:
        print("content is null (premium problem) -- read the page in Chrome instead.")
        return
    print(to_text(content))
    if question.get("hints"):
        print("\n--- hints ---")
        for hint in question["hints"]:
            print(f"- {to_text(hint)}")


if __name__ == "__main__":
    sys.exit(main())
