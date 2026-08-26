# -*- coding: utf-8 -*-

"""
技能文本向量化（仅向量化，不做聚类）

目录示例：

job_evolution_kb_project/
│
├─ skill_keyword_extractor/
│   ├─ extract_skill_keywords_final.py
│   └─ 整理后_技能提取结果_final.xlsx
│
└─ skill_vectorization/
    ├─ vectorize_skills.py
    └─ 整理后_技能提取结果_final.xlsx

功能：
1. 读取 Excel 中“技能明细”Sheet
2. 只提取 skill 字段
3. 去除空值、重复技能
4. 使用 BAAI/bge-small-zh-v1.5 做文本向量化
5. 对向量进行归一化
6. 保存：
   - skill_vectors.npz
   - skill_vector_metadata.csv
   - skill_vector_result.xlsx

注意：
- 不把 verb 放入向量
- 不把 keyword 放入向量
- 不把 source_sentence 放入向量
- 不做 K-means 聚类
- 聚类单独放到 cluster_skills.py 中完成

安装依赖：
    pip install sentence-transformers pandas numpy openpyxl

运行：
    python vectorize_skills.py
"""

import argparse
from pathlib import Path

import numpy as np
import pandas as pd


# ============================================================
# 1. 默认配置
# ============================================================

SCRIPT_DIR = Path(__file__).resolve().parent
PROJECT_ROOT = SCRIPT_DIR.parent
PROCESSED_DIR = PROJECT_ROOT / "data" / "processed"

DEFAULT_INPUT_FILE = (
    PROCESSED_DIR
    / "整理后_技能提取结果_final.xlsx"
)

DEFAULT_OUTPUT_DIR = (
    SCRIPT_DIR
    / "output"
)

DEFAULT_MODEL_NAME = (
    "BAAI/bge-small-zh-v1.5"
)

DEFAULT_BATCH_SIZE = 64


# ============================================================
# 2. 加载 SentenceTransformer 模型
# ============================================================

def load_embedding_model(model_name):
    """
    加载文本向量模型。

    默认：
        BAAI/bge-small-zh-v1.5

    第一次运行时，如果本机没有模型，
    sentence-transformers 会自动下载。
    """

    try:
        from sentence_transformers import (
            SentenceTransformer
        )

    except ImportError as exc:

        raise ImportError(
            "\n缺少 sentence-transformers。\n"
            "请先安装：\n\n"
            "pip install sentence-transformers pandas numpy openpyxl\n"
        ) from exc

    print("=" * 70)
    print("加载文本向量模型")
    print("=" * 70)

    print(
        f"模型：{model_name}"
    )

    print(
        "如果是第一次运行，"
        "程序可能需要下载模型，请耐心等待..."
    )

    model = SentenceTransformer(
        model_name
    )

    print(
        "模型加载完成。\n"
    )

    return model


# ============================================================
# 3. 读取技能明细
# ============================================================

def load_skill_detail(input_path):
    """
    从技能提取结果中读取“技能明细”Sheet。
    """

    input_path = Path(
        input_path
    )

    if not input_path.exists():

        raise FileNotFoundError(
            f"\n找不到输入文件：\n"
            f"{input_path}\n\n"
            "请确认："
            "整理后_技能提取结果_final.xlsx "
            "已经放在 data/processed 文件夹中。"
        )

    suffix = (
        input_path.suffix.lower()
    )

    if suffix in {
        ".xlsx",
        ".xls"
    }:

        excel_file = pd.ExcelFile(
            input_path
        )

        print("=" * 70)
        print("读取技能提取结果")
        print("=" * 70)

        print(
            f"输入文件：{input_path}"
        )

        print(
            f"Sheet：{excel_file.sheet_names}"
        )

        if (
            "技能明细"
            not in excel_file.sheet_names
        ):

            raise ValueError(
                "\nExcel 中没有找到 "
                "'技能明细' Sheet。\n"
                f"当前 Sheet："
                f"{excel_file.sheet_names}"
            )

        df = pd.read_excel(
            input_path,
            sheet_name="技能明细"
        )

    elif suffix == ".csv":

        df = pd.read_csv(
            input_path,
            encoding="utf-8-sig"
        )

    else:

        raise ValueError(
            f"不支持的输入格式："
            f"{suffix}"
        )

    if "skill" not in df.columns:

        raise ValueError(
            "\n数据中没有 skill 字段。\n"
            f"当前字段："
            f"{list(df.columns)}"
        )

    print(
        f"\n技能明细总数："
        f"{len(df):,}"
    )

    print(
        f"字段："
        f"{list(df.columns)}"
    )

    return df


# ============================================================
# 4. 清洗技能名称
# ============================================================

