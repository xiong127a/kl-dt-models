package com.zb.kl.busi.aspectmodel.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.zb.kl.busi.aspectmodel.entity.AspectModelType;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;



/**
 * <p>
 * 自定义模型的树形菜单 请求参数对象
 * </p>
 *
 * @author hhw
 * @since 2024-01-17 14:34:00
 */
@ApiModel(value = "自定义模型的树形菜单请求对象",description = "自定义模型的树形菜单请求对象")
@Data
public class AspectModelTypeVo extends BasePageInfo implements Serializable {

    @ApiModelProperty(value = "菜单名称",required = false)
    private String name;

    @ApiModelProperty("描述")
    private String description;


    @ApiModelProperty("数字模型类型：1(时空模型) 、2(几何模型)、3(地理模型)、4(气象模型)")
    private String aspectModelType;
}
