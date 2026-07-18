/**
 * 企业端 Mock API 公共工具
 * -------------------------------------------------------------
 * 提供统一的延迟模拟与深拷贝，保证 mock 数据源不被页面修改污染。
 * 对接后端时，各 api 文件只需把 mockResponse(...) 替换为 request({...}) 即可。
 */

// 深拷贝，避免页面直接修改 mock 源数据
export function clone(data) {
  return JSON.parse(JSON.stringify(data));
}

// 模拟 300-800ms 网络延迟并返回数据的 Promise
export function mockResponse(data, { min = 300, max = 800 } = {}) {
  const delay = Math.floor(Math.random() * (max - min)) + min;
  return new Promise((resolve) => {
    setTimeout(() => resolve(clone(data)), delay);
  });
}
