# -*- coding: utf-8 -*-

"""
所有岗位 × 年份 × 技能 年度统计
================================

用途：
    将以下三部分结果合并：

    1. 岗位归一化结果.xlsx
       Sheet: 岗位结果_归一化

    2. 整理后_技能提取结果_final.xlsx
       Sheet: 技能明细

    3. skill_category_corrected.xlsx
       Sheet: 最终技能分类

最终生成：
    job_skill_yearly_result.xlsx

输出 Sheet：
    1. 岗位技能明细
    2. 岗位年度统计
    3. 岗位技能年度统计
    4. 岗位类别年度统计
    5. 数据质量检查

核心指标：

技能需求率 =
    该岗位该年份“包含该技能”的招聘记录数
    /
    该岗位该年份招聘总记录数

技能类别需求率 =
    该岗位该年份“包含该技能类别”的招聘记录数
    /
    该岗位该年份招聘总记录数

平均要求强度：
    只对 level_score > 0 的记录计算均值

注意：
    你的 create_at 同时存在两种形式：

    2024-01-07 10:38:19
    2025

    因此不能直接 pd.to_datetime(create_at)，
    否则整数 2025 会被解析成 1970 年附近的时间。

本代码已专门处理该问题。
"""

import argparse
from pathlib import Path

import numpy as np
import pandas as pd


# ============================================================
# 1. 默认目录配置
# ============================================================

SCRIPT_DIR = Path(__file__).resolve().parent
PROJECT_ROOT = SCRIPT_DIR.parent
PROCESSED_DIR = PROJECT_ROOT / "data" / "processed"

DEFAULT_NORMALIZED_JOB_FILE = (
    PROCESSED_DIR
    / "岗位归一化结果.xlsx"
)

DEFAULT_SKILL_DETAIL_FILE = (
    PROCESSED_DIR
    / "整理后_技能提取结果_final.xlsx"
)

DEFAULT_SKILL_CATEGORY_FILE = (
    PROCESSED_DIR
    / "skill_category_corrected.xlsx"
)

DEFAULT_OUTPUT_FILE = (
    PROCESSED_DIR
    / "job_skill_yearly_result.xlsx"
)


# ============================================================
# 2. Sheet 名称
# ============================================================

JOB_SHEET = "岗位结果_归一化"
SKILL_DETAIL_SHEET = "技能明细"
SKILL_CATEGORY_SHEET = "最终技能分类"


# ============================================================
# 3. 时间段提取
# ============================================================

def period_code(year, month=None):
    """将日期转换为兼容现有整数年份字段的时间段编码。

    2026 年按真实月份拆分为：
        20261 = 2026 上半年
        20262 = 2026 下半年

    其他年份仍使用原四位年份编码。
    """
    year = int(year)
    if year == 2026 and month is not None:
        return 20261 if int(month) <= 6 else 20262
    return year


def is_valid_period_code(value):
    value = int(value)
    return 1900 <= value <= 2100 or value in {20261, 20262}

def extract_year(value):
    """
    从 create_at 中提取年度或半年度时间段编码。

    支持：
        datetime.datetime
        pandas.Timestamp
        "2024-01-07 10:38:19"
        "2024-01-07"
        2025
        "2025"

    特别处理：
        数值 2025 直接视为年份，
        不交给 pd.to_datetime()。
    """

    if pd.isna(value):
        return np.nan

    # --------------------------------------------------------
    # 1. pandas / datetime 对象
    # --------------------------------------------------------

    if isinstance(
        value,
        (
            pd.Timestamp,
        )
    ):
        return period_code(value.year, value.month)

    # Python datetime/date
    if hasattr(
        value,
        "year"
    ):
        try:
            year = period_code(value.year, getattr(value, "month", None))

            if is_valid_period_code(year):
                return year

        except Exception:
            pass

    # --------------------------------------------------------
    # 2. 整数 / 浮点数
    # --------------------------------------------------------

    if isinstance(
        value,
        (
            int,
            np.integer,
            float,
            np.floating,
        )
    ):

        try:
            number = int(
                value
            )

            # 直接是年份
            if 1900 <= number <= 2100:
                return number

        except Exception:
            pass

    # --------------------------------------------------------
    # 3. 字符串
    # --------------------------------------------------------

    text = str(
        value
    ).strip()

    if not text:
        return np.nan

    if (
        text.lower()
        == "nan"
    ):
        return np.nan

    # 纯四位年份
    if (
        len(text) == 4
        and text.isdigit()
    ):

        year = int(
            text
        )

        if is_valid_period_code(year):
            return year

    # 常规日期字符串
    dt = pd.to_datetime(
        text,
        errors="coerce",
        dayfirst=False
    )

    if pd.notna(
        dt
    ):

        year = int(
            dt.year
        )

        if (
            1900
            <= year
            <= 2100
        ):
            return period_code(dt.year, dt.month)

    return np.nan


