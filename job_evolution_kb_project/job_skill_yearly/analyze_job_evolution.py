# -*- coding: utf-8 -*-
"""岗位演变分析（基于真实招聘样本和岗位技能结构）。

这个脚本和技能演变分析是两个层次：

* 技能演变：判断某个技能在岗位中的新增、增强、减弱和消失；
* 岗位演变：判断岗位招聘规模在时间上的变化，并用技能结构相似度、
  新增/减弱技能解释岗位需求是否发生了结构变化。

算法不把“样本不足”当成“岗位消失”。小样本仍然保留在结果中，但只标记
为低置信度，不输出强趋势结论。这样 2026 上半年、2026 下半年等分段数据
可以参与演化，同时不会因为阈值过高丢掉岗位。

输入：data/processed/job_skill_yearly_result.xlsx
输出：data/processed/job_evolution_result.xlsx
"""

import argparse
import re
from difflib import SequenceMatcher
from pathlib import Path

import pandas as pd


SCRIPT_DIR = Path(__file__).resolve().parent
PROJECT_ROOT = SCRIPT_DIR.parent
PROCESSED_DIR = PROJECT_ROOT / "data" / "processed"
DEFAULT_INPUT = PROCESSED_DIR / "job_skill_yearly_result.xlsx"
DEFAULT_RAW_JOBS = PROCESSED_DIR / "岗位归一化结果.xlsx"
DEFAULT_OUTPUT = PROCESSED_DIR / "job_evolution_result.xlsx"

JOB_SHEET = "岗位年度统计"
SKILL_SHEET = "岗位技能年度统计"

STAGES = [
    ("2024", 2024),
    ("2025", 2025),
    ("2026上半年", 20261),
    ("2026下半年", 20262),
]
STAGE_LABELS = dict(STAGES)
STAGE_CODES = [code for _, code in STAGES]


def pick_column(frame, names, required=True):
    for name in names:
        if name in frame.columns:
            return name
    if not required:
        return None
    raise ValueError(f"缺少字段 {names}，当前字段：{list(frame.columns)}")


def normalize_period(value):
    """统一年度/半年度编码；日期会按月份拆分 2026 上下半年。"""
    if value is None or (isinstance(value, float) and pd.isna(value)):
        return None

    if hasattr(value, "year"):
        try:
            year = int(value.year)
            if year == 2026:
                return 20261 if int(getattr(value, "month", 12)) <= 6 else 20262
            if year in (2024, 2025):
                return year
        except (TypeError, ValueError):
            pass

    if isinstance(value, str):
        text = value.strip()
        if len(text) != 4 or not text.isdigit():
            parsed = pd.to_datetime(text, errors="coerce")
            if pd.notna(parsed):
                return normalize_period(parsed)
        value = text

    try:
        code = int(float(value))
    except (TypeError, ValueError):
        return None
    if code == 20261:
        return 20261
    if code in (2026, 20262):
        return 20262
    if code in (2024, 2025):
        return code
    return None


def confidence(sample_count, min_postings):
    if sample_count <= 0:
        return "无"
    if sample_count < min_postings:
        return "低"
    if sample_count < 20:
        return "中"
    return "高"


def stage_status(sample_count, min_postings):
    if sample_count <= 0:
        return "无数据"
    if sample_count < min_postings:
        return "样本不足"
    return "有效"


def fmt_rate(value):
    if value is None or pd.isna(value):
        return ""
    return round(float(value) * 100, 2)


def rate_change(current, previous):
    if previous in (None, 0) or pd.isna(previous):
        return None
    return (float(current) - float(previous)) / float(previous)


def top_text(profile, limit=10):
    items = sorted(profile.items(), key=lambda item: (-item[1], item[0]))[:limit]
    return "、".join(f"{name}({fmt_rate(rate)}%)" for name, rate in items)


