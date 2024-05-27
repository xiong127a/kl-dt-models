package com.zb.kl.busi.aspectmodel.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;


/**
 * <p>
 * 自定义模型列表 请求参数对象
 * </p>
 *
 * @author hhw
 * @since 2024-01-17 17:16:28
 */
@ApiModel(value = "分页基类对象",description = "分页基类对象")
@Data
public class BasePageInfo implements Serializable {

    @ApiModelProperty("当前页数")
    private Long pageNo;

    @ApiModelProperty("每页显示条数")
    private Long pageSize;

}
