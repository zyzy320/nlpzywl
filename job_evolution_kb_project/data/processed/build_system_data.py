# -*- coding: utf-8 -*-

"""
build_system_data_v3.py
=======================

用途
----
把岗位技能演变系统需要的多个 Excel 结果整理成一个统一的系统数据文件。

输入
----
1. job_skill_evolution_result.xlsx
2. job_skill_yearly_result.xlsx
3. 岗位归一化结果.xlsx

输出
----
岗位技能演化系统数据.xlsx

输出 Sheet
----------
1. 系统技能演变明细
2. 岗位演变摘要
3. 岗位年度概览
4. 岗位类别演变
5. 岗位搜索映射
6. 单年度技能明细
7. 单年度类别明细
8. 系统字典
9. 数据质量检查

V3 重点修复
-----------
1. 删除 original_summary 无效读取
2. 修复图谱重要度 NaN
3. 样本量一致性检查 + max()
4. 技能演变明细去重
5. ExcelFile 复用，避免重复打开
6. 数值显示函数安全转换
7. 岗位类别演变标准化
8. 所有 Sheet 固定创建
9. Top 技能函数移出循环
10. 招聘样本量 round 后转整数
11. 缺失年份记录直接过滤
12. cleaned_positionName 使用候选字段匹配
13. 删除 require_sheet 死代码
14. 负数 level_score 标记为“异常”
"""

import argparse
import sys
from pathlib import Path

import numpy as np
import pandas as pd


ALGORITHM_ROOT = Path(__file__).resolve().parents[2]
if str(ALGORITHM_ROOT) not in sys.path:
    sys.path.insert(0, str(ALGORITHM_ROOT))
from job_skill_yearly.analyze_job_evolution import (  # noqa: E402
    normalize_period,
    raw_name_relation,
    raw_name_similarity,
)


# ============================================================
# 1. 默认路径
# ============================================================

SCRIPT_DIR = Path(__file__).resolve().parent

DEFAULT_EVOLUTION_FILE = SCRIPT_DIR / "job_skill_evolution_result.xlsx"
DEFAULT_JOB_EVOLUTION_FILE = SCRIPT_DIR / "job_evolution_result.xlsx"
DEFAULT_YEARLY_FILE = SCRIPT_DIR / "job_skill_yearly_result.xlsx"
DEFAULT_JOB_FILE = SCRIPT_DIR / "岗位归一化结果.xlsx"
DEFAULT_OUTPUT_FILE = SCRIPT_DIR / "岗位技能演化系统数据.xlsx"


# ============================================================
# 2. Sheet 名
# ============================================================

EVOLUTION_DETAIL_SHEET = "技能演变明细"
EVOLUTION_CATEGORY_SHEET = "岗位类别演变"

YEARLY_JOB_SHEET = "岗位年度统计"
YEARLY_SKILL_SHEET = "岗位技能年度统计"
YEARLY_CATEGORY_SHEET = "岗位类别年度统计"

JOB_NORMALIZED_SHEET = "岗位结果_归一化"


# ============================================================
# 3. 基础工具函数
# ============================================================

def require_file(path):
    path = Path(path)
    if not path.exists():
        raise FileNotFoundError(f"找不到文件：{path}")
    return path


def pick_column(df, candidates, required=True):
    for col in candidates:
        if col in df.columns:
            return col

    if required:
        raise ValueError(
            f"找不到字段之一：{candidates}\n"
            f"当前字段：{list(df.columns)}"
        )

    return None


def safe_numeric(series):
    return pd.to_numeric(series, errors="coerce")


def clean_text(series):
    return (
        series
        .fillna("")
        .astype(str)
        .str.strip()
    )


def period_label(value):
    """将内部时间段编码转换为可读的演变区间标签。"""
    try:
        code = int(value)
    except (TypeError, ValueError):
        return str(value)
    if code == 20261:
        return "2026上半年"
    if code == 20262:
        return "2026下半年"
    return str(code)


def safe_float(value):
    if pd.isna(value):
        return np.nan

    try:
        value = float(value)
    except (TypeError, ValueError):
        return np.nan

    if not np.isfinite(value):
        return np.nan

    return value


# ============================================================
# 4. 显示映射
# ============================================================

def level_score_to_text(value):
    """
    映射 avg_level_score 到前端显示文字。

    负数表示上游异常，不能静默当作“无”。
    """

    value = safe_float(value)

    if pd.isna(value):
        return "无"

    if value < 0:
        return "异常"

    if value == 0:
        return "无"

    if value < 2.5:
        return "了解"

    if value < 3.25:
        return "熟悉"

    if value < 3.75:
        return "掌握"

    if value < 4.5:
        return "熟练"

    return "精通"


def evolution_to_visual_group(label):
    label = str(label).strip()

    if label in {
        "稳定",
        "稳定核心",
        "稳定核心-要求增强",
        "稳定核心-要求减弱",
        "稳定-要求增强",
        "稳定-要求减弱",
    }:
        return "保留/稳定"

    if label in {
        "增强",
        "快速增强",
    }:
        return "能力提升/增强"

    if label in {
        "新增技能",
        "新增",
    }:
        return "新增"

    if label in {
        "减弱",
        "快速减弱",
        "消失技能",
        "消失",
    }:
        return "弱化/淘汰"

    return "其他"


def visual_color_key(group):
    return {
        "保留/稳定": "green",
        "能力提升/增强": "blue",
        "新增": "red",
        "弱化/淘汰": "gray",
        "其他": "gray",
    }.get(group, "gray")


