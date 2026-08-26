# -*- coding: utf-8 -*-

"""
技能类别语义校正
================

用途：
    对 K-means（固定K=12）聚类后的技能结果做规则校正，
    将12类初始聚类结果校正为14类可解释的业务技能类别。

输入：
    skill_clustering_result.xlsx（来自cluster_skills.py，K=12）

读取 Sheet：
    技能聚类结果

保留：
    cluster_id
    representative_skill
    cluster_center_similarity

新增：
    skill_category
    category_rule
    category_confidence

输出：
    skill_category_corrected.xlsx（最终14类业务技能分类）

输出 Sheet：
    1. 最终技能分类
    2. 技能类别汇总
    3. 待人工复核
    4. KMeans与最终类别对照

设计原则：
    - K-means 结果保留，不删除
    - 最终 skill_category 用规则进行语义校正
    - 无法明确分类的技能不乱归类
    - 后续岗位技能演变主要使用 skill_category
"""

from pathlib import Path
from collections import defaultdict

import pandas as pd


# ============================================================
# 1. 文件路径
# ============================================================

SCRIPT_DIR = Path(__file__).resolve().parent
PROJECT_ROOT = SCRIPT_DIR.parent
PROCESSED_DIR = PROJECT_ROOT / "data" / "processed"

INPUT_FILE = (
    SCRIPT_DIR
    / "output"
    / "skill_clustering_result.xlsx"
)

OUTPUT_FILE = (
    PROCESSED_DIR
    / "skill_category_corrected.xlsx"
)

SOURCE_SHEET = "技能聚类结果"


# ============================================================
# 2. 最终技能分类体系
# ============================================================

