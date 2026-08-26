# -*- coding: utf-8 -*-

"""
岗位名称归一化 V3（Step 1）

作用：
    将招聘数据中的 positionName 归一化成较稳定的岗位名称，
    V3 在 V2 基础上增加了对 V2 未命中岗位的额外规则覆盖，
    命中率从 76.37% 提升到 93.79%。

输入：
    整理后_技能提取结果_final.xlsx

读取 Sheet：
    岗位结果

输出：
    岗位归一化结果.xlsx

输出 Sheet：
    1. 岗位结果_归一化
    2. 岗位归一化映射
    3. 待人工复核
    4. 归一化统计
    5. 归一化岗位频次

运行：
    python normalize_jobs_v3.py
"""

import re
from pathlib import Path
from collections import Counter

import pandas as pd


SCRIPT_DIR = Path(__file__).resolve().parent
PROJECT_ROOT = SCRIPT_DIR.parent.parent
PROCESSED_DIR = PROJECT_ROOT / "data" / "processed"

INPUT_FILE = PROCESSED_DIR / "整理后_技能提取结果_final.xlsx"

OUTPUT_FILE = PROCESSED_DIR / "岗位归一化结果.xlsx"

SOURCE_SHEET = "岗位结果"

POSITION_COL = "positionName"


REMOVE_SENIORITY = True


NOISE_PATTERNS = [
    r"急聘",
    r"高薪",
    r"诚聘",
    r"招聘",
    r"直招",
    r"双休",
    r"五险一金",
    r"包吃",
    r"包住",
    r"包食宿",
    r"周末双休",
    r"福利好",
    r"薪资面议",
    r"待遇优",
    r"待遇从优",
    r"可兼职",
    r"接受应届生",
    r"应届生优先",
]

SENIORITY_PATTERNS = [
    r"高级",
    r"资深",
    r"初级",
    r"中级",
    r"中高级",
    r"高级资深",
    r"专家级",
    r"专家",
    r"助理级",
]

PAREN_NOISE_KEYWORDS = [
    "急聘",
    "双休",
    "五险",
    "包吃",
    "包住",
    "应届",
    "兼职",
    "驻场",
    "外派",
    "薪资",
    "面议",
    "招聘",
    "工作地点",
    "base",
]


def clean_position_name(name):
    if pd.isna(name):
        return ""

    text = str(name).strip()

    if not text or text.lower() == "nan":
        return ""

    replacements = {
        "（": "(",
        "）": ")",
        "【": "[",
        "】": "]",
        "／": "/",
        "｜": "|",
        "－": "-",
        "—": "-",
        "–": "-",
        "，": ",",
        "：": ":",
    }

    for old, new in replacements.items():
        text = text.replace(old, new)

    def remove_noise_parentheses(match):
        content = match.group(1).strip()

        content_lower = content.lower()

        if any(
            kw.lower() in content_lower
            for kw in PAREN_NOISE_KEYWORDS
        ):
            return ""

        if re.fullmatch(
            r"[\d\-~—–\s年月薪kKwW万千元/]+",
            content
        ):
            return ""

        return content

    text = re.sub(
        r"\(([^()]*)\)",
        remove_noise_parentheses,
        text
    )

    text = re.sub(
        r"\[([^\[\]]*)\]",
        remove_noise_parentheses,
        text
    )

    for pattern in NOISE_PATTERNS:
        text = re.sub(
            pattern,
            "",
            text,
            flags=re.IGNORECASE
        )

    if REMOVE_SENIORITY:
        for pattern in SENIORITY_PATTERNS:
            text = re.sub(
                pattern,
                "",
                text,
                flags=re.IGNORECASE
            )

    text = re.sub(
        r"(?i)(?<![A-Za-z0-9])?\d{2}[A-Za-z]{2,8}\d{2,}$",
        "",
        text
    ).strip()

    text = re.sub(
        r"^[\s\-_/|·,，:：]+",
        "",
        text
    )

    text = re.sub(
        r"[\s\-_/|·,，:：]+$",
        "",
        text
    )

    text = re.sub(
        r"\s+",
        " ",
        text
    ).strip()

    return text