def build_change_label(value):
    value = safe_float(value)
    if pd.isna(value):
        return ""
    return f"{value:+.2f}pp"


def build_level_change_label(value):
    value = safe_float(value)
    if pd.isna(value):
        return ""
    return f"{value:+.2f}"


# ============================================================
# 5. 技能演变明细标准化
# ============================================================

def load_evolution_data(path):
    path = require_file(path)
    xls = pd.ExcelFile(path)

    if EVOLUTION_DETAIL_SHEET not in xls.sheet_names:
        raise ValueError(
            f"文件 {path.name} 缺少 Sheet：{EVOLUTION_DETAIL_SHEET}\n"
            f"当前 Sheet：{xls.sheet_names}"
        )

    detail = pd.read_excel(
        xls,
        sheet_name=EVOLUTION_DETAIL_SHEET
    )

    job_col = pick_column(
        detail,
        ["normalized_positionName", "岗位", "positionName"]
    )

    from_year_col = pick_column(
        detail,
        ["from_year", "起始年份"]
    )

    to_year_col = pick_column(
        detail,
        ["to_year", "结束年份"]
    )

    skill_col = pick_column(
        detail,
        ["skill", "技能"]
    )

    category_col = pick_column(
        detail,
        ["skill_category", "技能类别"],
        required=False
    )

    evolution_col = pick_column(
        detail,
        [
            "overall_evolution",
            "evolution_type",
            "demand_evolution",
            "演变类型",
        ]
    )

    from_pct_col = pick_column(
        detail,
        ["from_demand_pct", "起始需求率(%)"]
    )

    to_pct_col = pick_column(
        detail,
        ["to_demand_pct", "结束需求率(%)"]
    )

    change_pp_col = pick_column(
        detail,
        ["demand_pct_point_change", "需求变化(pp)"]
    )

    from_level_col = pick_column(
        detail,
        ["from_avg_level_score", "起始要求强度"],
        required=False
    )

    to_level_col = pick_column(
        detail,
        ["to_avg_level_score", "结束要求强度"],
        required=False
    )

    level_change_col = pick_column(
        detail,
        ["level_score_change", "要求强度变化"],
        required=False
    )

    from_sample_col = pick_column(
        detail,
        ["from_job_posting_count", "起始年岗位样本量"],
        required=False
    )

    to_sample_col = pick_column(
        detail,
        ["to_job_posting_count", "结束年岗位样本量"],
        required=False
    )

    confidence_col = pick_column(
        detail,
        ["evolution_confidence", "演变置信度", "sample_confidence"],
        required=False
    )

    scope_col = pick_column(
        detail,
        ["evolution_scope", "演变范围"],
        required=False
    )

    out = pd.DataFrame()

    out["岗位"] = clean_text(detail[job_col])

    out["起始年份"] = safe_numeric(
        detail[from_year_col]
    ).astype("Int64")

    out["结束年份"] = safe_numeric(
        detail[to_year_col]
    ).astype("Int64")

    # --------------------------------------------------------
    # 缺失年份过滤
    # --------------------------------------------------------

    valid_year_mask = (
        out["起始年份"].notna()
        &
        out["结束年份"].notna()
    )

    invalid_year_count = int(
        (~valid_year_mask).sum()
    )

    if invalid_year_count > 0:
        print(
            f"警告：技能演变明细中有 "
            f"{invalid_year_count:,} 条年份缺失记录，已过滤。"
        )

    out = out[valid_year_mask].reset_index(drop=True)
    detail = detail[valid_year_mask].reset_index(drop=True)

    out["演变区间"] = [
        f"{period_label(start)}→{period_label(end)}"
        for start, end in zip(out["起始年份"], out["结束年份"])
    ]

    out["技能"] = clean_text(detail[skill_col])

    if category_col:
        out["技能类别"] = clean_text(detail[category_col])
    else:
        out["技能类别"] = ""

    out["起始需求率(%)"] = safe_numeric(detail[from_pct_col])
    out["结束需求率(%)"] = safe_numeric(detail[to_pct_col])
    out["需求变化(pp)"] = safe_numeric(detail[change_pp_col])

    if from_level_col:
        out["起始要求强度"] = safe_numeric(detail[from_level_col])
    else:
        out["起始要求强度"] = np.nan

    if to_level_col:
        out["结束要求强度"] = safe_numeric(detail[to_level_col])
    else:
        out["结束要求强度"] = np.nan

    if level_change_col:
        out["要求强度变化"] = safe_numeric(detail[level_change_col])
    else:
        out["要求强度变化"] = (
            out["结束要求强度"]
            - out["起始要求强度"]
        )

    if from_sample_col:
        out["起始年岗位样本量"] = (
            safe_numeric(detail[from_sample_col])
            .round()
            .astype("Int64")
        )
    else:
        out["起始年岗位样本量"] = pd.Series(
            pd.array([pd.NA] * len(out), dtype="Int64")
        )

    if to_sample_col:
        out["结束年岗位样本量"] = (
            safe_numeric(detail[to_sample_col])
            .round()
            .astype("Int64")
        )
    else:
        out["结束年岗位样本量"] = pd.Series(
            pd.array([pd.NA] * len(out), dtype="Int64")
        )

    if confidence_col:
        out["演变置信度"] = clean_text(
            detail[confidence_col]
        )
        out["演变置信度"] = out["演变置信度"].replace(
            {
                "高可信": "高",
                "中高可信": "中",
                "可用": "低",
                "不足": "不足",
            }
        )
    else:
        min_samples = pd.concat(
            [
                out["起始年岗位样本量"].astype(float),
                out["结束年岗位样本量"].astype(float),
            ],
            axis=1,
        ).min(axis=1)
        out["演变置信度"] = np.select(
            [min_samples >= 20, min_samples >= 10, min_samples >= 5],
            ["高", "中", "低"],
            default="不足",
        )

    if scope_col:
        out["演变范围"] = clean_text(
            detail[scope_col]
        )
    else:
        out["演变范围"] = np.where(
            out["演变置信度"].isin(["中", "高", "高可信", "中高可信"]),
            "正式",
            "参考",
        )

    out["演变类型"] = clean_text(detail[evolution_col])

    if "demand_evolution" in detail.columns:
        out["需求演变类型"] = clean_text(
            detail["demand_evolution"]
        )
    else:
        out["需求演变类型"] = out["演变类型"]

    if "level_evolution" in detail.columns:
        out["要求强度演变类型"] = clean_text(
            detail["level_evolution"]
        )
    else:
        out["要求强度演变类型"] = ""

    # --------------------------------------------------------
    # 负数要求强度检查
    # --------------------------------------------------------

    negative_level_mask = (
        out["起始要求强度"].lt(0).fillna(False)
        |
        out["结束要求强度"].lt(0).fillna(False)
    )

    negative_level_count = int(
        negative_level_mask.sum()
    )

    if negative_level_count > 0:
        print(
            f"警告：发现 {negative_level_count:,} 条负数要求强度，"
            f"前端要求程度将显示为“异常”。"
        )

    # --------------------------------------------------------
    # 前端字段
    # --------------------------------------------------------

    out["起始要求程度"] = (
        out["起始要求强度"]
        .apply(level_score_to_text)
    )

    out["结束要求程度"] = (
        out["结束要求强度"]
        .apply(level_score_to_text)
    )

    out["需求变化显示"] = (
        out["需求变化(pp)"]
        .apply(build_change_label)
    )

    out["强度变化显示"] = (
        out["要求强度变化"]
        .apply(build_level_change_label)
    )

    out["视觉分组"] = (
        out["演变类型"]
        .apply(evolution_to_visual_group)
    )

    out["颜色Key"] = (
        out["视觉分组"]
        .apply(visual_color_key)
    )

    # --------------------------------------------------------
    # 去重
    # --------------------------------------------------------

    dedup_keys = [
        "岗位",
        "起始年份",
        "结束年份",
        "技能",
        "技能类别",
    ]

    duplicate_mask = out.duplicated(
        subset=dedup_keys,
        keep=False
    )

    duplicate_involved_count = int(
        duplicate_mask.sum()
    )

    before = len(out)

    out = (
        out
        .drop_duplicates(
            subset=dedup_keys,
            keep="first"
        )
        .reset_index(drop=True)
    )

    removed = before - len(out)

    if duplicate_involved_count > 0:
        print(
            f"警告：发现 {duplicate_involved_count:,} 条涉及重复键的技能演变记录，"
            f"实际删除 {removed:,} 条。"
        )

    # --------------------------------------------------------
    # 图谱重要度
    # --------------------------------------------------------

    base_rate = (
        out[
            ["起始需求率(%)", "结束需求率(%)"]
        ]
        .max(axis=1)
        .fillna(0)
    )

    change_abs = (
        out["需求变化(pp)"]
        .abs()
        .fillna(0)
    )

    out["图谱重要度"] = (
        base_rate
        + change_abs * 0.5
    )

    out["图谱排名"] = (
        out
        .groupby(
            ["岗位", "起始年份", "结束年份"]
        )["图谱重要度"]
        .rank(
            method="first",
            ascending=False
        )
        .astype("Int64")
    )

    out["默认图谱显示"] = (
        out["图谱排名"] <= 10
    )

    out = (
        out
        .sort_values(
            [
                "岗位",
                "起始年份",
                "结束年份",
                "图谱排名",
            ]
        )
        .reset_index(drop=True)
    )

    category = load_category_evolution(
        xls
    )

    quality = {
        "技能演变原始记录数": len(detail) + invalid_year_count,
        "技能演变有效记录数": len(out),
        "技能演变缺失年份记录数": invalid_year_count,
        "技能演变重复删除数": removed,
        "负数要求强度记录数": negative_level_count,
    }

    return out, category, quality


