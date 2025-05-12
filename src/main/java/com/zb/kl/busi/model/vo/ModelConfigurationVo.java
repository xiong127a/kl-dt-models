package com.zb.kl.busi.model.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.zb.kl.busi.model.entity.ModelConfiguration;
import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(title = "模型（孪生体模型）配置请求对象",description = "模型（孪生体模型）配置请求对象")
@Data
public class ModelConfigurationVo extends ModelConfiguration implements Serializable {

    @TableField(exist = false)
    @Schema(description = "当前页数")
    private Long pageNo;

    @TableField(exist = false)
    @Schema(description = "每页显示条数")
    private Long pageSize;

    @TableField(exist = false)
    @Schema(description = "配置项")
    private List<ModelConfigurationItemVo> items;

}