def clean_skill(value):
    """
    只做基础文本清洗。

    不做 Java/JVM/JDK 等语义合并，
    避免破坏前面已经整理好的技能体系。
    """

    if pd.isna(value):
        return ""

    text = str(value).strip()

    if not text:
        return ""

    if text.lower() == "nan":
        return ""

    # 多个空格合并为一个
    text = " ".join(
        text.split()
    )

    return text


# ============================================================
# 5. 构建唯一技能表
# ============================================================

def build_unique_skill_table(
        detail_df
):
    """
    从技能明细中只取 skill，
    并去重。

    同时记录每个技能在原数据中出现多少次。
    """

    df = detail_df.copy()

    df["skill_clean"] = (
        df["skill"]
        .apply(clean_skill)
    )

    # 去空值
    df = df[
        df["skill_clean"] != ""
    ].copy()

    if df.empty:

        raise ValueError(
            "清洗后没有有效技能。"
        )

    # --------------------------------------------------------
    # 统计每个技能出现次数
    # --------------------------------------------------------

    frequency_df = (
        df["skill_clean"]
        .value_counts()
        .rename_axis("skill")
        .reset_index(name="frequency")
    )

    # --------------------------------------------------------
    # 如果有 level_score，
    # 顺便保存平均程度值，但不参与向量化
    # --------------------------------------------------------

    if "level_score" in df.columns:

        df["level_score_num"] = (
            pd.to_numeric(
                df["level_score"],
                errors="coerce"
            )
        )

        positive_df = df[
            df[
                "level_score_num"
            ].fillna(0) > 0
        ].copy()

        if not positive_df.empty:

            avg_level_df = (
                positive_df
                .groupby(
                    "skill_clean"
                )[
                    "level_score_num"
                ]
                .mean()
                .reset_index()
                .rename(
                    columns={
                        "skill_clean":
                            "skill",

                        "level_score_num":
                            "avg_level_score"
                    }
                )
            )

            frequency_df = (
                frequency_df
                .merge(
                    avg_level_df,
                    on="skill",
                    how="left"
                )
            )

    # --------------------------------------------------------
    # 如果有 verb，
    # 保存“有动词技能”出现次数
    # --------------------------------------------------------

    if "verb" in df.columns:

        verb_mask = (
            df["verb"]
            .fillna("")
            .astype(str)
            .str.strip()
            .ne("")
        )

        verb_count_df = (
            df.loc[
                verb_mask
            ]["skill_clean"]
            .value_counts()
            .rename_axis("skill")
            .reset_index(
                name="with_verb_count"
            )
        )

        frequency_df = (
            frequency_df
            .merge(
                verb_count_df,
                on="skill",
                how="left"
            )
        )

        frequency_df[
            "with_verb_count"
        ] = (
            frequency_df[
                "with_verb_count"
            ]
            .fillna(0)
            .astype(int)
        )

    # --------------------------------------------------------
    # 排序
    # --------------------------------------------------------

    frequency_df = (
        frequency_df
        .sort_values(
            [
                "frequency",
                "skill"
            ],
            ascending=[
                False,
                True
            ]
        )
        .reset_index(
            drop=True
        )
    )

    print("\n" + "=" * 70)
    print("技能去重")
    print("=" * 70)

    print(
        f"原始技能明细："
        f"{len(df):,}"
    )

    print(
        f"唯一技能数量："
        f"{len(frequency_df):,}"
    )

    print(
        "\n出现频率最高的 20 个技能："
    )

    for _, row in (
        frequency_df
        .head(20)
        .iterrows()
    ):

        print(
            f"  "
            f"{str(row['skill']):<25}"
            f"{int(row['frequency']):>7} 次"
        )

    return frequency_df


# ============================================================
# 6. 构造向量化文本
# ============================================================

def build_embedding_texts(
        unique_skill_df
):
    """
    向量化文本只使用 skill。

    正确：
        Python
        Java
        MySQL
        Spring Boot

    不使用：
        精通Python
        熟悉Java

    也不使用：
        source_sentence
        keyword
    """

    texts = (
        unique_skill_df[
            "skill"
        ]
        .astype(str)
        .tolist()
    )

    return texts


# ============================================================
# 7. 文本向量化
# ============================================================