def weighted_jaccard(left, right):
    keys = set(left) | set(right)
    if not keys:
        return None
    numerator = sum(min(left.get(key, 0), right.get(key, 0)) for key in keys)
    denominator = sum(max(left.get(key, 0), right.get(key, 0)) for key in keys)
    return round(numerator / denominator, 4) if denominator else None


def capability_metrics(profile, level_profile, category_profile, skill_threshold):
    """从岗位内部技能需求率计算能力要求强度，不使用年度招聘总量。"""
    if not profile:
        return {
            "score": None,
            "skill_intensity": None,
            "advanced_ratio": None,
            "effective_skill_count": 0,
            "skill_category_count": 0,
        }

    items = []
    for skill_name, rate in profile.items():
        demand_rate = max(0.0, min(1.0, float(rate)))
        level = level_profile.get(skill_name, 1.0)
        level = max(1.0, min(4.0, float(level or 1.0)))
        category = str(category_profile.get(skill_name, "未分类") or "未分类").strip()
        items.append((skill_name, demand_rate, level, category))

    total_rate = sum(item[1] for item in items)
    if total_rate <= 0:
        return {
            "score": None,
            "skill_intensity": None,
            "advanced_ratio": None,
            "effective_skill_count": 0,
            "skill_category_count": 0,
        }

    weighted_level = sum(item[1] * item[2] for item in items) / total_rate
    skill_intensity = (weighted_level - 1.0) / 3.0
    advanced_ratio = sum(item[1] for item in items if item[2] >= 3.0) / total_rate
    effective = [item for item in items if item[1] >= skill_threshold]
    categories = {item[3] for item in effective if item[3]}
    breadth_score = min(1.0, len(effective) / 10.0)
    category_score = min(1.0, len(categories) / 6.0)
    complexity = 0.7 * breadth_score + 0.3 * category_score
    score = 100.0 * (0.5 * skill_intensity + 0.3 * advanced_ratio + 0.2 * complexity)
    return {
        "score": round(score, 2),
        "skill_intensity": round(skill_intensity, 4),
        "advanced_ratio": round(advanced_ratio, 4),
        "effective_skill_count": len(effective),
        "skill_category_count": len(categories),
    }


def capability_level(score):
    if score is None:
        return "无能力数据"
    if score >= 70:
        return "高能力要求"
    if score >= 40:
        return "中能力要求"
    return "基础能力要求"


def capability_evolution_type(capability_change, name_similarity, skill_changed):
    if capability_change is not None:
        if capability_change >= 8:
            return "岗位能力要求上升"
        if capability_change <= -8:
            return "岗位能力要求下降"
    if skill_changed or (name_similarity is not None and name_similarity < 0.5):
        return "岗位结构调整"
    return "岗位能力要求稳定"


def normalize_raw_name(value):
    text = str(value or "").strip().lower()
    text = re.sub(r"[（(].*?[）)]", "", text)
    text = re.sub(r"\d+(?:[.]\d+)?\s*[k万千]?(?:\s*[-~至]\s*\d+(?:[.]\d+)?\s*[k万千]?)?", "", text)
    return re.sub(r"[^0-9a-z\u4e00-\u9fff]+", "", text)


def raw_name_similarity(left, right):
    """计算两个代表性原始岗位名称的可解释相似度。"""
    left = normalize_raw_name(left)
    right = normalize_raw_name(right)
    if not left or not right:
        return None
    if left == right:
        return 1.0
    left_grams = {left[i:i + 2] for i in range(max(1, len(left) - 1))}
    right_grams = {right[i:i + 2] for i in range(max(1, len(right) - 1))}
    union = left_grams | right_grams
    jaccard = len(left_grams & right_grams) / len(union) if union else 0.0
    sequence = SequenceMatcher(None, left, right).ratio()
    return round(0.6 * sequence + 0.4 * jaccard, 4)


def raw_name_relation(similarity):
    if similarity is None:
        return "无法比较"
    if similarity >= 0.75:
        return "名称基本一致"
    if similarity >= 0.5:
        return "名称高度相似"
    if similarity >= 0.3:
        return "名称部分相似"
    return "名称差异较大"


