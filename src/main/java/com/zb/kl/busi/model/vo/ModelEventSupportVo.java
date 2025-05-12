package com.zb.kl.busi.model.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.zb.kl.busi.model.entity.ModelEventSupport;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;



/**
 * <p>
 * 模型（孪生体）事件支撑 请求参数对象
 * </p>
 *
 * @author qianyue
 * @since 2024-09-26 16:48:13
 */
@Schema(title = "模型（孪生体）事件支撑请求对象",description = "模型（孪生体）事件支撑请求对象")
@Data
public class ModelEventSupportVo extends ModelEventSupport implements Serializable {

    @TableField(exist = false)
    @Schema(description = "当前页数")
    private Long pageNo;

    @TableField(exist = false)
    @Schema(description = "每页显示条数")
    private Long pageSize;

   

}