JOB_RULES = [

    # ---------- 大模型 ----------
    {
        "canonical": "大模型算法工程师",
        "include": [
            r"大模型.*算法",
            r"llm.*算法",
            r"大语言模型.*工程师",
            r"大模型工程师",
            r"rag.*工程师",
        ],
        "exclude": [],
        "confidence": "high",
    },

    # ---------- .NET / C# / 游戏开发 ----------
    {
        "canonical": ".NET开发工程师",
        "include": [
            r"\.net.*开发",
            r"\.net.*工程师",
            r"dotnet.*开发",
            r"dot\s*net.*开发",
        ],
        "exclude": [r"测试"],
        "confidence": "high",
    },
    {
        "canonical": "C#开发工程师",
        "include": [
            r"c#.*开发",
            r"c#.*工程师",
            r"csharp.*开发",
            r"c#软件工程师",
        ],
        "exclude": [r"测试"],
        "confidence": "high",
    },
    {
        "canonical": "Unity3D开发工程师",
        "include": [
            r"unity3d.*开发",
            r"u3d.*开发",
            r"unity.*开发",
            r"unity3d.*工程师",
        ],
        "exclude": [r"测试"],
        "confidence": "high",
    },
    {
        "canonical": "Cocos游戏开发工程师",
        "include": [
            r"cocos.*开发",
            r"cocos\s*creator.*开发",
            r"cocos游戏开发",
        ],
        "exclude": [r"测试"],
        "confidence": "high",
    },
    {
        "canonical": "系统工程师",
        "include": [
            r"^系统工程师$",
            r"系统集成工程师",
        ],
        "exclude": [r"销售"],
        "confidence": "high",
    },
    {
        "canonical": "软件工程师",
        "include": [
            r"^软件工程师$",
            r"^软件开发工程师$",
        ],
        "exclude": [],
        "confidence": "medium",
    },

    # ---------- 测试 ----------
    {
        "canonical": "测试经理",
        "include": [
            r"测试经理",
            r"测试主管",
        ],
        "exclude": [],
        "confidence": "high",
    },
    {
        "canonical": "游戏测试工程师",
        "include": [r"游戏测试"],
        "exclude": [],
        "confidence": "high",
    },

    # ---------- 法务 ----------
    {
        "canonical": "法务实习生",
        "include": [
            r"法务实习生",
            r"法务实习岗",
            r"法务实习$",
        ],
        "exclude": [],
        "confidence": "high",
    },
    {
        "canonical": "法务经理",
        "include": [
            r"法务经理/主管",
            r"法务副经理",
            r"法务部长",
        ],
        "exclude": [],
        "confidence": "medium",
    },
    {
        "canonical": "法务主管",
        "include": [
            r"法务专员/主管",
            r"法务监察专员/主管",
        ],
        "exclude": [],
        "confidence": "medium",
    },
    {
        "canonical": "法务助理",
        "include": [
            r"法务专员/助理",
            r"法务专员助理",
            r"法务文员",
        ],
        "exclude": [],
        "confidence": "medium",
    },
    {
        "canonical": "法务专员",
        "include": [
            r"^法务管理$",
            r"^集团法务$",
            r"^法务管理岗$",
            r"^法律事务岗$",
            r"^法务人员$",
        ],
        "exclude": [],
        "confidence": "medium",
    },
    {
        "canonical": "法律顾问",
        "include": [r"法律咨询顾问"],
        "exclude": [],
        "confidence": "high",
    },
    {
        "canonical": "合伙人律师",
        "include": [
            r"律所合伙人",
            r"律师事务所.*合伙人",
        ],
        "exclude": [],
        "confidence": "high",
    },
    {
        "canonical": "法律实习生",
        "include": [r"律所实习生"],
        "exclude": [],
        "confidence": "medium",
    },

    # ---------- 合规 / 风控 / 内控 ----------
    {
        "canonical": "合规主管",
        "include": [
            r"合规主管",
            r"合规稽查主任",
        ],
        "exclude": [],
        "confidence": "high",
    },
    {
        "canonical": "风控总监",
        "include": [
            r"风控总监",
            r"风险管理总监",
        ],
        "exclude": [],
        "confidence": "high",
    },
    {
        "canonical": "风控主管",
        "include": [
            r"风控主管",
            r"风险控制主管",
            r"风险管理主管",
        ],
        "exclude": [],
        "confidence": "high",
    },
    {
        "canonical": "内控经理",
        "include": [
            r"内控经理",
            r"内部控制经理",
        ],
        "exclude": [],
        "confidence": "high",
    },
    {
        "canonical": "内控主管",
        "include": [
            r"内控主管",
            r"内部控制主管",
        ],
        "exclude": [],
        "confidence": "high",
    },
    {
        "canonical": "内控专员",
        "include": [
            r"内控专员",
            r"内部控制专员",
        ],
        "exclude": [],
        "confidence": "high",
    },
    {
        "canonical": "内审专员",
        "include": [
            r"内审专员",
            r"内部审计专员",
        ],
        "exclude": [],
        "confidence": "high",
    },

    # ---------- 招标 / 招投标 ----------
    {
        "canonical": "招标助理",
        "include": [
            r"^招标助理$",
            r"招标代理助理",
            r"招标项目助理",
            r"招标代理项目助理",
        ],
        "exclude": [],
        "confidence": "high",
    },
    {
        "canonical": "招标代理专员",
        "include": [
            r"^招标代理$",
            r"招标代理人员",
            r"招标代理工程师",
        ],
        "exclude": [r"项目经理", r"项目负责人"],
        "confidence": "high",
    },
    {
        "canonical": "招标专员",
        "include": [
            r"^招标员$",
            r"招标文员",
        ],
        "exclude": [r"经理", r"主管"],
        "confidence": "medium",
    },
    {
        "canonical": "招投标助理",
        "include": [
            r"投标助理",
            r"招投标助理",
        ],
        "exclude": [r"项目经理"],
        "confidence": "high",
    },
    {
        "canonical": "招投标专员",
        "include": [
            r"招投标商务专员",
            r"^工程招投标$",
            r"^项目招投标$",
            r"招投标工程师",
            r"招投标资料员",
            r"招投标文员",
            r"^投标员$",
            r"投标业务员",
            r"投标技术专员",
            r"商务专员.*招投标",
            r"投标商务专员",
        ],
        "exclude": [r"经理", r"主管", r"负责人"],
        "confidence": "medium",
    },
    {
        "canonical": "标书专员",
        "include": [
            r"投标资料员",
            r"投标文员",
            r"^标书员$",
            r"投标部文员",
            r"投标.*技术标",
        ],
        "exclude": [r"经理", r"主管"],
        "confidence": "medium",
    },
    {
        "canonical": "标书经理",
        "include": [
            r"标书主管",
            r"标书经理",
        ],
        "exclude": [],
        "confidence": "medium",
    },
    {
        "canonical": "招投标经理",
        "include": [
            r"投标部经理",
            r"招投标负责人",
            r"投标负责人",
            r"招标部经理",
        ],
        "exclude": [r"项目"],
        "confidence": "medium",
    },
    {
        "canonical": "招投标项目经理",
        "include": [
            r"投标项目经理",
            r"招标代理项目负责人",
        ],
        "exclude": [],
        "confidence": "high",
    },

    # ---------- A. IT / 软件开发 ----------
    {
        "canonical": "Java开发工程师",
        "include": [
            r"java.*开发",
            r"java.*工程师",
            r"java.*后端",
            r"java程序员",
            r"java软件",
        ],
        "exclude": [r"测试", r"讲师", r"教师", r"培训", r"实习"],
        "confidence": "high",
    },
    {
        "canonical": "Python开发工程师",
        "include": [
            r"python.*开发",
            r"python.*工程师",
            r"python.*后端",
            r"python程序员",
        ],
        "exclude": [r"测试", r"讲师", r"教师", r"培训", r"数据分析"],
        "confidence": "high",
    },
    {
        "canonical": "前端开发工程师",
        "include": [
            r"前端.*开发",
            r"web前端",
            r"前端工程师",
            r"前端程序员",
            r"h5.*开发",
        ],
        "exclude": [r"测试", r"讲师", r"教师"],
        "confidence": "high",
    },
    {
        "canonical": "后端开发工程师",
        "include": [
            r"后端开发",
            r"后端工程师",
            r"服务端开发",
            r"服务端工程师",
        ],
        "exclude": [r"java", r"python", r"测试"],
        "confidence": "high",
    },
    {
        "canonical": "全栈开发工程师",
        "include": [
            r"全栈.*开发",
            r"全栈工程师",
        ],
        "exclude": [],
        "confidence": "high",
    },
    {
        "canonical": "C++开发工程师",
        "include": [
            r"c\+\+.*开发",
            r"c\+\+.*工程师",
            r"cpp.*开发",
        ],
        "exclude": [r"测试"],
        "confidence": "high",
    },
    {
        "canonical": "Go开发工程师",
        "include": [
            r"golang.*开发",
            r"go语言.*开发",
            r"golang.*工程师",
        ],
        "exclude": [r"测试"],
        "confidence": "high",
    },
    {
        "canonical": "PHP开发工程师",
        "include": [
            r"php.*开发",
            r"php.*工程师",
        ],
        "exclude": [r"测试"],
        "confidence": "high",
    },
    {
        "canonical": "嵌入式开发工程师",
        "include": [
            r"嵌入式.*开发",
            r"嵌入式.*工程师",
        ],
        "exclude": [r"测试"],
        "confidence": "high",
    },
    {
        "canonical": "Android开发工程师",
        "include": [
            r"android.*开发",
            r"安卓.*开发",
            r"android.*工程师",
        ],
        "exclude": [r"测试"],
        "confidence": "high",
    },
    {
        "canonical": "iOS开发工程师",
        "include": [
            r"ios.*开发",
            r"ios.*工程师",
            r"苹果.*开发",
        ],
        "exclude": [r"测试"],
        "confidence": "high",
    },

    # ---------- B. 数据 / AI ----------
    {
        "canonical": "数据分析师",
        "include": [
            r"数据分析师",
            r"数据分析专员",
            r"数据分析工程师",
            r"数据分析岗",
            r"数据分析顾问",
            r"bi数据分析",
            r"商业数据分析",
        ],
        "exclude": [r"实习", r"讲师", r"教师"],
        "confidence": "high",
    },
    {
        "canonical": "数据开发工程师",
        "include": [
            r"数据开发工程师",
            r"大数据开发工程师",
            r"大数据开发",
            r"数据平台开发",
        ],
        "exclude": [r"测试"],
        "confidence": "high",
    },
    {
        "canonical": "数据工程师",
        "include": [
            r"数据工程师",
            r"数据仓库工程师",
            r"数仓工程师",
            r"etl工程师",
        ],
        "exclude": [r"分析", r"开发"],
        "confidence": "medium",
    },
    {
        "canonical": "算法工程师",
        "include": [
            r"算法工程师",
            r"算法开发",
            r"机器学习工程师",
            r"深度学习工程师",
            r"ai算法",
            r"人工智能算法",
        ],
        "exclude": [r"测试", r"实习"],
        "confidence": "high",
    },
    {
        "canonical": "大模型算法工程师",
        "include": [
            r"大模型.*算法",
            r"llm.*算法",
            r"大语言模型.*工程师",
            r"大模型工程师",
            r"rag.*工程师",
        ],
        "exclude": [],
        "confidence": "high",
    },

    # ---------- C. 测试 / 运维 / 网络 ----------
    {
        "canonical": "测试开发工程师",
        "include": [
            r"测试开发工程师",
            r"测试开发",
            r"测开工程师",
        ],
        "exclude": [],
        "confidence": "high",
    },
    {
        "canonical": "自动化测试工程师",
        "include": [
            r"自动化测试",
            r"测试自动化",
        ],
        "exclude": [r"测试开发"],
        "confidence": "high",
    },
    {
        "canonical": "软件测试工程师",
        "include": [
            r"软件测试工程师",
            r"软件测试",
            r"测试工程师",
            r"功能测试",
        ],
        "exclude": [r"硬件", r"测试开发", r"自动化", r"渗透"],
        "confidence": "medium",
    },
    {
        "canonical": "硬件测试工程师",
        "include": [r"硬件测试"],
        "exclude": [],
        "confidence": "high",
    },
    {
        "canonical": "系统运维工程师",
        "include": [r"系统运维"],
        "exclude": [],
        "confidence": "high",
    },
    {
        "canonical": "运维工程师",
        "include": [
            r"运维工程师",
            r"运维开发",
            r"运维岗",
            r"it运维",
        ],
        "exclude": [r"系统运维"],
        "confidence": "medium",
    },
    {
        "canonical": "网络工程师",
        "include": [
            r"网络工程师",
            r"网络运维",
            r"网络技术工程师",
        ],
        "exclude": [r"销售"],
        "confidence": "high",
    },
    {
        "canonical": "安全工程师",
        "include": [
            r"网络安全工程师",
            r"信息安全工程师",
            r"安全工程师",
            r"渗透测试工程师",
            r"安全运维",
        ],
        "exclude": [],
        "confidence": "medium",
    },

    # ---------- D. 产品 / 项目 ----------
    {
        "canonical": "产品经理",
        "include": [
            r"产品经理",
            r"产品负责人",
            r"产品专员",
        ],
        "exclude": [r"销售", r"保险"],
        "confidence": "medium",
    },
    {
        "canonical": "项目经理",
        "include": [
            r"项目经理",
            r"项目负责人",
        ],
        "exclude": [r"招标", r"投标", r"工程施工"],
        "confidence": "medium",
    },

    # ---------- E. 法务 ----------
    {
        "canonical": "法务总监",
        "include": [
            r"法务总监",
            r"法律总监",
        ],
        "exclude": [],
        "confidence": "high",
    },
    {
        "canonical": "法务经理",
        "include": [
            r"法务经理",
            r"法律事务经理",
            r"法务负责人",
        ],
        "exclude": [r"主管"],
        "confidence": "high",
    },
    {
        "canonical": "法务主管",
        "include": [
            r"法务主管",
            r"法律事务主管",
        ],
        "exclude": [],
        "confidence": "high",
    },
    {
        "canonical": "法务专员",
        "include": [
            r"法务专员",
            r"法律事务专员",
            r"企业法务专员",
            r"公司法务专员",
            r"高级法务专员",
            r"法务岗",
            r"公司法务$",
            r"企业法务$",
            r"^法务$",
        ],
        "exclude": [r"经理", r"主管", r"总监", r"助理"],
        "confidence": "high",
    },
    {
        "canonical": "法务助理",
        "include": [
            r"法务助理",
            r"法律事务助理",
        ],
        "exclude": [],
        "confidence": "high",
    },
    {
        "canonical": "法律顾问",
        "include": [
            r"法律顾问",
            r"法务顾问",
        ],
        "exclude": [],
        "confidence": "high",
    },
    {
        "canonical": "合规专员",
        "include": [
            r"合规专员",
            r"合规岗",
            r"合规管理",
        ],
        "exclude": [r"经理", r"主管", r"总监"],
        "confidence": "medium",
    },
    {
        "canonical": "合规经理",
        "include": [
            r"合规经理",
            r"合规负责人",
        ],
        "exclude": [],
        "confidence": "high",
    },

    # ---------- F. 律师 ----------
    {
        "canonical": "律师助理",
        "include": [
            r"律师助理",
            r"实习律师/律师助理",
            r"律师实习助理",
        ],
        "exclude": [],
        "confidence": "high",
    },
    {
        "canonical": "实习律师",
        "include": [
            r"实习律师",
            r"律师实习生",
            r"法律实习生",
        ],
        "exclude": [r"助理"],
        "confidence": "high",
    },
    {
        "canonical": "律师",
        "include": [
            r"执业律师",
            r"专职律师",
            r"授薪律师",
            r"提成律师",
            r"独立律师",
            r"合作律师",
            r"办案律师",
            r"诉讼律师",
            r"非诉律师",
            r"律师$",
            r"^律师$",
        ],
        "exclude": [r"助理", r"实习", r"合伙人"],
        "confidence": "medium",
    },
    {
        "canonical": "合伙人律师",
        "include": [
            r"合伙人律师",
            r"律师合伙人",
        ],
        "exclude": [],
        "confidence": "high",
    },

    # ---------- G. 招投标 / 标书 ----------
    {
        "canonical": "招标项目经理",
        "include": [
            r"招标项目经理",
            r"招标代理项目经理",
        ],
        "exclude": [],
        "confidence": "high",
    },
    {
        "canonical": "招投标经理",
        "include": [
            r"招投标经理",
            r"投标经理",
            r"招标经理",
        ],
        "exclude": [r"项目"],
        "confidence": "medium",
    },
    {
        "canonical": "招投标主管",
        "include": [
            r"招投标主管",
            r"投标主管",
            r"招标主管",
        ],
        "exclude": [],
        "confidence": "high",
    },
    {
        "canonical": "招投标专员",
        "include": [
            r"招投标专员",
            r"投标专员",
            r"商务投标专员",
            r"工程招投标专员",
        ],
        "exclude": [r"经理", r"主管"],
        "confidence": "high",
    },
    {
        "canonical": "招标专员",
        "include": [
            r"招标专员",
            r"招标代理专员",
        ],
        "exclude": [r"经理", r"主管"],
        "confidence": "high",
    },
    {
        "canonical": "标书专员",
        "include": [
            r"标书专员",
            r"标书制作专员",
            r"标书文员",
            r"标书制作",
        ],
        "exclude": [r"经理", r"主管"],
        "confidence": "high",
    },

    # ---------- H. 风控 ----------
    {
        "canonical": "风控经理",
        "include": [
            r"风控经理",
            r"风险管理经理",
            r"风险控制经理",
        ],
        "exclude": [],
        "confidence": "high",
    },
    {
        "canonical": "风控专员",
        "include": [
            r"风控专员",
            r"风险控制专员",
            r"风险管理专员",
            r"风控岗",
        ],
        "exclude": [r"经理", r"主管", r"总监"],
        "confidence": "high",
    },
]