# ============================================================
# 4. 读取岗位归一化结果
# ============================================================

def load_normalized_jobs(
        path
):
    path = Path(
        path
    )

    if not path.exists():

        raise FileNotFoundError(
            f"\n找不到岗位归一化文件：\n"
            f"{path}"
        )

    if path.suffix.lower() == ".csv":

        df = pd.read_csv(
            path,
            encoding="utf-8-sig",
        )

    else:

        xls = pd.ExcelFile(
            path
        )

        if (
            JOB_SHEET
            not in xls.sheet_names
        ):

            raise ValueError(
                f"\n岗位归一化文件中"
                f"没有 Sheet："
                f"{JOB_SHEET}\n"
                f"当前 Sheet："
                f"{xls.sheet_names}"
            )

        df = pd.read_excel(
            path,
            sheet_name=JOB_SHEET
        )

    required = {
        "positionName",
        "normalized_positionName",
        "create_at",
    }

    missing = (
        required
        - set(
            df.columns
        )
    )

    if missing:

        raise ValueError(
            f"\n岗位归一化表缺少字段："
            f"{sorted(missing)}"
        )

    # --------------------------------------------------------
    # 保留 DataFrame 原始行号
    #
    # 技能明细中的 row_index
    # 就是技能提取时原始岗位表的行号。
    #
    # 所以这里不用 id 连接，
    # 因为你的 id 并不是唯一值。
    # --------------------------------------------------------

    df = df.copy()

    df[
        "job_row_index"
    ] = np.arange(
        len(df)
    )

    # --------------------------------------------------------
    # 年份
    # --------------------------------------------------------

    df[
        "year"
    ] = (
        df[
            "create_at"
        ]
        .apply(
            extract_year
        )
    )

    print(
        "=" * 70
    )

    print(
        "读取岗位归一化数据"
    )

    print(
        "=" * 70
    )

    print(
        f"岗位记录："
        f"{len(df):,}"
    )

    print(
        f"归一化岗位数："
        f"{df['normalized_positionName'].nunique():,}"
    )

    print(
        "\n年份分布："
    )

    year_counts = (
        df["year"]
        .value_counts(
            dropna=False
        )
        .sort_index()
    )

    print(
        year_counts
    )

    return df


# ============================================================
# 5. 读取技能明细
# ============================================================

def load_skill_detail(
        path
):
    path = Path(
        path
    )

    if not path.exists():

        raise FileNotFoundError(
            f"\n找不到技能提取结果：\n"
            f"{path}"
        )

    xls = pd.ExcelFile(
        path
    )

    if (
        SKILL_DETAIL_SHEET
        not in xls.sheet_names
    ):

        raise ValueError(
            f"\n技能提取结果中"
            f"没有 Sheet："
            f"{SKILL_DETAIL_SHEET}"
        )

    df = pd.read_excel(
        path,
        sheet_name=SKILL_DETAIL_SHEET
    )

    required = {
        "row_index",
        "skill",
        "verb",
        "level_score",
    }

    missing = (
        required
        - set(
            df.columns
        )
    )

    if missing:

        raise ValueError(
            f"\n技能明细缺少字段："
            f"{sorted(missing)}"
        )

    df = df.copy()

    df[
        "row_index"
    ] = pd.to_numeric(
        df[
            "row_index"
        ],
        errors="coerce"
    )

    df[
        "level_score"
    ] = pd.to_numeric(
        df[
            "level_score"
        ],
        errors="coerce"
    )

    df[
        "skill"
    ] = (
        df[
            "skill"
        ]
        .fillna("")
        .astype(str)
        .str.strip()
    )

    df[
        "verb"
    ] = (
        df[
            "verb"
        ]
        .fillna("")
        .astype(str)
        .str.strip()
    )

    df = df[
        (
            df[
                "row_index"
            ]
            .notna()
        )
        &
        (
            df[
                "skill"
            ]
            .ne("")
        )
    ].copy()

    df[
        "row_index"
    ] = (
        df[
            "row_index"
        ]
        .astype(int)
    )

    print(
        "\n" + "=" * 70
    )

    print(
        "读取技能明细"
    )

    print(
        "=" * 70
    )

    print(
        f"技能明细："
        f"{len(df):,}"
    )

    print(
        f"唯一技能："
        f"{df['skill'].nunique():,}"
    )

    return df


