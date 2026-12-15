#!/usr/bin/env python3
"""Turns the documentation/ folder into pages of the GitHub wiki.

A wiki is a flat set of pages, so every Markdown file becomes one page named after its path
(documentation/plugins/getting-started.md -> Plugins-Getting-Started.md, documentation/README.md -> Home.md) and the
relative links between pages are rewritten to those names. Links that leave the folder (the main README, the license)
become links to the file on the default branch. A sidebar is built from the index page.

Usage: sync_wiki.py <documentation dir> <output dir> <owner/repo> [branch]
"""
import posixpath
import re
import shutil
import sys
from pathlib import Path

LINK = re.compile(r"(\]\()([^)\s]+)(\))")
INDEX_ENTRY = re.compile(r"^- \[([^\]]+)\]\(([^)\s]+\.md)\)", re.MULTILINE)


def page_name(relative: str) -> str:
    """'plugins/getting-started.md' -> 'Plugins-Getting-Started'; the index of a folder takes the folder's name."""
    parts = relative[: -len(".md")].split("/")
    if parts[-1].lower() == "readme":
        parts = parts[:-1]
    if not parts:
        return "Home"
    return "-".join(word.capitalize() for part in parts for word in part.split("-"))


def rewrite(text: str, source: str, pages: dict, repo: str, branch: str) -> str:
    folder = posixpath.dirname(source)

    def replace(match: re.Match) -> str:
        target = match.group(2)
        if re.match(r"^[a-z][a-z0-9+.-]*:", target) or target.startswith("#"):
            return match.group(0)
        path, _, anchor = target.partition("#")
        resolved = posixpath.normpath(posixpath.join(folder, path))
        suffix = "#" + anchor if anchor else ""
        if resolved in pages:
            return f"{match.group(1)}{pages[resolved]}{suffix}{match.group(3)}"
        if resolved.startswith(".."):
            outside = posixpath.normpath(posixpath.join("documentation", resolved))
            return f"{match.group(1)}https://github.com/{repo}/blob/{branch}/{outside}{suffix}{match.group(3)}"
        return match.group(0)

    return LINK.sub(replace, text)


def sidebar(index_text: str, pages: dict) -> str:
    lines = ["**[Arqueo](Home)**", ""]
    for title, target in INDEX_ENTRY.findall(index_text):
        resolved = posixpath.normpath(target)
        if resolved in pages:
            lines.append(f"- [{title}]({pages[resolved]})")
    return "\n".join(lines) + "\n"


def main() -> int:
    if len(sys.argv) < 4:
        print(__doc__)
        return 2
    source_dir, output_dir, repo = Path(sys.argv[1]), Path(sys.argv[2]), sys.argv[3]
    branch = sys.argv[4] if len(sys.argv) > 4 else "main"
    files = sorted(p for p in source_dir.rglob("*.md"))
    relatives = [p.relative_to(source_dir).as_posix() for p in files]
    pages = {relative: page_name(relative) for relative in relatives}
    names = list(pages.values())
    if len(set(names)) != len(names):
        print("Two documentation files map to the same wiki page: " + ", ".join(names))
        return 1
    output_dir.mkdir(parents=True, exist_ok=True)
    for old in output_dir.glob("*.md"):
        old.unlink()
    for path, relative in zip(files, relatives):
        text = path.read_text(encoding="utf-8")
        (output_dir / f"{pages[relative]}.md").write_text(
            rewrite(text, relative, pages, repo, branch), encoding="utf-8", newline="\n")
    index = (source_dir / "README.md").read_text(encoding="utf-8")
    (output_dir / "_Sidebar.md").write_text(sidebar(index, pages), encoding="utf-8", newline="\n")
    print(f"Wrote {len(files)} pages and the sidebar to {output_dir}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
