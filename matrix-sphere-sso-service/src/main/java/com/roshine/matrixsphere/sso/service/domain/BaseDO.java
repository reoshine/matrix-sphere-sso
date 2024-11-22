package com.roshine.matrixsphere.sso.service.domain;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author roshine
 * @version 1.0.0
 * @date 2022-08-04 21:27
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class BaseDO<T extends Model<T>> extends Model<T> implements Serializable {

    @Serial
    private static final long serialVersionUID = -2548248444612845271L;

    @Schema(defaultValue = "主键id")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(defaultValue = "创建人id")
    @TableField(value = "create_by", fill = FieldFill.INSERT)
    private Long createBy;

    @Schema(defaultValue = "创建人")
    @TableField(value = "create_by_name", fill = FieldFill.INSERT)
    private String createByName;

    @Schema(defaultValue = "创建时间")
    @TableField(value = "gmt_create", fill = FieldFill.INSERT)
    private LocalDateTime gmtCreate;

    @Schema(defaultValue = "修改人id")
    @TableField(value = "modify_by", fill = FieldFill.INSERT_UPDATE)
    private Long modifyBy;

    @Schema(defaultValue = "修改人")
    @TableField(value = "modify_by_name", fill = FieldFill.INSERT)
    private String modifyByName;

    @Schema(defaultValue = "修改时间")
    @TableField(value = "gmt_modify", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime gmtModify;

    @Schema(defaultValue = "是否已删除 1-已删除 0-未删除")
    @TableField(value = "is_deleted", fill = FieldFill.INSERT)
    private Integer isDeleted;

    @Schema(defaultValue = "版本号")
    @TableField(value = "version", fill = FieldFill.INSERT)
    private Long version;
}
