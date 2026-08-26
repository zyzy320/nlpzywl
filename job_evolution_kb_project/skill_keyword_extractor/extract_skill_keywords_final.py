# -*- coding: utf-8 -*-

"""
招聘岗位：动词 + 技能 提取 FINAL

输出：
1. 岗位结果：
   保持原始岗位一行不拆分，新增两列：
   - 动词+技能：精通Java；熟悉Spring Boot；掌握MySQL
   - 技能：Git；Docker；Maven

2. 技能明细：
   一条技能一行，便于后续做技能演化分析。

主要规则：
- 同一岗位可以提取多个技能
- 支持“一个动词对应多个并列技能”
- 支持“冒号后的技能列表继承”
- Java / JVM / JDK 分开
- 多线程 / 高并发 分开
- 避免动词跨“负责、参与、部署、安装、配置”等语义继承
- 同一岗位同一技能默认只保留最高程度
- 已有动词的技能，不再重复进入“技能”列
"""

import re
from pathlib import Path
from collections import defaultdict

import pandas as pd


def _clean_df_for_excel(df):
    def _safe_string(v):
        if pd.isna(v):
            return v
        return "".join(
            c for c in str(v)
            if ord(c) >= 32 or c in ("\t", "\n", "\r")
        )

    for col in df.columns:
        if (
            df[col].dtype == object
            or pd.api.types.is_string_dtype(
                df[col]
            )
        ):
            df[col] = df[col].apply(
                _safe_string
            )

    return df


# ============================================================
# 1. 文件配置
# ============================================================

SCRIPT_DIR = Path(__file__).resolve().parent
PROJECT_ROOT = SCRIPT_DIR.parent
RAW_DIR = PROJECT_ROOT / "data" / "raw"
PROCESSED_DIR = PROJECT_ROOT / "data" / "processed"

# 原始数据以最新整理的 Excel 为准；读取逻辑同时兼容 CSV。
INPUT_FILE = RAW_DIR / "整理后(1).xlsx"
OUTPUT_FILE = PROCESSED_DIR / "整理后_技能提取结果_final.xlsx"

TEXT_FIELD = "positionDetail"

# False：同一个岗位同一技能只保留最高程度
# True：保留多个程度
KEEP_MULTIPLE_LEVELS = False


# ============================================================
# 2. 程度动词
# ============================================================

LEVEL_SCORES = {
    "精通于": 5.0,
    "精通": 5.0,
    "深谙": 5.0,

    "熟练掌握": 4.5,
    "熟练使用": 4.2,
    "熟练运用": 4.2,
    "熟练操作": 4.0,

    "深入理解": 4.0,

    "掌握": 3.5,
    "熟练": 3.5,
    "能熟练": 3.5,

    "熟悉": 3.0,

    "能够独立": 2.8,
    "能独立": 2.8,

    "理解": 2.5,
    "了解": 2.0,

    "具备": 1.5,
}

LEVEL_WORDS = sorted(
    LEVEL_SCORES.keys(),
    key=len,
    reverse=True
)

LEVEL_PATTERN = re.compile(
    "|".join(re.escape(word) for word in LEVEL_WORDS)
)


# ============================================================
# 3. 技能词典
# ============================================================

