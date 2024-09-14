package com.zb.kl.busi.model.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.zb.kl.busi.model.entity.ModelEventField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;



/**
 * <p>
 * 模型（孪生体模型）事件字段 请求参数对象
 * </p>
 *
 * @author qianyue
 * @since 2024-09-12 11:07:33
 */
@ApiModel(value = "模型（孪生体模型）事件字段",description = "模型（孪生体模型）事件字段")
@Data
public class ModelEventFieldVo extends ModelEventField implements Serializable {

    @TableField(exist = false)
    @ApiModelProperty("当前页数")
    private Long pageNo;

    @TableField(exist = false)
    @ApiModelProperty("每页显示条数")
    private Long pageSize;

   

}
