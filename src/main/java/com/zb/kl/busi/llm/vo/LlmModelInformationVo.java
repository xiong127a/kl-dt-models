package com.zb.kl.busi.llm.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.zb.kl.busi.llm.entity.LlmModelInformation;
import com.zb.kl.busi.llm.entity.LlmModelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(name = "LLM数字模型主体请求对象",description = "LLM数字模型主体请求对象")
@Data
public class LlmModelInformationVo extends LlmModelInformation implements Serializable {

    @TableField(exist = false)
    @Schema(description = "当前页数")
    private Long pageNo;

    @TableField(exist = false)
    @Schema(description = "每页显示条数")
    private Long pageSize;

    @TableField(exist = false)
    @Schema(description = "分类名称")
    private String categoryName;

    @TableField(exist = false)
    @Schema(description = "模型属性列表")
    private List<LlmModelProperty> propertyList;

}