# ============================================================
# 6. 岗位类别演变标准化
# ============================================================

def load_category_evolution(xls):
    columns = [
        "岗位",
        "起始年份",
        "结束年份",
        "演变区间",
        "技能类别",
        "起始类别需求率(%)",
        "结束类别需求率(%)",
        "类别需求变化(pp)",
        "类别演变类型",
        "视觉分组",
        "颜色Key",
    ]

    if EVOLUTION_CATEGORY_SHEET not in xls.sheet_names:
        return pd.DataFrame(columns=columns)

    raw = pd.read_excel(
        xls,
        sheet_name=EVOLUTION_CATEGORY_SHEET
    )

    if raw.empty:
        return pd.DataFrame(columns=columns)

    job_col = pick_column(
        raw,
        ["normalized_positionName", "岗位"]
    )

    from_year_col = pick_column(
        raw,
        ["from_year", "起始年份"]
    )

    to_year_col = pick_column(
        raw,
        ["to_year", "结束年份"]
    )

    cat_col = pick_column(
        raw,
        ["skill_category", "技能类别"]
    )

    from_rate_col = pick_column(
        raw,
        [
            "from_category_demand_pct",
            "from_category_demand_rate",
            "起始类别需求率(%)",
        ],
        required=False
    )

    to_rate_col = pick_column(
        raw,
        [
            "to_category_demand_pct",
            "to_category_demand_rate",
            "结束类别需求率(%)",
        ],
        required=False
    )

    change_col = pick_column(
        raw,
        [
            "category_pct_point_change",
            "category_demand_change",
            "类别需求变化(pp)",
        ],
        required=False
    )

    type_col = pick_column(
        raw,
        [
            "category_evolution",
            "类别演变类型",
            "演变类型",
        ],
        required=False
    )

    out = pd.DataFrame()

    out["岗位"] = clean_text(raw[job_col])

    out["起始年份"] = safe_numeric(
        raw[from_year_col]
    ).astype("Int64")

    out["结束年份"] = safe_numeric(
        raw[to_year_col]
    ).astype("Int64")

    valid = (
        out["起始年份"].notna()
        &
        out["结束年份"].notna()
    )

    out = out[valid].reset_index(drop=True)
    raw = raw[valid].reset_index(drop=True)

    out["演变区间"] = [
        f"{period_label(start)}→{period_label(end)}"
        for start, end in zip(out["起始年份"], out["结束年份"])
    ]

    out["技能类别"] = clean_text(raw[cat_col])

    def rate_to_pct(source_col):
        if not source_col:
            return pd.Series(
                np.nan,
                index=raw.index
            )

        values = safe_numeric(raw[source_col])

        if "pct" not in source_col.lower():
            finite = values.dropna()
            if not finite.empty and finite.abs().max() <= 1.000001:
                values = values * 100

        return values

    out["起始类别需求率(%)"] = rate_to_pct(
        from_rate_col
    )

    out["结束类别需求率(%)"] = rate_to_pct(
        to_rate_col
    )

    if change_col:
        change_values = safe_numeric(
            raw[change_col]
        )

        if (
            "pct_point" not in change_col.lower()
            and
            "pp" not in change_col.lower()
        ):
            finite = change_values.dropna()
            if (
                not finite.empty
                and finite.abs().max() <= 1.000001
            ):
                change_values = change_values * 100

        out["类别需求变化(pp)"] = change_values

    else:
        out["类别需求变化(pp)"] = (
            out["结束类别需求率(%)"]
            - out["起始类别需求率(%)"]
        )

    if type_col:
        out["类别演变类型"] = clean_text(
            raw[type_col]
        )
    else:
        out["类别演变类型"] = ""

    out["视觉分组"] = (
        out["类别演变类型"]
        .apply(evolution_to_visual_group)
    )

    out["颜色Key"] = (
        out["视觉分组"]
        .apply(visual_color_key)
    )

    out = (
        out
        .drop_duplicates(
            subset=[
                "岗位",
                "起始年份",
                "结束年份",
                "技能类别",
            ]
        )
        .reset_index(drop=True)
    )

    return out[columns]


