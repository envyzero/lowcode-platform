package com.lowcode.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lowcode.system.entity.SysUser;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 角色-菜单关联表 Mapper（复合主键）。
 */
public interface SysRoleMenuMapper extends BaseMapper<SysUser> {

    @Insert({
        "<script>",
        "INSERT INTO sys_role_menu (role_id, menu_id) VALUES ",
        "<foreach collection='menuIds' item='menuId' separator=','>",
        "(#{roleId}, #{menuId})",
        "</foreach>",
        "</script>"
    })
    int batchInsertRoleMenus(@Param("roleId") Long roleId, @Param("menuIds") List<Long> menuIds);

    @Select("SELECT menu_id FROM sys_role_menu WHERE role_id = #{roleId}")
    List<Long> selectMenuIdsByRoleId(@Param("roleId") Long roleId);
}