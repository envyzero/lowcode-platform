package com.lowcode.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lowcode.system.entity.SysDept;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface SysDeptMapper extends BaseMapper<SysDept> {

    /** 查询某部门及其所有下级部门 ID（树递归，用于"本部门及以下"数据权限） */
    @Select("WITH RECURSIVE dept_tree AS (" +
            "  SELECT id FROM sys_dept WHERE id = #{deptId}" +
            "  UNION ALL" +
            "  SELECT d.id FROM sys_dept d INNER JOIN dept_tree t ON d.parent_id = t.id" +
            ") SELECT id FROM dept_tree")
    List<Long> selectDeptAndChildren(@org.apache.ibatis.annotations.Param("deptId") Long deptId);
}