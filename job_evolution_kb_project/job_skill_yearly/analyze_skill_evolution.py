# -*- coding: utf-8 -*-

"""
所有岗位技能演变分析
====================

输入：
    job_skill_yearly_result.xlsx

读取 Sheet：
    1. 岗位技能年度统计
    2. 岗位类别年度统计
    3. 岗位年度统计

输出：
    job_skill_evolution_result.xlsx

输出 Sheet：
    1. 技能演变明细
    2. 技能演变汇总
    3. 岗位类别演变
    4. 岗位演变摘要
    5. 参数说明
    6. 数据质量检查

------------------------------------------------------------
核心思想
------------------------------------------------------------

对每个归一化岗位，比较相邻时间段：

    2024 -> 2025
    2025 -> 2026上半年
    2026上半年 -> 2026下半年
    ...

技能需求率：

    skill_demand_rate =
        该岗位该年份包含该技能的招聘数
        /
        该岗位该年份招聘总数

技能要求强度：

    avg_level_score

演变类型：

    新增技能
    消失技能
    快速增强
    增强
    稳定核心
    稳定
    减弱
    快速减弱

同时单独判断：

    要求强度增强
    要求强度稳定
    要求强度减弱
    无法比较

------------------------------------------------------------
默认参数
------------------------------------------------------------

某岗位某年份招聘量至少：
    20 条

需求率普通变化阈值：
    5 个百分点

需求率快速变化阈值：
    15 个百分点

新增/消失有效需求率：
    5%

稳定核心技能阈值：
    两年平均需求率 >= 30%

要求强度变化阈值：
    level_score 变化 >= 0.30

这些参数都可以通过命令行修改。

运行：
    python analyze_skill_evolution.py

示例：
    python analyze_skill_evolution.py --min-postings 20

    python analyze_skill_evolution.py \
        --min-postings 30 \
        --change-threshold 0.05 \
        --strong-threshold 0.15 \
        --new-threshold 0.05 \
        --core-threshold 0.30 \
        --level-threshold 0.30
"""

import argparse
from pathlib import Path

import numpy as np
import pandas as pd


# ============================================================
# 1. 默认路径
# ============================================================

SCRIPT_DIR = Path(__file__).resolve().parent
PROJECT_ROOT = SCRIPT_DIR.parent
PROCESSED_DIR = PROJECT_ROOT / "data" / "processed"

DEFAULT_INPUT_FILE = (
    PROCESSED_DIR
    / "job_skill_yearly_result.xlsx"
)

DEFAULT_OUTPUT_FILE = (
    PROCESSED_DIR
    / "job_skill_evolution_result.xlsx"
)


# ============================================================
# 2. Sheet 名
# ============================================================

SKILL_YEARLY_SHEET = "岗位技能年度统计"
CATEGORY_YEARLY_SHEET = "岗位类别年度统计"
JOB_YEARLY_SHEET = "岗位年度统计"


# ============================================================
# 3. 默认阈值
# ============================================================

DEFAULT_MIN_POSTINGS = 5

# 5个百分点
DEFAULT_CHANGE_THRESHOLD = 0.05

# 15个百分点
DEFAULT_STRONG_THRESHOLD = 0.15

# 新增/消失技能至少达到5%
DEFAULT_NEW_THRESHOLD = 0.05

# 两年平均需求率 >= 30%，且变化不大，视为稳定核心
DEFAULT_CORE_THRESHOLD = 0.30

# level_score 变化阈值
DEFAULT_LEVEL_THRESHOLD = 0.30


def period_label(value):
    """将内部时间段编码转换为可读标签。"""
    try:
        code = int(value)
    except (TypeError, ValueError):
        return str(value)
    if code == 20261:
        return "2026上半年"
    if code == 20262:
        return "2026下半年"
    return str(code)


# ============================================================
# 4. 样本置信度分层
# ============================================================

def classify_evolution_confidence(min_count):
    """
    保留小样本岗位的覆盖率，但明确区分结果可信度。

    5-9 条为参考性结果，10-19 条为中等可信，20 条及以上为高可信。
    实际是否参与演变分析仍由 min_postings（默认5）决定。
    """
    try:
        count = int(min_count)
    except (TypeError, ValueError):
        count = 0

    if count >= 20:
        return "高"
    if count >= 10:
        return "中"
    if count >= 5:
        return "低"
    return "不足"


def classify_evolution_scope(min_count):
    """
    表明结果是正式分析还是参考性分析。
    """
    try:
        count = int(min_count)
    except (TypeError, ValueError):
        count = 0

    if count >= 10:
        return "正式"
    if count >= 5:
        return "参考"
    return "不参与"


# ============================================================
# 5. 读取数据
# ============================================================

