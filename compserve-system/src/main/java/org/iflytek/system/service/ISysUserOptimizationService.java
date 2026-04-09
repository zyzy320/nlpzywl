// D:\\wqq\\competitionsystem\\compserve\\compserve-system\\src\\main\\java\\org\\iflytek\\system\\service\\ISysUserOptimizationService.java
package org.iflytek.system.service;

public interface ISysUserOptimizationService {
    /**
     * 更新用户优化次数
     */
    int updateOptimizationCount(Long userId);
    
    /**
     * 根据用户ID获取优化次数
     */
    Integer getOptimizationCount(Long userId);
}