def skill_changes(left, right, threshold, change_threshold):
    keys = set(left) | set(right)
    added = []
    weakened = []
    upgraded = []
    for key in keys:
        before = left.get(key, 0)
        after = right.get(key, 0)
        delta = after - before
        if before < threshold <= after:
            added.append((key, after))
        if before >= threshold and after < threshold:
            weakened.append((key, before))
        if delta >= change_threshold and after >= threshold:
            upgraded.append((key, delta))
    added.sort(key=lambda item: (-item[1], item[0]))
    weakened.sort(key=lambda item: (-item[1], item[0]))
    upgraded.sort(key=lambda item: (-item[1], item[0]))
    return added, weakened, upgraded


def load_raw_names(raw_path):
    raw_path = Path(raw_path)
    if not raw_path.exists():
        raise FileNotFoundError(f"找不到岗位原始名称文件：{raw_path}")
    book = pd.ExcelFile(raw_path)
    sheet = "岗位结果_归一化"
    if sheet not in book.sheet_names:
        raise ValueError(f"岗位归一化文件缺少 Sheet：{sheet}")
    raw = pd.read_excel(book, sheet_name=sheet)
    job_col = pick_column(raw, ["normalized_positionName", "标准岗位名称"])
    name_col = pick_column(raw, ["positionName", "原始岗位名称"])
    date_col = pick_column(raw, ["create_at", "创建时间", "日期"])
    out = pd.DataFrame({
        "岗位": raw[job_col].fillna("").astype(str).str.strip(),
        "原始岗位名称": raw[name_col].fillna("").astype(str).str.strip(),
        "阶段编码": pd.to_datetime(raw[date_col], errors="coerce").map(normalize_period),
    })
    out = out[(out["岗位"] != "") & (out["原始岗位名称"] != "") & out["阶段编码"].notna()]
    return (
        out.groupby(["岗位", "阶段编码", "原始岗位名称"], as_index=False)
        .size()
        .rename(columns={"size": "出现次数"})
    )


def load_data(input_path, raw_path):
    input_path = Path(input_path)
    if not input_path.exists():
        raise FileNotFoundError(f"找不到输入文件：{input_path}")
    book = pd.ExcelFile(input_path)
    if JOB_SHEET not in book.sheet_names or SKILL_SHEET not in book.sheet_names:
        raise ValueError(f"输入文件必须包含 {JOB_SHEET} 和 {SKILL_SHEET}")

    job_raw = pd.read_excel(book, sheet_name=JOB_SHEET)
    skill_raw = pd.read_excel(book, sheet_name=SKILL_SHEET)
    level_col = pick_column(skill_raw, ["avg_level_score", "平均等级分", "平均要求强度"], required=False)
    category_col = pick_column(skill_raw, ["skill_category", "技能类别"], required=False)

    job = pd.DataFrame({
        "岗位": job_raw[pick_column(job_raw, ["normalized_positionName", "岗位"])].fillna("").astype(str).str.strip(),
        "阶段编码": job_raw[pick_column(job_raw, ["year", "年份"])].map(normalize_period),
        "招聘样本量": pd.to_numeric(job_raw[pick_column(job_raw, ["job_posting_count", "岗位招聘数", "招聘样本量"])], errors="coerce").fillna(0),
    })
    job = job[(job["岗位"] != "") & job["阶段编码"].notna()]
    job["招聘样本量"] = job["招聘样本量"].round().astype(int)
    job = job.groupby(["岗位", "阶段编码"], as_index=False)["招聘样本量"].sum()

    skill = pd.DataFrame({
        "岗位": skill_raw[pick_column(skill_raw, ["normalized_positionName", "岗位"])].fillna("").astype(str).str.strip(),
        "阶段编码": skill_raw[pick_column(skill_raw, ["year", "年份"])].map(normalize_period),
        "技能": skill_raw[pick_column(skill_raw, ["skill", "技能"])].fillna("").astype(str).str.strip(),
        "技能招聘数": pd.to_numeric(skill_raw[pick_column(skill_raw, ["skill_posting_count", "技能招聘数"])], errors="coerce").fillna(0),
        "平均等级分": pd.to_numeric(
            skill_raw[level_col] if level_col else pd.Series(1.0, index=skill_raw.index),
            errors="coerce",
        ).fillna(1.0),
        "技能类别": (
            skill_raw[category_col] if category_col else pd.Series("未分类", index=skill_raw.index)
        ).fillna("未分类").astype(str).str.strip(),
    })
    skill = skill[(skill["岗位"] != "") & (skill["技能"] != "") & skill["阶段编码"].notna()]
    skill["技能招聘数"] = skill["技能招聘数"].clip(lower=0)
    skill["平均等级分"] = skill["平均等级分"].clip(lower=1, upper=4)
    skill["等级加权分"] = skill["平均等级分"] * skill["技能招聘数"]
    skill = skill.groupby(["岗位", "阶段编码", "技能"], as_index=False).agg(
        技能招聘数=("技能招聘数", "sum"),
        等级加权分=("等级加权分", "sum"),
        技能类别=("技能类别", "first"),
    )
    skill["平均等级分"] = skill.apply(
        lambda row: row["等级加权分"] / row["技能招聘数"] if row["技能招聘数"] > 0 else 1.0,
        axis=1,
    )
    return job, skill, load_raw_names(raw_path)