def load_input_data(input_path):
    """
    读取年度统计结果。
    """

    input_path = Path(
        input_path
    )

    if not input_path.exists():

        raise FileNotFoundError(
            f"\n找不到输入文件：\n"
            f"{input_path}"
        )

    xls = pd.ExcelFile(
        input_path
    )

    required_sheets = {
        SKILL_YEARLY_SHEET,
        CATEGORY_YEARLY_SHEET,
        JOB_YEARLY_SHEET,
    }

    missing_sheets = (
        required_sheets
        - set(
            xls.sheet_names
        )
    )

    if missing_sheets:

        raise ValueError(
            f"\n输入文件缺少 Sheet："
            f"{sorted(missing_sheets)}\n"
            f"当前 Sheet："
            f"{xls.sheet_names}"
        )

    skill_df = pd.read_excel(
        input_path,
        sheet_name=SKILL_YEARLY_SHEET
    )

    category_df = pd.read_excel(
        input_path,
        sheet_name=CATEGORY_YEARLY_SHEET
    )

    job_year_df = pd.read_excel(
        input_path,
        sheet_name=JOB_YEARLY_SHEET
    )

    # --------------------------------------------------------
    # 检查字段
    # --------------------------------------------------------

    skill_required = {
        "normalized_positionName",
        "year",
        "skill",
        "skill_category",
        "skill_posting_count",
        "job_posting_count",
        "skill_demand_rate",
        "avg_level_score",
    }

    category_required = {
        "normalized_positionName",
        "year",
        "skill_category",
        "category_posting_count",
        "job_posting_count",
        "category_demand_rate",
    }

    job_required = {
        "normalized_positionName",
        "year",
        "job_posting_count",
    }

    for name, df, required in [
        (
            "岗位技能年度统计",
            skill_df,
            skill_required
        ),
        (
            "岗位类别年度统计",
            category_df,
            category_required
        ),
        (
            "岗位年度统计",
            job_year_df,
            job_required
        ),
    ]:

        missing = (
            required
            - set(
                df.columns
            )
        )

        if missing:

            raise ValueError(
                f"\n{name} 缺少字段："
                f"{sorted(missing)}"
            )

    # --------------------------------------------------------
    # 类型转换
    # --------------------------------------------------------

    for df in [
        skill_df,
        category_df,
        job_year_df,
    ]:

        df[
            "year"
        ] = pd.to_numeric(
            df[
                "year"
            ],
            errors="coerce"
        )

        df.dropna(
            subset=[
                "year"
            ],
            inplace=True
        )

        df[
            "year"
        ] = (
            df[
                "year"
            ]
            .astype(int)
        )

    for col in [
        "skill_demand_rate",
        "avg_level_score",
        "skill_posting_count",
        "job_posting_count",
    ]:

        if col in skill_df.columns:

            skill_df[
                col
            ] = pd.to_numeric(
                skill_df[
                    col
                ],
                errors="coerce"
            )

    for col in [
        "category_demand_rate",
        "category_posting_count",
        "job_posting_count",
    ]:

        if col in category_df.columns:

            category_df[
                col
            ] = pd.to_numeric(
                category_df[
                    col
                ],
                errors="coerce"
            )

    job_year_df[
        "job_posting_count"
    ] = pd.to_numeric(
        job_year_df[
            "job_posting_count"
        ],
        errors="coerce"
    )

    print(
        "=" * 70
    )

    print(
        "读取年度统计数据"
    )

    print(
        "=" * 70
    )

    print(
        f"岗位技能年度统计："
        f"{len(skill_df):,} 行"
    )

    print(
        f"岗位类别年度统计："
        f"{len(category_df):,} 行"
    )

    print(
        f"岗位年度组合："
        f"{len(job_year_df):,} 行"
    )

    print(
        "\n年份："
        f"{sorted(job_year_df['year'].unique().tolist())}"
    )

    print(
        "岗位数量："
        f"{job_year_df['normalized_positionName'].nunique():,}"
    )

    return (
        skill_df,
        category_df,
        job_year_df
    )


# ============================================================
# 5. 构建可比较年份对
# ============================================================

def build_comparable_year_pairs(
        job_year_df,
        min_postings
):
    """
    对每个岗位找“实际有招聘数据的连续时间段”组合。

    例如：
        Java开发工程师
        2024 = 100条
        2025 = 120条

    生成：
        2024 -> 2025

    如果有 2026 的真实日期：
        2025 -> 2026上半年 -> 2026下半年

    某岗位在中间时间段没有招聘记录时，跳过空时间段，
    比较它前后实际有数据的时间段。例如 Python 开发工程师
    在 2026 上半年为 0、下半年有数据时，生成：
        2025 -> 2026下半年

    中间时间段有记录但低于 min_postings 时，保留原相邻组合
    作为样本不足诊断，同时补充前后达到门槛的跨段组合。
    例如前端开发工程师 2026 上半年只有 2 条、下半年 50 条时，
    额外生成可分析的：
        2025 -> 2026下半年

    只有两个年份的招聘量都 >= min_postings
    才进入正式演变分析。
    """

    rows = []

    for job, group in (
        job_year_df.groupby(
            "normalized_positionName"
        )
    ):

        count_map = dict(
            zip(
                group[
                    "year"
                ],
                group[
                    "job_posting_count"
                ]
            )
        )

        # 每个岗位独立取实际存在的时间段。不能使用全局时间轴补 0，
        # 否则任一空时间段都会把该岗位后续真实数据挡在演变链之外。
        available_years = sorted(
            group.loc[
                pd.to_numeric(
                    group["job_posting_count"],
                    errors="coerce",
                ).fillna(0) > 0,
                "year",
            ]
            .dropna()
            .unique()
            .tolist()
        )

        year_pairs = list(
            zip(
                available_years,
                available_years[1:],
            )
        )

        # 低于最低样本量的中间阶段不能挡住前后两个可分析阶段。
        # 原相邻组合仍保留用于质量检查，跨段组合只在尚不存在时补充。
        comparable_years = [
            year
            for year in available_years
            if float(count_map.get(year, 0) or 0) >= min_postings
        ]
        for pair in zip(comparable_years, comparable_years[1:]):
            if pair not in year_pairs:
                year_pairs.append(pair)

        year_pairs.sort(key=lambda pair: (pair[0], pair[1]))

        for from_year, to_year in year_pairs:

            from_count = int(
                count_map.get(
                    from_year,
                    0
                )
                or 0
            )

            to_count = int(
                count_map.get(
                    to_year,
                    0
                )
                or 0
            )

            valid = (
                from_count
                >= min_postings
                and
                to_count
                >= min_postings
            )

            min_count = min(from_count, to_count)

            evolution_confidence = classify_evolution_confidence(
                min_count
            )
            evolution_scope = classify_evolution_scope(
                min_count
            )

            if min_count >= 20:
                confidence = "高可信"
            elif min_count >= 10:
                confidence = "中高可信"
            elif min_count >= 5:
                confidence = "可用"
            else:
                confidence = "不足"

            rows.append({
                "normalized_positionName":
                    job,

                "from_year":
                    from_year,

                "to_year":
                    to_year,

                "from_job_posting_count":
                    from_count,

                "to_job_posting_count":
                    to_count,

                "sample_valid":
                    valid,

                "sample_confidence":
                    confidence,

                "evolution_confidence":
                    evolution_confidence,

                "evolution_scope":
                    evolution_scope,
            })

    columns = [
        "normalized_positionName",
        "from_year",
        "to_year",
        "from_job_posting_count",
        "to_job_posting_count",
        "sample_valid",
        "sample_confidence",
        "evolution_confidence",
        "evolution_scope",
    ]

    return pd.DataFrame(
        rows,
        columns=columns,
    )