SKILL_ALIAS_MAP = {

    # ---------- 编程语言 ----------
    "Java": ["Java"],
    "JVM": ["JVM", "Java虚拟机"],
    "JDK": ["JDK"],
    "Python": ["Python", "Python3"],
    "C": ["C语言"],
    "C++": ["C++", "CPP"],
    "C#": ["C#", "CSharp"],
    "Go": ["Golang", "Go语言"],
    "PHP": ["PHP"],
    "JavaScript": ["JavaScript", "Javascript", "JS"],
    "TypeScript": ["TypeScript", "Typescript"],
    "R": ["R语言", "RStudio", "R Studio"],

    # ---------- Java生态 ----------
    "Spring": ["Spring"],
    "Spring Boot": ["Spring Boot", "SpringBoot"],
    "Spring MVC": ["Spring MVC", "SpringMVC"],
    "Spring Cloud": ["Spring Cloud", "SpringCloud"],
    "Spring Cloud Alibaba": ["Spring Cloud Alibaba", "SpringCloudAlibaba"],
    "MyBatis": ["MyBatis", "Mybatis"],
    "MyBatis Plus": ["MyBatis Plus", "MyBatis-Plus", "MybatisPlus"],
    "Hibernate": ["Hibernate"],
    "Maven": ["Maven"],
    "Gradle": ["Gradle"],
    "Tomcat": ["Tomcat"],

    # ---------- Python生态 ----------
    "Pandas": ["Pandas"],
    "NumPy": ["NumPy", "Numpy"],
    "Django": ["Django"],
    "Flask": ["Flask"],
    "FastAPI": ["FastAPI", "Fast API"],
    "Celery": ["Celery"],

    # ---------- 数据库 ----------
    "SQL": ["SQL", "SQL语言"],
    "MySQL": ["MySQL", "Mysql"],
    "Oracle": ["Oracle"],
    "PostgreSQL": ["PostgreSQL", "Postgres"],
    "SQL Server": ["SQL Server", "SQLServer"],
    "SQLite": ["SQLite"],
    "MongoDB": ["MongoDB"],
    "Redis": ["Redis"],
    "Elasticsearch": ["Elasticsearch", "ElasticSearch"],
    "Neo4j": ["Neo4j"],
    "ClickHouse": ["ClickHouse"],

    # ---------- 大数据 ----------
    "Hadoop": ["Hadoop"],
    "Spark": ["Spark"],
    "Hive": ["Hive"],
    "HiveSQL": ["HiveSQL", "HQL"],
    "Flink": ["Flink"],
    "Kafka": ["Kafka"],
    "HBase": ["HBase"],
    "MapReduce": ["MapReduce"],
    "HDFS": ["HDFS"],
    "Storm": ["Storm"],

    # ---------- 数据分析 ----------
    "Excel": ["Excel"],
    "VLOOKUP": ["VLOOKUP"],
    "XLOOKUP": ["XLOOKUP"],
    "Power Query": ["Power Query"],
    "Power BI": ["Power BI", "PowerBI", "Power-BI"],
    "DAX": ["DAX"],
    "Tableau": ["Tableau"],
    "FineBI": ["FineBI", "Fine BI", "帆软BI"],
    "SPSS": ["SPSS"],
    "SAS": ["SAS"],
    "数据分析": ["数据分析"],
    "数据清洗": ["数据清洗", "数据预处理"],
    "数据可视化": ["数据可视化", "可视化分析"],
    "数据建模": ["数据建模", "维度建模"],
    "统计分析": ["统计分析"],
    "回归分析": ["回归分析"],
    "A/B测试": ["A/B测试", "AB测试"],

    # ---------- AI / ML ----------
    "机器学习": ["机器学习", "Machine Learning"],
    "深度学习": ["深度学习", "Deep Learning"],
    "PyTorch": ["PyTorch", "Pytorch"],
    "TensorFlow": ["TensorFlow", "Tensorflow"],
    "Scikit-learn": ["Scikit-learn", "sklearn"],
    "NLP": ["NLP", "自然语言处理"],
    "计算机视觉": ["计算机视觉", "Computer Vision"],
    "LLM": ["LLM", "大语言模型", "大模型"],
    "Transformer": ["Transformer", "Transformers"],
    "BERT": ["BERT"],
    "GPT": ["GPT"],
    "RAG": ["RAG", "检索增强生成"],
    "GraphRAG": ["GraphRAG"],
    "LangChain": ["LangChain"],
    "LangGraph": ["LangGraph"],
    "Milvus": ["Milvus"],
    "FAISS": ["FAISS"],
    "Chroma": ["Chroma"],
    "向量数据库": ["向量数据库"],
    "模型微调": ["模型微调"],
    "LoRA": ["LoRA"],
    "AI": ["AI", "人工智能", "Artificial Intelligence"],
    "生成式AI": ["生成式AI", "AIGC", "生成式人工智能"],
    "Agent": ["Agent", "智能体", "AI Agent"],
    "Prompt工程": ["Prompt", "提示词工程", "Prompt Engineering"],
    "HuggingFace": ["HuggingFace", "Hugging Face"],
    "多模态": ["多模态", "Multimodal"],
    "语音识别": ["语音识别", "ASR", "Automatic Speech Recognition"],
    "语音合成": ["语音合成", "TTS", "Text-to-Speech"],
    "知识图谱": ["知识图谱", "Knowledge Graph"],
    "推荐系统": ["推荐系统", "Recommendation System"],
    "强化学习": ["强化学习", "Reinforcement Learning"],
    "GAN": ["GAN", "生成对抗网络"],
    "MLOps": ["MLOps"],
    "模型部署": ["模型部署", "模型推理"],
    "Embedding": ["Embedding", "向量检索", "语义检索"],
    "对话系统": ["对话系统", "聊天机器人", "Chatbot"],
    "智能客服": ["智能客服"],
    "智能推荐": ["智能推荐"],
    "智能搜索": ["智能搜索"],
    "DALL-E": ["DALL-E", "DALL-E 2", "DALL-E 3"],
    "Stable Diffusion": ["Stable Diffusion", "SD"],
    "Midjourney": ["Midjourney"],
    "文生图": ["文生图", "图像生成"],
    "意图识别": ["意图识别"],
    "语义理解": ["语义理解"],
    "AutoML": ["AutoML"],
    "模型训练": ["模型训练"],
    "计算机图形学": ["计算机图形学", "Computer Graphics"],
    "OCR": ["OCR", "光学字符识别"],
    "SLAM": ["SLAM"],
    "自动驾驶": ["自动驾驶", "Autonomous Driving"],
    "机器人": ["机器人", "Robotics"],
    "数字孪生": ["数字孪生", "Digital Twin"],
    "边缘计算": ["边缘计算", "Edge Computing"],
    "联邦学习": ["联邦学习", "Federated Learning"],
    "迁移学习": ["迁移学习", "Transfer Learning"],
    "自监督学习": ["自监督学习", "Self-supervised Learning"],
    "Few-shot学习": ["Few-shot", "Few-shot Learning", "少样本学习"],
    "Zero-shot学习": ["Zero-shot", "Zero-shot Learning", "零样本学习"],
    "扩散模型": ["扩散模型", "Diffusion Model"],
    "大模型应用": ["大模型应用"],
    "模型量化": ["模型量化", "Quantization"],
    "模型压缩": ["模型压缩"],
    "模型蒸馏": ["模型蒸馏", "Knowledge Distillation"],
    "模型评估": ["模型评估"],
    "特征工程": ["特征工程"],
    "超参数调优": ["超参数调优", "Hyperparameter Tuning"],
    "交叉验证": ["交叉验证"],
    "过拟合": ["过拟合"],
    "正则化": ["正则化"],
    "优化算法": ["优化算法"],
    "梯度下降": ["梯度下降"],
    "反向传播": ["反向传播"],
    "卷积神经网络": ["卷积神经网络", "CNN"],
    "循环神经网络": ["循环神经网络", "RNN"],
    "LSTM": ["LSTM"],
    "GRU": ["GRU"],
    "注意力机制": ["注意力机制", "Attention"],
    "自注意力": ["自注意力", "Self-Attention"],
    "位置编码": ["位置编码", "Positional Encoding"],
    "词向量": ["词向量", "Word Embedding"],
    "预训练模型": ["预训练模型", "Pre-trained Model"],
    "基础模型": ["基础模型", "Foundation Model"],
    "指令微调": ["指令微调", "Instruction Tuning"],
    "对齐": ["对齐", "Alignment", "RLHF"],
    "人类反馈": ["人类反馈", "RLHF", "Reinforcement Learning from Human Feedback"],
    "思维链": ["思维链", "Chain of Thought", "CoT"],
    "工具调用": ["工具调用", "Tool Use", "Function Calling"],
    "智能体编排": ["智能体编排", "Agent Orchestration"],
    "多智能体": ["多智能体", "Multi-Agent"],
    "检索系统": ["检索系统", "Information Retrieval"],
    "向量搜索": ["向量搜索", "Vector Search"],
    "语义搜索": ["语义搜索", "Semantic Search"],
    "混合搜索": ["混合搜索", "Hybrid Search"],
    "重排序": ["重排序", "Reranking"],
    "文档解析": ["文档解析", "Document Parsing"],
    "数据标注": ["数据标注", "Data Annotation"],
    "数据集构建": ["数据集构建"],
    "评估指标": ["评估指标", "Evaluation Metrics"],
    "准确率": ["准确率"],
    "召回率": ["召回率"],
    "F1分数": ["F1", "F1 Score", "F1分数"],
    "AUC": ["AUC", "ROC"],
    " perplexity": ["Perplexity", "困惑度"],
    "BLEU": ["BLEU"],
    "ROUGE": ["ROUGE"],
    "METEOR": ["METEOR"],
    "CIDEr": ["CIDEr"],
    "SPICE": ["SPICE"],
    "CLIP": ["CLIP"],
    "SAM": ["SAM", "Segment Anything"],
    "YOLO": ["YOLO"],
    "ResNet": ["ResNet"],
    "VGG": ["VGG"],
    "MobileNet": ["MobileNet"],
    "EfficientNet": ["EfficientNet"],
    "ViT": ["ViT", "Vision Transformer"],
    "Swin Transformer": ["Swin Transformer"],
    "MAE": ["MAE", "Masked Autoencoder"],
    "DINO": ["DINO"],
    "BEiT": ["BEiT"],
    "Qwen": ["Qwen", "通义千问"],
    "ChatGLM": ["ChatGLM"],
    "Baichuan": ["Baichuan", "百川"],
    "Llama": ["Llama", "LLaMA"],
    "Mistral": ["Mistral"],
    "Falcon": ["Falcon"],
    "PaLM": ["PaLM"],
    "Gemini": ["Gemini"],
    "Claude": ["Claude"],
    "文心一言": ["文心一言", "ERNIE"],
    "讯飞星火": ["讯飞星火"],
    "智谱清言": ["智谱清言", "GLM"],
    "Kimi": ["Kimi"],
    "DeepSeek": ["DeepSeek", "深度求索"],
    "MiniMax": ["MiniMax"],
    "月之暗面": ["月之暗面"],
    "零一万物": ["零一万物"],
    "百川智能": ["百川智能"],
    "商汤日日新": ["商汤日日新", "SenseNova"],
    "阿里云百炼": ["阿里云百炼"],
    "火山引擎": ["火山引擎"],
    "百度千帆": ["百度千帆"],
    "腾讯混元": ["腾讯混元"],
    "华为盘古": ["华为盘古", "盘古大模型"],

    # ---------- 前端 ----------
    "Vue": ["Vue", "Vue.js", "VueJS"],
    "React": ["React", "React.js", "ReactJS"],
    "Angular": ["Angular"],
    "HTML": ["HTML", "HTML5"],
    "CSS": ["CSS", "CSS3"],
    "Node.js": ["Node.js", "NodeJS"],

    # ---------- Linux / DevOps ----------
    "Linux": ["Linux"],
    "Unix": ["Unix"],
    "Shell": ["Shell", "Bash"],
    "Docker": ["Docker"],
    "Kubernetes": ["Kubernetes", "K8s"],
    "Git": ["Git"],
    "GitHub": ["GitHub"],
    "GitLab": ["GitLab"],
    "Jenkins": ["Jenkins"],
    "CI/CD": ["CI/CD", "持续集成", "持续部署"],
    "DevOps": ["DevOps"],
    "Nginx": ["Nginx"],

    # ---------- 云 ----------
    "AWS": ["AWS", "Amazon Web Services"],
    "Azure": ["Azure"],
    "阿里云": ["阿里云"],
    "腾讯云": ["腾讯云"],
    "华为云": ["华为云"],

    # ---------- 中间件 ----------
    "RabbitMQ": ["RabbitMQ"],
    "RocketMQ": ["RocketMQ"],
    "Dubbo": ["Dubbo"],
    "Zookeeper": ["Zookeeper", "ZooKeeper"],

    # ---------- 软件工程 ----------
    "微服务": ["微服务", "Microservices"],
    "分布式": ["分布式"],
    "多线程": ["多线程"],
    "高并发": ["高并发"],
    "并发编程": ["并发编程"],
    "设计模式": ["设计模式"],
    "数据结构": ["数据结构"],
    "算法": ["算法"],
    "RESTful API": ["RESTful API", "REST API", "RESTful"],
    "GraphQL": ["GraphQL"],
    "HTTP": ["HTTP"],
    "HTTPS": ["HTTPS"],
    "TCP/IP": ["TCP/IP"],
    "TCP": ["TCP"],

    # ---------- 数据工程 ----------
    "ETL": ["ETL"],
    "数据仓库": ["数据仓库", "Data Warehouse"],
    "数据湖": ["数据湖", "Data Lake"],

    # ---------- 管理 / 分析 ----------
    "项目管理": ["项目管理", "PMP"],
    "敏捷开发": ["敏捷开发", "Scrum", "Kanban"],
    "产品设计": ["产品设计"],
    "商业分析": ["商业分析", "BI分析"],
    "用户分析": ["用户分析", "用户研究"],
    "运营分析": ["运营分析", "数据运营"],
}


