package com.zb.kl.busi.llm.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.zb.kl.busi.llm.entity.LlmModelServiceParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;



/**
 * <p>
 * LLM数字模型服务参数 请求参数对象
 * </p>
 *
 * @author qianyue
 * @since 2025-03-05 16:59:33
 */
@Schema(title = "LLM数字模型服务参数请求对象",description = "LLM数字模型服务参数请求对象")
@Data
public class LlmModelServiceParamVo extends LlmModelServiceParam implements Serializable {

    @TableField(exist = false)
    @Schema(description = "当前页数")
    private Long pageNo;

    @TableField(exist = false)
    @Schema(description = "每页显示条数")
    private Long pageSize;

   

}