# ============================================================
# 6. 技能要求强度变化
# ============================================================

def classify_level_change(
        prev_level,
        curr_level,
        threshold
):
    """
    单独判断技能要求强度变化。
    """

    if (
        pd.isna(
            prev_level
        )
        or
        pd.isna(
            curr_level
        )
    ):

        return (
            "无法比较",
            np.nan
        )

    delta = (
        float(curr_level)
        - float(prev_level)
    )

    if delta >= threshold:

        label = (
            "要求强度增强"
        )

    elif delta <= -threshold:

        label = (
            "要求强度减弱"
        )

    else:

        label = (
            "要求强度稳定"
        )

    return (
        label,
        delta
    )


# ============================================================
# 7. 技能需求演变类型
# ============================================================

def classify_demand_evolution(
        prev_rate,
        curr_rate,
        change_threshold,
        strong_threshold,
        new_threshold,
        core_threshold
):
    """
    根据需求率变化判断技能演变。

    参数全部使用 0~1 的比例。

    例如：
        5个百分点 = 0.05
    """

    prev_rate = float(
        prev_rate
        if pd.notna(
            prev_rate
        )
        else 0
    )

    curr_rate = float(
        curr_rate
        if pd.notna(
            curr_rate
        )
        else 0
    )

    delta = (
        curr_rate
        - prev_rate
    )

    # --------------------------------------------------------
    # 新增
    # --------------------------------------------------------

    if (
        prev_rate
        < new_threshold
        and
        curr_rate
        >= new_threshold
    ):

        # 如果上一年完全没有，优先标记“新增”
        if prev_rate == 0:

            return (
                "新增技能",
                delta
            )

    # --------------------------------------------------------
    # 消失
    # --------------------------------------------------------

    if (
        curr_rate
        < new_threshold
        and
        prev_rate
        >= new_threshold
    ):

        if curr_rate == 0:

            return (
                "消失技能",
                delta
            )

    # --------------------------------------------------------
    # 快速增强
    # --------------------------------------------------------

    if delta >= strong_threshold:

        return (
            "快速增强",
            delta
        )

    # --------------------------------------------------------
    # 增强
    # --------------------------------------------------------

    if delta >= change_threshold:

        return (
            "增强",
            delta
        )

    # --------------------------------------------------------
    # 快速减弱
    # --------------------------------------------------------

    if delta <= -strong_threshold:

        return (
            "快速减弱",
            delta
        )

    # --------------------------------------------------------
    # 减弱
    # --------------------------------------------------------

    if delta <= -change_threshold:

        return (
            "减弱",
            delta
        )

    # --------------------------------------------------------
    # 稳定核心
    # --------------------------------------------------------

    mean_rate = (
        prev_rate
        + curr_rate
    ) / 2

    if mean_rate >= core_threshold:

        return (
            "稳定核心",
            delta
        )

    return (
        "稳定",
        delta
    )


# ============================================================
# 8. 构建综合演变描述
# ============================================================

def build_overall_label(
        demand_label,
        level_label
):
    """
    将需求率变化和要求强度变化组合成
    更方便系统展示的综合标签。
    """

    if demand_label in [
        "新增技能",
        "消失技能",
        "快速增强",
        "增强",
        "快速减弱",
        "减弱",
    ]:

        return demand_label

    if (
        demand_label
        == "稳定核心"
    ):

        if (
            level_label
            == "要求强度增强"
        ):

            return (
                "稳定核心-要求增强"
            )

        elif (
            level_label
            == "要求强度减弱"
        ):

            return (
                "稳定核心-要求减弱"
            )

        return (
            "稳定核心"
        )

    if (
        demand_label
        == "稳定"
    ):

        if (
            level_label
            == "要求强度增强"
        ):

            return (
                "稳定-要求增强"
            )

        elif (
            level_label
            == "要求强度减弱"
        ):

            return (
                "稳定-要求减弱"
            )

    return demand_label


# ============================================================
# 9. 构建所有岗位的技能演变
# ============================================================

