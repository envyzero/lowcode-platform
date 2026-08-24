package com.lowcode.system.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 系统部门（树形）。
 */
@Data
@TableName("sys_dept")
public class SysDept {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long parentId;

    private String deptName;

    private Integer sort;

    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /** 非表字段：子部门 */
    @TableField(exist = false)
    private List<SysDept> children;
}