def vectorize_skills(
        model,
        texts,
        batch_size=64
):
    """
    使用 SentenceTransformer
    将技能转成语义向量。
    """

    if not texts:

        raise ValueError(
            "没有可向量化的技能。"
        )

    print("\n" + "=" * 70)
    print("技能文本向量化")
    print("=" * 70)

    print(
        f"待向量化技能数量："
        f"{len(texts):,}"
    )

    print(
        f"Batch Size："
        f"{batch_size}"
    )

    vectors = model.encode(
        texts,

        batch_size=batch_size,

        show_progress_bar=True,

        # 非常重要：
        # 向量归一化后，
        # 后面可以直接用点积计算余弦相似度
        normalize_embeddings=True,

        convert_to_numpy=True
    )

    vectors = np.asarray(
        vectors,
        dtype=np.float32
    )

    print(
        "\n向量化完成。"
    )

    print(
        f"向量矩阵形状："
        f"{vectors.shape}"
    )

    print(
        f"技能数量："
        f"{vectors.shape[0]}"
    )

    print(
        f"每个技能向量维度："
        f"{vectors.shape[1]}"
    )

    return vectors


# ============================================================
# 8. 验证向量归一化
# ============================================================

def check_vector_norms(
        vectors
):
    """
    检查 normalize_embeddings=True
    是否正常生效。
    """

    norms = np.linalg.norm(
        vectors,
        axis=1
    )

    print("\n" + "=" * 70)
    print("向量归一化检查")
    print("=" * 70)

    print(
        f"向量范数最小值："
        f"{norms.min():.6f}"
    )

    print(
        f"向量范数最大值："
        f"{norms.max():.6f}"
    )

    print(
        f"向量范数平均值："
        f"{norms.mean():.6f}"
    )

    if np.allclose(
        norms,
        1.0,
        atol=1e-3
    ):

        print(
            "检查结果：正常，"
            "向量已完成归一化。"
        )

    else:

        print(
            "检查结果："
            "部分向量范数偏离1，"
            "建议检查模型输出。"
        )


# ============================================================
# 9. 简单相似度检查
# ============================================================

def similarity_search(
        query,
        model,
        vectors,
        skill_df,
        top_k=8
):
    """
    用于人工检查向量语义是否合理。
    不属于聚类。
    """

    query_vector = model.encode(
        [query],
        normalize_embeddings=True,
        convert_to_numpy=True
    )[0]

    # vectors 已归一化，
    # 点积即可得到 cosine similarity
    scores = (
        vectors
        @ query_vector
    )

    top_k = min(
        top_k,
        len(skill_df)
    )

    indices = (
        np.argsort(
            scores
        )[::-1][:top_k]
    )

    result = (
        skill_df.iloc[
            indices
        ][
            [
                col
                for col in [
                    "skill",
                    "frequency"
                ]
                if col
                in skill_df.columns
            ]
        ]
        .copy()
    )

    result[
        "similarity"
    ] = (
        scores[
            indices
        ]
    )

    return result


def print_similarity_check(
        model,
        vectors,
        skill_df
):
    """
    自动测试几个技能，
    看向量是否符合直觉。
    """

    test_queries = [
        "Python",
        "Java",
        "MySQL",
        "机器学习",
    ]

    print("\n" + "=" * 70)
    print("向量语义快速检查")
    print("=" * 70)

    for query in test_queries:

        result = similarity_search(
            query=query,
            model=model,
            vectors=vectors,
            skill_df=skill_df,
            top_k=6
        )

        print(
            f"\n查询技能："
            f"{query}"
        )

        for _, row in (
            result.iterrows()
        ):

            print(
                f"  "
                f"{str(row['skill']):<25}"
                f"相似度="
                f"{row['similarity']:.4f}"
            )


# ============================================================
# 10. 保存向量结果
# ============================================================

def save_results(
        output_dir,
        vectors,
        skill_df,
        model_name
):
    """
    保存3份结果：

    1. skill_vectors.npz
       真正的数值向量

    2. skill_vector_metadata.csv
       技能名称及频率等元数据

    3. skill_vector_result.xlsx
       方便人工查看
       不直接把512维全部写入Excel
    """

    output_dir = Path(
        output_dir
    )

    output_dir.mkdir(
        parents=True,
        exist_ok=True
    )

    # --------------------------------------------------------
    # 1. 保存 npz
    # --------------------------------------------------------

    npz_path = (
        output_dir
        / "skill_vectors.npz"
    )

    np.savez_compressed(
        npz_path,

        vectors=vectors,

        skills=(
            skill_df[
                "skill"
            ]
            .astype(str)
            .to_numpy()
        ),

        model_name=np.array(
            [model_name]
        )
    )

    # --------------------------------------------------------
    # 2. 保存元数据 CSV
    # --------------------------------------------------------

    metadata_path = (
        output_dir
        / "skill_vector_metadata.csv"
    )

    skill_df.to_csv(
        metadata_path,
        index=False,
        encoding="utf-8-sig"
    )

    # --------------------------------------------------------
    # 3. Excel说明文件
    # --------------------------------------------------------

    excel_path = (
        output_dir
        / "skill_vector_result.xlsx"
    )

    summary_df = pd.DataFrame(
        [
            {
                "指标":
                    "唯一技能数量",

                "数值":
                    len(skill_df)
            },

            {
                "指标":
                    "向量维度",

                "数值":
                    vectors.shape[1]
            },

            {
                "指标":
                    "模型",

                "数值":
                    model_name
            },

            {
                "指标":
                    "是否归一化",

                "数值":
                    "是"
            },

            {
                "指标":
                    "向量文件",

                "数值":
                    "skill_vectors.npz"
            },
        ]
    )

    with pd.ExcelWriter(
        excel_path,
        engine="openpyxl"
    ) as writer:

        skill_df.to_excel(
            writer,
            sheet_name="唯一技能",
            index=False
        )

        summary_df.to_excel(
            writer,
            sheet_name="向量化信息",
            index=False
        )

    print("\n" + "=" * 70)
    print("保存结果")
    print("=" * 70)

    print(
        f"向量文件：\n"
        f"  {npz_path}"
    )

    print(
        f"\n技能元数据：\n"
        f"  {metadata_path}"
    )

    print(
        f"\nExcel查看文件：\n"
        f"  {excel_path}"
    )

    return (
        npz_path,
        metadata_path,
        excel_path
    )