# ============================================================
# 6. 读取最终技能分类
# ============================================================

def load_skill_categories(
        path
):
    path = Path(
        path
    )

    if not path.exists():

        raise FileNotFoundError(
            f"\n找不到最终技能分类文件：\n"
            f"{path}"
        )

    xls = pd.ExcelFile(
        path
    )

    if (
        SKILL_CATEGORY_SHEET
        not in xls.sheet_names
    ):

        raise ValueError(
            f"\n技能分类文件中"
            f"没有 Sheet："
            f"{SKILL_CATEGORY_SHEET}"
        )

    df = pd.read_excel(
        path,
        sheet_name=SKILL_CATEGORY_SHEET
    )

    required = {
        "skill",
        "skill_category",
    }

    missing = (
        required
        - set(
            df.columns
        )
    )

    if missing:

        raise ValueError(
            f"\n最终技能分类缺少字段："
            f"{sorted(missing)}"
        )

    keep_columns = [
        col
        for col in [
            "skill",
            "skill_category",
            "cluster_id",
            "representative_skill",
            "category_rule",
            "category_confidence",
        ]
        if col
        in df.columns
    ]

    df = df[
        keep_columns
    ].copy()

    df[
        "skill"
    ] = (
        df[
            "skill"
        ]
        .fillna("")
        .astype(str)
        .str.strip()
    )

    df = (
        df[
            df[
                "skill"
            ]
            .ne("")
        ]
        .drop_duplicates(
            subset=[
                "skill"
            ]
        )
        .reset_index(
            drop=True
        )
    )

    print(
        "\n" + "=" * 70
    )

    print(
        "读取最终技能分类"
    )

    print(
        "=" * 70
    )

    print(
        f"技能："
        f"{len(df):,}"
    )

    print(
        f"技能类别："
        f"{df['skill_category'].nunique():,}"
    )

    return df


# ============================================================
# 7. 构建岗位技能明细总表
# ============================================================

def build_job_skill_detail(
        jobs_df,
        skill_df,
        category_df
):
    """
    关联方式：

        skill_detail.row_index
            ↓
        jobs.job_row_index

    不使用 id 作为主连接键，
    因为实际数据中的 id 大量重复。
    """

    job_columns = [
        col
        for col in [
            "job_row_index",
            "id",
            "positionName",
            "cleaned_positionName",
            "normalized_positionName",
            "normalization_confidence",
            "rule_matched",
            "create_at",
            "year",
        ]
        if col
        in jobs_df.columns
    ]

    job_base = jobs_df[
        job_columns
    ].copy()

    detail = (
        skill_df
        .merge(
            job_base,
            left_on="row_index",
            right_on="job_row_index",
            how="left",
            validate="many_to_one"
        )
    )

    # --------------------------------------------------------
    # 加入技能类别
    # --------------------------------------------------------

    detail = (
        detail
        .merge(
            category_df,
            on="skill",
            how="left",
            validate="many_to_one"
        )
    )

    # --------------------------------------------------------
    # 没有技能类别的标出来
    # --------------------------------------------------------

    if (
        "skill_category"
        in detail.columns
    ):

        detail[
            "skill_category"
        ] = (
            detail[
                "skill_category"
            ]
            .fillna(
                "未分类"
            )
        )

    # --------------------------------------------------------
    # 有明确程度要求
    # --------------------------------------------------------

    detail[
        "has_level_requirement"
    ] = (
        detail[
            "level_score"
        ]
        .fillna(0)
        .gt(0)
    )

    # --------------------------------------------------------
    # 去除无法关联岗位/年份的数据
    # --------------------------------------------------------

    before = len(
        detail
    )

    detail = detail[
        (
            detail[
                "normalized_positionName"
            ]
            .notna()
        )
        &
        (
            detail[
                "normalized_positionName"
            ]
            .astype(str)
            .str.strip()
            .ne("")
        )
        &
        (
            detail[
                "year"
            ]
            .notna()
        )
    ].copy()

    detail[
        "year"
    ] = (
        detail[
            "year"
        ]
        .astype(int)
    )

    after = len(
        detail
    )

    print(
        "\n" + "=" * 70
    )

    print(
        "构建岗位技能明细"
    )

    print(
        "=" * 70
    )

    print(
        f"关联前技能明细："
        f"{before:,}"
    )

    print(
        f"有效岗位技能明细："
        f"{after:,}"
    )

    print(
        f"丢弃："
        f"{before - after:,}"
    )

    return detail


