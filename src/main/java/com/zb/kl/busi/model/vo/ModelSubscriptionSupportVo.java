package com.zb.kl.busi.model.vo;

import cn.afterturn.easypoi.excel.annotation.ExcelIgnore;
import com.baomidou.mybatisplus.annotation.TableField;
import com.zb.kl.busi.model.entity.ModelSubscriptionSupport;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;



/**
 * <p>
 * 模型（孪生体）订阅支撑 请求参数对象
 * </p>
 *
 * @author qianyue
 * @since 2024-09-26 17:27:49
 */
@ApiModel(value = "模型（孪生体）订阅支撑请求对象",description = "模型（孪生体）订阅支撑请求对象")
@Data
public class ModelSubscriptionSupportVo extends ModelSubscriptionSupport implements Serializable {

    @TableField(exist = false)
    @ApiModelProperty("当前页数")
    private Long pageNo;

    @TableField(exist = false)
    @ApiModelProperty("每页显示条数")
    private Long pageSize;

   

}