# ============================================================
# 4. 语义阻断词
# ============================================================

# 这些词如果出现在“动词”和“技能”之间，
# 通常意味着已经进入新的动作/职责语义，不应继续继承程度词
BLOCK_WORDS = [
    "负责",
    "参与",
    "从事",
    "承担",
    "协助",

    "部署",
    "安装",
    "配置",
    "应用",
    "调用",
    "编写",
    "实现",
    "维护",
    "实施",
    "优化",
    "搭建",
    "解决",
    "制定",
    "推进",

    "岗位职责",
    "工作职责",
    "任职要求",
    "职位要求",

    "优先",
]

# 注意：不把“开发”“设计”直接列为强阻断词，
# 因为：
# 掌握Web前端开发技术：HTML、CSS、JavaScript
# 这里“开发”不能阻断。


STRONG_BOUNDARY_PATTERN = re.compile(r"[。！？!?；;\n\r]")


# ============================================================
# 5. 技能别名构建
# ============================================================

def build_skill_aliases():
    aliases = []

    for canonical, alias_list in SKILL_ALIAS_MAP.items():
        for alias in alias_list:
            aliases.append({
                "alias": alias,
                "skill": canonical
            })

    aliases.sort(
        key=lambda x: len(x["alias"]),
        reverse=True
    )

    return aliases


