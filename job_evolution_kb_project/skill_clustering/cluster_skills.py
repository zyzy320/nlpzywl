# -*- coding: utf-8 -*-

"""
技能 K-means 聚类（独立版）

建议目录：

job_evolution_kb_project/
│
├─ skill_keyword_extractor/
│
├─ skill_vectorization/
│   └─ output/
│       ├─ skill_vectors.npz
│       ├─ skill_vector_metadata.csv
│       └─ skill_vector_result.xlsx
│
└─ skill_clustering/
    └─ cluster_skills.py

功能：
1. 读取 skill_vectors.npz
2. 读取 skill_vector_metadata.csv
3. 检查技能与向量是否一一对应
4. 测试不同 K：
   - Inertia / SSE（肘部法参考）
   - Silhouette Score（轮廓系数）
5. 默认固定K=12（经多轮评估确定的最优初始聚类数，后续可通过语义校正形成14类业务分类）
6. 使用 K-means 进行最终聚类
7. 为每个聚类寻找代表技能
8. 输出：
   - k_evaluation.csv
   - skill_cluster_mapping.csv
   - skill_clustering_result.xlsx
   - cluster_centers.npz

安装依赖：
    pip install scikit-learn pandas numpy openpyxl

运行（默认K=12）：
    python cluster_skills.py

手动覆盖默认K：
    python cluster_skills.py --k 8

修改 K 搜索范围（仅用于重新评估K时）：
    python cluster_skills.py --min-k 2 --max-k 20 --k 0  # 临时把K设为0触发评估
"""

import argparse
from pathlib import Path

import numpy as np
import pandas as pd


# ============================================================
# 1. 默认路径
# ============================================================

SCRIPT_DIR = Path(__file__).resolve().parent

DEFAULT_VECTOR_FILE = (
    SCRIPT_DIR.parent
    / "skill_vectorization"
    / "output"
    / "skill_vectors.npz"
)

DEFAULT_METADATA_FILE = (
    SCRIPT_DIR.parent
    / "skill_vectorization"
    / "output"
    / "skill_vector_metadata.csv"
)

DEFAULT_OUTPUT_DIR = (
    SCRIPT_DIR
    / "output"
)

RANDOM_STATE = 42


# ============================================================
# 2. 读取向量
# ============================================================

def load_vectors(vector_path):
    """
    读取 vectorize_skills.py 生成的 npz 文件。
    """

    vector_path = Path(vector_path)

    if not vector_path.exists():
        raise FileNotFoundError(
            f"\n找不到向量文件：\n{vector_path}\n"
            "请先运行 skill_vectorization/vectorize_skills.py"
        )

    data = np.load(
        vector_path,
        allow_pickle=True
    )

    required_keys = {
        "vectors",
        "skills"
    }

    missing = (
        required_keys
        - set(data.files)
    )

    if missing:
        raise ValueError(
            f"向量文件缺少字段：{missing}\n"
            f"当前字段：{data.files}"
        )

    vectors = np.asarray(
        data["vectors"],
        dtype=np.float32
    )

    skills = (
        data["skills"]
        .astype(str)
    )

    model_name = ""

    if "model_name" in data.files:
        model_value = data["model_name"]

        if len(model_value) > 0:
            model_name = str(
                model_value[0]
            )

    if vectors.ndim != 2:
        raise ValueError(
            f"vectors 应为二维矩阵，"
            f"当前 shape={vectors.shape}"
        )

    if len(skills) != len(vectors):
        raise ValueError(
            "技能数量与向量数量不一致："
            f"{len(skills)} != {len(vectors)}"
        )

    print("=" * 70)
    print("读取技能向量")
    print("=" * 70)

    print(
        f"向量文件：{vector_path}"
    )

    print(
        f"技能数量：{len(skills)}"
    )

    print(
        f"向量维度：{vectors.shape[1]}"
    )

    if model_name:
        print(
            f"向量模型：{model_name}"
        )

    return (
        vectors,
        skills,
        model_name
    )


# ============================================================
# 3. 读取技能元数据
# ============================================================