# ============================================================
# 8. 岗位年度招聘量统计
# ============================================================

def build_job_year_counts(
        jobs_df
):
    """
    denominator：
        某岗位某年份所有招聘记录数。

    注意：
        包括没有提取到技能的招聘记录。

    这样技能需求率的分母才是完整岗位招聘量。
    """

    valid = jobs_df[
        (
            jobs_df[
                "normalized_positionName"
            ]
            .notna()
        )
        &
        (
            jobs_df[
                "normalized_positionName"
            ]
            .astype(str)
            .str.strip()
            .ne("")
        )
        &
        (
            jobs_df[
                "year"
            ]
            .notna()
        )
    ].copy()

    valid[
        "year"
    ] = (
        valid[
            "year"
        ]
        .astype(int)
    )

    result = (
        valid
        .groupby(
            [
                "normalized_positionName",
                "year",
            ],
            as_index=False
        )
        .agg(
            job_posting_count=(
                "job_row_index",
                "nunique"
            )
        )
    )

    return result


# ============================================================
# 9. 岗位 × 年份 × 技能统计
# ============================================================

def build_job_skill_yearly(
        detail_df,
        job_year_counts
):
    """
    每一个：
        岗位 + 年份 + skill

    输出：
        技能招聘数
        技能需求率
        有明确要求动词的招聘数
        明确要求率
        平均要求强度
        最大要求强度
    """

    # --------------------------------------------------------
    # 同一招聘岗位同一个 skill 只计一次
    #
    # 如果同一行因异常出现重复，
    # 需求频率不能重复计数。
    #
    # level_score 取该招聘中最高值。
    # --------------------------------------------------------

    dedup = (
        detail_df
        .groupby(
            [
                "job_row_index",
                "normalized_positionName",
                "year",
                "skill",
                "skill_category",
            ],
            as_index=False,
            dropna=False
        )
        .agg(
            level_score=(
                "level_score",
                "max"
            ),

            has_level_requirement=(
                "has_level_requirement",
                "max"
            )
        )
    )

    # --------------------------------------------------------
    # 技能招聘数
    # --------------------------------------------------------

    skill_counts = (
        dedup
        .groupby(
            [
                "normalized_positionName",
                "year",
                "skill",
                "skill_category",
            ],
            as_index=False,
            dropna=False
        )
        .agg(
            skill_posting_count=(
                "job_row_index",
                "nunique"
            ),

            explicit_level_posting_count=(
                "has_level_requirement",
                "sum"
            ),
        )
    )

    # --------------------------------------------------------
    # 平均要求强度
    # 只统计 level_score > 0
    # --------------------------------------------------------

    positive = dedup[
        dedup[
            "level_score"
        ].fillna(0) > 0
    ].copy()

    if not positive.empty:

        level_stats = (
            positive
            .groupby(
                [
                    "normalized_positionName",
                    "year",
                    "skill",
                    "skill_category",
                ],
                as_index=False,
                dropna=False
            )
            .agg(
                avg_level_score=(
                    "level_score",
                    "mean"
                ),

                max_level_score=(
                    "level_score",
                    "max"
                ),

                min_level_score=(
                    "level_score",
                    "min"
                ),
            )
        )

        skill_counts = (
            skill_counts
            .merge(
                level_stats,
                on=[
                    "normalized_positionName",
                    "year",
                    "skill",
                    "skill_category",
                ],
                how="left"
            )
        )

    else:

        skill_counts[
            "avg_level_score"
        ] = np.nan

        skill_counts[
            "max_level_score"
        ] = np.nan

        skill_counts[
            "min_level_score"
        ] = np.nan

    # --------------------------------------------------------
    # 分母：岗位年度总招聘量
    # --------------------------------------------------------

    result = (
        skill_counts
        .merge(
            job_year_counts,
            on=[
                "normalized_positionName",
                "year",
            ],
            how="left",
            validate="many_to_one"
        )
    )

    # --------------------------------------------------------
    # 技能需求率
    # --------------------------------------------------------

    result[
        "skill_demand_rate"
    ] = (
        result[
            "skill_posting_count"
        ]
        /
        result[
            "job_posting_count"
        ]
    )

    # 百分比方便 Excel 人工查看
    result[
        "skill_demand_pct"
    ] = (
        result[
            "skill_demand_rate"
        ]
        * 100
    )

    # --------------------------------------------------------
    # 该技能出现时，有多少招聘明确写了程度动词
    # --------------------------------------------------------

    result[
        "explicit_level_rate"
    ] = (
        result[
            "explicit_level_posting_count"
        ]
        /
        result[
            "skill_posting_count"
        ]
    )

    result[
        "explicit_level_pct"
    ] = (
        result[
            "explicit_level_rate"
        ]
        * 100
    )

    # --------------------------------------------------------
    # 四舍五入
    # --------------------------------------------------------

    for col in [
        "skill_demand_rate",
        "explicit_level_rate",
        "avg_level_score",
        "max_level_score",
        "min_level_score",
    ]:

        if col in result.columns:

            result[
                col
            ] = (
                result[
                    col
                ]
                .round(6)
            )

    for col in [
        "skill_demand_pct",
        "explicit_level_pct",
    ]:

        result[
            col
        ] = (
            result[
                col
            ]
            .round(2)
        )

    # --------------------------------------------------------
    # 排序
    # --------------------------------------------------------

    result = (
        result
        .sort_values(
            [
                "normalized_positionName",
                "year",
                "skill_demand_rate",
                "skill",
            ],
            ascending=[
                True,
                True,
                False,
                True,
            ]
        )
        .reset_index(
            drop=True
        )
    )

    return result