def build_skill_evolution(
        skill_df,
        comparable_pairs,
        change_threshold,
        strong_threshold,
        new_threshold,
        core_threshold,
        level_threshold
):
    """
    对全部岗位自动计算技能演变。
    """

    rows = []

    # 建索引，加快查找
    indexed = {}

    for (
        job,
        year
    ), group in skill_df.groupby(
        [
            "normalized_positionName",
            "year"
        ]
    ):

        indexed[
            (
                job,
                int(year)
            )
        ] = group.set_index(
            "skill"
        )

    valid_pairs = comparable_pairs[
        comparable_pairs[
            "sample_valid"
        ]
    ]

    total_pairs = len(
        valid_pairs
    )

    print(
        "\n" + "=" * 70
    )

    print(
        "计算所有岗位技能演变"
    )

    print(
        "=" * 70
    )

    print(
        f"满足样本量要求的岗位年份对："
        f"{total_pairs:,}"
    )

    for pair_index, pair in (
        valid_pairs
        .reset_index(
            drop=True
        )
        .iterrows()
    ):

        job = (
            pair[
                "normalized_positionName"
            ]
        )

        from_year = int(
            pair[
                "from_year"
            ]
        )

        to_year = int(
            pair[
                "to_year"
            ]
        )

        prev_group = indexed.get(
            (
                job,
                from_year
            )
        )

        curr_group = indexed.get(
            (
                job,
                to_year
            )
        )

        prev_skills = (
            set(
                prev_group.index
            )
            if prev_group
            is not None
            else set()
        )

        curr_skills = (
            set(
                curr_group.index
            )
            if curr_group
            is not None
            else set()
        )

        all_skills = sorted(
            prev_skills
            | curr_skills
        )

        for skill in all_skills:

            # ------------------------------------------------
            # 前一年
            # ------------------------------------------------

            if (
                prev_group
                is not None
                and
                skill
                in prev_group.index
            ):

                prev_row = (
                    prev_group.loc[
                        skill
                    ]
                )

                # 理论上每个岗位+年+技能一行
                # 如果异常重复，取第一行
                if isinstance(
                    prev_row,
                    pd.DataFrame
                ):

                    prev_row = (
                        prev_row.iloc[0]
                    )

                prev_rate = float(
                    prev_row[
                        "skill_demand_rate"
                    ]
                )

                prev_count = int(
                    prev_row[
                        "skill_posting_count"
                    ]
                )

                prev_level = (
                    prev_row[
                        "avg_level_score"
                    ]
                )

                skill_category = (
                    prev_row[
                        "skill_category"
                    ]
                )

            else:

                prev_rate = 0.0
                prev_count = 0
                prev_level = np.nan
                skill_category = np.nan

            # ------------------------------------------------
            # 后一年
            # ------------------------------------------------

            if (
                curr_group
                is not None
                and
                skill
                in curr_group.index
            ):

                curr_row = (
                    curr_group.loc[
                        skill
                    ]
                )

                if isinstance(
                    curr_row,
                    pd.DataFrame
                ):

                    curr_row = (
                        curr_row.iloc[0]
                    )

                curr_rate = float(
                    curr_row[
                        "skill_demand_rate"
                    ]
                )

                curr_count = int(
                    curr_row[
                        "skill_posting_count"
                    ]
                )

                curr_level = (
                    curr_row[
                        "avg_level_score"
                    ]
                )

                if pd.isna(
                    skill_category
                ):

                    skill_category = (
                        curr_row[
                            "skill_category"
                        ]
                    )

            else:

                curr_rate = 0.0
                curr_count = 0
                curr_level = np.nan

            # ------------------------------------------------
            # 需求率演变
            # ------------------------------------------------

            demand_label, rate_delta = (
                classify_demand_evolution(
                    prev_rate=prev_rate,
                    curr_rate=curr_rate,
                    change_threshold=change_threshold,
                    strong_threshold=strong_threshold,
                    new_threshold=new_threshold,
                    core_threshold=core_threshold
                )
            )

            # ------------------------------------------------
            # 要求强度演变
            # ------------------------------------------------

            level_label, level_delta = (
                classify_level_change(
                    prev_level=prev_level,
                    curr_level=curr_level,
                    threshold=level_threshold
                )
            )

            overall_label = (
                build_overall_label(
                    demand_label,
                    level_label
                )
            )

            # ------------------------------------------------
            # 相对增长率
            # ------------------------------------------------

            if prev_rate > 0:

                relative_growth = (
                    rate_delta
                    / prev_rate
                )

            else:

                relative_growth = np.nan

            rows.append({

                "normalized_positionName":
                    job,

                "from_year":
                    from_year,

                "to_year":
                    to_year,

                "year_transition":
                f"{period_label(from_year)}->{period_label(to_year)}",

                "skill":
                    skill,

                "skill_category":
                    skill_category,

                "from_job_posting_count":
                    int(
                        pair[
                            "from_job_posting_count"
                        ]
                    ),

                "to_job_posting_count":
                    int(
                        pair[
                            "to_job_posting_count"
                        ]
                    ),

                "sample_confidence":
                    pair[
                        "sample_confidence"
                    ],

                "evolution_confidence":
                    pair[
                        "evolution_confidence"
                    ],

                "evolution_scope":
                    pair[
                        "evolution_scope"
                    ],

                "from_skill_posting_count":
                    prev_count,

                "to_skill_posting_count":
                    curr_count,

                "from_demand_rate":
                    prev_rate,

                "to_demand_rate":
                    curr_rate,

                "from_demand_pct":
                    round(
                        prev_rate * 100,
                        2
                    ),

                "to_demand_pct":
                    round(
                        curr_rate * 100,
                        2
                    ),

                "demand_rate_change":
                    round(
                        rate_delta,
                        6
                    ),

                "demand_pct_point_change":
                    round(
                        rate_delta * 100,
                        2
                    ),

                "relative_growth_rate":
                    (
                        round(
                            relative_growth,
                            6
                        )
                        if pd.notna(
                            relative_growth
                        )
                        else np.nan
                    ),

                "relative_growth_pct":
                    (
                        round(
                            relative_growth
                            * 100,
                            2
                        )
                        if pd.notna(
                            relative_growth
                        )
                        else np.nan
                    ),

                "from_avg_level_score":
                    (
                        round(
                            float(
                                prev_level
                            ),
                            4
                        )
                        if pd.notna(
                            prev_level
                        )
                        else np.nan
                    ),

                "to_avg_level_score":
                    (
                        round(
                            float(
                                curr_level
                            ),
                            4
                        )
                        if pd.notna(
                            curr_level
                        )
                        else np.nan
                    ),

                "level_score_change":
                    (
                        round(
                            float(
                                level_delta
                            ),
                            4
                        )
                        if pd.notna(
                            level_delta
                        )
                        else np.nan
                    ),

                "demand_evolution":
                    demand_label,

                "level_evolution":
                    level_label,

                "overall_evolution":
                    overall_label,
            })

        if (
            (
                pair_index + 1
            )
            % 100
            == 0
            or
            (
                pair_index + 1
            )
            == total_pairs
        ):

            print(
                f"进度："
                f"{pair_index + 1:,}/"
                f"{total_pairs:,}"
            )

    result = pd.DataFrame(
        rows
    )

    if result.empty:

        return result

    # --------------------------------------------------------
    # 演变强度排序分数
    # --------------------------------------------------------

    result[
        "evolution_strength"
    ] = (
        result[
            "demand_rate_change"
        ]
        .abs()
    )

    # 新增/消失额外提高排序优先级
    priority_bonus = {
        "新增技能": 1.0,
        "消失技能": 1.0,
        "快速增强": 0.8,
        "快速减弱": 0.8,
        "增强": 0.5,
        "减弱": 0.5,
        "稳定核心": 0.3,
        "稳定核心-要求增强": 0.35,
        "稳定核心-要求减弱": 0.35,
        "稳定": 0.1,
        "稳定-要求增强": 0.15,
        "稳定-要求减弱": 0.15,
    }

    result[
        "evolution_priority"
    ] = (
        result[
            "overall_evolution"
        ]
        .map(
            priority_bonus
        )
        .fillna(0)
        +
        result[
            "evolution_strength"
        ]
    )

    result = (
        result
        .sort_values(
            [
                "normalized_positionName",
                "from_year",
                "evolution_priority",
                "to_demand_rate",
            ],
            ascending=[
                True,
                True,
                False,
                False,
            ]
        )
        .reset_index(
            drop=True
        )
    )

    return result


