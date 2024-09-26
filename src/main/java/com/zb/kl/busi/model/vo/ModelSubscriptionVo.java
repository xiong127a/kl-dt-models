package com.zb.kl.busi.model.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.zb.kl.busi.model.entity.ModelSubscription;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;



/**
 * <p>
 * 模型（孪生体模型）订阅 请求参数对象
 * </p>
 *
 * @author qianyue
 * @since 2024-09-18 11:15:13
 */
@ApiModel(value = "模型（孪生体模型）订阅请求对象",description = "模型（孪生体模型）订阅请求对象")
@Data
public class ModelSubscriptionVo extends ModelSubscription implements Serializable {

    @TableField(exist = false)
    @ApiModelProperty("领域编码")
    private String abilityCode;

    @TableField(exist = false)
    @ApiModelProperty("领域名称")
    private String abilityName;
}