# ============================================================
# 10. 岗位 × 年份 × 技能类别统计
# ============================================================

def build_job_category_yearly(
        detail_df,
        job_year_counts
):
    """
    一个招聘只要包含该类别中的任意技能，
    就认为该招聘要求了这个技能类别。

    例如：
        Java开发工程师
        一条招聘同时出现：
            Spring
            Spring Boot
            MyBatis

        都属于 Java后端开发。

        在类别需求统计中，
        这一条招聘只计 1 次，
        不能计 3 次。
    """

    category_postings = (
        detail_df[
            [
                "job_row_index",
                "normalized_positionName",
                "year",
                "skill_category",
            ]
        ]
        .drop_duplicates()
    )

    category_counts = (
        category_postings
        .groupby(
            [
                "normalized_positionName",
                "year",
                "skill_category",
            ],
            as_index=False
        )
        .agg(
            category_posting_count=(
                "job_row_index",
                "nunique"
            )
        )
    )

    # --------------------------------------------------------
    # 该岗位类别下有多少不同技能
    # --------------------------------------------------------

    category_skill_count = (
        detail_df
        .groupby(
            [
                "normalized_positionName",
                "year",
                "skill_category",
            ],
            as_index=False
        )
        .agg(
            unique_skill_count=(
                "skill",
                "nunique"
            )
        )
    )

    result = (
        category_counts
        .merge(
            category_skill_count,
            on=[
                "normalized_positionName",
                "year",
                "skill_category",
            ],
            how="left"
        )
        .merge(
            job_year_counts,
            on=[
                "normalized_positionName",
                "year",
            ],
            how="left",
            validate="many_to_one"
        )
    )

    result[
        "category_demand_rate"
    ] = (
        result[
            "category_posting_count"
        ]
        /
        result[
            "job_posting_count"
        ]
    )

    result[
        "category_demand_pct"
    ] = (
        result[
            "category_demand_rate"
        ]
        * 100
    ).round(2)

    result[
        "category_demand_rate"
    ] = (
        result[
            "category_demand_rate"
        ]
        .round(6)
    )

    result = (
        result
        .sort_values(
            [
                "normalized_positionName",
                "year",
                "category_demand_rate",
                "skill_category",
            ],
            ascending=[
                True,
                True,
                False,
                True,
            ]
        )
        .reset_index(
            drop=True
        )
    )

    return result


# ============================================================
# 11. 数据质量检查
# ============================================================

