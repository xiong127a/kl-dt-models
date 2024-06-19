package com.zb.kl.busi.aspectmodel.vo;

import cn.afterturn.easypoi.excel.annotation.ExcelIgnore;
import com.baomidou.mybatisplus.annotation.TableField;
import com.zb.kl.busi.aspectmodel.entity.AspectModelSubscription;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;



/**
 * <p>
 * 自定义模型的事件订阅信息 请求参数对象
 * </p>
 *
 * @author hhw
 * @since 2024-04-22 14:14:11
 */
@ApiModel(value = "自定义模型的事件订阅信息请求对象",description = "自定义模型的事件订阅信息请求对象")
@Data
public class AspectModelSubscriptionVo extends AspectModelSubscription implements Serializable {

    @TableField(exist = false)
    @ApiModelProperty("当前页数")
    private Long pageNo;

    @TableField(exist = false)
    @ApiModelProperty("每页显示条数")
    private Long pageSize;

   

}