# ============================================================
# 7. 年度数据
# ============================================================

def load_yearly_data(path):
    path = require_file(path)
    xls = pd.ExcelFile(path)

    if YEARLY_JOB_SHEET not in xls.sheet_names:
        raise ValueError(
            f"文件 {path.name} 缺少 Sheet：{YEARLY_JOB_SHEET}\n"
            f"当前 Sheet：{xls.sheet_names}"
        )

    raw = pd.read_excel(
        xls,
        sheet_name=YEARLY_JOB_SHEET
    )

    job_col = pick_column(
        raw,
        ["normalized_positionName", "岗位"]
    )

    year_col = pick_column(
        raw,
        ["year", "年份"]
    )

    count_col = pick_column(
        raw,
        [
            "job_posting_count",
            "岗位招聘数",
            "招聘样本量",
        ]
    )

    out = pd.DataFrame()

    out["岗位"] = clean_text(raw[job_col])

    out["年份"] = safe_numeric(
        raw[year_col]
    ).astype("Int64")

    sample = safe_numeric(
        raw[count_col]
    )

    non_integer_mask = (
        sample.notna()
        &
        (
            (
                sample - sample.round()
            )
            .abs()
            > 1e-9
        )
    )

    non_integer_count = int(
        non_integer_mask.sum()
    )

    if non_integer_count > 0:
        print(
            f"警告：岗位年度统计中发现 "
            f"{non_integer_count:,} 条非整数样本量，已四舍五入。"
        )

    out["招聘样本量"] = (
        sample
        .fillna(0)
        .round()
        .astype(int)
    )

    out = (
        out
        .dropna(
            subset=["年份"]
        )
        .sort_values(
            ["岗位", "年份"]
        )
        .reset_index(drop=True)
    )

    # --------------------------------------------------------
    # 单年度技能明细
    # --------------------------------------------------------

    if YEARLY_SKILL_SHEET in xls.sheet_names:
        skill_year = pd.read_excel(
            xls,
            sheet_name=YEARLY_SKILL_SHEET
        )
    else:
        skill_year = pd.DataFrame(
            columns=[
                "normalized_positionName",
                "year",
                "skill",
                "skill_category",
                "skill_posting_count",
                "job_posting_count",
                "skill_demand_rate",
                "skill_demand_pct",
                "avg_level_score",
            ]
        )

    # --------------------------------------------------------
    # 单年度类别明细
    # --------------------------------------------------------

    if YEARLY_CATEGORY_SHEET in xls.sheet_names:
        category_year = pd.read_excel(
            xls,
            sheet_name=YEARLY_CATEGORY_SHEET
        )
    else:
        category_year = pd.DataFrame(
            columns=[
                "normalized_positionName",
                "year",
                "skill_category",
                "category_posting_count",
                "job_posting_count",
                "category_demand_rate",
                "category_demand_pct",
            ]
        )

    quality = {
        "岗位年度记录数": len(out),
        "岗位年度非整数样本量记录数": non_integer_count,
    }

    return out, skill_year, category_year, quality


