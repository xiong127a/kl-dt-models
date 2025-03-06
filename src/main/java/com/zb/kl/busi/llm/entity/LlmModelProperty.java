package com.zb.kl.busi.llm.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zb.kl.busi.model.entity.ModelBaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * LLM数字模型属性对象
 * </p>
 *
 * @author qianyue
 * @since 2025-03-05 16:53:36
 */
@Data
@TableName("llm_model_property")
@ApiModel(value = "LLM数字模型属性对象", description = "LLM数字模型属性对象")
public class LlmModelProperty extends ModelBaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 数据类型
    */
    
    @ApiModelProperty("数据类型")
    @TableField("data_type")
    private String dataType;

    /**
     * 扩展信息（JSON）
    */
    
    @ApiModelProperty("扩展信息（JSON）")
    @TableField("extra_info")
    private String extraInfo;

    /**
     * 序号
    */
    
    @ApiModelProperty("序号")
    @TableField("ordinal")
    private Integer ordinal;

}