# ============================================================
# 10. 技能类别演变
# ============================================================

def build_category_evolution(
        category_df,
        comparable_pairs,
        change_threshold,
        strong_threshold,
        new_threshold,
        core_threshold
):
    """
    同样的方法分析技能类别需求率变化。
    """

    rows = []

    indexed = {}

    for (
        job,
        year
    ), group in category_df.groupby(
        [
            "normalized_positionName",
            "year"
        ]
    ):

        indexed[
            (
                job,
                int(year)
            )
        ] = group.set_index(
            "skill_category"
        )

    valid_pairs = comparable_pairs[
        comparable_pairs[
            "sample_valid"
        ]
    ]

    for _, pair in (
        valid_pairs.iterrows()
    ):

        job = (
            pair[
                "normalized_positionName"
            ]
        )

        from_year = int(
            pair[
                "from_year"
            ]
        )

        to_year = int(
            pair[
                "to_year"
            ]
        )

        prev_group = indexed.get(
            (
                job,
                from_year
            )
        )

        curr_group = indexed.get(
            (
                job,
                to_year
            )
        )

        prev_categories = (
            set(
                prev_group.index
            )
            if prev_group
            is not None
            else set()
        )

        curr_categories = (
            set(
                curr_group.index
            )
            if curr_group
            is not None
            else set()
        )

        all_categories = sorted(
            prev_categories
            | curr_categories
        )

        for category in all_categories:

            if (
                prev_group
                is not None
                and
                category
                in prev_group.index
            ):

                prev_row = (
                    prev_group.loc[
                        category
                    ]
                )

                if isinstance(
                    prev_row,
                    pd.DataFrame
                ):

                    prev_row = (
                        prev_row.iloc[0]
                    )

                prev_rate = float(
                    prev_row[
                        "category_demand_rate"
                    ]
                )

                prev_count = int(
                    prev_row[
                        "category_posting_count"
                    ]
                )

            else:

                prev_rate = 0.0
                prev_count = 0

            if (
                curr_group
                is not None
                and
                category
                in curr_group.index
            ):

                curr_row = (
                    curr_group.loc[
                        category
                    ]
                )

                if isinstance(
                    curr_row,
                    pd.DataFrame
                ):

                    curr_row = (
                        curr_row.iloc[0]
                    )

                curr_rate = float(
                    curr_row[
                        "category_demand_rate"
                    ]
                )

                curr_count = int(
                    curr_row[
                        "category_posting_count"
                    ]
                )

            else:

                curr_rate = 0.0
                curr_count = 0

            label, delta = (
                classify_demand_evolution(
                    prev_rate=prev_rate,
                    curr_rate=curr_rate,
                    change_threshold=change_threshold,
                    strong_threshold=strong_threshold,
                    new_threshold=new_threshold,
                    core_threshold=core_threshold
                )
            )

            rows.append({

                "normalized_positionName":
                    job,

                "from_year":
                    from_year,

                "to_year":
                    to_year,

                "year_transition":
                f"{period_label(from_year)}->{period_label(to_year)}",

                "skill_category":
                    category,

                "from_job_posting_count":
                    int(
                        pair[
                            "from_job_posting_count"
                        ]
                    ),

                "to_job_posting_count":
                    int(
                        pair[
                            "to_job_posting_count"
                        ]
                    ),

                "sample_confidence":
                    pair[
                        "sample_confidence"
                    ],

                "evolution_confidence":
                    pair[
                        "evolution_confidence"
                    ],

                "evolution_scope":
                    pair[
                        "evolution_scope"
                    ],

                "from_category_posting_count":
                    prev_count,

                "to_category_posting_count":
                    curr_count,

                "from_category_demand_rate":
                    prev_rate,

                "to_category_demand_rate":
                    curr_rate,

                "from_category_demand_pct":
                    round(
                        prev_rate * 100,
                        2
                    ),

                "to_category_demand_pct":
                    round(
                        curr_rate * 100,
                        2
                    ),

                "category_demand_change":
                    round(
                        delta,
                        6
                    ),

                "category_pct_point_change":
                    round(
                        delta * 100,
                        2
                    ),

                "category_evolution":
                    label,
            })

    result = pd.DataFrame(
        rows
    )

    if not result.empty:

        result = (
            result
            .sort_values(
                [
                    "normalized_positionName",
                    "from_year",
                    "category_demand_change",
                ],
                ascending=[
                    True,
                    True,
                    False,
                ]
            )
            .reset_index(
                drop=True
            )
        )

    return result


# ============================================================
# 11. 技能演变汇总
# ============================================================

def build_skill_evolution_summary(
        evolution_df
):
    """
    每个岗位、每个年份区间，
    统计各种演变类型的技能数量。
    """

    if evolution_df.empty:

        return pd.DataFrame()

    summary = (
        evolution_df
        .groupby(
            [
                "normalized_positionName",
                "from_year",
                "to_year",
                "year_transition",
                "overall_evolution",
            ],
            as_index=False
        )
        .agg(
            skill_count=(
                "skill",
                "nunique"
            )
        )
    )

    pivot = (
        summary
        .pivot_table(
            index=[
                "normalized_positionName",
                "from_year",
                "to_year",
                "year_transition",
            ],
            columns="overall_evolution",
            values="skill_count",
            fill_value=0,
            aggfunc="sum"
        )
        .reset_index()
    )

    pivot.columns.name = None

    return pivot