def load_metadata(
        metadata_path,
        skills
):
    """
    读取：
        skill
        frequency
        avg_level_score
        with_verb_count

    等元数据。

    如果文件不存在，则至少生成 skill 列，
    聚类本身仍然可以继续。
    """

    metadata_path = Path(
        metadata_path
    )

    if not metadata_path.exists():

        print(
            "\n警告：没有找到技能元数据文件。"
        )

        print(
            "将只使用 npz 中的技能名称进行聚类。"
        )

        return pd.DataFrame({
            "skill": skills
        })

    df = pd.read_csv(
        metadata_path,
        encoding="utf-8-sig"
    )

    if "skill" not in df.columns:
        raise ValueError(
            "skill_vector_metadata.csv "
            "中没有 skill 字段。"
        )

    df["skill"] = (
        df["skill"]
        .astype(str)
        .str.strip()
    )

    # --------------------------------------------------------
    # 非常重要：
    # 元数据必须按照 npz 中的 skills 顺序重新排列
    # --------------------------------------------------------

    skill_order = pd.DataFrame({
        "skill": skills,
        "_vector_index": np.arange(
            len(skills)
        )
    })

    merged = (
        skill_order
        .merge(
            df,
            on="skill",
            how="left"
        )
        .sort_values(
            "_vector_index"
        )
        .reset_index(
            drop=True
        )
    )

    if merged["skill"].isna().any():
        raise ValueError(
            "部分向量技能无法在元数据中找到。"
        )

    print(
        f"\n元数据记录数："
        f"{len(merged)}"
    )

    return merged


# ============================================================
# 4. 检查向量
# ============================================================

def check_vectors(vectors):
    """
    检查：
    1. NaN
    2. Inf
    3. 向量范数
    """

    print("\n" + "=" * 70)
    print("向量质量检查")
    print("=" * 70)

    if np.isnan(vectors).any():
        raise ValueError(
            "向量中存在 NaN。"
        )

    if np.isinf(vectors).any():
        raise ValueError(
            "向量中存在 Inf。"
        )

    norms = np.linalg.norm(
        vectors,
        axis=1
    )

    print(
        f"最小范数：{norms.min():.6f}"
    )

    print(
        f"最大范数：{norms.max():.6f}"
    )

    print(
        f"平均范数：{norms.mean():.6f}"
    )

    if np.allclose(
        norms,
        1.0,
        atol=1e-3
    ):
        print(
            "向量已归一化：正常。"
        )
    else:
        print(
            "提示：向量不是完全单位化，"
            "K-means仍可运行。"
        )


# ============================================================
# 5. K 值评估
# ============================================================

def evaluate_k(
        vectors,
        min_k=2,
        max_k=20
):
    """
    对多个 K 做聚类评估。

    输出：
    - inertia：SSE，供肘部法参考
    - silhouette_score：轮廓系数

    自动推荐：
    轮廓系数最高的 K。
    """

    from sklearn.cluster import KMeans
    from sklearn.metrics import (
        silhouette_score
    )

    n_samples = len(vectors)

    if n_samples < 3:
        raise ValueError(
            "样本少于3个，"
            "无法进行 K-means 聚类评估。"
        )

    min_k = max(
        2,
        int(min_k)
    )

    max_k = min(
        int(max_k),
        n_samples - 1
    )

    if min_k > max_k:
        raise ValueError(
            f"K 范围无效："
            f"{min_k} ~ {max_k}"
        )

    rows = []

    print("\n" + "=" * 70)
    print("评估 K 值")
    print("=" * 70)

    print(
        f"测试范围："
        f"K={min_k} ~ {max_k}"
    )

    for k in range(
        min_k,
        max_k + 1
    ):

        kmeans = KMeans(
            n_clusters=k,
            random_state=RANDOM_STATE,
            n_init=30
        )

        labels = kmeans.fit_predict(
            vectors
        )

        inertia = float(
            kmeans.inertia_
        )

        silhouette = float(
            silhouette_score(
                vectors,
                labels,
                metric="euclidean"
            )
        )

        rows.append({
            "k": k,
            "inertia": inertia,
            "silhouette_score": silhouette
        })

        print(
            f"K={k:>2} | "
            f"Inertia={inertia:>10.4f} | "
            f"Silhouette={silhouette:.4f}"
        )

    result_df = pd.DataFrame(
        rows
    )

    best_index = (
        result_df[
            "silhouette_score"
        ].idxmax()
    )

    recommended_k = int(
        result_df.loc[
            best_index,
            "k"
        ]
    )

    best_score = float(
        result_df.loc[
            best_index,
            "silhouette_score"
        ]
    )

    print("\n推荐 K：")
    print(
        f"K = {recommended_k}"
    )

    print(
        f"轮廓系数 = "
        f"{best_score:.4f}"
    )

    return (
        result_df,
        recommended_k
    )


# ============================================================
# 6. 最终 K-means
# ============================================================

