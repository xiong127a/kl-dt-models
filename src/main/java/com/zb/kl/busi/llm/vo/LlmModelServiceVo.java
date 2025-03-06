package com.zb.kl.busi.llm.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.zb.kl.busi.llm.entity.LlmModelService;
import com.zb.kl.busi.table.vo.TableModelServiceParamVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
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
@ApiModel(value = "LLM数字模型服务请求对象",description = "LLM数字模型服务请求对象")
@Data
public class LlmModelServiceVo extends LlmModelService implements Serializable {

    @TableField(exist = false)
    @ApiModelProperty("当前页数")
    private Long pageNo;

    @TableField(exist = false)
    @ApiModelProperty("每页显示条数")
    private Long pageSize;

    @TableField(exist = false)
    @ApiModelProperty("服务参数")
    private List<LlmModelServiceParamVo> params;

    @TableField(exist = false)
    @ApiModelProperty("来源类型")
    private String sourceType;

    @TableField(exist = false)
    @ApiModelProperty("来源者编码")
    private String sourceCode;

}
