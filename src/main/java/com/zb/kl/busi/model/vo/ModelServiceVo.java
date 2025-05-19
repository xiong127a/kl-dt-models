package com.zb.kl.busi.model.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.zb.kl.busi.model.entity.ModelService;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.List;


/**
 * <p>
 * 服务（孪生体、数字模型等） 请求参数对象
 * </p>
 *
 * @author qianyue
 * @since 2024-08-29 14:26:31
 */
@EqualsAndHashCode(callSuper = true)
@Schema(title = "服务（孪生体、数字模型等）请求对象",description = "服务（孪生体、数字模型等）请求对象")
@Data
public class ModelServiceVo extends ModelService implements Serializable {

    @TableField(exist = false)
    @Schema(description = "服务信息（参数）")
    private List<ModelServiceInfoVo> serviceInfos ;

    @TableField(exist = false)
    @Schema(description = "领域编码")
    private String abilityCode;

    @TableField(exist = false)
    @Schema(description = "领域名称")
    private String abilityName;
}