# ============================================================
# 8. 岗位搜索映射
# ============================================================

def load_job_mapping(path):
    path = require_file(path)
    xls = pd.ExcelFile(path)

    if JOB_NORMALIZED_SHEET not in xls.sheet_names:
        raise ValueError(
            f"文件 {path.name} 缺少 Sheet：{JOB_NORMALIZED_SHEET}\n"
            f"当前 Sheet：{xls.sheet_names}"
        )

    df = pd.read_excel(
        xls,
        sheet_name=JOB_NORMALIZED_SHEET
    )

    raw_col = pick_column(
        df,
        ["positionName", "原始岗位"]
    )

    normalized_col = pick_column(
        df,
        [
            "normalized_positionName",
            "标准岗位",
        ]
    )

    cleaned_col = pick_column(
        df,
        [
            "cleaned_positionName",
            "clean_positionName",
            "cleaned_job_name",
            "清洗岗位名称",
        ],
        required=False
    )

    cols = [
        raw_col,
        normalized_col,
    ]

    if cleaned_col:
        cols.append(cleaned_col)

    out = df[cols].copy()

    rename = {
        raw_col: "原始岗位名称",
        normalized_col: "标准岗位名称",
    }

    if cleaned_col:
        rename[cleaned_col] = "清洗岗位名称"

    out = out.rename(
        columns=rename
    )

    out["原始岗位名称"] = clean_text(
        out["原始岗位名称"]
    )

    out["标准岗位名称"] = clean_text(
        out["标准岗位名称"]
    )

    if "清洗岗位名称" not in out.columns:
        out["清洗岗位名称"] = ""

    out["清洗岗位名称"] = clean_text(
        out["清洗岗位名称"]
    )

    out = (
        out
        .drop_duplicates(
            subset=[
                "原始岗位名称",
                "标准岗位名称",
            ]
        )
        .reset_index(drop=True)
    )

    return out


def load_raw_name_evolution(path, job_year, min_postings=5):
    """从归一化明细生成每个阶段的代表原始岗位名称和名称演变关系。"""
    path = require_file(path)
    book = pd.ExcelFile(path)
    raw = pd.read_excel(book, sheet_name=JOB_NORMALIZED_SHEET)
    job_col = pick_column(raw, ["normalized_positionName", "标准岗位名称"])
    name_col = pick_column(raw, ["positionName", "原始岗位名称"])
    date_col = pick_column(raw, ["create_at", "创建时间", "日期"])
    names = pd.DataFrame({
        "岗位": clean_text(raw[job_col]),
        "年份": pd.to_datetime(raw[date_col], errors="coerce").map(normalize_period),
        "原始岗位名称": clean_text(raw[name_col]),
    })
    names = names[(names["岗位"] != "") & (names["原始岗位名称"] != "") & names["年份"].notna()]
    grouped = (
        names.groupby(["岗位", "年份", "原始岗位名称"], as_index=False)
        .size()
        .rename(columns={"size": "出现次数"})
    )
    stage_rows = []
    profiles = {}
    for (position, year), group in grouped.groupby(["岗位", "年份"]):
        group = group.sort_values(["出现次数", "原始岗位名称"], ascending=[False, True])
        profiles[(position, int(year))] = group
        stage_rows.append({
            "岗位": position,
            "年份": int(year),
            "代表原始岗位名称": group.iloc[0]["原始岗位名称"],
            "原始岗位名称数": int(group["原始岗位名称"].nunique()),
        })
    stage = pd.DataFrame(stage_rows)

    counts = {
        (row["岗位"], int(normalize_period(row["年份"]))): int(row["招聘样本量"])
        for _, row in job_year.iterrows()
        if normalize_period(row["年份"]) is not None
    }
    transition_rows = []
    for position in sorted({key[0] for key in counts} | {key[0] for key in profiles}):
        valid = [
            (year, counts.get((position, year), 0))
            for year in (2024, 2025, 20261, 20262)
            if counts.get((position, year), 0) >= min_postings
        ]
        for (from_year, _), (to_year, _) in zip(valid, valid[1:]):
            from_group = profiles.get((position, from_year), pd.DataFrame())
            to_group = profiles.get((position, to_year), pd.DataFrame())
            from_name = from_group.iloc[0]["原始岗位名称"] if not from_group.empty else ""
            to_name = to_group.iloc[0]["原始岗位名称"] if not to_group.empty else ""
            similarity = raw_name_similarity(from_name, to_name)
            transition_rows.append({
                "岗位": position,
                "起始年份": from_year,
                "结束年份": to_year,
                "起始代表原始岗位名称": from_name,
                "结束代表原始岗位名称": to_name,
                "岗位名称相似度": similarity,
                "岗位名称演变": raw_name_relation(similarity),
            })
    return stage, pd.DataFrame(transition_rows)