def run_kmeans(
        vectors,
        n_clusters
):
    """
    使用指定 K 执行最终 K-means。
    """

    from sklearn.cluster import KMeans
    from sklearn.metrics import (
        silhouette_score
    )

    print("\n" + "=" * 70)
    print("执行最终 K-means")
    print("=" * 70)

    print(
        f"K = {n_clusters}"
    )

    model = KMeans(
        n_clusters=n_clusters,
        random_state=RANDOM_STATE,
        n_init=50
    )

    labels = model.fit_predict(
        vectors
    )

    score = silhouette_score(
        vectors,
        labels,
        metric="euclidean"
    )

    print(
        f"最终轮廓系数："
        f"{score:.4f}"
    )

    return (
        labels,
        model.cluster_centers_,
        float(score)
    )


# ============================================================
# 7. 计算技能与聚类中心相似度
# ============================================================

def calculate_center_similarity(
        vectors,
        labels,
        centers
):
    """
    为每个技能计算：
    它与所属聚类中心的余弦相似度。

    相似度越高，
    说明该技能越接近这个聚类的中心。
    """

    center_norms = np.linalg.norm(
        centers,
        axis=1,
        keepdims=True
    )

    normalized_centers = (
        centers
        /
        np.clip(
            center_norms,
            1e-12,
            None
        )
    )

    similarities = []

    for index, cluster_id in enumerate(
        labels
    ):

        sim = float(
            np.dot(
                vectors[index],
                normalized_centers[
                    cluster_id
                ]
            )
        )

        similarities.append(
            sim
        )

    return np.asarray(
        similarities
    )


# ============================================================
# 8. 构建技能聚类表
# ============================================================

def build_cluster_mapping(
        metadata_df,
        vectors,
        labels,
        centers
):
    """
    最终生成：

    skill
    frequency
    avg_level_score
    cluster_id
    cluster_center_similarity
    representative_skill
    """

    result = (
        metadata_df.copy()
    )

    if "_vector_index" in result.columns:
        result = result.drop(
            columns=[
                "_vector_index"
            ]
        )

    result[
        "cluster_id"
    ] = labels

    similarities = (
        calculate_center_similarity(
            vectors,
            labels,
            centers
        )
    )

    result[
        "cluster_center_similarity"
    ] = np.round(
        similarities,
        6
    )

    # --------------------------------------------------------
    # 每类选一个最靠近中心的技能作为代表技能
    # --------------------------------------------------------

    representative_map = {}

    for cluster_id in sorted(
        result[
            "cluster_id"
        ].unique()
    ):

        subset = result[
            result[
                "cluster_id"
            ] == cluster_id
        ]

        best_idx = (
            subset[
                "cluster_center_similarity"
            ].idxmax()
        )

        representative_map[
            cluster_id
        ] = result.loc[
            best_idx,
            "skill"
        ]

    result[
        "representative_skill"
    ] = (
        result[
            "cluster_id"
        ]
        .map(
            representative_map
        )
    )

    # 排序：
    # cluster_id -> 中心相似度
    result = (
        result
        .sort_values(
            [
                "cluster_id",
                "cluster_center_similarity"
            ],
            ascending=[
                True,
                False
            ]
        )
        .reset_index(
            drop=True
        )
    )

    return result


# ============================================================
# 9. 聚类摘要
# ============================================================