def analyze(job, skill, raw_names, min_postings, new_threshold, change_threshold):
    jobs = sorted(set(job["岗位"]) | set(skill["岗位"]))
    job_counts = {(row["岗位"], int(row["阶段编码"])): int(row["招聘样本量"])
                  for _, row in job.iterrows()}
    skill_profiles = {}
    skill_levels = {}
    skill_categories = {}
    for (position, period), group in skill.groupby(["岗位", "阶段编码"]):
        total = job_counts.get((position, int(period)), 0)
        skill_profiles[(position, int(period))] = {
            row["技能"]: float(row["技能招聘数"]) / total
            for _, row in group.iterrows()
            if total > 0 and float(row["技能招聘数"]) > 0
        }
        skill_levels[(position, int(period))] = {
            row["技能"]: float(row["平均等级分"])
            for _, row in group.iterrows()
            if total > 0 and float(row["技能招聘数"]) > 0
        }
        skill_categories[(position, int(period))] = {
            row["技能"]: row["技能类别"]
            for _, row in group.iterrows()
            if total > 0 and float(row["技能招聘数"]) > 0
        }

    stage_rows = []
    transition_rows = []
    conclusion_rows = []
    for position in jobs:
        valid_history = []
        position_stages = []
        for label, code in STAGES:
            count = job_counts.get((position, code), 0)
            status = stage_status(count, min_postings)
            previous = valid_history[-1] if valid_history else None
            # 无数据/样本不足阶段只展示自身状态，不制造“由上一阶段变为 0”的岗位消失结论。
            comparison_previous = previous if status == "有效" else None
            change = rate_change(count, comparison_previous["count"]) if comparison_previous else None
            if status == "无数据":
                trend = "无数据"
            elif status == "样本不足":
                trend = "样本不足"
            elif comparison_previous is None:
                trend = "基准阶段"
            elif change is not None and comparison_previous["label"] != STAGES[STAGE_CODES.index(code) - 1][0]:
                trend = "需求恢复" if change >= -0.2 else "需求下降"
            elif change is None:
                trend = "无法比较"
            elif change >= 0.2:
                trend = "需求上升"
            elif change <= -0.2:
                trend = "需求下降"
            else:
                trend = "需求稳定"

            row = {
                "岗位": position,
                "阶段": label,
                "阶段编码": code,
                "招聘样本量": count,
                "是否有效": "是" if status == "有效" else "否",
                "置信度": confidence(count, min_postings),
                "岗位状态": trend,
                "比较基准阶段": comparison_previous["label"] if comparison_previous else "",
                "比较基准样本量": comparison_previous["count"] if comparison_previous else "",
                "样本变化量": count - comparison_previous["count"] if comparison_previous else "",
                "样本变化率(%)": fmt_rate(change),
                "核心技能Top10": top_text(skill_profiles.get((position, code), {})),
            }
            metrics = capability_metrics(
                skill_profiles.get((position, code), {}),
                skill_levels.get((position, code), {}),
                skill_categories.get((position, code), {}),
                new_threshold,
            )
            row.update({
                "技能要求强度": metrics["skill_intensity"],
                "高级技能占比(%)": fmt_rate(metrics["advanced_ratio"]),
                "有效技能数": metrics["effective_skill_count"],
                "技能类别数": metrics["skill_category_count"],
                "岗位能力要求强度": metrics["score"],
                "岗位能力等级": capability_level(metrics["score"]),
            })
            raw_profile = raw_names[
                raw_names["岗位"].eq(position)
                & raw_names["阶段编码"].eq(code)
            ]
            if raw_profile.empty:
                row["代表原始岗位名称"] = ""
                row["原始岗位名称数"] = 0
            else:
                raw_profile = raw_profile.sort_values(
                    ["出现次数", "原始岗位名称"],
                    ascending=[False, True]
                )
                row["代表原始岗位名称"] = raw_profile.iloc[0]["原始岗位名称"]
                row["原始岗位名称数"] = int(raw_profile["原始岗位名称"].nunique())
            stage_rows.append(row)
            position_stages.append(row)
            if status == "有效":
                valid_history.append({"label": label, "code": code, "count": count, "status": status})

        for before, after in zip(valid_history, valid_history[1:]):
            left = skill_profiles.get((position, before["code"]), {})
            right = skill_profiles.get((position, after["code"]), {})
            before_metrics = capability_metrics(
                left,
                skill_levels.get((position, before["code"]), {}),
                skill_categories.get((position, before["code"]), {}),
                new_threshold,
            )
            after_metrics = capability_metrics(
                right,
                skill_levels.get((position, after["code"]), {}),
                skill_categories.get((position, after["code"]), {}),
                new_threshold,
            )
            change = rate_change(after["count"], before["count"])
            added, weakened, upgraded = skill_changes(left, right, new_threshold, change_threshold)
            before_raw = raw_names[
                raw_names["岗位"].eq(position)
                & raw_names["阶段编码"].eq(before["code"])
            ]
            after_raw = raw_names[
                raw_names["岗位"].eq(position)
                & raw_names["阶段编码"].eq(after["code"])
            ]
            before_name = (
                before_raw.sort_values(
                    ["出现次数", "原始岗位名称"],
                    ascending=[False, True]
                ).iloc[0]["原始岗位名称"]
                if not before_raw.empty else ""
            )
            after_name = (
                after_raw.sort_values(
                    ["出现次数", "原始岗位名称"],
                    ascending=[False, True]
                ).iloc[0]["原始岗位名称"]
                if not after_raw.empty else ""
            )
            name_similarity = raw_name_similarity(before_name, after_name)
            if change >= 0.2:
                demand_type = "需求上升"
            elif change <= -0.2:
                demand_type = "需求下降"
            elif before["code"] != STAGE_CODES[STAGE_CODES.index(after["code"]) - 1]:
                demand_type = "需求恢复"
            else:
                demand_type = "需求稳定"
            structure_type = "能力结构升级" if added or upgraded else ("能力结构收缩" if weakened else "能力结构稳定")
            capability_change = (
                round(after_metrics["score"] - before_metrics["score"], 2)
                if after_metrics["score"] is not None and before_metrics["score"] is not None else None
            )
            skill_similarity = weighted_jaccard(left, right)
            job_type = capability_evolution_type(
                capability_change,
                name_similarity,
                bool(added or weakened or upgraded),
            )
            evidence = [
                f"岗位名称{raw_name_relation(name_similarity)}" if name_similarity is not None else "岗位名称无法比较",
                f"技能结构{structure_type}",
                f"技能结构相似度{skill_similarity}" if skill_similarity is not None else "技能结构无法比较",
            ]
            if capability_change is not None:
                evidence.append(f"岗位能力要求强度{'提升' if capability_change > 0 else '下降' if capability_change < 0 else '基本稳定'}{abs(capability_change):.2f}分")
            transition_rows.append({
                "岗位": position,
                "起始阶段": before["label"],
                "结束阶段": after["label"],
                "起始样本量": before["count"],
                "结束样本量": after["count"],
                "岗位演变类型": job_type,
                "需求演变类型": demand_type,
                "能力结构类型": structure_type,
                "置信度": confidence(min(before["count"], after["count"]), min_postings),
                "招聘变化量": after["count"] - before["count"],
                "招聘变化率(%)": fmt_rate(change),
                "技能结构相似度": skill_similarity,
                "起始岗位能力要求强度": before_metrics["score"],
                "结束岗位能力要求强度": after_metrics["score"],
                "岗位能力要求强度变化": capability_change,
                "新增技能Top10": "、".join(item[0] for item in added[:10]),
                "增强技能Top10": "、".join(item[0] for item in upgraded[:10]),
                "减弱技能Top10": "、".join(item[0] for item in weakened[:10]),
                "起始代表原始岗位名称": before_name,
                "结束代表原始岗位名称": after_name,
                "岗位名称相似度": name_similarity,
                "岗位名称演变": raw_name_relation(name_similarity),
                "岗位演化证据": "；".join(evidence) + f"；岗位演变判定为{job_type}",
                "间隔说明": "跨越无数据/样本不足阶段" if STAGE_CODES.index(after["code"]) - STAGE_CODES.index(before["code"]) > 1 else "相邻有效阶段",
                "演变说明": f"岗位能力要求强度由{before_metrics['score'] if before_metrics['score'] is not None else '无法计算'}变为{after_metrics['score'] if after_metrics['score'] is not None else '无法计算'}；{';'.join(evidence)}。",
            })

        latest = valid_history[-1] if valid_history else None
        last_transition = next((row for row in reversed(transition_rows) if row["岗位"] == position), None)
        if not latest:
            conclusion = "当前没有达到最小样本量的岗位阶段，暂不判断岗位演变。"
            evolution_type = "无法判断"
            latest_status = "无有效阶段"
        elif not last_transition:
            conclusion = f"{latest['label']}为首个有效阶段，作为岗位演变基准。"
            evolution_type = "基准阶段"
            latest_status = "基准阶段"
        else:
            evolution_type = last_transition["岗位演变类型"]
            latest_status = evolution_type
            conclusion = (
                f"最近有效阶段为{latest['label']}，岗位{evolution_type}；"
                f"招聘量辅助趋势为{last_transition['需求演变类型']}；"
                f"技能结构{last_transition['能力结构类型']}，"
                f"相似度为{last_transition['技能结构相似度'] if last_transition['技能结构相似度'] is not None else '无法计算'}。"
            )
        insufficient = [row["阶段"] for row in position_stages if row["岗位状态"] in ("无数据", "样本不足")]
        conclusion_rows.append({
            "岗位": position,
            "岗位演变类型": evolution_type,
            "最近有效阶段": latest["label"] if latest else "",
            "最近阶段状态": latest_status,
            "有效阶段数": len(valid_history),
            "无效阶段": "、".join(insufficient),
            "岗位演变结论": conclusion,
            "最近代表原始岗位名称": next(
                (
                    row["代表原始岗位名称"]
                    for row in reversed(position_stages)
                    if row["岗位状态"] not in ("无数据", "样本不足")
                    and row["代表原始岗位名称"]
                ),
                ""
            ),
        })

    return pd.DataFrame(stage_rows), pd.DataFrame(transition_rows), pd.DataFrame(conclusion_rows)


