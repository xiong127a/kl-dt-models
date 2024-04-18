package com.zb.kl.busi.aspectmodel.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.zb.kl.busi.aspectmodel.entity.AspectModelServiceInfoEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;



/**
 * <p>
 * 自定义模型的服务实现表 请求参数对象
 * </p>
 *
 * @author hhw
 * @since 2024-04-18 10:37:13
 */
@ApiModel(value = "自定义模型的服务实现表请求对象",description = "自定义模型的服务实现表请求对象")
@Data
public class AspectModelServiceInfoVo extends AspectModelServiceInfoEntity implements Serializable {

    @TableField(exist = false)
    @ApiModelProperty("当前页数")
    private Long pageNo;

    @TableField(exist = false)
    @ApiModelProperty("每页显示条数")
    private Long pageSize;

   

}