def load_job_capability_metrics(path):
    """读取岗位演变算法输出的能力指数，写入系统年度概览。"""
    path = Path(path)
    if not path.exists():
        return pd.DataFrame()
    book = pd.ExcelFile(path)
    if "岗位阶段统计" not in book.sheet_names:
        return pd.DataFrame()
    source = pd.read_excel(book, sheet_name="岗位阶段统计")
    required = {"岗位", "阶段编码", "岗位能力要求强度", "岗位能力等级"}
    if not required.issubset(source.columns):
        return pd.DataFrame()
    metrics = source.rename(columns={"阶段编码": "年份"})[["岗位", "年份", "岗位能力要求强度", "岗位能力等级"]].copy()
    for column in ["技能要求强度", "高级技能占比(%)", "有效技能数", "技能类别数"]:
        metrics[column] = source[column] if column in source.columns else np.nan
    metrics["年份"] = safe_numeric(metrics["年份"]).astype("Int64")
    return metrics.drop_duplicates(["岗位", "年份"])


# ============================================================
# 9. Top 技能工具
# ============================================================

def get_top_skill_text(
    group,
    visual_groups=None,
    top_n=8,
    sort_mode="abs_change",
):
    sub = group.copy()

    if visual_groups:
        sub = sub[
            sub["视觉分组"].isin(
                visual_groups
            )
        ]

    if sub.empty:
        return ""

    if sort_mode == "current":
        sub = sub.sort_values(
            "结束需求率(%)",
            ascending=False
        )

    elif sort_mode == "positive":
        sub = sub.sort_values(
            "需求变化(pp)",
            ascending=False
        )

    elif sort_mode == "negative":
        sub = sub.sort_values(
            "需求变化(pp)",
            ascending=True
        )

    else:
        sub = (
            sub
            .assign(
                _abs_change=(
                    sub["需求变化(pp)"]
                    .abs()
                    .fillna(0)
                )
            )
            .sort_values(
                "_abs_change",
                ascending=False
            )
        )

    return "；".join(
        sub["技能"]
        .head(top_n)
        .astype(str)
        .tolist()
    )


# ============================================================
# 10. 岗位演变摘要
# ============================================================

def build_job_summary(evolution):
    columns = [
        "岗位",
        "起始年份",
        "结束年份",
        "演变区间",
        "起始年岗位样本量",
        "结束年岗位样本量",
        "演变置信度",
        "演变范围",
        "技能总数",
        "新增技能数",
        "增强技能数",
        "稳定技能数",
        "弱化淘汰技能数",
        "平均需求变化(pp)",
        "增强技能Top",
        "新增技能Top",
        "稳定核心Top",
        "弱化技能Top",
        "要求强度提升Top",
    ]

    if evolution.empty:
        return pd.DataFrame(
            columns=columns
        )

    rows = []

    group_cols = [
        "岗位",
        "起始年份",
        "结束年份",
        "演变区间",
    ]

    for keys, group in evolution.groupby(
        group_cols,
        dropna=False
    ):
        job, from_year, to_year, transition = keys

        # ----------------------------------------------------
        # 样本量一致性检查
        # ----------------------------------------------------

        from_values = (
            group["起始年岗位样本量"]
            .dropna()
            .unique()
        )

        to_values = (
            group["结束年岗位样本量"]
            .dropna()
            .unique()
        )

        if len(from_values) > 1:
            print(
                f"警告：{job} {transition} "
                f"起始年样本量不一致："
                f"{sorted(from_values.tolist())}"
            )

        if len(to_values) > 1:
            print(
                f"警告：{job} {transition} "
                f"结束年样本量不一致："
                f"{sorted(to_values.tolist())}"
            )

        from_sample = (
            int(pd.Series(from_values).max())
            if len(from_values) > 0
            else 0
        )

        to_sample = (
            int(pd.Series(to_values).max())
            if len(to_values) > 0
            else 0
        )

        confidence_values = (
            group["演变置信度"]
            .dropna()
            .astype(str)
            .str.strip()
            .replace(
                {
                    "高可信": "高",
                    "中高可信": "中",
                    "可用": "低",
                    "不足": "不足",
                }
            )
            .unique()
        )
        confidence = (
            confidence_values[0]
            if len(confidence_values) > 0
            else "不足"
        )

        scope_values = (
            group["演变范围"]
            .dropna()
            .astype(str)
            .str.strip()
            .unique()
        )
        scope = (
            scope_values[0]
            if len(scope_values) > 0
            else ("正式" if confidence in {"中", "高"} else "参考")
        )

        new_count = int(
            (
                group["视觉分组"]
                == "新增"
            ).sum()
        )

        enhanced_count = int(
            (
                group["视觉分组"]
                == "能力提升/增强"
            ).sum()
        )

        stable_count = int(
            (
                group["视觉分组"]
                == "保留/稳定"
            ).sum()
        )

        weakened_count = int(
            (
                group["视觉分组"]
                == "弱化/淘汰"
            ).sum()
        )

        avg_from = (
            group["起始需求率(%)"]
            .mean()
        )

        avg_to = (
            group["结束需求率(%)"]
            .mean()
        )

        avg_change = (
            avg_to - avg_from
            if (
                pd.notna(avg_from)
                and pd.notna(avg_to)
            )
            else np.nan
        )

        level_up = (
            group[
                group["要求强度变化"]
                .fillna(0)
                > 0
            ]
            .sort_values(
                "要求强度变化",
                ascending=False
            )
        )

        level_up_text = "；".join(
            level_up["技能"]
            .head(8)
            .astype(str)
            .tolist()
        )

        rows.append({
            "岗位": job,
            "起始年份": from_year,
            "结束年份": to_year,
            "演变区间": transition,
            "起始年岗位样本量": from_sample,
            "结束年岗位样本量": to_sample,
            "演变置信度": confidence,
            "演变范围": scope,
            "技能总数": group["技能"].nunique(),
            "新增技能数": new_count,
            "增强技能数": enhanced_count,
            "稳定技能数": stable_count,
            "弱化淘汰技能数": weakened_count,
            "平均需求变化(pp)": (
                round(float(avg_change), 2)
                if pd.notna(avg_change)
                else np.nan
            ),
            "增强技能Top": get_top_skill_text(
                group,
                ["能力提升/增强"],
                sort_mode="positive"
            ),
            "新增技能Top": get_top_skill_text(
                group,
                ["新增"],
                sort_mode="positive"
            ),
            "稳定核心Top": get_top_skill_text(
                group,
                ["保留/稳定"],
                sort_mode="current"
            ),
            "弱化技能Top": get_top_skill_text(
                group,
                ["弱化/淘汰"],
                sort_mode="negative"
            ),
            "要求强度提升Top": level_up_text,
        })

    return (
        pd.DataFrame(rows)
        [columns]
        .sort_values(
            [
                "结束年岗位样本量",
                "岗位",
            ],
            ascending=[
                False,
                True,
            ]
        )
        .reset_index(drop=True)
    )