def build_quality_report(
        jobs_df,
        skill_df,
        category_df,
        detail_df,
        job_year_counts,
        job_skill_yearly
):
    """
    输出一些非常重要的数据质量指标。
    """

    valid_job_year = jobs_df[
        jobs_df[
            "year"
        ].notna()
    ]

    invalid_year_count = int(
        jobs_df[
            "year"
        ].isna()
        .sum()
    )

    unmatched_skill_rows = int(
        (
            detail_df[
                "skill_category"
            ]
            == "未分类"
        )
        .sum()
    )

    # row_index 是否越界
    invalid_row_index = int(
        (
            ~skill_df[
                "row_index"
            ]
            .isin(
                jobs_df[
                    "job_row_index"
                ]
            )
        )
        .sum()
    )

    # 需求率 > 1 理论上绝不应该出现
    demand_rate_over_one = int(
        (
            job_skill_yearly[
                "skill_demand_rate"
            ]
            > 1.000001
        )
        .sum()
    )

    stats = [
        {
            "指标":
                "岗位总记录数",
            "数值":
                len(jobs_df)
        },

        {
            "指标":
                "有效年份岗位记录数",
            "数值":
                len(valid_job_year)
        },

        {
            "指标":
                "无法识别年份的岗位记录数",
            "数值":
                invalid_year_count
        },

        {
            "指标":
                "归一化岗位数量",
            "数值":
                jobs_df[
                    "normalized_positionName"
                ]
                .nunique()
        },

        {
            "指标":
                "技能明细总数",
            "数值":
                len(skill_df)
        },

        {
            "指标":
                "有效岗位技能明细数",
            "数值":
                len(detail_df)
        },

        {
            "指标":
                "唯一技能数",
            "数值":
                skill_df[
                    "skill"
                ]
                .nunique()
        },

        {
            "指标":
                "最终技能分类表技能数",
            "数值":
                len(category_df)
        },

        {
            "指标":
                "未匹配技能类别明细数",
            "数值":
                unmatched_skill_rows
        },

        {
            "指标":
                "无效 row_index 明细数",
            "数值":
                invalid_row_index
        },

        {
            "指标":
                "岗位年度组合数量",
            "数值":
                len(job_year_counts)
        },

        {
            "指标":
                "岗位技能年度统计行数",
            "数值":
                len(job_skill_yearly)
        },

        {
            "指标":
                "技能需求率>1异常行数",
            "数值":
                demand_rate_over_one
        },
    ]

    # 年份分布
    for year, count in (
        jobs_df[
            "year"
        ]
        .dropna()
        .astype(int)
        .value_counts()
        .sort_index()
        .items()
    ):

        stats.append({
            "指标":
                f"{year}年岗位记录数",

            "数值":
                int(count)
        })

    return pd.DataFrame(
        stats
    )


# ============================================================
# 12. 保存结果
# ============================================================

