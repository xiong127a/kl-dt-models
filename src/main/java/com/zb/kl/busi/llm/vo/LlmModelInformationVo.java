package com.zb.kl.busi.llm.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.zb.kl.busi.llm.entity.LlmModelInformation;
import com.zb.kl.busi.llm.entity.LlmModelProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;


/**
 * <p>
 * LLM数字模型主体 请求参数对象
 * </p>
 *
 * @author qianyue
 * @since 2025-03-05 16:43:59
 */
@ApiModel(value = "LLM数字模型主体请求对象",description = "LLM数字模型主体请求对象")
@Data
public class LlmModelInformationVo extends LlmModelInformation implements Serializable {

    @TableField(exist = false)
    @ApiModelProperty("当前页数")
    private Long pageNo;

    @TableField(exist = false)
    @ApiModelProperty("每页显示条数")
    private Long pageSize;

    @TableField(exist = false)
    @ApiModelProperty("分类名称")
    private String categoryName;

    @TableField(exist = false)
    @ApiModelProperty("模型属性列表")
    private List<LlmModelProperty> propertyList;

}