SKILL_ALIASES = build_skill_aliases()


def make_alias_pattern(alias):
    """
    中文技能直接匹配；
    英文技能加入边界，避免 Java 匹配 JavaScript、
    R 匹配 Spring 等情况。
    """

    if re.search(r"[\u4e00-\u9fa5]", alias):
        return re.compile(
            re.escape(alias),
            flags=re.IGNORECASE
        )

    return re.compile(
        r"(?<![A-Za-z0-9])"
        + re.escape(alias)
        + r"(?![A-Za-z0-9])",
        flags=re.IGNORECASE
    )


ALIAS_PATTERNS = [
    (
        item["alias"],
        item["skill"],
        make_alias_pattern(item["alias"])
    )
    for item in SKILL_ALIASES
]


# ============================================================
# 6. 找所有技能
# ============================================================

def find_all_skills(text):
    candidates = []

    for alias, skill, pattern in ALIAS_PATTERNS:
        for match in pattern.finditer(text):
            candidates.append({
                "skill": skill,
                "alias": alias,
                "start": match.start(),
                "end": match.end(),
                "raw": match.group(0),
            })

    # 同位置长技能优先
    candidates.sort(
        key=lambda x: (
            x["start"],
            -(x["end"] - x["start"])
        )
    )

    result = []
    occupied = []

    for item in candidates:
        overlap = False

        for start, end in occupied:
            if not (
                item["end"] <= start
                or item["start"] >= end
            ):
                overlap = True
                break

        if overlap:
            continue

        result.append(item)
        occupied.append((item["start"], item["end"]))

    result.sort(key=lambda x: x["start"])

    return result