# ============================================================
# 12. 岗位演变摘要
# ============================================================

def build_job_summary(
        evolution_df,
        comparable_pairs
):
    """
    每个岗位每个年份区间生成一个摘要。

    包含：
        新增技能Top
        增强技能Top
        稳定核心Top
        减弱技能Top
        消失技能Top
    """

    rows = []

    valid_pairs = comparable_pairs[
        comparable_pairs[
            "sample_valid"
        ]
    ]

    for _, pair in (
        valid_pairs.iterrows()
    ):

        job = (
            pair[
                "normalized_positionName"
            ]
        )

        from_year = int(
            pair[
                "from_year"
            ]
        )

        to_year = int(
            pair[
                "to_year"
            ]
        )

        group = evolution_df[
            (
                evolution_df[
                    "normalized_positionName"
                ]
                == job
            )
            &
            (
                evolution_df[
                    "from_year"
                ]
                == from_year
            )
            &
            (
                evolution_df[
                    "to_year"
                ]
                == to_year
            )
        ].copy()

        def top_skills(
                labels,
                n=10
        ):

            sub = group[
                group[
                    "demand_evolution"
                ]
                .isin(
                    labels
                )
            ].copy()

            if sub.empty:

                return ""

            sub[
                "_sort"
            ] = (
                sub[
                    "demand_rate_change"
                ]
                .abs()
            )

            sub = sub.sort_values(
                "_sort",
                ascending=False
            )

            return "；".join(
                sub[
                    "skill"
                ]
                .head(n)
                .astype(str)
                .tolist()
            )

        # 核心技能按当前需求率排序
        core = group[
            group[
                "demand_evolution"
            ]
            == "稳定核心"
        ].copy()

        # 综合标签中也可能含稳定核心要求增强/减弱，
        # demand_evolution 仍是“稳定核心”，所以这里足够
        core = core.sort_values(
            "to_demand_rate",
            ascending=False
        )

        core_text = "；".join(
            core[
                "skill"
            ]
            .head(10)
            .astype(str)
            .tolist()
        )

        rows.append({

            "normalized_positionName":
                job,

            "from_year":
                from_year,

            "to_year":
                to_year,

            "year_transition":
                f"{period_label(from_year)}->{period_label(to_year)}",

            "sample_confidence":
                pair[
                    "sample_confidence"
                ],

            "evolution_confidence":
                pair[
                    "evolution_confidence"
                ],

            "evolution_scope":
                pair[
                    "evolution_scope"
                ],

            "from_job_posting_count":
                int(
                    pair[
                        "from_job_posting_count"
                    ]
                ),

            "to_job_posting_count":
                int(
                    pair[
                        "to_job_posting_count"
                    ]
                ),

            "skill_total":
                group[
                    "skill"
                ]
                .nunique(),

            "new_skill_count":
                int(
                    (
                        group[
                            "demand_evolution"
                        ]
                        == "新增技能"
                    )
                    .sum()
                ),

            "enhanced_skill_count":
                int(
                    group[
                        "demand_evolution"
                    ]
                    .isin(
                        [
                            "增强",
                            "快速增强",
                        ]
                    )
                    .sum()
                ),

            "stable_core_count":
                int(
                    (
                        group[
                            "demand_evolution"
                        ]
                        == "稳定核心"
                    )
                    .sum()
                ),

            "weakened_skill_count":
                int(
                    group[
                        "demand_evolution"
                    ]
                    .isin(
                        [
                            "减弱",
                            "快速减弱",
                        ]
                    )
                    .sum()
                ),

            "disappeared_skill_count":
                int(
                    (
                        group[
                            "demand_evolution"
                        ]
                        == "消失技能"
                    )
                    .sum()
                ),

            "new_skills_top":
                top_skills(
                    [
                        "新增技能"
                    ]
                ),

            "enhanced_skills_top":
                top_skills(
                    [
                        "增强",
                        "快速增强",
                    ]
                ),

            "stable_core_skills_top":
                core_text,

            "weakened_skills_top":
                top_skills(
                    [
                        "减弱",
                        "快速减弱",
                    ]
                ),

            "disappeared_skills_top":
                top_skills(
                    [
                        "消失技能"
                    ]
                ),
        })

    result = pd.DataFrame(
        rows
    )

    if not result.empty:

        result = result.sort_values(
            [
                "to_job_posting_count",
                "normalized_positionName"
            ],
            ascending=[
                False,
                True
            ]
        ).reset_index(
            drop=True
        )

    return result


# ============================================================
# 13. 参数说明
# ============================================================

def build_parameter_sheet(
        min_postings,
        change_threshold,
        strong_threshold,
        new_threshold,
        core_threshold,
        level_threshold
):
    """
    保存算法阈值，保证结果可解释、可复现。
    """

    rows = [
        {
            "参数":
                "min_job_postings",

            "数值":
                min_postings,

            "含义":
                "岗位某年份招聘量低于该值时，不参与正式演变判断"
        },

        {
            "参数":
                "evolution_confidence",

            "数值":
                "5-9=低；10-19=中；>=20=高",

            "含义":
                "保留样本量至少为5的岗位，同时以置信度区分参考性与正式结果"
        },

        {
            "参数":
                "change_threshold",

            "数值":
                change_threshold,

            "含义":
                f"技能需求率变化达到±{change_threshold*100:.1f}个百分点，判定增强/减弱"
        },

        {
            "参数":
                "strong_threshold",

            "数值":
                strong_threshold,

            "含义":
                f"技能需求率变化达到±{strong_threshold*100:.1f}个百分点，判定快速增强/快速减弱"
        },

        {
            "参数":
                "new_threshold",

            "数值":
                new_threshold,

            "含义":
                f"新增/消失技能的有效需求率阈值为{new_threshold*100:.1f}%"
        },

        {
            "参数":
                "core_threshold",

            "数值":
                core_threshold,

            "含义":
                f"两年平均需求率达到{core_threshold*100:.1f}%且变化不明显，判定稳定核心"
        },

        {
            "参数":
                "level_threshold",

            "数值":
                level_threshold,

            "含义":
                f"平均level_score变化达到±{level_threshold:.2f}，判定要求强度增强/减弱"
        },
    ]

    return pd.DataFrame(
        rows
    )


