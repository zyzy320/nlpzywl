# -*- coding: utf-8 -*-
"""将最新的岗位技能演化系统数据导入 MySQL。

示例：
    python import_system_data_to_db.py ^
        --host 117.72.113.94 ^
        --database zywl ^
        --user root ^
        --password "数据库密码"

密码优先建议通过环境变量 MYSQL_PASSWORD 传入。
"""

from __future__ import annotations

import argparse
import os
import subprocess
import tempfile
from pathlib import Path

import pandas as pd


PROJECT_ROOT = Path(__file__).resolve().parent
SYSTEM_FILE = PROJECT_ROOT / "data" / "processed" / "岗位技能演化系统数据.xlsx"


TABLE_SPECS = [
    (
        "job_evolution_skill_detail",
        0,
        {
            "position_name": "岗位",
            "start_year": "起始年份",
            "end_year": "结束年份",
            "evolution_range": "演变区间",
            "skill_name": "技能",
            "skill_category": "技能类别",
            "start_demand_rate": "起始需求率(%)",
            "end_demand_rate": "结束需求率(%)",
            "demand_change_pp": "需求变化(pp)",
            "start_level": "起始要求强度",
            "end_level": "结束要求强度",
            "level_change": "要求强度变化",
            "start_job_posting_count": "起始年岗位样本量",
            "end_job_posting_count": "结束年岗位样本量",
            "evolution_confidence": "演变置信度",
            "evolution_scope": "演变范围",
            "evolution_type": "演变类型",
            "demand_evolution": "需求演变类型",
            "level_evolution": "要求强度演变类型",
            "start_level_name": "起始要求程度",
            "end_level_name": "结束要求程度",
            "demand_change_display": "需求变化显示",
            "level_change_display": "强度变化显示",
            "visual_group": "视觉分组",
            "color_key": "颜色Key",
            "graph_importance": "图谱重要度",
            "graph_rank": "图谱排名",
            "default_graph_show": "默认图谱显示",
        },
    ),
    (
        "job_evolution_summary",
        1,
        {
            "position_name": "岗位",
            "start_year": "起始年份",
            "end_year": "结束年份",
            "evolution_range": "演变区间",
            "start_job_posting_count": "起始年岗位样本量",
            "end_job_posting_count": "结束年岗位样本量",
            "evolution_confidence": "演变置信度",
            "evolution_scope": "演变范围",
            "total_skill_count": "技能总数",
            "new_skill_count": "新增技能数",
            "enhanced_skill_count": "增强技能数",
            "stable_skill_count": "稳定技能数",
            "weakened_or_eliminated_skill_count": "弱化淘汰技能数",
            "avg_demand_change_pp": "平均需求变化(pp)",
            "enhanced_skills_top": "增强技能Top",
            "new_skills_top": "新增技能Top",
            "stable_skills_top": "稳定核心Top",
            "weakened_skills_top": "弱化技能Top",
            "to_enhance_skills_top": "要求强度提升Top",
            "start_raw_position_name": "起始代表原始岗位名称",
            "end_raw_position_name": "结束代表原始岗位名称",
            "raw_position_name_similarity": "岗位名称相似度",
            "position_name_evolution": "岗位名称演变",
        },
    ),
    (
        "job_evolution_year_overview",
        2,
        {
            "position_name": "岗位",
            "year_value": "年份",
            "job_posting_count": "招聘样本量",
            "representative_raw_position_name": "代表原始岗位名称",
            "raw_position_name_count": "原始岗位名称数",
            "capability_score": "岗位能力要求强度",
            "capability_level": "岗位能力等级",
            "skill_intensity": "技能要求强度",
            "advanced_skill_ratio": "高级技能占比(%)",
            "effective_skill_count": "有效技能数",
            "skill_category_count": "技能类别数",
        },
    ),
    (
        "job_evolution_category",
        3,
        {
            "position_name": "岗位",
            "start_year": "起始年份",
            "end_year": "结束年份",
            "evolution_range": "演变区间",
            "skill_category": "技能类别",
            "start_category_demand_rate": "起始类别需求率(%)",
            "end_category_demand_rate": "结束类别需求率(%)",
            "category_demand_change_pp": "类别需求变化(pp)",
            "category_evolution": "类别演变类型",
            "visual_group": "视觉分组",
            "color_key": "颜色Key",
        },
    ),
    (
        "job_position_name_mapping",
        4,
        {
            "original_position_name": "原始岗位名称",
            "standard_position_name": "标准岗位名称",
            "cleaned_position_name": "清洗岗位名称",
        },
    ),
    (
        "job_skill_yearly_detail",
        5,
        {
            "normalized_position_name": "normalized_positionName",
            "year_value": "year",
            "skill_name": "skill",
            "skill_category": "skill_category",
            "skill_posting_count": "skill_posting_count",
            "explicit_level_posting_count": "explicit_level_posting_count",
            "avg_level_score": "avg_level_score",
            "max_level_score": "max_level_score",
            "min_level_score": "min_level_score",
            "job_posting_count": "job_posting_count",
            "skill_demand_rate": "skill_demand_rate",
            "skill_demand_pct": "skill_demand_pct",
            "explicit_level_rate": "explicit_level_rate",
            "explicit_level_pct": "explicit_level_pct",
        },
    ),
    (
        "job_category_yearly_detail",
        6,
        {
            "normalized_position_name": "normalized_positionName",
            "year_value": "year",
            "skill_category": "skill_category",
            "category_posting_count": "category_posting_count",
            "unique_skill_count": "unique_skill_count",
            "job_posting_count": "job_posting_count",
            "category_demand_rate": "category_demand_rate",
            "category_demand_pct": "category_demand_pct",
        },
    ),
    (
        "job_evolution_legend",
        7,
        {
            "item_key": "项目",
            "description": "说明",
            "frontend_color_key": "前端颜色Key",
        },
    ),
    (
        "job_evolution_statistics",
        8,
        {
            "metric_name": "指标",
            "metric_value": "数值",
        },
    ),
]