def save_output(output_path, stages, transitions, conclusions, job, skill, min_postings):
    quality = pd.DataFrame([
        {"指标": "岗位阶段记录数", "值": len(stages)},
        {"指标": "有效岗位阶段数", "值": int((stages["是否有效"] == "是").sum()) if not stages.empty else 0},
        {"指标": "岗位有效转移数", "值": len(transitions)},
        {"指标": "样本不足阶段数", "值": int((stages["岗位状态"] == "样本不足").sum()) if not stages.empty else 0},
        {"指标": "无数据阶段数", "值": int((stages["岗位状态"] == "无数据").sum()) if not stages.empty else 0},
        {"指标": "最小有效样本量", "值": min_postings},
        {"指标": "算法说明", "值": "岗位高度使用岗位能力要求强度；岗位演化结合原始岗位名称映射、名称相似度和技能结构变化判断；招聘样本量仅作为辅助说明。"},
    ])
    parameters = pd.DataFrame([
        {"参数": "min_postings", "值": min_postings, "说明": "达到该样本量才允许输出强趋势；小样本保留但标记样本不足"},
        {"参数": "trend_threshold", "值": 0.2, "说明": "招聘样本相对变化达到20%判定为上升/下降，仅作为辅助趋势"},
        {"参数": "new_skill_threshold", "值": 0.05, "说明": "技能需求率达到5%才计为有效新增/减弱"},
        {"参数": "skill_change_threshold", "值": 0.05, "说明": "技能需求率变化达到5个百分点计为增强"},
        {"参数": "capability_score", "值": "50%技能要求强度 + 30%高级技能占比 + 20%技能复杂度", "说明": "按岗位阶段内部技能需求率计算，不使用年度招聘总量"},
        {"参数": "skill_similarity", "值": "weighted Jaccard", "说明": "按技能需求率计算两阶段能力结构相似度"},
    ])
    output_path = Path(output_path)
    output_path.parent.mkdir(parents=True, exist_ok=True)
    with pd.ExcelWriter(output_path, engine="openpyxl") as writer:
        stages.to_excel(writer, sheet_name="岗位阶段统计", index=False)
        transitions.to_excel(writer, sheet_name="岗位阶段演变", index=False)
        conclusions.to_excel(writer, sheet_name="岗位演变结论", index=False)
        parameters.to_excel(writer, sheet_name="参数说明", index=False)
        quality.to_excel(writer, sheet_name="数据质量检查", index=False)
    return output_path


def main():
    parser = argparse.ArgumentParser(description="基于招聘规模和技能结构的岗位演变分析")
    parser.add_argument("--input", default=str(DEFAULT_INPUT))
    parser.add_argument("--raw-jobs", default=str(DEFAULT_RAW_JOBS))
    parser.add_argument("--output", default=str(DEFAULT_OUTPUT))
    parser.add_argument("--min-postings", type=int, default=5)
    parser.add_argument("--new-threshold", type=float, default=0.05)
    parser.add_argument("--change-threshold", type=float, default=0.05)
    args = parser.parse_args()

    job, skill, raw_names = load_data(args.input, args.raw_jobs)
    stages, transitions, conclusions = analyze(
        job, skill, raw_names, args.min_postings, args.new_threshold, args.change_threshold
    )
    output = save_output(
        args.output, stages, transitions, conclusions,
        job, skill, args.min_postings
    )
    print(f"岗位阶段统计：{len(stages):,} 条")
    print(f"岗位有效演变：{len(transitions):,} 条")
    print(f"岗位演变结论：{len(conclusions):,} 条")
    print(f"结果文件：{output}")


if __name__ == "__main__":
    main()