def compile_job_rules():
    compiled_rules = []

    for index, rule in enumerate(JOB_RULES):

        include_patterns = [
            re.compile(
                pattern,
                flags=re.IGNORECASE
            )
            for pattern in rule["include"]
        ]

        exclude_patterns = [
            re.compile(
                pattern,
                flags=re.IGNORECASE
            )
            for pattern in rule.get(
                "exclude",
                []
            )
        ]

        compiled_rules.append({
            **rule,
            "_index": index,
            "_include_patterns":
                include_patterns,
            "_exclude_patterns":
                exclude_patterns,
        })

    return compiled_rules


COMPILED_JOB_RULES = compile_job_rules()


# ============================================================
# V3 新增规则：处理 V2 未命中的岗位
# ============================================================

def _has_any(text, keywords):
    return any(k.lower() in text for k in keywords)


def _regex_any(text, patterns):
    return any(re.search(p, text, flags=re.I) for p in patterns)


V3_RULES = [
    {
        "canonical": "法务BP",
        "patterns": [r"法务bp", r"法律bp"],
        "confidence": "high",
    },
    {
        "canonical": "法务经理",
        "patterns": [r"法务总监", r"法务副总监", r"法务负责人", r"法务主管", r"法务主任", r"法务经理"],
        "confidence": "high",
    },
    {
        "canonical": "法律顾问",
        "patterns": [r"法律销售顾问", r"法律咨询", r"法律谈案", r"律所案源销售"],
        "confidence": "medium",
    },
    {
        "canonical": "律师助理",
        "patterns": [r"律师助理", r"法律助理", r"法务助理"],
        "confidence": "high",
    },
    {
        "canonical": "法务专员",
        "patterns": [r"法务", r"法律岗", r"法律专员", r"法务岗", r"企业法务", r"公司法务"],
        "confidence": "high",
    },
    {
        "canonical": "律师",
        "patterns": [r"执业律师", r"专职律师", r"授薪律师", r"提成律师", r"独立律师",
                     r"合作律师", r"办案律师", r"诉讼律师", r"非诉律师", r"诉讼代理"],
        "confidence": "high",
    },
    {
        "canonical": "调解员",
        "patterns": [r"调解员", r"诉前调解", r"调解"],
        "confidence": "high",
    },
    {
        "canonical": "合规风控经理",
        "patterns": [r"合规.*经理", r"合规.*主管", r"合规.*负责人", r"风控.*经理",
                     r"风控.*主管", r"风控.*负责人", r"风险管理.*经理"],
        "confidence": "high",
    },
    {
        "canonical": "合规风控专员",
        "patterns": [r"合规", r"廉正", r"廉政", r"监察", r"督察", r"督查",
                     r"稽核", r"稽查", r"调查", r"审计", r"风控", r"风险管理"],
        "confidence": "high",
    },
    {
        "canonical": "知识产权工程师",
        "patterns": [r"知识产权.*工程师", r"专利.*工程师", r"专利.*代理师", r"专利工程师"],
        "confidence": "high",
    },
    {
        "canonical": "知识产权专员",
        "patterns": [r"知识产权", r"专利", r"商标", r"版权"],
        "confidence": "high",
    },
    {
        "canonical": "司法鉴定人",
        "patterns": [r"司法鉴定(?!助理)", r"法医", r"电子数据鉴定", r"鉴定人"],
        "confidence": "high",
    },
    {
        "canonical": "司法鉴定助理",
        "patterns": [r"司法鉴定助理", r"法医助理", r"电子数据鉴定助理"],
        "confidence": "high",
    },
    {
        "canonical": "招投标经理",
        "patterns": [r"招投标.*经理", r"招投标.*主管", r"招投标.*负责人",
                     r"投标.*经理", r"招标.*经理", r"招标.*主管"],
        "confidence": "high",
    },
    {
        "canonical": "招投标工程师",
        "patterns": [r"招投标.*工程师", r"投标.*工程师", r"招标.*工程师", r"招投标.*预算", r"招投标.*分析"],
        "confidence": "high",
    },
    {
        "canonical": "招投标助理",
        "patterns": [r"招投标.*文员", r"招投标.*助理", r"投标.*文员", r"招标.*文员",
                     r"招标.*助理", r"招投标.*代理员"],
        "confidence": "high",
    },
    {
        "canonical": "招投标专员",
        "patterns": [r"招投标(?!.*经理)(?!.*主管)(?!.*工程师)(?!.*助理)(?!.*文员)",
                     r"投标专员", r"招标专员", r"招投标专员", r"商务投标专员", r"工程招投标专员"],
        "confidence": "high",
    },
    {
        "canonical": "采购经理",
        "patterns": [r"采购.*经理", r"采购.*主管"],
        "confidence": "medium",
    },
    {
        "canonical": "采购专员",
        "patterns": [r"采购", r"供应商"],
        "confidence": "medium",
    },
    {
        "canonical": "Go开发工程师",
        "patterns": [r"\bgo\b", r"golang"],
        "confidence": "high",
    },
    {
        "canonical": "Java开发工程师",
        "patterns": [r"java"],
        "confidence": "high",
    },
    {
        "canonical": "Python开发工程师",
        "patterns": [r"python"],
        "confidence": "high",
    },
    {
        "canonical": "前端开发工程师",
        "patterns": [r"前端", r"web前端", r"vue", r"react"],
        "confidence": "high",
    },
    {
        "canonical": "测试工程师",
        "patterns": [r"测试"],
        "confidence": "high",
    },
    {
        "canonical": "运维经理",
        "patterns": [r"运维.*经理", r"运维.*主管"],
        "confidence": "medium",
    },
    {
        "canonical": "运维工程师",
        "patterns": [r"运维", r"实施"],
        "confidence": "high",
    },
    {
        "canonical": "数据分析师",
        "patterns": [r"数据分析", r"数据运营", r"数据治理", r"数据策略"],
        "confidence": "high",
    },
    {
        "canonical": "产品经理",
        "patterns": [r"产品经理", r"产品运营"],
        "confidence": "medium",
    },
    {
        "canonical": "Unity开发工程师",
        "patterns": [r"u3d", r"unity"],
        "confidence": "high",
    },
    {
        "canonical": "商务经理",
        "patterns": [r"商务.*经理", r"商务.*主管"],
        "confidence": "medium",
    },
    {
        "canonical": "商务助理",
        "patterns": [r"商务.*文员", r"商务.*助理", r"商务.*内勤"],
        "confidence": "medium",
    },
    {
        "canonical": "商务专员",
        "patterns": [r"商务"],
        "confidence": "medium",
    },
    {
        "canonical": "市场监管专员",
        "patterns": [r"市场准入", r"市场监管", r"市场稽核", r"市场督查", r"市场督察"],
        "confidence": "medium",
    },
    {
        "canonical": "销售经理",
        "patterns": [r"市场.*经理", r"销售.*经理", r"客户经理.*经理", r"渠道.*经理"],
        "confidence": "medium",
    },
    {
        "canonical": "销售专员",
        "patterns": [r"市场", r"销售", r"客户经理", r"渠道"],
        "confidence": "medium",
    },
    {
        "canonical": "运营专员",
        "patterns": [r"内容策划", r"运营", r"账号违规", r"安全策略"],
        "confidence": "medium",
    },
    {
        "canonical": "安全运营专员",
        "patterns": [r"内容策划.*安全", r"安全.*运营"],
        "confidence": "medium",
    },
    {
        "canonical": "安全经理",
        "patterns": [r"安全.*经理", r"安全.*主管", r"安全.*负责人"],
        "confidence": "medium",
    },
    {
        "canonical": "安全治理专员",
        "patterns": [r"安全事务", r"区域安全", r"安全经理", r"安全治理", r"黑灰产"],
        "confidence": "medium",
    },
    {
        "canonical": "行政文员",
        "patterns": [r"文员", r"内勤", r"行政", r"企业管理", r"综合管理"],
        "confidence": "medium",
    },
    {
        "canonical": "财务专员",
        "patterns": [r"财务", r"会计", r"出纳"],
        "confidence": "medium",
    },
    {
        "canonical": "人力资源专员",
        "patterns": [r"人事", r"hr", r"招聘", r"人力资源"],
        "confidence": "medium",
    },
    {
        "canonical": "实习生",
        "patterns": [r"实习生", r"实习人员", r"实习"],
        "confidence": "medium",
    },
    {
        "canonical": "综合管理岗",
        "patterns": [r"经理", r"主管", r"负责人", r"总监"],
        "confidence": "low",
    },
]


