package org.iflytek.system.service.impl;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.iflytek.common.annotation.DataScope;
import org.iflytek.common.constant.UserConstants;
import org.iflytek.common.core.domain.TreeSelect;
import org.iflytek.common.core.domain.entity.SysDept;
import org.iflytek.common.core.domain.entity.SysRole;
import org.iflytek.common.core.text.Convert;
import org.iflytek.common.exception.ServiceException;
import org.iflytek.common.utils.SecurityUtils;
import org.iflytek.common.utils.StringUtils;
import org.iflytek.common.utils.spring.SpringUtils;
import org.iflytek.system.mapper.SysDeptMapper;
import org.iflytek.system.mapper.SysRoleMapper;
import org.iflytek.system.service.ISysDeptService;

/**
 * 部门管理 服务实现
 * 
 * @author ruoyi
 */
@Service
public class SysDeptServiceImpl implements ISysDeptService
{
    @Autowired
    private SysDeptMapper deptMapper;

    @Autowired
    private SysRoleMapper roleMapper;

    /**
     * 查询部门管理数据
     * 
     * @param dept 部门信息
     * @return 部门信息集合
     */
    @Override
    @DataScope(deptAlias = "d")
    public List<SysDept> selectDeptList(SysDept dept)
    {
        return deptMapper.selectDeptList(dept);
    }

    /**
     * 查询部门列表（公开场景使用，不做数据权限过滤，仅返回正常状态的部门）
     *
     * @param dept 部门信息
     * @return 部门信息集合
     */
    @Override
    public List<SysDept> selectDeptListPublic(SysDept dept)
    {
        if (StringUtils.isBlank(dept.getStatus()))
        {
            dept.setStatus(UserConstants.DEPT_NORMAL);
        }
        if (StringUtils.isBlank(dept.getDelFlag()))
        {
            dept.setDelFlag(UserConstants.DEPT_NORMAL);
        }
        // 防止 Mapper XML 中 ${params.dataScope} 取 null 导致 SQL 语法错误
        dept.getParams().putIfAbsent("dataScope", "");
        return deptMapper.selectDeptList(dept);
    }

    /**
     * 查询部门下拉树结构（公开场景使用，不做数据权限过滤）
     *
     * @param dept 部门信息
     * @return 部门下拉树集合
     */
    @Override
    public List<TreeSelect> selectDeptTreeSelectPublic(SysDept dept)
    {
        List<SysDept> depts = selectDeptListPublic(dept);
        return buildDeptTreeSelect(depts);
    }

    /**
     * 根据部门名称获取或自动创建部门（企业用户自填部门用，无需管理员预先创建）
     */
    @Override
    public SysDept getOrCreateDeptByName(Long currentDeptId, String targetDeptName)
    {
        final Long fallbackParentId = 100L;
        final String rootAncestors = "0";

        Long parentId = fallbackParentId;
        String parentAncestors = rootAncestors + "," + fallbackParentId;

        // 1. 优先从用户原所属部门的父节点下挂
        if (currentDeptId != null && currentDeptId > 0)
        {
            SysDept currentDept = deptMapper.selectDeptById(currentDeptId);
            if (currentDept != null && UserConstants.DEPT_NORMAL.equals(currentDept.getDelFlag()))
            {
                SysDept parent = currentDept.getParentId() != null ? deptMapper.selectDeptById(currentDept.getParentId()) : null;
                if (parent != null && UserConstants.DEPT_NORMAL.equals(parent.getStatus())
                        && UserConstants.DEPT_NORMAL.equals(parent.getDelFlag()))
                {
                    parentId = parent.getDeptId();
                    parentAncestors = parent.getAncestors() + "," + parent.getDeptId();
                }
                else if (UserConstants.DEPT_NORMAL.equals(currentDept.getStatus()))
                {
                    // 原部门本身就是可挂的正常父节点，直接挂在原部门同级（同父）
                    parentId = currentDept.getParentId() != null && currentDept.getParentId() > 0
                            ? currentDept.getParentId() : fallbackParentId;
                    SysDept p = deptMapper.selectDeptById(parentId);
                    if (p != null)
                    {
                        parentAncestors = p.getAncestors() + "," + p.getDeptId();
                    }
                }
            }
        }

        // 2. 在选定父节点下查同名部门，能复用直接返回
        SysDept existed = deptMapper.checkDeptNameUnique(targetDeptName, parentId);
        if (existed != null && existed.getDeptId() != null)
        {
            return existed;
        }

        // 3. 不存在则自动创建新部门：直接绕过 insertDept 里的 checkDeptDataScope 权限校验，用原生 SQL 插入
        SysDept newDept = new SysDept();
        newDept.setParentId(parentId);
        newDept.setAncestors(parentAncestors);
        newDept.setDeptName(targetDeptName);
        newDept.setOrderNum(0);
        newDept.setStatus(UserConstants.DEPT_NORMAL);
        newDept.setDelFlag(UserConstants.DEPT_NORMAL);
        if (SecurityUtils.getAuthentication() != null && SecurityUtils.getLoginUser() != null)
        {
            String currentUsername = SecurityUtils.getUsername();
            newDept.setCreateBy(currentUsername);
            newDept.setUpdateBy(currentUsername);
        }
        deptMapper.insertDept(newDept);
        return newDept;
    }