# ============================================================
# 7. 找所有程度词
# ============================================================

def find_all_verbs(text):
    verbs = []

    for match in LEVEL_PATTERN.finditer(text):
        verb = match.group(0)

        verbs.append({
            "verb": verb,
            "start": match.start(),
            "end": match.end(),
            "score": LEVEL_SCORES.get(verb, 1.0),
        })

    return verbs


# ============================================================
# 8. 基础判断
# ============================================================

def has_strong_boundary(text):
    return bool(
        STRONG_BOUNDARY_PATTERN.search(text)
    )


def contains_block_word(text):
    for word in BLOCK_WORDS:
        if word in text:
            return True
    return False


def has_new_requirement_phrase(text):
    """
    判断中间是否已经出现明显新的语义段落。
    """

    patterns = [
        r"负责.{0,15}$",
        r"参与.{0,15}$",
        r"从事.{0,15}$",
        r"承担.{0,15}$",
        r"协助.{0,15}$",
        r"部署.{0,15}$",
        r"安装.{0,15}$",
        r"配置.{0,15}$",
        r"使用.{0,15}$",
        r"应用.{0,15}$",
    ]

    for pattern in patterns:
        if re.search(pattern, text):
            return True

    return False


# ============================================================
# 9. 冒号列表规则
# ============================================================

def find_colon_controller(text, skill_start, verbs):
    """
    支持：

    掌握Web前端开发技术：HTML、CSS、JavaScript

    熟悉以下技术：
    Java、Spring Boot、MySQL、Redis

    返回冒号前最近的有效程度词。
    """

    # 找技能前最近的冒号
    prefix = text[:skill_start]

    colon_pos = max(
        prefix.rfind("："),
        prefix.rfind(":")
    )

    if colon_pos == -1:
        return None

    # 冒号与技能不能隔太远
    after_colon = text[colon_pos + 1:skill_start]

    # 如果冒号后已经跨强句子边界，则不继承
    if has_strong_boundary(after_colon):
        return None

    if len(after_colon) > 120:
        return None

    # 冒号前最多回看60字符
    lookback_start = max(0, colon_pos - 60)
    before_colon = text[lookback_start:colon_pos]

    candidates = []

    for verb in verbs:
        if (
            verb["end"] <= colon_pos
            and verb["start"] >= lookback_start
        ):
            candidates.append(verb)

    if not candidates:
        return None

    candidates.sort(
        key=lambda x: x["end"],
        reverse=True
    )

    for verb in candidates:
        between = text[
            verb["end"]:colon_pos
        ]

        # 冒号前不允许再出现强句界
        if has_strong_boundary(between):
            continue

        # 如果中间有另一个程度词，则当前动词失效
        if LEVEL_PATTERN.search(between):
            continue

        # 允许：
        # 掌握Web前端开发技术：
        # 熟悉数据库相关技术：
        #
        # 但不允许：
        # 熟悉Linux。负责以下工作：
        if contains_block_word(between):
            continue

        return verb

    return None


# ============================================================
# 10. 获取技能对应动词
# ============================================================