def build_cluster_summary(
        cluster_df
):
    """
    为每个 Cluster 输出：
    - 技能数量
    - 总招聘出现频率
    - 代表技能
    - 最靠近中心的技能
    - 高频技能
    """

    rows = []

    for cluster_id, group in (
        cluster_df.groupby(
            "cluster_id"
        )
    ):

        group_center = (
            group
            .sort_values(
                "cluster_center_similarity",
                ascending=False
            )
        )

        if "frequency" in group.columns:

            group_freq = (
                group
                .sort_values(
                    "frequency",
                    ascending=False
                )
            )

            total_frequency = int(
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

            group_freq = group

            total_frequency = np.nan

        center_skills = "；".join(
            group_center[
                "skill"
            ]
            .head(10)
            .astype(str)
            .tolist()
        )

        freq_skills = "；".join(
            group_freq[
                "skill"
            ]
            .head(10)
            .astype(str)
            .tolist()
        )

        representative = str(
            group[
                "representative_skill"
            ].iloc[0]
        )

        row = {
            "cluster_id":
                int(cluster_id),

            "representative_skill":
                representative,

            "skill_count":
                len(group),

            "total_frequency":
                total_frequency,

            "center_nearest_skills":
                center_skills,

            "high_frequency_skills":
                freq_skills,
        }

        # 如果元数据里有平均技能强度，
        # 顺便给出类内平均值
        if (
            "avg_level_score"
            in group.columns
        ):

            values = pd.to_numeric(
                group[
                    "avg_level_score"
                ],
                errors="coerce"
            )

            row[
                "mean_skill_level"
            ] = (
                round(
                    values.mean(),
                    4
                )
                if values.notna().any()
                else np.nan
            )

        rows.append(
            row
        )

    summary = pd.DataFrame(
        rows
    )

    return (
        summary
        .sort_values(
            "cluster_id"
        )
        .reset_index(
            drop=True
        )
    )


# ============================================================
# 10. 保存结果
# ============================================================

def save_results(
        output_dir,
        k_eval_df,
        cluster_df,
        cluster_summary_df,
        centers,
        selected_k,
        silhouette,
        model_name
):
    """
    保存所有聚类结果。
    """

    output_dir = Path(
        output_dir
    )

    output_dir.mkdir(
        parents=True,
        exist_ok=True
    )

    # --------------------------------------------------------
    # K值评估
    # --------------------------------------------------------

    k_csv = (
        output_dir
        / "k_evaluation.csv"
    )

    k_eval_df.to_csv(
        k_csv,
        index=False,
        encoding="utf-8-sig"
    )

    # --------------------------------------------------------
    # skill -> cluster 映射
    # --------------------------------------------------------

    mapping_csv = (
        output_dir
        / "skill_cluster_mapping.csv"
    )

    cluster_df.to_csv(
        mapping_csv,
        index=False,
        encoding="utf-8-sig"
    )

    # --------------------------------------------------------
    # 聚类中心
    # --------------------------------------------------------

    center_path = (
        output_dir
        / "cluster_centers.npz"
    )

    np.savez_compressed(
        center_path,
        centers=centers,
        selected_k=np.array(
            [selected_k]
        ),
        silhouette_score=np.array(
            [silhouette]
        )
    )

    # --------------------------------------------------------
    # Excel
    # --------------------------------------------------------

    excel_path = (
        output_dir
        / "skill_clustering_result.xlsx"
    )

    run_info = pd.DataFrame([
        {
            "指标": "唯一技能数",
            "数值": len(cluster_df)
        },
        {
            "指标": "最终K",
            "数值": selected_k
        },
        {
            "指标": "轮廓系数",
            "数值": round(
                silhouette,
                6
            )
        },
        {
            "指标": "向量模型",
            "数值": model_name
        },
    ])

    with pd.ExcelWriter(
        excel_path,
        engine="openpyxl"
    ) as writer:

        cluster_df.to_excel(
            writer,
            sheet_name="技能聚类结果",
            index=False
        )

        cluster_summary_df.to_excel(
            writer,
            sheet_name="聚类摘要",
            index=False
        )

        k_eval_df.to_excel(
            writer,
            sheet_name="K值评估",
            index=False
        )

        run_info.to_excel(
            writer,
            sheet_name="运行信息",
            index=False
        )

    print("\n" + "=" * 70)
    print("聚类结果保存完成")
    print("=" * 70)

    print(
        f"K值评估：\n"
        f"  {k_csv}"
    )

    print(
        f"\n技能聚类映射：\n"
        f"  {mapping_csv}"
    )

    print(
        f"\n聚类中心：\n"
        f"  {center_path}"
    )

    print(
        f"\nExcel结果：\n"
        f"  {excel_path}"
    )


# ============================================================
# 11. 打印聚类结果
# ============================================================

def print_cluster_summary(
        summary_df
):
    """
    在控制台快速查看每个聚类。
    """

    print("\n" + "=" * 70)
    print("聚类摘要")
    print("=" * 70)

    for _, row in (
        summary_df.iterrows()
    ):

        print(
            f"\nCluster "
            f"{int(row['cluster_id'])}"
        )

        print(
            f"代表技能："
            f"{row['representative_skill']}"
        )

        print(
            f"技能数量："
            f"{int(row['skill_count'])}"
        )

        print(
            "中心附近技能："
        )

        print(
            f"  "
            f"{row['center_nearest_skills']}"
        )


# ============================================================
# 12. 主程序
# ============================================================

def main():

    parser = argparse.ArgumentParser(
        description=(
            "技能向量 K-means 聚类"
        )
    )

    parser.add_argument(
        "--vectors",
        type=str,
        default=str(
            DEFAULT_VECTOR_FILE
        ),
        help=(
            "skill_vectors.npz 路径"
        )
    )

    parser.add_argument(
        "--metadata",
        type=str,
        default=str(
            DEFAULT_METADATA_FILE
        ),
        help=(
            "skill_vector_metadata.csv 路径"
        )
    )

    parser.add_argument(
        "--output-dir",
        type=str,
        default=str(
            DEFAULT_OUTPUT_DIR
        ),
        help=(
            "输出目录"
        )
    )

    parser.add_argument(
        "--min-k",
        type=int,
        default=2,
        help=(
            "自动评估最小K，默认2"
        )
    )

    parser.add_argument(
        "--max-k",
        type=int,
        default=20,
        help=(
            "自动评估最大K，默认20"
        )
    )

    parser.add_argument(
        "--k",
        type=int,
        default=12,
        help=(
            "手动指定最终K（默认固定为12，"
            "经多轮评估确定的最优初始聚类数）。"
            "设为0时触发K范围评估并选择最优K。"
        )
    )

    args = parser.parse_args()

    vector_path = Path(
        args.vectors
    ).resolve()

    metadata_path = Path(
        args.metadata
    ).resolve()

    output_dir = Path(
        args.output_dir
    ).resolve()

    print("=" * 70)
    print("技能 K-means 聚类")
    print("=" * 70)

    print(
        f"向量文件："
        f"{vector_path}"
    )

    print(
        f"元数据文件："
        f"{metadata_path}"
    )

    print(
        f"输出目录："
        f"{output_dir}"
    )

    # --------------------------------------------------------
    # A. 读取向量
    # --------------------------------------------------------

    vectors, skills, model_name = (
        load_vectors(
            vector_path
        )
    )

    # --------------------------------------------------------
    # B. 元数据
    # --------------------------------------------------------

    metadata_df = load_metadata(
        metadata_path,
        skills
    )

    # --------------------------------------------------------
    # C. 检查向量
    # --------------------------------------------------------

    check_vectors(
        vectors
    )

    # --------------------------------------------------------
    # D. 决定最终K
    # --------------------------------------------------------

    # 默认固定K=12（经多轮评估确定的最优初始聚类数）
    # 设为0时触发K范围评估并选择最优K
    if args.k == 0:
        print("\n" + "-" * 50)
        print("触发K范围评估（因为--k设为0）")
        print("-" * 50)
        k_eval_df, recommended_k = (
            evaluate_k(
                vectors=vectors,
                min_k=args.min_k,
                max_k=args.max_k
            )
        )
        selected_k = recommended_k
        print(
            f"\n使用自动推荐："
            f"K={selected_k}"
        )
    else:
        selected_k = int(args.k)
        if not (2 <= selected_k < len(vectors)):
            raise ValueError(
                f"手动K必须在 2 ~ {len(vectors)-1} 之间。"
            )
        print(
            f"\n使用固定K（经多轮评估确定）："
            f"K={selected_k}"
        )
        # 跳过K评估，生成空的k_eval_df
        k_eval_df = pd.DataFrame(columns=["k", "inertia", "silhouette_score"])

    # --------------------------------------------------------
    # F. 最终聚类
    # --------------------------------------------------------

    labels, centers, silhouette = (
        run_kmeans(
            vectors=vectors,
            n_clusters=selected_k
        )
    )

    # --------------------------------------------------------
    # G. 技能 -> cluster
    # --------------------------------------------------------

    cluster_df = (
        build_cluster_mapping(
            metadata_df=metadata_df,
            vectors=vectors,
            labels=labels,
            centers=centers
        )
    )

    # --------------------------------------------------------
    # H. 聚类摘要
    # --------------------------------------------------------

    summary_df = (
        build_cluster_summary(
            cluster_df
        )
    )

    # --------------------------------------------------------
    # I. 保存
    # --------------------------------------------------------

    save_results(
        output_dir=output_dir,
        k_eval_df=k_eval_df,
        cluster_df=cluster_df,
        cluster_summary_df=summary_df,
        centers=centers,
        selected_k=selected_k,
        silhouette=silhouette,
        model_name=model_name
    )

    # --------------------------------------------------------
    # J. 显示
    # --------------------------------------------------------

    print_cluster_summary(
        summary_df
    )

    print("\n" + "=" * 70)
    print("聚类全部完成")
    print("=" * 70)

    print(
        "\n下一步："
        "根据每个 Cluster 的技能列表人工命名技能类别，"
        "然后把 cluster_id 合并回原始技能明细，"
        "按年份计算技能类别和具体技能的变化。"
    )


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