    /**
     * 查询部门树结构信息
     * 
     * @param dept 部门信息
     * @return 部门树信息集合
     */
    @Override
    public List<TreeSelect> selectDeptTreeList(SysDept dept)
    {
        List<SysDept> depts = SpringUtils.getAopProxy(this).selectDeptList(dept);
        return buildDeptTreeSelect(depts);
    }

    /**
     * 构建前端所需要树结构
     * 
     * @param depts 部门列表
     * @return 树结构列表
     */
    @Override
    public List<SysDept> buildDeptTree(List<SysDept> depts)
    {
        List<SysDept> returnList = new ArrayList<SysDept>();
        List<Long> tempList = depts.stream().map(SysDept::getDeptId).collect(Collectors.toList());
        for (SysDept dept : depts)
        {
            // 如果是顶级节点, 遍历该父节点的所有子节点
            if (!tempList.contains(dept.getParentId()))
            {
                recursionFn(depts, dept);
                returnList.add(dept);
            }
        }
        if (returnList.isEmpty())
        {
            returnList = depts;
        }
        return returnList;
    }

    /**
     * 构建前端所需要下拉树结构
     * 
     * @param depts 部门列表
     * @return 下拉树结构列表
     */
    @Override
    public List<TreeSelect> buildDeptTreeSelect(List<SysDept> depts)
    {
        List<SysDept> deptTrees = buildDeptTree(depts);
        return deptTrees.stream().map(TreeSelect::new).collect(Collectors.toList());
    }

    /**
     * 根据角色ID查询部门树信息
     * 
     * @param roleId 角色ID
     * @return 选中部门列表
     */
    @Override
    public List<Long> selectDeptListByRoleId(Long roleId)
    {
        SysRole role = roleMapper.selectRoleById(roleId);
        return deptMapper.selectDeptListByRoleId(roleId, role.isDeptCheckStrictly());
    }

    /**
     * 根据部门ID查询信息
     * 
     * @param deptId 部门ID
     * @return 部门信息
     */
    @Override
    public SysDept selectDeptById(Long deptId)
    {
        return deptMapper.selectDeptById(deptId);
    }

    /**
     * 根据ID查询所有子部门（正常状态）
     * 
     * @param deptId 部门ID
     * @return 子部门数
     */
    @Override
    public int selectNormalChildrenDeptById(Long deptId)
    {
        return deptMapper.selectNormalChildrenDeptById(deptId);
    }

    /**
     * 是否存在子节点
     * 
     * @param deptId 部门ID
     * @return 结果
     */
    @Override
    public boolean hasChildByDeptId(Long deptId)
    {
        int result = deptMapper.hasChildByDeptId(deptId);
        return result > 0;
    }

    /**
     * 查询部门是否存在用户
     * 
     * @param deptId 部门ID
     * @return 结果 true 存在 false 不存在
     */
    @Override
    public boolean checkDeptExistUser(Long deptId)
    {
        int result = deptMapper.checkDeptExistUser(deptId);
        return result > 0;
    }

    /**
     * 校验部门名称是否唯一
     * 
     * @param dept 部门信息
     * @return 结果
     */
    @Override
    public boolean checkDeptNameUnique(SysDept dept)
    {
        Long deptId = StringUtils.isNull(dept.getDeptId()) ? -1L : dept.getDeptId();
        SysDept info = deptMapper.checkDeptNameUnique(dept.getDeptName(), dept.getParentId());
        if (StringUtils.isNotNull(info) && info.getDeptId().longValue() != deptId.longValue())
        {
            return UserConstants.NOT_UNIQUE;
        }
        return UserConstants.UNIQUE;
    }