# ============================================================
# 14. 数据质量检查
# ============================================================

def build_quality_report(
        comparable_pairs,
        evolution_df,
        category_evolution_df
):
    """
    输出演变阶段质量信息。
    """

    total_pairs = len(
        comparable_pairs
    )

    valid_pairs = int(
        comparable_pairs[
            "sample_valid"
        ]
        .sum()
    )

    invalid_pairs = (
        total_pairs
        - valid_pairs
    )

    valid_df = comparable_pairs[
        comparable_pairs["sample_valid"]
    ]

    if "sample_confidence" in comparable_pairs.columns:
        conf_counts = valid_df["sample_confidence"].value_counts().to_dict()
    else:
        conf_counts = {}

    if "evolution_confidence" in comparable_pairs.columns:
        evolution_conf_counts = valid_df[
            "evolution_confidence"
        ].value_counts().to_dict()
    else:
        evolution_conf_counts = {}

    rows = [
        {
            "指标":
                "全部岗位年份对数量",

            "数值":
                total_pairs
        },

        {
            "指标":
                "满足最小样本量的岗位年份对",

            "数值":
                valid_pairs
        },

        {
            "指标":
                "因样本量不足被过滤的岗位年份对",

            "数值":
                invalid_pairs
        },

        {
            "指标":
                "样本可信度：高可信（两年均>=20）",

            "数值":
                conf_counts.get("高可信", 0)
        },

        {
            "指标":
                "样本可信度：中高可信（两年均>=10）",

            "数值":
                conf_counts.get("中高可信", 0)
        },

        {
            "指标":
                "样本可信度：可用（两年均>=5）",

            "数值":
                conf_counts.get("可用", 0)
        },

        {
            "指标":
                "演变置信度：高（两年均>=20）",

            "数值":
                evolution_conf_counts.get("高", 0)
        },

        {
            "指标":
                "演变置信度：中（两年均>=10）",

            "数值":
                evolution_conf_counts.get("中", 0)
        },

        {
            "指标":
                "演变置信度：低（两年均>=5）",

            "数值":
                evolution_conf_counts.get("低", 0)
        },

        {
            "指标":
                "技能演变明细数量",

            "数值":
                len(
                    evolution_df
                )
        },

        {
            "指标":
                "技能类别演变明细数量",

            "数值":
                len(
                    category_evolution_df
                )
        },
    ]

    if not evolution_df.empty:

        for label, count in (
            evolution_df[
                "demand_evolution"
            ]
            .value_counts()
            .items()
        ):

            rows.append({
                "指标":
                    f"技能演变-{label}",

                "数值":
                    int(count)
            })

    return pd.DataFrame(
        rows
    )


# ============================================================
# 15. 保存
# ============================================================

def save_output(
        output_path,
        evolution_df,
        summary_df,
        category_evolution_df,
        job_summary_df,
        comparable_pairs,
        parameter_df,
        quality_df
):
    """
    保存最终结果。
    """

    output_path = Path(
        output_path
    )

    output_path.parent.mkdir(
        parents=True,
        exist_ok=True
    )

    print(
        "\n" + "=" * 70
    )

    print(
        "保存技能演变结果"
    )

    print(
        "=" * 70
    )

    print(
        f"输出："
        f"{output_path}"
    )

    with pd.ExcelWriter(
        output_path,
        engine="openpyxl"
    ) as writer:

        evolution_df.to_excel(
            writer,
            sheet_name="技能演变明细",
            index=False
        )

        summary_df.to_excel(
            writer,
            sheet_name="技能演变汇总",
            index=False
        )

        category_evolution_df.to_excel(
            writer,
            sheet_name="岗位类别演变",
            index=False
        )

        job_summary_df.to_excel(
            writer,
            sheet_name="岗位演变摘要",
            index=False
        )

        comparable_pairs.to_excel(
            writer,
            sheet_name="岗位年份样本检查",
            index=False
        )

        parameter_df.to_excel(
            writer,
            sheet_name="参数说明",
            index=False
        )

        quality_df.to_excel(
            writer,
            sheet_name="数据质量检查",
            index=False
        )

    print(
        "保存完成。"
    )


# ============================================================
# 16. 控制台展示
# ============================================================

def print_examples(
        job_summary_df
):
    """
    输出几个招聘量较大的岗位示例。
    """

    print(
        "\n" + "=" * 70
    )

    print(
        "岗位技能演变示例"
    )

    print(
        "=" * 70
    )

    if job_summary_df.empty:

        print(
            "没有满足样本量要求的岗位。"
        )

        return

    for _, row in (
        job_summary_df
        .head(10)
        .iterrows()
    ):

        print(
            f"\n岗位："
            f"{row['normalized_positionName']}"
        )

        print(
            f"区间："
            f"{row['year_transition']}"
        )

        print(
            f"招聘量："
            f"{row['from_job_posting_count']} "
            f"-> "
            f"{row['to_job_posting_count']}"
        )

        print(
            f"新增："
            f"{row['new_skills_top']}"
        )

        print(
            f"增强："
            f"{row['enhanced_skills_top']}"
        )

        print(
            f"稳定核心："
            f"{row['stable_core_skills_top']}"
        )

        print(
            f"减弱："
            f"{row['weakened_skills_top']}"
        )

        print(
            f"消失："
            f"{row['disappeared_skills_top']}"
        )


# ============================================================
# 17. 主程序
# ============================================================