# ============================================================
# 11. 系统字典
# ============================================================

def build_system_dictionary():
    return pd.DataFrame(
        [
            {
                "项目": "保留/稳定",
                "说明": "稳定、稳定核心及稳定但要求强度变化",
                "前端颜色Key": "green",
            },
            {
                "项目": "能力提升/增强",
                "说明": "增强、快速增强",
                "前端颜色Key": "blue",
            },
            {
                "项目": "新增",
                "说明": "新增技能",
                "前端颜色Key": "red",
            },
            {
                "项目": "弱化/淘汰",
                "说明": "减弱、快速减弱、消失技能",
                "前端颜色Key": "gray",
            },
            {
                "项目": "需求变化(pp)",
                "说明": "结束年份需求率 - 起始年份需求率，单位为百分点",
                "前端颜色Key": "",
            },
            {
                "项目": "要求强度变化",
                "说明": "结束年份 avg_level_score - 起始年份 avg_level_score",
                "前端颜色Key": "",
            },
            {
                "项目": "默认图谱显示",
                "说明": "每个岗位每个演变区间默认展示图谱重要度最高的前10个技能",
                "前端颜色Key": "",
            },
            {
                "项目": "图谱重要度",
                "说明": "max(起始需求率,结束需求率)+0.5×|需求变化|，仅用于界面排序",
                "前端颜色Key": "",
            },
        ]
    )


# ============================================================
# 12. 数据质量检查
# ============================================================

def build_quality_report(
    evolution_quality,
    yearly_quality,
    system_evolution,
    category_evolution,
    job_mapping,
    job_evolution_quality=None,
):
    rows = []

    for key, value in evolution_quality.items():
        rows.append({
            "指标": key,
            "数值": value,
        })

    for key, value in yearly_quality.items():
        rows.append({
            "指标": key,
            "数值": value,
        })

    rows.extend(
        [
            {
                "指标": "系统可演变岗位数",
                "数值": system_evolution["岗位"].nunique(),
            },
            {
                "指标": "系统技能演变明细行数",
                "数值": len(system_evolution),
            },
            {
                "指标": "岗位类别演变行数",
                "数值": len(category_evolution),
            },
            {
                "指标": "岗位搜索映射行数",
                "数值": len(job_mapping),
            },
        ]
    )

    if job_evolution_quality:
        for key, value in job_evolution_quality.items():
            rows.append({
                "指标": f"岗位演变算法_{key}",
                "数值": value,
            })

    return pd.DataFrame(rows)


def load_job_evolution_quality(path):
    """读取岗位演变算法的质量摘要，不把结果扩成第10张数据库表。"""
    path = Path(path)
    if not path.exists():
        return {"结果文件": "未生成"}
    book = pd.ExcelFile(path)
    # job_evolution_statistics.metric_value 在数据库中是数值型，不能写入文件名。
    result = {"结果文件是否存在": 1}
    if "岗位阶段统计" in book.sheet_names:
        stages = pd.read_excel(book, sheet_name="岗位阶段统计")
        result["岗位阶段记录数"] = len(stages)
        if "是否有效" in stages.columns:
            result["有效岗位阶段数"] = int((stages["是否有效"] == "是").sum())
    if "岗位阶段演变" in book.sheet_names:
        result["岗位有效演变记录数"] = len(pd.read_excel(book, sheet_name="岗位阶段演变"))
    if "岗位演变结论" in book.sheet_names:
        result["岗位演变结论数"] = len(pd.read_excel(book, sheet_name="岗位演变结论"))
    return result


# ============================================================
# 13. 保存
# ============================================================