def run_mysql(args: argparse.Namespace, sql: str) -> str:
    env = os.environ.copy()
    env["MYSQL_PWD"] = args.password
    command = [
        args.mysql,
        "--local-infile=1",
        "-h",
        args.host,
        "-P",
        str(args.port),
        "-u",
        args.user,
        "--default-character-set=utf8mb4",
        "-D",
        args.database,
        "-N",
        "-B",
        "-e",
        sql,
    ]
    result = subprocess.run(
        command,
        env=env,
        text=True,
        encoding="utf-8",
        capture_output=True,
    )
    if result.returncode != 0:
        raise RuntimeError(result.stderr.strip() or result.stdout.strip())
    return result.stdout.strip()


def ensure_confidence_columns(args: argparse.Namespace) -> None:
    required = {
        "job_evolution_skill_detail": {
            "evolution_confidence": "varchar(16)",
            "evolution_scope": "varchar(16)",
        },
        "job_evolution_summary": {
            "evolution_confidence": "varchar(16)",
            "evolution_scope": "varchar(16)",
            "start_raw_position_name": "varchar(255)",
            "end_raw_position_name": "varchar(255)",
            "raw_position_name_similarity": "decimal(8,4)",
            "position_name_evolution": "varchar(32)",
        },
        "job_evolution_year_overview": {
            "representative_raw_position_name": "varchar(255)",
            "raw_position_name_count": "int",
            "capability_score": "decimal(8,2)",
            "capability_level": "varchar(32)",
            "skill_intensity": "decimal(8,4)",
            "advanced_skill_ratio": "decimal(8,2)",
            "effective_skill_count": "int",
            "skill_category_count": "int",
        },
    }
    for table_name, columns in required.items():
        for column_name, sql_type in columns.items():
            exists_sql = (
                "SELECT COUNT(*) FROM information_schema.COLUMNS "
                f"WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = '{table_name}' "
                f"AND COLUMN_NAME = '{column_name}';"
            )
            exists = int(run_mysql(args, exists_sql) or 0)
            if not exists:
                run_mysql(
                    args,
                    f"ALTER TABLE {table_name} "
                    f"ADD COLUMN {column_name} {sql_type} NULL;",
                )