SKILL_CATEGORY_MAP = {

    # ========================================================
    # 01 编程语言
    # ========================================================

    "Java": "编程语言",
    "Python": "编程语言",
    "C": "编程语言",
    "C++": "编程语言",
    "C#": "编程语言",
    "Go": "编程语言",
    "PHP": "编程语言",
    "JavaScript": "编程语言",
    "TypeScript": "编程语言",
    "R": "编程语言",

    # ========================================================
    # 02 Java后端生态
    # ========================================================

    "JVM": "Java后端开发",
    "JDK": "Java后端开发",
    "Spring": "Java后端开发",
    "Spring Boot": "Java后端开发",
    "Spring MVC": "Java后端开发",
    "Spring Cloud": "Java后端开发",
    "Spring Cloud Alibaba": "Java后端开发",
    "MyBatis": "Java后端开发",
    "MyBatis Plus": "Java后端开发",
    "Hibernate": "Java后端开发",
    "Maven": "Java后端开发",
    "Gradle": "Java后端开发",
    "Tomcat": "Java后端开发",
    "Dubbo": "Java后端开发",

    # ========================================================
    # 03 Python生态
    # ========================================================

    "Pandas": "Python开发与数据处理",
    "NumPy": "Python开发与数据处理",
    "Django": "Python开发与数据处理",
    "Flask": "Python开发与数据处理",
    "FastAPI": "Python开发与数据处理",
    "Celery": "Python开发与数据处理",

    # ========================================================
    # 04 数据库
    # ========================================================

    "SQL": "数据库与存储",
    "MySQL": "数据库与存储",
    "Oracle": "数据库与存储",
    "PostgreSQL": "数据库与存储",
    "SQL Server": "数据库与存储",
    "SQLite": "数据库与存储",
    "MongoDB": "数据库与存储",
    "Redis": "数据库与存储",
    "Elasticsearch": "数据库与存储",
    "Neo4j": "数据库与存储",
    "ClickHouse": "数据库与存储",
    "GraphQL": "数据库与存储",

    # ========================================================
    # 05 大数据
    # ========================================================

    "Hadoop": "大数据技术",
    "Spark": "大数据技术",
    "Hive": "大数据技术",
    "HiveSQL": "大数据技术",
    "Flink": "大数据技术",
    "Kafka": "大数据技术",
    "HBase": "大数据技术",
    "MapReduce": "大数据技术",
    "HDFS": "大数据技术",
    "Storm": "大数据技术",

    # ========================================================
    # 06 数据分析 / BI
    # ========================================================

    "Excel": "数据分析与BI",
    "VLOOKUP": "数据分析与BI",
    "XLOOKUP": "数据分析与BI",
    "Power Query": "数据分析与BI",
    "Power BI": "数据分析与BI",
    "DAX": "数据分析与BI",
    "Tableau": "数据分析与BI",
    "FineBI": "数据分析与BI",
    "SPSS": "数据分析与BI",
    "SAS": "数据分析与BI",
    "数据分析": "数据分析与BI",
    "数据清洗": "数据分析与BI",
    "数据可视化": "数据分析与BI",
    "数据建模": "数据分析与BI",
    "统计分析": "数据分析与BI",
    "回归分析": "数据分析与BI",
    "A/B测试": "数据分析与BI",
    "商业分析": "数据分析与BI",
    "用户分析": "数据分析与BI",
    "运营分析": "数据分析与BI",

    # ========================================================
    # 07 AI / 机器学习 / 大模型
    # ========================================================

    "机器学习": "AI与机器学习",
    "深度学习": "AI与机器学习",
    "PyTorch": "AI与机器学习",
    "TensorFlow": "AI与机器学习",
    "Scikit-learn": "AI与机器学习",
    "NLP": "AI与机器学习",
    "计算机视觉": "AI与机器学习",
    "LLM": "AI与机器学习",
    "Transformer": "AI与机器学习",
    "BERT": "AI与机器学习",
    "GPT": "AI与机器学习",
    "RAG": "AI与机器学习",
    "GraphRAG": "AI与机器学习",
    "LangChain": "AI与机器学习",
    "LangGraph": "AI与机器学习",
    "Milvus": "AI与机器学习",
    "FAISS": "AI与机器学习",
    "Chroma": "AI与机器学习",
    "向量数据库": "AI与机器学习",
    "模型微调": "AI与机器学习",
    "LoRA": "AI与机器学习",

    # ========================================================
    # 08 前端
    # ========================================================

    "Vue": "前端开发",
    "React": "前端开发",
    "Angular": "前端开发",
    "HTML": "前端开发",
    "CSS": "前端开发",
    "Node.js": "前端开发",

    # ========================================================
    # 09 DevOps / 云原生
    # ========================================================

    "Linux": "DevOps与云原生",
    "Unix": "DevOps与云原生",
    "Shell": "DevOps与云原生",
    "Docker": "DevOps与云原生",
    "Kubernetes": "DevOps与云原生",
    "Git": "DevOps与云原生",
    "GitHub": "DevOps与云原生",
    "GitLab": "DevOps与云原生",
    "Jenkins": "DevOps与云原生",
    "CI/CD": "DevOps与云原生",
    "DevOps": "DevOps与云原生",
    "Nginx": "DevOps与云原生",

    # ========================================================
    # 10 云平台
    # ========================================================

    "AWS": "云平台",
    "Azure": "云平台",
    "阿里云": "云平台",
    "腾讯云": "云平台",
    "华为云": "云平台",

    # ========================================================
    # 11 消息队列 / 中间件
    # ========================================================

    "RabbitMQ": "消息与中间件",
    "RocketMQ": "消息与中间件",
    "Zookeeper": "消息与中间件",

    # ========================================================
    # 12 软件工程基础
    # ========================================================

    "微服务": "软件工程与架构",
    "分布式": "软件工程与架构",
    "多线程": "软件工程与架构",
    "高并发": "软件工程与架构",
    "并发编程": "软件工程与架构",
    "设计模式": "软件工程与架构",
    "数据结构": "软件工程与架构",
    "算法": "软件工程与架构",
    "RESTful API": "软件工程与架构",
    "HTTP": "软件工程与架构",
    "HTTPS": "软件工程与架构",
    "TCP/IP": "软件工程与架构",
    "TCP": "软件工程与架构",

    # ========================================================
    # 13 数据工程
    # ========================================================

    "ETL": "数据工程",
    "数据仓库": "数据工程",
    "数据湖": "数据工程",

    # ========================================================
    # 14 项目 / 产品 / 管理
    # ========================================================

    "项目管理": "项目与产品管理",
    "敏捷开发": "项目与产品管理",
    "产品设计": "项目与产品管理",
}