def save_output(
        output_path,
        detail_df,
        job_year_counts,
        job_skill_yearly,
        job_category_yearly,
        quality_df
):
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
        "保存年度统计结果"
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

        # ----------------------------------------------------
        # 明细量较大，但当前 8 万左右可以放进 Excel
        # ----------------------------------------------------

        detail_df.to_excel(
            writer,
            sheet_name="岗位技能明细",
            index=False
        )

        job_year_counts.to_excel(
            writer,
            sheet_name="岗位年度统计",
            index=False
        )

        job_skill_yearly.to_excel(
            writer,
            sheet_name="岗位技能年度统计",
            index=False
        )

        job_category_yearly.to_excel(
            writer,
            sheet_name="岗位类别年度统计",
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
# 13. 控制台示例
# ============================================================

def print_examples(
        job_skill_yearly
):
    print(
        "\n" + "=" * 70
    )

    print(
        "结果示例"
    )

    print(
        "=" * 70
    )

    if (
        job_skill_yearly.empty
    ):
        print(
            "没有可显示的数据。"
        )
        return

    # 招聘量/技能数据较多的岗位前几个
    jobs = (
        job_skill_yearly[
            "normalized_positionName"
        ]
        .value_counts()
        .head(3)
        .index
        .tolist()
    )

    for job in jobs:

        print(
            f"\n岗位：{job}"
        )

        subset = (
            job_skill_yearly[
                job_skill_yearly[
                    "normalized_positionName"
                ]
                == job
            ]
            .sort_values(
                [
                    "year",
                    "skill_demand_rate"
                ],
                ascending=[
                    True,
                    False
                ]
            )
        )

        for year in sorted(
            subset[
                "year"
            ]
            .unique()
        ):

            print(
                f"\n  {year} 年 Top 10 技能："
            )

            top = (
                subset[
                    subset[
                        "year"
                    ]
                    == year
                ]
                .head(10)
            )

            for _, row in (
                top.iterrows()
            ):

                print(
                    f"    "
                    f"{str(row['skill']):<25}"
                    f"需求率="
                    f"{row['skill_demand_pct']:>6.2f}%  "
                    f"平均强度="
                    f"{row['avg_level_score']}"
                )


# ============================================================
# 14. 主程序
# ============================================================

def main():

    parser = argparse.ArgumentParser(
        description=(
            "构建所有岗位 × 年份 × 技能年度统计"
        )
    )

    parser.add_argument(
        "--jobs",
        type=str,
        default=str(
            DEFAULT_NORMALIZED_JOB_FILE
        ),
        help="岗位归一化结果.xlsx"
    )

    parser.add_argument(
        "--skills",
        type=str,
        default=str(
            DEFAULT_SKILL_DETAIL_FILE
        ),
        help="整理后_技能提取结果_final.xlsx"
    )

    parser.add_argument(
        "--categories",
        type=str,
        default=str(
            DEFAULT_SKILL_CATEGORY_FILE
        ),
        help="skill_category_corrected.xlsx"
    )

    parser.add_argument(
        "--output",
        type=str,
        default=str(
            DEFAULT_OUTPUT_FILE
        ),
        help="输出Excel"
    )

    args = parser.parse_args()

    print(
        "=" * 70
    )

    print(
        "所有岗位 × 年份 × 技能 年度统计"
    )

    print(
        "=" * 70
    )

    # --------------------------------------------------------
    # A. 读取三个输入
    # --------------------------------------------------------

    jobs_df = load_normalized_jobs(
        args.jobs
    )

    skill_df = load_skill_detail(
        args.skills
    )

    category_df = load_skill_categories(
        args.categories
    )

    # --------------------------------------------------------
    # B. 岗位技能明细
    # --------------------------------------------------------

    detail_df = (
        build_job_skill_detail(
            jobs_df,
            skill_df,
            category_df
        )
    )

    # --------------------------------------------------------
    # C. 岗位年度总量
    # --------------------------------------------------------

    job_year_counts = (
        build_job_year_counts(
            jobs_df
        )
    )

    print(
        "\n岗位 × 年份组合："
        f"{len(job_year_counts):,}"
    )

    # --------------------------------------------------------
    # D. 岗位技能年度统计
    # --------------------------------------------------------

    print(
        "\n正在统计岗位 × 年份 × 技能..."
    )

    job_skill_yearly = (
        build_job_skill_yearly(
            detail_df,
            job_year_counts
        )
    )

    print(
        "岗位技能年度统计："
        f"{len(job_skill_yearly):,} 行"
    )

    # --------------------------------------------------------
    # E. 岗位技能类别年度统计
    # --------------------------------------------------------

    print(
        "\n正在统计岗位 × 年份 × 技能类别..."
    )

    job_category_yearly = (
        build_job_category_yearly(
            detail_df,
            job_year_counts
        )
    )

    print(
        "岗位类别年度统计："
        f"{len(job_category_yearly):,} 行"
    )

    # --------------------------------------------------------
    # F. 数据质量
    # --------------------------------------------------------

    quality_df = (
        build_quality_report(
            jobs_df=jobs_df,
            skill_df=skill_df,
            category_df=category_df,
            detail_df=detail_df,
            job_year_counts=job_year_counts,
            job_skill_yearly=job_skill_yearly
        )
    )

    # --------------------------------------------------------
    # G. 保存
    # --------------------------------------------------------

    save_output(
        output_path=args.output,
        detail_df=detail_df,
        job_year_counts=job_year_counts,
        job_skill_yearly=job_skill_yearly,
        job_category_yearly=job_category_yearly,
        quality_df=quality_df
    )

    # --------------------------------------------------------
    # H. 示例
    # --------------------------------------------------------

    print_examples(
        job_skill_yearly
    )

    print(
        "\n" + "=" * 70
    )

    print(
        "年度统计全部完成"
    )

    print(
        "=" * 70
    )

    print(
        "\n下一步可以使用 "
        "'岗位技能年度统计' "
        "计算："
    )

    print(
        "新增 / 增强 / 稳定 / "
        "减弱 / 消失 技能。"
    )


# ============================================================
# 15. 程序入口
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