def find_verb_for_skill(text, skill_item, verbs):

    skill_start = skill_item["start"]

    # --------------------------------------------------------
    # 规则1：优先判断冒号技能列表
    # --------------------------------------------------------

    colon_verb = find_colon_controller(
        text,
        skill_start,
        verbs
    )

    if colon_verb:
        return colon_verb

    # --------------------------------------------------------
    # 规则2：普通就近继承
    # --------------------------------------------------------

    previous_verbs = [
        verb
        for verb in verbs
        if verb["end"] <= skill_start
    ]

    if not previous_verbs:
        return None

    previous_verbs.sort(
        key=lambda x: x["end"],
        reverse=True
    )

    for verb_item in previous_verbs:

        between = text[
            verb_item["end"]:skill_start
        ]

        # 不跨句
        if has_strong_boundary(between):
            continue

        # 距离限制
        if len(between) > 50:
            continue

        # 中间出现新的程度词
        if LEVEL_PATTERN.search(between):
            continue

        # 语义阻断
        if contains_block_word(between):
            continue

        if has_new_requirement_phrase(between):
            continue

        # ----------------------------------------------------
        # 如果中间出现“开发/设计”，进一步区分：
        #
        # 允许：
        # 掌握Web前端开发技术 HTML/CSS
        #
        # 不允许：
        # 熟悉Java开发，Python项目
        #
        # 简单规则：
        # “开发技术/开发框架/开发工具/开发语言/设计模式”
        # 视为技能类别短语，可以继承；
        # 其他场景若靠近技能，则阻断。
        # ----------------------------------------------------

        if "开发" in between:
            allowed_dev_phrases = [
                "开发技术",
                "开发框架",
                "开发工具",
                "开发语言",
                "开发环境",
                "开发平台",
            ]

            if not any(
                phrase in between
                for phrase in allowed_dev_phrases
            ):
                # 如果“开发”距离当前技能很近，
                # 更可能已经进入新的动作语义
                tail = between[-12:]

                if "开发" in tail:
                    continue

        # “设计模式”属于技能词，不应简单阻断
        if "设计" in between:
            allowed_design_phrases = [
                "设计模式",
                "设计原则",
                "架构设计",
                "系统设计",
            ]

            if not any(
                phrase in between
                for phrase in allowed_design_phrases
            ):
                tail = between[-12:]

                if "设计" in tail:
                    continue

        return verb_item

    return None


# ============================================================
# 11. 获取技能所在原句
# ============================================================

def get_source_sentence(text, position):
    left = position

    while left > 0:
        if text[left - 1] in (
            "。", "！", "？", "!", "?",
            "；", ";", "\n", "\r"
        ):
            break

        left -= 1

    right = position

    while right < len(text):
        if text[right] in (
            "。", "！", "？", "!", "?",
            "；", ";", "\n", "\r"
        ):
            break

        right += 1

    return text[left:right].strip()


# ============================================================
# 12. 单条岗位提取
# ============================================================

def extract_from_text(text):

    if pd.isna(text):
        return {
            "verb_skills": [],
            "normal_skills": [],
            "details": []
        }

    text = str(text).strip()

    if not text:
        return {
            "verb_skills": [],
            "normal_skills": [],
            "details": []
        }

    skills = find_all_skills(text)
    verbs = find_all_verbs(text)

    skill_with_verbs = defaultdict(list)
    ordinary_skills = []

    for skill_item in skills:

        skill = skill_item["skill"]

        verb_item = find_verb_for_skill(
            text,
            skill_item,
            verbs
        )

        source_sentence = get_source_sentence(
            text,
            skill_item["start"]
        )

        if verb_item:
            skill_with_verbs[skill].append({
                "verb": verb_item["verb"],
                "score": verb_item["score"],
                "source_sentence": source_sentence,
                "raw_skill": skill_item["raw"],
            })

        else:
            ordinary_skills.append({
                "skill": skill,
                "source_sentence": source_sentence,
                "raw_skill": skill_item["raw"],
            })

    verb_skill_results = []
    normal_skill_results = []
    detail_rows = []

    final_skill_has_verb = set()

    # --------------------------------------------------------
    # 有动词技能
    # --------------------------------------------------------

    if KEEP_MULTIPLE_LEVELS:

        seen = set()

        for skill, occurrences in skill_with_verbs.items():

            for item in occurrences:
                key = (
                    item["verb"],
                    skill
                )

                if key in seen:
                    continue

                seen.add(key)

                keyword = (
                    item["verb"]
                    + skill
                )

                verb_skill_results.append(keyword)
                final_skill_has_verb.add(skill)

                detail_rows.append({
                    "verb": item["verb"],
                    "skill": skill,
                    "keyword": keyword,
                    "level_score": item["score"],
                    "raw_skill": item["raw_skill"],
                    "source_sentence": item["source_sentence"],
                })

    else:

        # 同一岗位同一技能只保留程度最高的一次
        for skill, occurrences in skill_with_verbs.items():

            best = max(
                occurrences,
                key=lambda x: x["score"]
            )

            keyword = (
                best["verb"]
                + skill
            )

            verb_skill_results.append(keyword)
            final_skill_has_verb.add(skill)

            detail_rows.append({
                "verb": best["verb"],
                "skill": skill,
                "keyword": keyword,
                "level_score": best["score"],
                "raw_skill": best["raw_skill"],
                "source_sentence": best["source_sentence"],
            })

    # --------------------------------------------------------
    # 无动词技能
    # --------------------------------------------------------

    seen_normal = set()

    for item in ordinary_skills:

        skill = item["skill"]

        # 已经有“动词+技能”就不重复进第二列
        if skill in final_skill_has_verb:
            continue

        if skill in seen_normal:
            continue

        seen_normal.add(skill)

        normal_skill_results.append(skill)

        detail_rows.append({
            "verb": "",
            "skill": skill,
            "keyword": skill,
            "level_score": 0,
            "raw_skill": item["raw_skill"],
            "source_sentence": item["source_sentence"],
        })

    return {
        "verb_skills": verb_skill_results,
        "normal_skills": normal_skill_results,
        "details": detail_rows,
    }