# ============================================================
# 3. 分类函数
# ============================================================

def classify_skill(skill):
    """
    返回：
        skill_category
        category_rule
        category_confidence
    """

    if pd.isna(skill):
        return (
            "待人工复核",
            "EMPTY",
            "low"
        )

    skill = str(skill).strip()

    if not skill:
        return (
            "待人工复核",
            "EMPTY",
            "low"
        )

    if skill in SKILL_CATEGORY_MAP:

        return (
            SKILL_CATEGORY_MAP[
                skill
            ],
            "EXACT_SKILL_MAP",
            "high"
        )

    # ----------------------------------------------
    # 少量兜底规则
    # ----------------------------------------------

    lower = skill.lower()

    if "spring" in lower:
        return (
            "Java后端开发",
            "KEYWORD_SPRING",
            "medium"
        )

    if (
        "sql" in lower
        or "database" in lower
        or "数据库" in skill
    ):
        return (
            "数据库与存储",
            "KEYWORD_DATABASE",
            "medium"
        )

    if (
        "机器学习" in skill
        or "深度学习" in skill
        or "大模型" in skill
        or "自然语言" in skill
    ):
        return (
            "AI与机器学习",
            "KEYWORD_AI",
            "medium"
        )

    if (
        "数据分析" in skill
        or "统计" in skill
        or "可视化" in skill
    ):
        return (
            "数据分析与BI",
            "KEYWORD_DATA_ANALYSIS",
            "medium"
        )

    return (
        "待人工复核",
        "UNMATCHED",
        "low"
    )


# ============================================================
# 4. 构建最终分类表
# ============================================================

def build_corrected_result(df):

    result = df.copy()

    categories = []
    rules = []
    confidences = []

    for skill in result[
        "skill"
    ]:

        category, rule, confidence = (
            classify_skill(
                skill
            )
        )

        categories.append(
            category
        )

        rules.append(
            rule
        )

        confidences.append(
            confidence
        )

    result[
        "skill_category"
    ] = categories

    result[
        "category_rule"
    ] = rules

    result[
        "category_confidence"
    ] = confidences

    return result


# ============================================================
# 5. 技能类别汇总
# ============================================================

def build_category_summary(
        corrected_df
):

    rows = []

    for category, group in (
        corrected_df.groupby(
            "skill_category"
        )
    ):

        if (
            "frequency"
            in group.columns
        ):

            frequency = (
                pd.to_numeric(
                    group[
                        "frequency"
                    ],
                    errors="coerce"
                )
                .fillna(0)
                .sum()
            )

        else:

            frequency = 0

        skills = "；".join(
            group["skill"]
            .astype(str)
            .tolist()
        )

        rows.append({
            "skill_category":
                category,

            "skill_count":
                len(group),

            "total_frequency":
                int(frequency),

            "skills":
                skills,
        })

    summary = pd.DataFrame(
        rows
    )

    return (
        summary
        .sort_values(
            [
                "skill_count",
                "total_frequency"
            ],
            ascending=[
                False,
                False
            ]
        )
        .reset_index(
            drop=True
        )
    )


# ============================================================
# 6. KMeans 与最终分类对照
# ============================================================

def build_cluster_category_cross(
        corrected_df
):

    if (
        "cluster_id"
        not in corrected_df.columns
    ):

        return pd.DataFrame()

    cross = (
        pd.crosstab(
            corrected_df[
                "cluster_id"
            ],
            corrected_df[
                "skill_category"
            ]
        )
        .reset_index()
    )

    return cross


