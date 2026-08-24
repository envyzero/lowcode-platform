package ${packageName}.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * ${tableComment}
 */
@Data
@TableName("${meta.tableName}")
public class ${className} {

<#list meta.columns as col>
<#if col.primaryKey>
    @TableId(type = IdType.ASSIGN_ID)
    private ${col.javaType} ${col.propertyName};
<#elseif col.propertyName == 'createTime' || col.propertyName == 'createBy'>
    @TableField(fill = FieldFill.INSERT)
    private ${col.javaType} ${col.propertyName};
<#elseif col.propertyName == 'updateTime' || col.propertyName == 'updateBy'>
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private ${col.javaType} ${col.propertyName};
<#else>
    private ${col.javaType} ${col.propertyName};
</#if>
</#list>
}