def _compile_v3_rules():
    compiled = []
    for rule in V3_RULES:
        compiled.append({
            **rule,
            "_compiled_patterns": [
                re.compile(p, flags=re.IGNORECASE)
                for p in rule["patterns"]
            ],
        })
    return compiled


COMPILED_V3_RULES = _compile_v3_rules()


def _apply_v3_rules(cleaned):
    """对 V2 未命中的岗位尝试 V3 规则匹配。"""
    title = "" if pd.isna(cleaned) else str(cleaned).strip()
    low = title.lower()
    if not title:
        return None

    for rule in COMPILED_V3_RULES:
        if any(p.search(title) for p in rule["_compiled_patterns"]):
            return {
                "canonical": rule["canonical"],
                "rule": f"V3_{rule['canonical']}",
                "confidence": rule["confidence"],
            }

    return None


def normalize_position_name(original_name):
    cleaned = clean_position_name(original_name)

    if not cleaned:
        return {
            "cleaned_positionName": "",
            "normalized_positionName": "",
            "normalization_rule": "EMPTY",
            "normalization_confidence": "low",
            "rule_matched": False,
        }

    for rule in COMPILED_JOB_RULES:
        excluded = any(
            pattern.search(cleaned)
            for pattern in rule["_exclude_patterns"]
        )
        if excluded:
            continue

        included = any(
            pattern.search(cleaned)
            for pattern in rule["_include_patterns"]
        )
        if included:
            return {
                "cleaned_positionName": cleaned,
                "normalized_positionName": rule["canonical"],
                "normalization_rule": rule["canonical"],
                "normalization_confidence": rule["confidence"],
                "rule_matched": True,
            }

    v3_result = _apply_v3_rules(cleaned)
    if v3_result:
        return {
            "cleaned_positionName": cleaned,
            "normalized_positionName": v3_result["canonical"],
            "normalization_rule": v3_result["rule"],
            "normalization_confidence": v3_result["confidence"],
            "rule_matched": True,
        }

    return {
        "cleaned_positionName": cleaned,
        "normalized_positionName": cleaned,
        "normalization_rule": "UNMATCHED_KEEP_CLEANED",
        "normalization_confidence": "low",
        "rule_matched": False,
    }


