package com.zb.kl.busi.llm.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zb.kl.kldtmetadata.types.LLMType;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * LLM数字模型主体对象
 * </p>
 *
 * @author qianyue
 * @since 2025-03-05 16:43:59
 */
@Data
@TableName("llm_model_information")
@ApiModel(value = "LLM数字模型主体对象", description = "LLM数字模型主体对象")
public class LlmModelInformation implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
    */
    
    @ApiModelProperty("主键id")
    @TableId("id")
    private String id;

    /**
     * 编码
    */
    
    @ApiModelProperty("编码")
    @TableField("code")
    private String code;

    /**
     * 名称
    */
    
    @ApiModelProperty("名称")
    @TableField("name")
    private String name;

    /**
     * 描述
    */
    
    @ApiModelProperty("描述")
    @TableField("description")
    private String description;

    /**
     * 模型类型（AspectModel:数字模型；默认）
    */
    
    @ApiModelProperty("模型类型（AspectModel:数字模型；默认）")
    @TableField("model_type")
    private String modelType;

    /**
     * 数字模型类型（时空模型、几何模型、地理模型、气象模型、AI模型、LLM模型、数据表模型、数据模型等）
    */
    
    @ApiModelProperty("数字模型类型（时空模型、几何模型、地理模型、气象模型、AI模型、LLM模型、数据表模型、数据模型等）")
    @TableField("aspect_type")
    private String aspectType;

    /**
     * LLM类型（TEXT、CHAT）
     */

    @ApiModelProperty("LLM类型（TEXT、CHAT）")
    @TableField("llm_type")
    private LLMType llmType = LLMType.NOTHING;

    /**
     * 分类id
    */
    
    @ApiModelProperty("分类id")
    @TableField("category_id")
    private String categoryId;

    /**
     * 是否私有
    */
    
    @ApiModelProperty("是否私有")
    @TableField("personal")
    private Boolean personal;

    /**
     * 是否删除
    */
    
    @ApiModelProperty("是否删除")
    @TableField("deleted")
    private Boolean deleted;

    /**
     * 创建者id
    */
    
    @ApiModelProperty("创建者id")
    @TableField("creator_id")
    private String creatorId;

    /**
     * 更新者id
    */
    
    @ApiModelProperty("更新者id")
    @TableField("updater_id")
    private String updaterId;

    /**
     * 创建时间
    */
    
    @ApiModelProperty("创建时间")
    @TableField("create_time")
    private LocalDateTime createTime;

    /**
     * 更新时间
    */
    
    @ApiModelProperty("更新时间")
    @TableField("update_time")
    private LocalDateTime updateTime;


}