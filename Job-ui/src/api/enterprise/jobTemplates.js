/**
 * 企业端 - 岗位模板 Mock API
 * -------------------------------------------------------------
 * 模板的增删查走 jobTemplates Store（单一数据源）。
 * 接入真实后端时，将 mockResponse 替换为 request 即可。
 */
import { mockResponse } from "./_mock";
import useJobTemplatesStore from "@/store/modules/jobTemplates";

// 获取全部岗位模板
export function getJobTemplates() {
  const store = useJobTemplatesStore();
  return mockResponse(store.templates);
}

// 保存模板（新增 / 更新）
export function saveJobTemplate(data) {
  const store = useJobTemplatesStore();
  const id = data.id || `tpl-${Date.now()}`;
  store.saveTemplate({ ...data, id });
  return mockResponse({ success: true, id });
}

// 删除模板
export function deleteJobTemplate(id) {
  const store = useJobTemplatesStore();
  store.removeTemplate(id);
  return mockResponse({ success: true, id });
}