def main():

    parser = argparse.ArgumentParser(
        description=(
            "所有岗位技能演变分析"
        )
    )

    parser.add_argument(
        "--input",
        type=str,
        default=str(
            DEFAULT_INPUT_FILE
        ),
        help=(
            "job_skill_yearly_result.xlsx"
        )
    )

    parser.add_argument(
        "--output",
        type=str,
        default=str(
            DEFAULT_OUTPUT_FILE
        ),
        help=(
            "输出文件"
        )
    )

    parser.add_argument(
        "--min-postings",
        type=int,
        default=(
            DEFAULT_MIN_POSTINGS
        ),
        help=(
            "岗位某年份最小招聘样本量，默认20"
        )
    )

    parser.add_argument(
        "--change-threshold",
        type=float,
        default=(
            DEFAULT_CHANGE_THRESHOLD
        ),
        help=(
            "普通增强/减弱阈值，默认0.05"
        )
    )

    parser.add_argument(
        "--strong-threshold",
        type=float,
        default=(
            DEFAULT_STRONG_THRESHOLD
        ),
        help=(
            "快速变化阈值，默认0.15"
        )
    )

    parser.add_argument(
        "--new-threshold",
        type=float,
        default=(
            DEFAULT_NEW_THRESHOLD
        ),
        help=(
            "新增/消失有效需求率阈值，默认0.05"
        )
    )

    parser.add_argument(
        "--core-threshold",
        type=float,
        default=(
            DEFAULT_CORE_THRESHOLD
        ),
        help=(
            "稳定核心需求率阈值，默认0.30"
        )
    )

    parser.add_argument(
        "--level-threshold",
        type=float,
        default=(
            DEFAULT_LEVEL_THRESHOLD
        ),
        help=(
            "要求强度变化阈值，默认0.30"
        )
    )

    args = parser.parse_args()

    print(
        "=" * 70
    )

    print(
        "所有岗位技能演变分析"
    )

    print(
        "=" * 70
    )

    print(
        f"输入："
        f"{Path(args.input).resolve()}"
    )

    print(
        f"最小岗位年度样本量："
        f"{args.min_postings}"
    )

    print(
        f"普通需求变化阈值："
        f"{args.change_threshold*100:.1f}个百分点"
    )

    print(
        f"快速需求变化阈值："
        f"{args.strong_threshold*100:.1f}个百分点"
    )

    # --------------------------------------------------------
    # A. 读取
    # --------------------------------------------------------

    skill_df, category_df, job_year_df = (
        load_input_data(
            args.input
        )
    )

    # --------------------------------------------------------
    # B. 可比较岗位年份
    # --------------------------------------------------------

    comparable_pairs = (
        build_comparable_year_pairs(
            job_year_df=job_year_df,
            min_postings=args.min_postings
        )
    )

    print(
        "\n满足样本量的岗位年份对："
        f"{int(comparable_pairs['sample_valid'].sum()):,}"
    )

    print(
        "样本不足年份对："
        f"{int((~comparable_pairs['sample_valid']).sum()):,}"
    )

    # --------------------------------------------------------
    # C. 具体技能演变
    # --------------------------------------------------------

    evolution_df = (
        build_skill_evolution(
            skill_df=skill_df,
            comparable_pairs=comparable_pairs,
            change_threshold=args.change_threshold,
            strong_threshold=args.strong_threshold,
            new_threshold=args.new_threshold,
            core_threshold=args.core_threshold,
            level_threshold=args.level_threshold
        )
    )

    print(
        "\n技能演变明细："
        f"{len(evolution_df):,}"
    )

    # --------------------------------------------------------
    # D. 技能类别演变
    # --------------------------------------------------------

    category_evolution_df = (
        build_category_evolution(
            category_df=category_df,
            comparable_pairs=comparable_pairs,
            change_threshold=args.change_threshold,
            strong_threshold=args.strong_threshold,
            new_threshold=args.new_threshold,
            core_threshold=args.core_threshold
        )
    )

    print(
        "技能类别演变明细："
        f"{len(category_evolution_df):,}"
    )

    # --------------------------------------------------------
    # E. 汇总
    # --------------------------------------------------------

    summary_df = (
        build_skill_evolution_summary(
            evolution_df
        )
    )

    job_summary_df = (
        build_job_summary(
            evolution_df,
            comparable_pairs
        )
    )

    # --------------------------------------------------------
    # F. 参数与质量
    # --------------------------------------------------------

    parameter_df = (
        build_parameter_sheet(
            min_postings=args.min_postings,
            change_threshold=args.change_threshold,
            strong_threshold=args.strong_threshold,
            new_threshold=args.new_threshold,
            core_threshold=args.core_threshold,
            level_threshold=args.level_threshold
        )
    )

    quality_df = (
        build_quality_report(
            comparable_pairs,
            evolution_df,
            category_evolution_df
        )
    )

    # --------------------------------------------------------
    # G. 保存
    # --------------------------------------------------------

    save_output(
        output_path=args.output,
        evolution_df=evolution_df,
        summary_df=summary_df,
        category_evolution_df=category_evolution_df,
        job_summary_df=job_summary_df,
        comparable_pairs=comparable_pairs,
        parameter_df=parameter_df,
        quality_df=quality_df
    )

    # --------------------------------------------------------
    # H. 示例
    # --------------------------------------------------------

    print_examples(
        job_summary_df
    )

    print(
        "\n" + "=" * 70
    )

    print(
        "所有岗位技能演变分析完成"
    )

    print(
        "=" * 70
    )

    print(
        "\n下一步可以直接使用："
    )

    print(
        "  1. 技能演变明细"
    )

    print(
        "  2. 岗位类别演变"
    )

    print(
        "  3. 岗位演变摘要"
    )

    print(
        "\n制作 Streamlit 岗位技能演变页面。"
    )


# ============================================================
# 18. 程序入口
# ============================================================

if __name__ == "__main__":

    try:

        main()

    except KeyboardInterrupt:

        print(
            "\n程序已被用户中断。"
        )

    except Exception as exc:

        print(
            "\n程序运行失败："
        )

        print(
            str(exc)
        )

        raise
