package com.zb.kl.busi.table.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zb.kl.busi.model.entity.ModelBaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <p>
 * table_model_service对象
 * </p>
 *
 * @author qianyue
 * @since 2024-12-27 16:09:25
 */
@Data
@TableName("table_model_service")
@Schema(title = "table_model_service对象", description = "table_model_service对象")
public class TableModelService extends ModelBaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 响应名称
    */
    
    @Schema(description = "响应名称")
    @TableField("response_name")
    private String responseName;

    /**
     * 响应类型
    */
    
    @Schema(description = "响应类型")
    @TableField("response_type")
    private String responseType;

    /**
     * 响应描述
    */
    
    @Schema(description = "响应描述")
    @TableField("response_description")
    private String responseDescription;

    /**
     * 辅助代码类型
    */
    
    @Schema(description = "辅助代码类型")
    @TableField("process_type")
    private String processType;

    /**
     * 源码
    */
    
    @Schema(description = "源码")
    @TableField("source")
    private String source;

    /**
     * 是否对外
    */
    
    @Schema(description = "是否对外")
    @TableField("external")
    private Boolean external;

    /**
     * 扩展信息
    */
    
    @Schema(description = "扩展信息")
    @TableField("extra_info")
    private String extraInfo;

}