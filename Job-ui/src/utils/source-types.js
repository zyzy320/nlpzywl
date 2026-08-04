const STORAGE_KEY = "job-ui-custom-source-types"
const HIDDEN_KEY = "job-ui-hidden-source-types"

export const SOURCE_TYPE_THEME_OPTIONS = [
  { value: "blue", label: "科技蓝" },
  { value: "green", label: "生态绿" },
  { value: "purple", label: "报告紫" },
  { value: "cyan", label: "社区青" },
  { value: "orange", label: "接口橙" }
]

const DEFAULT_SOURCE_TYPES = [
  {
    id: null,
    type: "recruitment_site",
    label: "招聘网站",
    description: "招聘平台与岗位 JD 来源",
    theme: "blue",
    sortNum: 1
  },
  {
    id: null,
    type: "company_official",
    label: "企业官方招聘",
    description: "企业官网、校招与社招入口",
    theme: "green",
    sortNum: 2
  },
  {
    id: null,
    type: "news_media",
    label: "新闻媒体",
    description: "行业资讯、技术媒体与专题报道",
    theme: "cyan",
    sortNum: 3
  },
  {
    id: null,
    type: "job_site",
    label: "招聘网站 JD",
    description: "聚合主流招聘平台岗位 JD",
    theme: "blue",
    sortNum: 4
  },
  {
    id: null,
    type: "company_site",
    label: "企业招聘官网",
    description: "企业官方招聘页与校招入口",
    theme: "green",
    sortNum: 5
  },
  {
    id: null,
    type: "policy_report",
    label: "政策与行业报告",
    description: "政策快讯、行业白皮书与趋势报告",
    theme: "purple",
    sortNum: 6
  },
  {
    id: null,
    type: "tech_community",
    label: "技术与开源社区",
    description: "技术论坛、社区话题与趋势资料",
    theme: "cyan",
    sortNum: 7
  },
  {
    id: null,
    type: "api_data",
    label: "Excel CSV JSON API",
    description: "结构化文件与接口同步数据",
    theme: "orange",
    sortNum: 8
  },
  {
    id: null,
    type: "government_public_recruitment",
    label: "政务公共招聘平台",
    description: "各地人社局、人事考试网等公共招聘平台",
    theme: "purple",
    sortNum: 9
  }
]

const THEME_CLASS_MAP = {
  blue: {
    typeClass: "type-job",
    cardClass: "source-type-card--job",
    heroClass: "type-hero--job"
  },
  green: {
    typeClass: "type-company",
    cardClass: "source-type-card--company",
    heroClass: "type-hero--company"
  },
  purple: {
    typeClass: "type-policy",
    cardClass: "source-type-card--policy",
    heroClass: "type-hero--policy"
  },
  cyan: {
    typeClass: "type-tech",
    cardClass: "source-type-card--tech",
    heroClass: "type-hero--tech"
  },
  orange: {
    typeClass: "type-api",
    cardClass: "source-type-card--api",
    heroClass: "type-hero--api"
  }
}

function canUseStorage() {
  return typeof window !== "undefined" && typeof window.localStorage !== "undefined"
}

function readJson(key, fallback) {
  if (!canUseStorage()) return fallback
  try {
    const raw = window.localStorage.getItem(key)
    if (!raw) return fallback
    const parsed = JSON.parse(raw)
    return parsed ?? fallback
  } catch {
    return fallback
  }
}

function writeJson(key, value) {
  if (!canUseStorage()) return
  window.localStorage.setItem(key, JSON.stringify(value))
}

function getHiddenTypes() {
  const hidden = readJson(HIDDEN_KEY, [])
  return Array.isArray(hidden) ? hidden : []
}

function readCustomTypes() {
  const types = readJson(STORAGE_KEY, [])
  return Array.isArray(types) ? types : []
}

function writeCustomTypes(types) {
  writeJson(STORAGE_KEY, types)
}

export function normalizeSourceType(item = {}) {
  const theme = THEME_CLASS_MAP[item.theme] ? item.theme : "blue"

  return {
    id: item.id ?? null,
    type: item.type || "",
    label: item.label || item.name || "未命名类型",
    description: item.description || "暂无类型说明",
    theme,
    sortNum: item.sortNum ?? 0,
    isDeletable: true,
    ...THEME_CLASS_MAP[theme]
  }
}

export function buildSourceTypeMap(list = []) {
  return list.reduce((acc, item) => {
    acc[item.type] = item
    return acc
  }, {})
}

export function getFallbackSourceTypes() {
  const hidden = new Set(getHiddenTypes())
  return DEFAULT_SOURCE_TYPES
    .filter((item) => !hidden.has(item.type))
    .map((item) => normalizeSourceType(item))
}

export function getSourceTypeList() {
  const defaults = getFallbackSourceTypes()
  const custom = readCustomTypes().map((item) => normalizeSourceType(item))
  return [...defaults, ...custom]
}

export function getSourceTypeMap() {
  return buildSourceTypeMap(getSourceTypeList())
}

export function saveSourceType(payload) {
  const label = String(payload.label || "").trim()
  if (!label) {
    throw new Error("请输入数据源类型名称")
  }

  const existed = getSourceTypeList().some(
    (item) => String(item.label || "").trim().toLowerCase() === label.toLowerCase()
  )

  if (existed) {
    throw new Error("该类型名称已存在")
  }

  const current = readCustomTypes()
  const next = {
    id: `local_${Date.now()}`,
    type: payload.type || `custom_${Date.now()}`,
    label,
    description: String(payload.description || "").trim() || "自定义来源类型",
    theme: payload.theme || "blue",
    sortNum: current.length + DEFAULT_SOURCE_TYPES.length + 1
  }

  writeCustomTypes([...current, next])
  return normalizeSourceType(next)
}

export function removeSourceType(type) {
  const customTypes = readCustomTypes()
  const customMatched = customTypes.find((item) => item.type === type)
  if (customMatched) {
    writeCustomTypes(customTypes.filter((item) => item.type !== type))
    return customMatched
  }

  const defaultMatched = DEFAULT_SOURCE_TYPES.find((item) => item.type === type)
  if (!defaultMatched) {
    throw new Error("未找到可删除的来源类型")
  }

  const hidden = getHiddenTypes()
  if (!hidden.includes(type)) {
    writeJson(HIDDEN_KEY, [...hidden, type])
  }
  return defaultMatched
}

export function updateSourceType(type, payload) {
  const customTypes = readCustomTypes()
  const customIndex = customTypes.findIndex((item) => item.type === type)
  
  if (customIndex !== -1) {
    const updated = {
      ...customTypes[customIndex],
      label: payload.label || customTypes[customIndex].label,
      description: payload.description !== undefined ? payload.description : customTypes[customIndex].description,
      theme: payload.theme || customTypes[customIndex].theme,
    }
    customTypes[customIndex] = updated
    writeCustomTypes(customTypes)
    return normalizeSourceType(updated)
  }

  const defaultType = DEFAULT_SOURCE_TYPES.find((item) => item.type === type)
  if (!defaultType) {
    throw new Error("未找到可编辑的来源类型")
  }

  const updated = {
    ...defaultType,
    label: payload.label || defaultType.label,
    description: payload.description !== undefined ? payload.description : defaultType.description,
    theme: payload.theme || defaultType.theme,
  }
  
  const custom = readCustomTypes()
  writeCustomTypes([...custom, { ...updated, id: `local_${Date.now()}` }])
  
  const hidden = getHiddenTypes()
  if (!hidden.includes(type)) {
    writeJson(HIDDEN_KEY, [...hidden, type])
  }
  
  return normalizeSourceType(updated)
}