package org.iflytek.system.service;

import java.util.List;
import org.iflytek.common.core.domain.TreeSelect;
import org.iflytek.common.core.domain.entity.SysDept;

/**
 * 部门管理 服务层
 * 
 * @author ruoyi
 */
public interface ISysDeptService
{
    /**
     * 查询部门管理数据
     * 
     * @param dept 部门信息
     * @return 部门信息集合
     */
    public List<SysDept> selectDeptList(SysDept dept);

    /**
     * 查询部门管理树
     * 
     * @param dept 部门信息
     * @return 所有部门信息
     */
    public List<TreeSelect> selectDeptTreeList(SysDept dept);

    /**
     * 查询部门列表（公开场景使用，不做数据权限过滤，仅返回正常状态）
     *
     * @param dept 部门信息
     * @return 部门信息集合
     */
    public List<SysDept> selectDeptListPublic(SysDept dept);

    /**
     * 查询部门下拉树结构（公开场景使用，不做数据权限过滤）
     *
     * @param dept 部门信息
     * @return 部门下拉树集合
     */
    public List<TreeSelect> selectDeptTreeSelectPublic(SysDept dept);

    /**
     * 根据部门名称获取或自动创建部门（企业用户自填部门用，无需管理员预先创建）
     * 查找逻辑：优先使用当前用户原部门的父部门作为新部门父节点；若原部门不存在则挂到根节点 parentId=100
     * 重名逻辑：同一父部门下同名的直接复用 ID，不同名创建新部门
     *
     * @param currentDeptId   当前登录用户原所属部门ID（可为空）
     * @param targetDeptName  用户填写的部门名称（已trim）
     * @return 最终返回的部门对象（一定含 deptId）
     */
    public SysDept getOrCreateDeptByName(Long currentDeptId, String targetDeptName);

    /**
     * 构建前端所需要树结构
     * 
     * @param depts 部门列表
     * @return 树结构列表
     */
    public List<SysDept> buildDeptTree(List<SysDept> depts);

    /**
     * 构建前端所需要下拉树结构
     * 
     * @param depts 部门列表
     * @return 下拉树结构列表
     */
    public List<TreeSelect> buildDeptTreeSelect(List<SysDept> depts);

    /**
     * 根据角色ID查询部门树信息
     * 
     * @param roleId 角色ID
     * @return 选中部门列表
     */
    public List<Long> selectDeptListByRoleId(Long roleId);

    /**
     * 根据部门ID查询信息
     * 
     * @param deptId 部门ID
     * @return 部门信息
     */
    public SysDept selectDeptById(Long deptId);

    /**
     * 根据ID查询所有子部门（正常状态）
     * 
     * @param deptId 部门ID
     * @return 子部门数
     */
    public int selectNormalChildrenDeptById(Long deptId);

    /**
     * 是否存在部门子节点
     * 
     * @param deptId 部门ID
     * @return 结果
     */
    public boolean hasChildByDeptId(Long deptId);

    /**
     * 查询部门是否存在用户
     * 
     * @param deptId 部门ID
     * @return 结果 true 存在 false 不存在
     */
    public boolean checkDeptExistUser(Long deptId);

    /**
     * 校验部门名称是否唯一
     * 
     * @param dept 部门信息
     * @return 结果
     */
    public boolean checkDeptNameUnique(SysDept dept);

    /**
     * 校验部门是否有数据权限
     * 
     * @param deptId 部门id
     */
    public void checkDeptDataScope(Long deptId);

    /**
     * 新增保存部门信息
     * 
     * @param dept 部门信息
     * @return 结果
     */
    public int insertDept(SysDept dept);

    /**
     * 修改保存部门信息
     * 
     * @param dept 部门信息
     * @return 结果
     */
    public int updateDept(SysDept dept);

    /**
     * 删除部门管理信息
     * 
     * @param deptId 部门ID
     * @return 结果
     */
    public int deleteDeptById(Long deptId);
}