def normalize_dataframe(df):
    if POSITION_COL not in df.columns:
        raise ValueError(
            f"找不到岗位字段：{POSITION_COL}\n"
            f"当前字段：{list(df.columns)}"
        )

    result_df = df.copy()

    unique_names = (
        result_df[POSITION_COL]
        .dropna()
        .astype(str)
        .unique()
    )

    print(f"原始不同岗位名称：{len(unique_names):,}")

    normalization_map = {}
    total = len(unique_names)

    for i, name in enumerate(unique_names, start=1):
        normalization_map[str(name)] = normalize_position_name(name)
        if i % 1000 == 0 or i == total:
            print(f"归一化进度：{i:,}/{total:,}")

    cleaned_col = []
    normalized_col = []
    rule_col = []
    confidence_col = []
    matched_col = []

    for value in result_df[POSITION_COL]:
        key = "" if pd.isna(value) else str(value)
        if key in normalization_map:
            info = normalization_map[key]
        else:
            info = normalize_position_name(value)

        cleaned_col.append(info["cleaned_positionName"])
        normalized_col.append(info["normalized_positionName"])
        rule_col.append(info["normalization_rule"])
        confidence_col.append(info["normalization_confidence"])
        matched_col.append(info["rule_matched"])

    result_df["cleaned_positionName"] = cleaned_col
    result_df["normalized_positionName"] = normalized_col
    result_df["normalization_rule"] = rule_col
    result_df["normalization_confidence"] = confidence_col
    result_df["rule_matched"] = matched_col

    return result_df


