package com.zb.kl.busi.model.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.zb.kl.busi.model.entity.ModelServiceSupport;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;



/**
 * <p>
 * 模型（孪生体、数字模型等）服务支撑表 请求参数对象
 * </p>
 *
 * @author qianyue
 * @since 2024-09-20 16:11:28
 */
@Schema(title = "模型（孪生体、数字模型等）服务支撑表请求对象",description = "模型（孪生体、数字模型等）服务支撑表请求对象")
@Data
public class ModelServiceSupportVo extends ModelServiceSupport implements Serializable {

    @TableField(exist = false)
    @Schema(description = "当前页数")
    private Long pageNo;

    @TableField(exist = false)
    @Schema(description = "每页显示条数")
    private Long pageSize;

   

}