def build_import_frame(frame: pd.DataFrame, mapping: dict[str, str]) -> pd.DataFrame:
    missing = set(mapping.values()) - set(frame.columns)
    if missing:
        raise ValueError(f"Sheet 缺少字段：{sorted(missing)}")

    result = pd.DataFrame(
        {
            db_column: frame[source_column]
            for db_column, source_column in mapping.items()
        }
    )
    result.insert(0, "source_row_no", range(1, len(result) + 1))
    result = result.replace({True: 1, False: 0})
    return result


def import_one(
    args: argparse.Namespace,
    table_name: str,
    frame: pd.DataFrame,
    mapping: dict[str, str],
    temp_dir: Path,
) -> int:
    result = build_import_frame(frame, mapping)
    csv_path = temp_dir / f"{table_name}.csv"
    result.to_csv(
        csv_path,
        index=False,
        encoding="utf-8",
        na_rep="",
        lineterminator="\n",
    )

    columns = list(result.columns)
    escaped_path = csv_path.as_posix().replace("'", "''")
    sql = (
        f"START TRANSACTION; "
        f"DELETE FROM {table_name}; "
        f"LOAD DATA LOCAL INFILE '{escaped_path}' "
        f"INTO TABLE {table_name} "
        f"CHARACTER SET utf8mb4 "
        f"FIELDS TERMINATED BY ',' OPTIONALLY ENCLOSED BY '\"' "
        f"ESCAPED BY '\"' LINES TERMINATED BY '\\n' "
        f"IGNORE 1 LINES ({', '.join(columns)}); "
        f"COMMIT;"
    )
    run_mysql(args, sql)
    count = int(run_mysql(args, f"SELECT COUNT(*) FROM {table_name};") or 0)
    if count != len(result):
        raise RuntimeError(
            f"{table_name} 导入行数不一致：本地 {len(result)}，数据库 {count}"
        )
    return count


def to_db_value(value):
    """把 pandas/numpy 标量转换为 PyMySQL 可安全绑定的 Python 值。"""
    if pd.isna(value):
        return None
    if isinstance(value, pd.Timestamp):
        return value.to_pydatetime()
    if hasattr(value, "item") and not isinstance(value, (str, bytes)):
        try:
            return value.item()
        except (ValueError, AttributeError):
            pass
    return value