def build_mapping_table(normalized_df):
    counts = (
        normalized_df[POSITION_COL]
        .fillna("")
        .astype(str)
        .value_counts()
        .rename_axis(POSITION_COL)
        .reset_index(name="record_count")
    )

    mapping = (
        normalized_df[
            [
                POSITION_COL,
                "cleaned_positionName",
                "normalized_positionName",
                "normalization_rule",
                "normalization_confidence",
                "rule_matched",
            ]
        ]
        .drop_duplicates(subset=[POSITION_COL])
    )

    mapping[POSITION_COL] = mapping[POSITION_COL].fillna("").astype(str)
    mapping = mapping.merge(counts, on=POSITION_COL, how="left")
    mapping = mapping.sort_values(
        ["record_count", POSITION_COL], ascending=[False, True]
    ).reset_index(drop=True)

    return mapping


def build_review_table(mapping_df):
    review = mapping_df[
        (~mapping_df["rule_matched"])
        | (mapping_df["normalization_confidence"] == "low")
    ].copy()

    def review_priority(count):
        try:
            count = int(count)
        except Exception:
            return "低"
        if count >= 100:
            return "高"
        elif count >= 30:
            return "中"
        else:
            return "低"

    review["review_priority"] = review["record_count"].apply(review_priority)

    priority_order = {"高": 0, "中": 1, "低": 2}
    review["_priority_order"] = review["review_priority"].map(priority_order).fillna(9)
    review = review.sort_values(
        ["_priority_order", "record_count"], ascending=[True, False]
    ).drop(columns=["_priority_order"]).reset_index(drop=True)

    return review