# ============================================================
# 11. 主程序
# ============================================================

def main():

    parser = argparse.ArgumentParser(
        description=(
            "技能文本向量化："
            "skill去重 + BGE向量化"
        )
    )

    parser.add_argument(
        "--input",
        type=str,
        default=str(
            DEFAULT_INPUT_FILE
        ),

        help=(
            "输入Excel路径。"
            "默认读取 data/processed 下的 "
            "整理后_技能提取结果_final.xlsx"
        )
    )

    parser.add_argument(
        "--output-dir",
        type=str,
        default=str(
            DEFAULT_OUTPUT_DIR
        ),

        help=(
            "输出文件夹，"
            "默认 skill_vectorization/output"
        )
    )

    parser.add_argument(
        "--model",
        type=str,
        default=(
            DEFAULT_MODEL_NAME
        ),

        help=(
            "SentenceTransformer "
            "模型名称"
        )
    )

    parser.add_argument(
        "--batch-size",
        type=int,
        default=(
            DEFAULT_BATCH_SIZE
        ),

        help=(
            "向量化 batch size"
        )
    )

    parser.add_argument(
        "--skip-check",
        action="store_true",

        help=(
            "跳过向量相似度"
            "快速检查"
        )
    )

    args = parser.parse_args()

    input_path = Path(
        args.input
    ).resolve()

    output_dir = Path(
        args.output_dir
    ).resolve()

    print("=" * 70)
    print("技能文本向量化")
    print("=" * 70)

    print(
        f"输入文件："
        f"{input_path}"
    )

    print(
        f"输出目录："
        f"{output_dir}"
    )

    # --------------------------------------------------------
    # A. 读取技能明细
    # --------------------------------------------------------

    detail_df = (
        load_skill_detail(
            input_path
        )
    )

    # --------------------------------------------------------
    # B. 去重得到唯一技能
    # --------------------------------------------------------

    unique_skill_df = (
        build_unique_skill_table(
            detail_df
        )
    )

    # --------------------------------------------------------
    # C. 只使用 skill 做向量文本
    # --------------------------------------------------------

    texts = (
        build_embedding_texts(
            unique_skill_df
        )
    )

    # --------------------------------------------------------
    # D. 加载BGE模型
    # --------------------------------------------------------

    embedding_model = (
        load_embedding_model(
            args.model
        )
    )

    # --------------------------------------------------------
    # E. 文本向量化
    # --------------------------------------------------------

    vectors = (
        vectorize_skills(
            model=embedding_model,

            texts=texts,

            batch_size=(
                args.batch_size
            )
        )
    )

    # --------------------------------------------------------
    # F. 检查向量归一化
    # --------------------------------------------------------

    check_vector_norms(
        vectors
    )

    # --------------------------------------------------------
    # G. 相似度快速检查
    # --------------------------------------------------------

    if not args.skip_check:

        print_similarity_check(
            model=embedding_model,

            vectors=vectors,

            skill_df=unique_skill_df
        )

    # --------------------------------------------------------
    # H. 保存
    # --------------------------------------------------------

    save_results(
        output_dir=output_dir,

        vectors=vectors,

        skill_df=unique_skill_df,

        model_name=args.model
    )

    print("\n" + "=" * 70)
    print("文本向量化全部完成")
    print("=" * 70)

    print(
        "\n注意："
        "本程序没有执行任何 K-means 聚类。"
    )

    print(
        "下一步请使用独立的 "
        "cluster_skills.py "
        "读取 output/skill_vectors.npz "
        "进行聚类。"
    )


# ============================================================
# 12. 程序入口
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