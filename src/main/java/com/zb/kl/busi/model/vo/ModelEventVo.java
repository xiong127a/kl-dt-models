package com.zb.kl.busi.model.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.zb.kl.busi.model.entity.ModelEvent;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;


/**
 * <p>
 * 模型（孪生体）事件 请求参数对象
 * </p>
 *
 * @author qianyue
 * @since 2024-09-12 11:05:43
 */
@ApiModel(value = "模型（孪生体）事件",description = "模型（孪生体）事件")
@Data
public class ModelEventVo extends ModelEvent implements Serializable {

    @TableField(exist = false)
    @ApiModelProperty("当前页数")
    private Long current;

    @TableField(exist = false)
    @ApiModelProperty("每页显示条数")
    private Long size;

    @TableField(exist = false)
    @ApiModelProperty("事件参数")
    private List<ModelEventFieldVo> fields;

    @TableField(exist = false)
    @ApiModelProperty("名称或编码")
    private String search;

    @TableField(exist = false)
    @ApiModelProperty("领域编码")
    private String abilityCode;

    @TableField(exist = false)
    @ApiModelProperty("领域名称")
    private String abilityName;
}