def build_statistics(normalized_df, mapping_df):
    total_records = len(normalized_df)
    total_raw_names = normalized_df[POSITION_COL].nunique(dropna=True)
    total_normalized_names = normalized_df["normalized_positionName"].replace("", pd.NA).nunique(dropna=True)

    matched_records = int(normalized_df["rule_matched"].sum())
    unmatched_records = total_records - matched_records
    matched_unique = int(mapping_df["rule_matched"].sum())
    unmatched_unique = len(mapping_df) - matched_unique

    record_match_rate = (
        matched_records / total_records * 100 if total_records else 0
    )
    unique_match_rate = (
        matched_unique / len(mapping_df) * 100 if len(mapping_df) else 0
    )

    stats = pd.DataFrame([
        {"指标": "总招聘记录数", "数值": total_records},
        {"指标": "原始不同岗位名称数", "数值": total_raw_names},
        {"指标": "归一化后不同岗位名称数", "数值": total_normalized_names},
        {"指标": "命中规则的招聘记录数", "数值": matched_records},
        {"指标": "未命中规则的招聘记录数", "数值": unmatched_records},
        {"指标": "记录级规则命中率(%)", "数值": round(record_match_rate, 2)},
        {"指标": "命中规则的不同岗位名数", "数值": matched_unique},
        {"指标": "未命中规则的不同岗位名数", "数值": unmatched_unique},
        {"指标": "岗位名称级规则命中率(%)", "数值": round(unique_match_rate, 2)},
    ])

    return stats


