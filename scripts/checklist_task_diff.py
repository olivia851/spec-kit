#!/usr/bin/env python3
"""Generate a report of tasks in doc/tasks.md that are not referenced in doc/checklists/comprehensive.md.

Intended to help keep the requirements quality checklist aligned with the task breakdown.

Usage:
    python scripts/checklist_task_diff.py

Output:
    - Prints a markdown snippet to stdout.
    - Optionally writes to doc/checklists/task-mapping-missing.md when --out is passed.
"""

import argparse
import re
from pathlib import Path


def parse_tasks_md(path: Path):
    """Parse tasks.md and return a dict of task_id -> description."""
    content = path.read_text(encoding='utf-8')
    task_re = re.compile(r"^(?:[-*]\s*)\[ \]\s*\*\*(TASK-[A-Z0-9]+)\*\*:\s*(.+)$", re.MULTILINE)
    tasks = {}
    for m in task_re.finditer(content):
        task_id = m.group(1).strip()
        desc = m.group(2).strip()
        tasks[task_id] = desc
    return tasks


def parse_checklist_task_ids(path: Path):
    """Parse comprehensive.md and return a set of task IDs referenced in it."""
    content = path.read_text(encoding='utf-8')
    return set(re.findall(r"TASK-[A-Z0-9]+", content))


def make_markdown_report(tasks: dict, referenced: set, source_tasks_path: Path, source_checklist_path: Path):
    missing = [tid for tid in sorted(tasks.keys()) if tid not in referenced]
    total = len(tasks)
    referenced_count = total - len(missing)
    lines = []
    lines.append("## 任务对照（自动生成）")
    lines.append("")
    lines.append(f"- **来源任务文件**：`{source_tasks_path.name}`")
    lines.append(f"- **对照清单文件**：`{source_checklist_path.name}`")
    lines.append("")
    lines.append(f"- **任务总数**：{total}")
    lines.append(f"- **已在清单中引用的任务**：{referenced_count}")
    lines.append(f"- **未在清单中引用（待补充）任务**：{len(missing)}")
    lines.append("")
    lines.append("### ❗ 需补充检查点的任务（缺失引用）")
    lines.append("")
    if not missing:
        lines.append("- ✅ 已全部引用，无需补充")
    else:
        for tid in missing:
            desc = tasks.get(tid, "(未找到描述)")
            lines.append(f"- **{tid}**: {desc}")
        lines.append("")
        lines.append("> 建议：为上述任务补充对应的“质量检查点”，或在清单中解释该任务为何无需单独检查。")

    return "\n".join(lines)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description="Generate a checklist/task diff report.")
    parser.add_argument("--tasks", default="doc/tasks.md", help="Path to tasks.md")
    parser.add_argument("--checklist", default="doc/checklists/comprehensive.md", help="Path to comprehensive checklist")
    parser.add_argument("--out", help="Optional output file path to write the markdown report")
    args = parser.parse_args()

    tasks_path = Path(args.tasks)
    checklist_path = Path(args.checklist)

    tasks = parse_tasks_md(tasks_path)
    referenced = parse_checklist_task_ids(checklist_path)

    report = make_markdown_report(tasks, referenced, tasks_path, checklist_path)
    print(report)

    if args.out:
        out_path = Path(args.out)
        out_path.write_text(report, encoding='utf-8')
        print(f"\n[INFO] 写入: {out_path}")