def import_all_batch(
    args: argparse.Namespace,
    input_path: Path,
) -> dict[str, int]:
    """通过参数化批量 INSERT 在一个事务内覆盖 9 张表。"""
    try:
        import pymysql
    except ImportError as exc:
        raise ImportError(
            "批量导入模式需要 pymysql，请先执行：pip install pymysql"
        ) from exc

    prepared = []
    with pd.ExcelFile(input_path) as excel_file:
        for table_name, sheet_index, mapping in TABLE_SPECS:
            frame = pd.read_excel(excel_file, sheet_name=sheet_index)
            result = build_import_frame(frame, mapping)
            prepared.append((table_name, result))

    connection = pymysql.connect(
        host=args.host,
        port=args.port,
        user=args.user,
        password=args.password,
        database=args.database,
        charset="utf8mb4",
        autocommit=False,
        connect_timeout=15,
        read_timeout=120,
        write_timeout=120,
    )
    imported = {}

    try:
        with connection.cursor() as cursor:
            # 删除任何数据前先完成全部表结构预检。
            for table_name, result in prepared:
                cursor.execute(f"SHOW COLUMNS FROM `{table_name}`")
                database_columns = {row[0] for row in cursor.fetchall()}
                missing = set(result.columns) - database_columns
                if missing:
                    raise RuntimeError(
                        f"{table_name} 缺少数据库字段：{sorted(missing)}"
                    )

            connection.begin()
            for table_name, result in prepared:
                columns = list(result.columns)
                quoted_columns = ", ".join(f"`{column}`" for column in columns)
                placeholders = ", ".join(["%s"] * len(columns))
                insert_sql = (
                    f"INSERT INTO `{table_name}` ({quoted_columns}) "
                    f"VALUES ({placeholders})"
                )

                cursor.execute(f"DELETE FROM `{table_name}`")
                rows = [
                    tuple(to_db_value(value) for value in row)
                    for row in result.itertuples(index=False, name=None)
                ]
                for start in range(0, len(rows), 500):
                    cursor.executemany(insert_sql, rows[start:start + 500])

                cursor.execute(f"SELECT COUNT(*) FROM `{table_name}`")
                count = int(cursor.fetchone()[0])
                if count != len(result):
                    raise RuntimeError(
                        f"{table_name} 导入行数不一致："
                        f"本地 {len(result)}，事务内数据库 {count}"
                    )
                imported[table_name] = count
                print(f"{table_name}: {count}")

        connection.commit()

        # 提交后再次验证，避免只验证到事务内的临时状态。
        with connection.cursor() as cursor:
            for table_name, expected in imported.items():
                cursor.execute(f"SELECT COUNT(*) FROM `{table_name}`")
                actual = int(cursor.fetchone()[0])
                if actual != expected:
                    raise RuntimeError(
                        f"{table_name} 提交后行数不一致："
                        f"预期 {expected}，实际 {actual}"
                    )
    except Exception:
        connection.rollback()
        raise
    finally:
        connection.close()

    return imported


def parse_args() -> argparse.Namespace:
    parser = argparse.ArgumentParser(description="导入岗位技能演化系统数据")
    parser.add_argument("--host", default=os.getenv("MYSQL_HOST", "127.0.0.1"))
    parser.add_argument("--port", type=int, default=int(os.getenv("MYSQL_PORT", "3306")))
    parser.add_argument("--user", default=os.getenv("MYSQL_USER", "root"))
    parser.add_argument("--password", default=os.getenv("MYSQL_PASSWORD", ""))
    parser.add_argument("--database", default=os.getenv("MYSQL_DATABASE", "zywl"))
    parser.add_argument(
        "--mysql",
        default=r"D:\MySQL\MySQL Server 8.0\bin\mysql.exe",
    )
    parser.add_argument(
        "--mode",
        choices=("batch", "local-infile"),
        default="batch",
        help="默认使用事务批量写入；local-infile 保留旧导入方式",
    )
    parser.add_argument("--input", default=str(SYSTEM_FILE))
    return parser.parse_args()


def main() -> None:
    args = parse_args()
    if not args.password:
        raise SystemExit("请通过 --password 或 MYSQL_PASSWORD 提供数据库密码")

    input_path = Path(args.input)
    if not input_path.exists():
        raise FileNotFoundError(input_path)

    run_mysql(args, "SELECT 1;")
    ensure_confidence_columns(args)

    if args.mode == "batch":
        imported = import_all_batch(args, input_path)
    else:
        with pd.ExcelFile(input_path) as excel_file:
            with tempfile.TemporaryDirectory(
                prefix="job_evolution_import_",
                dir=str(PROJECT_ROOT),
            ) as temp:
                temp_dir = Path(temp)
                imported = {}
                for table_name, sheet_index, mapping in TABLE_SPECS:
                    frame = pd.read_excel(
                        excel_file,
                        sheet_name=sheet_index,
                    )
                    count = import_one(
                        args,
                        table_name,
                        frame,
                        mapping,
                        temp_dir,
                    )
                    imported[table_name] = count
                    print(f"{table_name}: {count}")

    print("导入完成")
    for table_name, count in imported.items():
        print(f"{table_name}={count}")


if __name__ == "__main__":
    main()