# ============================================================
# 7. 主程序
# ============================================================

def main():

    print("=" * 70)
    print("技能类别语义校正")
    print("=" * 70)

    if not INPUT_FILE.exists():

        raise FileNotFoundError(
            f"\n找不到输入文件："
            f"{INPUT_FILE}\n\n"
            "请把 K=12 生成的 "
            "skill_clustering_result.xlsx "
            "放到和本程序同一个文件夹。"
        )

    xls = pd.ExcelFile(
        INPUT_FILE
    )

    if (
        SOURCE_SHEET
        not in xls.sheet_names
    ):

        raise ValueError(
            f"找不到 Sheet："
            f"{SOURCE_SHEET}\n"
            f"当前 Sheet："
            f"{xls.sheet_names}"
        )

    print(
        f"\n读取："
        f"{INPUT_FILE}"
    )

    df = pd.read_excel(
        INPUT_FILE,
        sheet_name=SOURCE_SHEET
    )

    if "skill" not in df.columns:

        raise ValueError(
            "输入表中缺少 skill 字段。"
        )

    print(
        f"技能数量："
        f"{len(df)}"
    )

    # ----------------------------------------------
    # 分类
    # ----------------------------------------------

    corrected_df = (
        build_corrected_result(
            df
        )
    )

    # ----------------------------------------------
    # 待人工复核
    # ----------------------------------------------

    review_df = (
        corrected_df[
            corrected_df[
                "skill_category"
            ]
            == "待人工复核"
        ]
        .copy()
        .reset_index(
            drop=True
        )
    )

    # ----------------------------------------------
    # 类别汇总
    # ----------------------------------------------

    summary_df = (
        build_category_summary(
            corrected_df
        )
    )

    # ----------------------------------------------
    # KMeans vs 最终分类
    # ----------------------------------------------

    cross_df = (
        build_cluster_category_cross(
            corrected_df
        )
    )

    # ----------------------------------------------
    # 保存
    # ----------------------------------------------

    OUTPUT_FILE.parent.mkdir(
        parents=True,
        exist_ok=True
    )

    with pd.ExcelWriter(
        OUTPUT_FILE,
        engine="openpyxl"
    ) as writer:

        corrected_df.to_excel(
            writer,
            sheet_name="最终技能分类",
            index=False
        )

        summary_df.to_excel(
            writer,
            sheet_name="技能类别汇总",
            index=False
        )

        review_df.to_excel(
            writer,
            sheet_name="待人工复核",
            index=False
        )

        if not cross_df.empty:

            cross_df.to_excel(
                writer,
                sheet_name="KMeans与最终类别对照",
                index=False
            )

    print(
        "\n" + "=" * 70
    )

    print(
        "技能类别校正完成"
    )

    print(
        "=" * 70
    )

    print(
        f"\n输出："
        f"{OUTPUT_FILE}"
    )

    print(
        f"\n最终类别数量："
        f"{corrected_df['skill_category'].nunique()}"
    )

    print(
        f"待人工复核技能："
        f"{len(review_df)}"
    )

    print(
        "\n类别统计："
    )

    for _, row in (
        summary_df.iterrows()
    ):

        print(
            f"  "
            f"{row['skill_category']:<20}"
            f"{int(row['skill_count']):>4} 个技能"
        )

    if len(review_df) > 0:

        print(
            "\n待复核技能："
        )

        for skill in (
            review_df[
                "skill"
            ]
            .astype(str)
            .tolist()
        ):

            print(
                f"  - {skill}"
            )

    print(
        "\n下一步："
        "确认最终技能类别后，"
        "把 skill_category 合并回招聘技能明细，"
        "开始做“岗位 × 年份 × 技能”的演变统计。"
    )


# ============================================================
# 8. 程序入口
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