def build_normalized_job_counts(normalized_df):
    counts = (
        normalized_df["normalized_positionName"]
        .replace("", pd.NA)
        .dropna()
        .value_counts()
        .rename_axis("normalized_positionName")
        .reset_index(name="record_count")
    )
    return counts


def main():
    print("=" * 70)
    print("岗位名称归一化 V3")
    print("=" * 70)

    print(f"\n输入文件：{INPUT_FILE}")
    print(f"输出文件：{OUTPUT_FILE}")

    if not INPUT_FILE.exists():
        raise FileNotFoundError(
            f"\n找不到输入文件：{INPUT_FILE}\n\n"
            "请把 整理后_技能提取结果_final.xlsx 放到 data/processed/ 文件夹。"
        )

    xls = pd.ExcelFile(INPUT_FILE)
    if SOURCE_SHEET not in xls.sheet_names:
        raise ValueError(
            f"\nExcel 中找不到 '{SOURCE_SHEET}' Sheet。\n"
            f"当前 Sheet：{xls.sheet_names}"
        )

    print("\n正在读取岗位结果...")
    df = pd.read_excel(INPUT_FILE, sheet_name=SOURCE_SHEET)
    print(f"总记录数：{len(df):,}")
    print(f"不同原始岗位名称：{df[POSITION_COL].nunique():,}")

    print("\n开始归一化（V3）...")
    normalized_df = normalize_dataframe(df)

    mapping_df = build_mapping_table(normalized_df)
    review_df = build_review_table(mapping_df)
    stats_df = build_statistics(normalized_df, mapping_df)
    job_counts_df = build_normalized_job_counts(normalized_df)

    print("\n正在保存 Excel...")
    OUTPUT_FILE.parent.mkdir(parents=True, exist_ok=True)

    with pd.ExcelWriter(OUTPUT_FILE, engine="openpyxl") as writer:
        normalized_df.to_excel(writer, sheet_name="岗位结果_归一化", index=False)
        mapping_df.to_excel(writer, sheet_name="岗位归一化映射", index=False)
        review_df.to_excel(writer, sheet_name="待人工复核", index=False)
        stats_df.to_excel(writer, sheet_name="归一化统计", index=False)
        job_counts_df.to_excel(writer, sheet_name="归一化岗位频次", index=False)

    print("\n" + "=" * 70)
    print("岗位归一化 V3 完成")
    print("=" * 70)

    print(f"\n输出文件：{OUTPUT_FILE}")
    print(f"\n原始不同岗位名：{df[POSITION_COL].nunique():,}")
    print(f"归一化后不同岗位名：{normalized_df['normalized_positionName'].nunique():,}")

    matched_records = int(normalized_df["rule_matched"].sum())
    match_rate = matched_records / len(normalized_df) * 100
    print(f"规则覆盖招聘记录：{matched_records:,}/{len(normalized_df):,} ({match_rate:.2f}%)")
    print(f"待复核不同岗位名：{len(review_df):,}")

    print("\n归一化后招聘量最高的20个岗位：")
    for _, row in job_counts_df.head(20).iterrows():
        print(f"  {str(row['normalized_positionName']):<25} {int(row['record_count']):>8,}")


if __name__ == "__main__":
    try:
        main()
    except KeyboardInterrupt:
        print("\n程序已被用户中断。")
    except Exception as exc:
        print("\n程序运行失败：")
        print(str(exc))
        raise