def save_output(
    output_path,
    system_evolution,
    job_summary,
    job_year,
    category_evolution,
    job_mapping,
    skill_year,
    category_year,
    system_dictionary,
    quality_report,
):
    output_path = Path(output_path)
    output_path.parent.mkdir(
        parents=True,
        exist_ok=True
    )

    with pd.ExcelWriter(
        output_path,
        engine="openpyxl"
    ) as writer:

        # 所有约定 Sheet 固定创建，即使为空
        system_evolution.to_excel(
            writer,
            sheet_name="系统技能演变明细",
            index=False
        )

        job_summary.to_excel(
            writer,
            sheet_name="岗位演变摘要",
            index=False
        )

        job_year.to_excel(
            writer,
            sheet_name="岗位年度概览",
            index=False
        )

        category_evolution.to_excel(
            writer,
            sheet_name="岗位类别演变",
            index=False
        )

        job_mapping.to_excel(
            writer,
            sheet_name="岗位搜索映射",
            index=False
        )

        skill_year.to_excel(
            writer,
            sheet_name="单年度技能明细",
            index=False
        )

        category_year.to_excel(
            writer,
            sheet_name="单年度类别明细",
            index=False
        )

        system_dictionary.to_excel(
            writer,
            sheet_name="系统字典",
            index=False
        )

        quality_report.to_excel(
            writer,
            sheet_name="数据质量检查",
            index=False
        )

    print(
        f"\n系统数据已生成：\n{output_path}"
    )


# ============================================================
# 14. 主程序
# ============================================================

def main():
    parser = argparse.ArgumentParser(
        description="构建岗位技能演化系统专用数据 V3"
    )

    parser.add_argument(
        "--evolution",
        type=str,
        default=str(DEFAULT_EVOLUTION_FILE)
    )

    parser.add_argument(
        "--yearly",
        type=str,
        default=str(DEFAULT_YEARLY_FILE)
    )

    parser.add_argument(
        "--jobs",
        type=str,
        default=str(DEFAULT_JOB_FILE)
    )

    parser.add_argument(
        "--output",
        type=str,
        default=str(DEFAULT_OUTPUT_FILE)
    )

    args = parser.parse_args()

    print("=" * 72)
    print("构建岗位技能演化系统数据 V3")
    print("=" * 72)

    system_evolution, category_evolution, evolution_quality = (
        load_evolution_data(
            args.evolution
        )
    )

    job_year, skill_year, category_year, yearly_quality = (
        load_yearly_data(
            args.yearly
        )
    )

    job_mapping = load_job_mapping(
        args.jobs
    )

    raw_name_stage, raw_name_transition = load_raw_name_evolution(
        args.jobs,
        job_year,
    )

    if not raw_name_stage.empty:
        job_year = job_year.merge(
            raw_name_stage,
            on=["岗位", "年份"],
            how="left",
        )
    else:
        job_year["代表原始岗位名称"] = ""
        job_year["原始岗位名称数"] = 0

    job_year["代表原始岗位名称"] = clean_text(
        job_year["代表原始岗位名称"]
    )
    job_year["原始岗位名称数"] = (
        safe_numeric(job_year["原始岗位名称数"])
        .fillna(0)
        .astype(int)
    )

    capability_metrics = load_job_capability_metrics(
        DEFAULT_JOB_EVOLUTION_FILE
    )
    if not capability_metrics.empty:
        job_year = job_year.merge(
            capability_metrics,
            on=["岗位", "年份"],
            how="left",
        )
    else:
        job_year["岗位能力要求强度"] = np.nan
        job_year["岗位能力等级"] = "无能力数据"
        job_year["技能要求强度"] = np.nan
        job_year["高级技能占比(%)"] = np.nan
        job_year["有效技能数"] = np.nan
        job_year["技能类别数"] = np.nan

    job_evolution_quality = load_job_evolution_quality(
        DEFAULT_JOB_EVOLUTION_FILE
    )

    job_summary = build_job_summary(
        system_evolution
    )

    if not raw_name_transition.empty:
        job_summary = job_summary.merge(
            raw_name_transition,
            on=["岗位", "起始年份", "结束年份"],
            how="left",
        )
    else:
        job_summary["起始代表原始岗位名称"] = ""
        job_summary["结束代表原始岗位名称"] = ""
        job_summary["岗位名称相似度"] = np.nan
        job_summary["岗位名称演变"] = ""

    for column in [
        "起始代表原始岗位名称",
        "结束代表原始岗位名称",
        "岗位名称演变",
    ]:
        job_summary[column] = clean_text(job_summary[column])

    system_dictionary = build_system_dictionary()

    quality_report = build_quality_report(
        evolution_quality=evolution_quality,
        yearly_quality=yearly_quality,
        system_evolution=system_evolution,
        category_evolution=category_evolution,
        job_mapping=job_mapping,
        job_evolution_quality=job_evolution_quality,
    )

    save_output(
        output_path=args.output,
        system_evolution=system_evolution,
        job_summary=job_summary,
        job_year=job_year,
        category_evolution=category_evolution,
        job_mapping=job_mapping,
        skill_year=skill_year,
        category_year=category_year,
        system_dictionary=system_dictionary,
        quality_report=quality_report,
    )

    print("\n完成。")
    print(
        f"系统技能演变明细：{len(system_evolution):,} 条"
    )
    print(
        f"可演变岗位：{system_evolution['岗位'].nunique():,} 个"
    )
    print(
        f"岗位类别演变：{len(category_evolution):,} 条"
    )
    print(
        f"岗位搜索映射：{len(job_mapping):,} 条"
    )


if __name__ == "__main__":
    try:
        main()

    except KeyboardInterrupt:
        print("\n程序已被用户中断。")

    except Exception as exc:
        print("\n程序运行失败：")
        print(str(exc))
        raise