    /**
     * 校验部门是否有数据权限
     * 
     * @param deptId 部门id
     */
    @Override
    public void checkDeptDataScope(Long deptId)
    {
        if (!SecurityUtils.isAdmin() && StringUtils.isNotNull(deptId))
        {
            SysDept dept = new SysDept();
            dept.setDeptId(deptId);
            List<SysDept> depts = SpringUtils.getAopProxy(this).selectDeptList(dept);
            if (StringUtils.isEmpty(depts))
            {
                throw new ServiceException("没有权限访问部门数据！");
            }
        }
    }

    /**
     * 新增保存部门信息
     * 
     * @param dept 部门信息
     * @return 结果
     */
    @Override
    public int insertDept(SysDept dept)
    {
        SysDept info = deptMapper.selectDeptById(dept.getParentId());
        // 如果父节点不为正常状态,则不允许新增子节点
        if (!UserConstants.DEPT_NORMAL.equals(info.getStatus()))
        {
            throw new ServiceException("部门停用，不允许新增");
        }
        dept.setAncestors(info.getAncestors() + "," + dept.getParentId());
        return deptMapper.insertDept(dept);
    }

    /**
     * 修改保存部门信息
     * 
     * @param dept 部门信息
     * @return 结果
     */
    @Override
    public int updateDept(SysDept dept)
    {
        SysDept newParentDept = deptMapper.selectDeptById(dept.getParentId());
        SysDept oldDept = deptMapper.selectDeptById(dept.getDeptId());
        if (StringUtils.isNotNull(newParentDept) && StringUtils.isNotNull(oldDept))
        {
            String newAncestors = newParentDept.getAncestors() + "," + newParentDept.getDeptId();
            String oldAncestors = oldDept.getAncestors();
            dept.setAncestors(newAncestors);
            updateDeptChildren(dept.getDeptId(), newAncestors, oldAncestors);
        }
        int result = deptMapper.updateDept(dept);
        if (UserConstants.DEPT_NORMAL.equals(dept.getStatus()) && StringUtils.isNotEmpty(dept.getAncestors())
                && !StringUtils.equals("0", dept.getAncestors()))
        {
            // 如果该部门是启用状态，则启用该部门的所有上级部门
            updateParentDeptStatusNormal(dept);
        }
        return result;
    }

    /**
     * 修改该部门的父级部门状态
     * 
     * @param dept 当前部门
     */
    private void updateParentDeptStatusNormal(SysDept dept)
    {
        String ancestors = dept.getAncestors();
        Long[] deptIds = Convert.toLongArray(ancestors);
        deptMapper.updateDeptStatusNormal(deptIds);
    }

    /**
     * 修改子元素关系
     * 
     * @param deptId 被修改的部门ID
     * @param newAncestors 新的父ID集合
     * @param oldAncestors 旧的父ID集合
     */
    public void updateDeptChildren(Long deptId, String newAncestors, String oldAncestors)
    {
        List<SysDept> children = deptMapper.selectChildrenDeptById(deptId);
        for (SysDept child : children)
        {
            child.setAncestors(child.getAncestors().replaceFirst(oldAncestors, newAncestors));
        }
        if (children.size() > 0)
        {
            deptMapper.updateDeptChildren(children);
        }
    }

    /**
     * 删除部门管理信息
     * 
     * @param deptId 部门ID
     * @return 结果
     */
    @Override
    public int deleteDeptById(Long deptId)
    {
        return deptMapper.deleteDeptById(deptId);
    }

    /**
     * 递归列表
     */
    private void recursionFn(List<SysDept> list, SysDept t)
    {
        // 得到子节点列表
        List<SysDept> childList = getChildList(list, t);
        t.setChildren(childList);
        for (SysDept tChild : childList)
        {
            if (hasChild(list, tChild))
            {
                recursionFn(list, tChild);
            }
        }
    }

    /**
     * 得到子节点列表
     */
    private List<SysDept> getChildList(List<SysDept> list, SysDept t)
    {
        List<SysDept> tlist = new ArrayList<SysDept>();
        Iterator<SysDept> it = list.iterator();
        while (it.hasNext())
        {
            SysDept n = (SysDept) it.next();
            if (StringUtils.isNotNull(n.getParentId()) && n.getParentId().longValue() == t.getDeptId().longValue())
            {
                tlist.add(n);
            }
        }
        return tlist;
    }

    /**
     * 判断是否有子节点
     */
    private boolean hasChild(List<SysDept> list, SysDept t)
    {
        return getChildList(list, t).size() > 0;
    }
}