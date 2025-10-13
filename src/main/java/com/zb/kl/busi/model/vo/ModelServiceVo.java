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

    /*
     * 以下字段参考 ModelServiceSource类
     */
    @Schema(description = "所属服务id（关联model_service表id）")
    @TableField(exist = false)
    private String serviceId;
    @Schema(description = "自定义源码（自定义服务源码、规则服务源码）")
    @TableField(exist = false)
    private String source;
    @Schema(description = "规则JSON，前端回显规则服务样式")
    @TableField(exist = false)
    private String ruleJson;
    @Schema(description = "辅助代码类型（js、drools）")
    @TableField(exist = false)
    private String processType;
    @Schema(description = "对外服务（是否对外开放服务，0:否  1:是）")
    @TableField(exist = false)
    private Boolean external;
    @Schema(description = "对外服务（MCP，是否对外开放服务，0:否  1:是）")
    @TableField(exist = false)
    private Boolean externalMcp;
    @Schema(description = "扩展信息（JSON）")
    @TableField(exist = false)
    private String extraInfo;

    @Schema(description = "服务实现id（model_service_source的id）")
    @TableField(exist = false)
    private String implId;
    @Schema(description = "当前模型id")
    @TableField(exist = false)
    private String currModelId;
    @Schema(description = "模型编码")
    @TableField(exist = false)
    private String modelCode;
    @Schema(description = "模型名称")
    @TableField(exist = false)
    private String modelName;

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