# ============================================================
# 13. 主程序
# ============================================================

def main():

    print("=" * 70)
    print("招聘岗位技能提取 FINAL")
    print("=" * 70)

    input_path = Path(INPUT_FILE)

    if not input_path.exists():
        print(
            f"\n错误：找不到文件：{INPUT_FILE}"
        )
        print(
            "请确认 Python 文件和 Excel 文件在同一文件夹。"
        )
        return

    print(
        f"\n正在读取：{INPUT_FILE}"
    )

    if input_path.suffix.lower() in {".xlsx", ".xls"}:
        df = pd.read_excel(input_path)
    else:
        df = pd.read_csv(
            input_path,
            encoding="utf-8-sig",
        )

    print(
        f"岗位总数：{len(df)}"
    )

    print("\n字段：")
    for column in df.columns:
        print(f"  - {column}")

    required_columns = {
        "id",
        "positionName",
        "positionDetail",
        "create_at",
    }
    missing_columns = required_columns - set(df.columns)
    if missing_columns:
        raise ValueError(
            f"\n原始数据缺少必要字段：{sorted(missing_columns)}\n"
            f"当前字段：{list(df.columns)}"
        )

    if TEXT_FIELD not in df.columns:
        raise ValueError(
            f"\n找不到职位描述字段：{TEXT_FIELD}\n"
            f"当前字段：{list(df.columns)}"
        )

    result_verb_skill = []
    result_normal_skill = []
    all_detail_rows = []

    total = len(df)

    print("\n开始提取技能...")

    for pos, (row_index, row) in enumerate(
        df.iterrows(),
        start=1
    ):

        text = row.get(
            TEXT_FIELD,
            ""
        )

        result = extract_from_text(text)

        result_verb_skill.append(
            "；".join(
                result["verb_skills"]
            )
        )

        result_normal_skill.append(
            "；".join(
                result["normal_skills"]
            )
        )

        for detail in result["details"]:

            detail_row = {
                "row_index": row_index,
                "verb": detail["verb"],
                "skill": detail["skill"],
                "keyword": detail["keyword"],
                "level_score": detail["level_score"],
                "raw_skill": detail["raw_skill"],
                "source_sentence": detail["source_sentence"],
            }

            for field in [
                "id",
                "positionName",
                "create_at"
            ]:
                if field in df.columns:
                    detail_row[field] = row.get(field)

            all_detail_rows.append(
                detail_row
            )

        step = max(
            1,
            total // 20
        )

        if (
            pos % step == 0
            or pos == total
        ):
            percent = (
                pos
                / total
                * 100
            )

            print(
                f"进度："
                f"{pos}/"
                f"{total} "
                f"({percent:.1f}%)"
            )

    # ========================================================
    # 14. 写回岗位结果
    # ========================================================

    df["动词+技能"] = result_verb_skill
    df["技能"] = result_normal_skill

    detail_df = pd.DataFrame(
        all_detail_rows
    )

    preferred_columns = [
        "row_index",
        "id",
        "positionName",
        "create_at",
        "verb",
        "skill",
        "keyword",
        "level_score",
        "raw_skill",
        "source_sentence",
    ]

    if len(detail_df) > 0:
        existing_columns = [
            col
            for col in preferred_columns
            if col in detail_df.columns
        ]

        detail_df = detail_df[
            existing_columns
        ]

    # ========================================================
    # 15. 生成基础统计
    # ========================================================

    has_verb = (
        df["动词+技能"]
        .fillna("")
        .str.strip()
        .ne("")
        .sum()
    )

    has_normal = (
        df["技能"]
        .fillna("")
        .str.strip()
        .ne("")
        .sum()
    )

    any_mask = (
        df["动词+技能"]
        .fillna("")
        .str.strip()
        .ne("")
        |
        df["技能"]
        .fillna("")
        .str.strip()
        .ne("")
    )

    has_any = any_mask.sum()

    coverage = (
        has_any
        / len(df)
        * 100
        if len(df) > 0
        else 0
    )

    if len(detail_df) > 0:

        skill_stats = (
            detail_df["skill"]
            .value_counts()
            .rename_axis("skill")
            .reset_index(name="count")
        )

        verb_stats = (
            detail_df[
                detail_df["verb"]
                .fillna("")
                .str.strip()
                .ne("")
            ]["verb"]
            .value_counts()
            .rename_axis("verb")
            .reset_index(name="count")
        )

        keyword_stats = (
            detail_df["keyword"]
            .value_counts()
            .rename_axis("keyword")
            .reset_index(name="count")
        )

    else:

        skill_stats = pd.DataFrame(
            columns=["skill", "count"]
        )

        verb_stats = pd.DataFrame(
            columns=["verb", "count"]
        )

        keyword_stats = pd.DataFrame(
            columns=["keyword", "count"]
        )

    summary_df = pd.DataFrame([
        {
            "指标": "总岗位数",
            "数值": len(df)
        },
        {
            "指标": "包含动词+技能的岗位数",
            "数值": has_verb
        },
        {
            "指标": "包含普通技能的岗位数",
            "数值": has_normal
        },
        {
            "指标": "至少提取到一个技能的岗位数",
            "数值": has_any
        },
        {
            "指标": "技能覆盖率(%)",
            "数值": round(coverage, 2)
        },
        {
            "指标": "技能明细总数",
            "数值": len(detail_df)
        },
    ])

    # ========================================================
    # 16. 输出Excel
    # ========================================================

    print("\n正在保存结果...")

    _clean_df_for_excel(df)

    if len(detail_df) > 0:
        _clean_df_for_excel(detail_df)

    _clean_df_for_excel(summary_df)

    if len(skill_stats) > 0:
        _clean_df_for_excel(skill_stats)

    if len(verb_stats) > 0:
        _clean_df_for_excel(verb_stats)

    if len(keyword_stats) > 0:
        _clean_df_for_excel(keyword_stats)

    OUTPUT_FILE.parent.mkdir(
        parents=True,
        exist_ok=True
    )

    with pd.ExcelWriter(
        OUTPUT_FILE,
        engine="openpyxl"
    ) as writer:

        df.to_excel(
            writer,
            sheet_name="岗位结果",
            index=False
        )

        detail_df.to_excel(
            writer,
            sheet_name="技能明细",
            index=False
        )

        summary_df.to_excel(
            writer,
            sheet_name="提取统计",
            index=False
        )

        skill_stats.to_excel(
            writer,
            sheet_name="技能频次",
            index=False
        )

        verb_stats.to_excel(
            writer,
            sheet_name="动词频次",
            index=False
        )

        keyword_stats.to_excel(
            writer,
            sheet_name="关键词频次",
            index=False
        )

    print("\n" + "=" * 70)
    print("提取完成")
    print("=" * 70)

    print(f"\n总岗位数：{len(df)}")
    print(f"包含动词+技能：{has_verb}")
    print(f"包含普通技能：{has_normal}")
    print(f"至少提取到一个技能：{has_any}")
    print(f"技能覆盖率：{coverage:.2f}%")
    print(f"技能明细数量：{len(detail_df)}")

    print(
        f"\n输出文件：{OUTPUT_FILE}"
    )

    print(
        "\n最终Excel包含："
    )

    print("  1. 岗位结果")
    print("  2. 技能明细")
    print("  3. 提取统计")
    print("  4. 技能频次")
    print("  5. 动词频次")
    print("  6. 关键词频次")

    print("\n===== 前10条示例 =====")

    for i in range(
        min(10, len(df))
    ):

        print("\n" + "-" * 50)

        if "positionName" in df.columns:
            print(
                "岗位：",
                df.iloc[i]["positionName"]
            )

        print(
            "动词+技能：",
            df.iloc[i]["动词+技能"]
        )

        print(
            "技能：",
            df.iloc[i]["技能"]
        )


# ============================================================
# 17. 程序入口
# ============================================================

if __name__ == "__main__":
    main()
