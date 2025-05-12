package com.zb.kl.busi.llm.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zb.kl.busi.model.entity.ModelBaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <p>
 * LLM数字模型服务对象
 * </p>
 *
 * @author qianyue
 * @since 2025-03-05 16:59:05
 */
@Data
@TableName("llm_model_service")
@Schema(title = "LLM数字模型服务对象", description = "LLM数字模型服务对象")
public class LlmModelService extends ModelBaseEntity {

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
     * 处理类型（JS）
    */
    
    @Schema(description = "处理类型（JS）")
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