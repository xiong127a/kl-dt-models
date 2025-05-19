package com.zb.kl.busi.llm.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.zb.kl.busi.llm.entity.LlmModelService;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;


/**
 * <p>
 * LLM数字模型服务 请求参数对象
 * </p>
 *
 * @author qianyue
 * @since 2025-03-05 16:59:05
 */
@Schema(title = "LLM数字模型服务请求对象",description = "LLM数字模型服务请求对象")
@Data
public class LlmModelServiceVo extends LlmModelService implements Serializable {

    @TableField(exist = false)
    @Schema(description = "当前页数")
    private Long pageNo;

    @TableField(exist = false)
    @Schema(description = "每页显示条数")
    private Long pageSize;

    @TableField(exist = false)
    @Schema(description = "服务参数")
    private List<LlmModelServiceParamVo> params;

    @TableField(exist = false)
    @Schema(description = "来源类型")
    private String sourceType;

    @TableField(exist = false)
    @Schema(description = "来源者编码")
    private String sourceCode;

}
