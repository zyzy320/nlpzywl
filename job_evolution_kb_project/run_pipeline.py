# -*- coding: utf-8 -*-

"""
一键运行全链路数据处理流水线
========================

按顺序执行 9 个步骤：

  Step 1  技能提取
  Step 2  岗位归一化
  Step 3  技能向量化
  Step 4  技能聚类
  Step 5  技能分类校正
  Step 6  构建年度统计
  Step 7  岗位演变分析
  Step 8  技能演变分析
  Step 9  生成系统数据（9张表）

运行：
    python run_pipeline.py

跳过已完成的步骤：
    python run_pipeline.py --skip 1,2,3

从指定步骤开始：
    python run_pipeline.py --start 4
"""

import argparse
import subprocess
import sys
import time
from pathlib import Path


PROJECT_ROOT = Path(__file__).resolve().parent

STEPS = [
    {
        "id": 1,
        "name": "技能提取",
        "desc": "从原始招聘数据中提取技能动词和技能",
        "script": PROJECT_ROOT / "skill_keyword_extractor" / "extract_skill_keywords_final.py",
    },
    {
        "id": 2,
        "name": "岗位归一化（V3）",
        "desc": "将岗位名称归一化成稳定名称（V3，命中率随当前数据动态统计）",
        "script": PROJECT_ROOT / "job_skill_evolution" / "job_normalization" / "normalize_jobs_v3.py",
    },
    {
        "id": 3,
        "name": "技能向量化",
        "desc": "使用 BGE 模型对技能文本做向量化",
        "script": PROJECT_ROOT / "skill_vectorization" / "vectorize_skills.py",
    },
    {
        "id": 4,
        "name": "技能聚类（K=12）",
        "desc": "K-means（固定K=12）聚类发现初始技能类别",
        "script": PROJECT_ROOT / "skill_clustering" / "cluster_skills.py",
    },
    {
        "id": 5,
        "name": "技能分类校正",
        "desc": "将K=12初始聚类校正为14类业务技能分类",
        "script": PROJECT_ROOT / "skill_clustering" / "skill_category_correction.py",
    },
    {
        "id": 6,
        "name": "构建年度统计",
        "desc": "汇总各岗位各年份技能数据",
        "script": PROJECT_ROOT / "job_skill_yearly" / "build_job_skill_yearly.py",
    },
    {
        "id": 7,
        "name": "岗位演变分析",
        "desc": "根据岗位招聘规模和技能结构，计算岗位阶段、需求趋势和结构变化",
        "script": PROJECT_ROOT / "job_skill_yearly" / "analyze_job_evolution.py",
    },
    {
        "id": 8,
        "name": "技能演变分析",
        "desc": "分析技能需求率和要求强度的年度变化",
        "script": PROJECT_ROOT / "job_skill_yearly" / "analyze_skill_evolution.py",
    },
    {
        "id": 9,
        "name": "生成系统数据（9张表）",
        "desc": "将年度统计和演变结果整理为数据库导入用的系统数据文件",
        "script": PROJECT_ROOT / "data" / "processed" / "build_system_data.py",
    },
]


def run_step(step):
    script = step["script"]
    if not script.exists():
        print(f"\n[ERROR] 脚本不存在：{script}")
        return False

    print(f"\n{'=' * 70}")
    print(f"  Step {step['id']}: {step['name']}")
    print(f"  {step['desc']}")
    print(f"  脚本: {script.relative_to(PROJECT_ROOT)}")
    print(f"{'=' * 70}\n")

    start = time.time()
    result = subprocess.run(
        [sys.executable, str(script)],
        cwd=PROJECT_ROOT,
    )
    elapsed = time.time() - start

    if result.returncode != 0:
        print(f"\n[FAILED] Step {step['id']} 失败，用时 {elapsed:.1f}s")
        return False

    print(f"\n[OK] Step {step['id']} 完成，用时 {elapsed:.1f}s")
    return True


def main():
    parser = argparse.ArgumentParser(description="一键运行全链路数据处理流水线")
    parser.add_argument(
        "--start",
        type=int,
        default=1,
        help="从第几步开始运行（默认1）",
    )
    parser.add_argument(
        "--skip",
        type=str,
        default="",
        help="跳过的步骤编号，逗号分隔，如 1,2,3",
    )
    args = parser.parse_args()

    skip_set = set()
    if args.skip:
        skip_set = {int(x.strip()) for x in args.skip.split(",") if x.strip()}

    valid_ids = {s["id"] for s in STEPS}
    if args.start not in valid_ids:
        print(f"无效的 start 值：{args.start}，可选：{sorted(valid_ids)}")
        return

    print("=" * 70)
    print("  岗位技能演变分析 - 全链路流水线")
    print("=" * 70)

    steps_to_run = [
        s for s in STEPS
        if s["id"] >= args.start and s["id"] not in skip_set
    ]

    if not steps_to_run:
        print("\n没有需要运行的步骤。")
        return

    print(f"\n将运行 {len(steps_to_run)} 个步骤：")
    for s in steps_to_run:
        print(f"  Step {s['id']}: {s['name']}")

    total_start = time.time()
    failed = False

    for step in steps_to_run:
        if not run_step(step):
            failed = True
            break

    total_elapsed = time.time() - total_start

    print(f"\n{'=' * 70}")
    if failed:
        print(f"  流水线中断，总用时 {total_elapsed:.1f}s")
    else:
        print(f"  流水线全部完成，总用时 {total_elapsed:.1f}s")
    print(f"{'=' * 70}")

    if not failed:
        processed_dir = PROJECT_ROOT / "data" / "processed"
        if processed_dir.exists():
            print(f"\n生成的文件（{processed_dir}）：")
            for f in sorted(processed_dir.iterdir()):
                size = f.stat().st_size if f.is_file() else 0
                if size > 1024 * 1024:
                    size_str = f"{size / 1024 / 1024:.1f} MB"
                elif size > 1024:
                    size_str = f"{size / 1024:.1f} KB"
                else:
                    size_str = f"{size} B"
                print(f"  {f.name}  ({size_str})")

    sys.exit(1 if failed else 0)


if __name__ == "__main__":
    main()
