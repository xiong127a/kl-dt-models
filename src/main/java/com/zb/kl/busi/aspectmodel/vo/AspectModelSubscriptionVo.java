package com.zb.kl.busi.aspectmodel.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.zb.kl.busi.aspectmodel.entity.AspectModelSubscription;
import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(title = "自定义模型的事件订阅信息请求对象",description = "自定义模型的事件订阅信息请求对象")
@Data
public class AspectModelSubscriptionVo extends AspectModelSubscription implements Serializable {

    @TableField(exist = false)
    @Schema(description = "当前页数")
    private Long pageNo;

    @TableField(exist = false)
    @Schema(description = "每页显示条数")
    private Long pageSize;

   

}
