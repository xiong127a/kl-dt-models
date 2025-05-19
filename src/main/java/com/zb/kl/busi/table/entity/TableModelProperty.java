package com.zb.kl.busi.table.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zb.kl.busi.model.entity.ModelBaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <p>
 * table_model_property对象
 * </p>
 *
 * @author qianyue
 * @since 2024-12-27 16:08:58
 */
@Data
@TableName("table_model_property")
@Schema(title = "table_model_property对象", description = "table_model_property对象")
public class TableModelProperty extends ModelBaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 数据类型
    */
    
    @Schema(description = "数据类型")
    @TableField("data_type")
    private String dataType;

    /**
     * 扩展信息
    */
    
    @Schema(description = "扩展信息")
    @TableField("extra_info")
    private String extraInfo;

    /**
     * 顺序
    */
    
    @Schema(description = "顺序")
    @TableField("ordinal")
    private Integer ordinal;


}