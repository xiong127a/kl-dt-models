package com.zb.kl.busi.llm.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.zb.kl.busi.llm.entity.LlmModelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;



/**
 * <p>
 * LLM数字模型属性 请求参数对象
 * </p>
 *
 * @author qianyue
 * @since 2025-03-05 16:53:36
 */
@Schema(title = "LLM数字模型属性请求对象",description = "LLM数字模型属性请求对象")
@Data
public class LlmModelPropertyVo extends LlmModelProperty implements Serializable {

    @TableField(exist = false)
    @Schema(description = "当前页数")
    private Long pageNo;

    @TableField(exist = false)
    @Schema(description = "每页显示条数")
    private Long pageSize;

   

}
