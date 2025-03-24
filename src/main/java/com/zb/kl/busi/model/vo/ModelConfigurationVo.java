package com.zb.kl.busi.model.vo;

import cn.afterturn.easypoi.excel.annotation.ExcelIgnore;
import com.baomidou.mybatisplus.annotation.TableField;
import com.zb.kl.busi.model.entity.ModelConfiguration;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;


/**
 * <p>
 * 模型（孪生体模型）配置 请求参数对象
 * </p>
 *
 * @author qianyue
 * @since 2025-03-23 16:51:07
 */
@ApiModel(value = "模型（孪生体模型）配置请求对象",description = "模型（孪生体模型）配置请求对象")
@Data
public class ModelConfigurationVo extends ModelConfiguration implements Serializable {

    @TableField(exist = false)
    @ApiModelProperty("当前页数")
    private Long pageNo;

    @TableField(exist = false)
    @ApiModelProperty("每页显示条数")
    private Long pageSize;

    @TableField(exist = false)
    @ApiModelProperty("配置项")
    private List<ModelConfigurationItemVo> items;

}
