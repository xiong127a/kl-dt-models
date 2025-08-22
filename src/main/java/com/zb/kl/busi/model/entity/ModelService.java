package com.zb.kl.busi.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <p>
 * 服务（孪生体、数字模型等）对象
 * </p>
 *
 * @author qianyue
 * @since 2024-08-29 14:26:31
 */
@Data
@TableName("model_service")
@Schema(title = "服务（孪生体、数字模型等）对象", description = "服务（孪生体、数字模型等）对象")
public class ModelService extends ModelBaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 响应（输出）名称
    */
    
    @Schema(description = "响应（输出）名称")
    @TableField("response_name")
    private String responseName;

    /**
     * 响应（输出）类型
    */
    
    @Schema(description = "响应（输出）类型")
    @TableField("response_type")
    private String responseType;

    /**
     * 响应（输出）描述
    */
    
    @Schema(description = "响应（输出）描述")
    @TableField("response_description")
    private String responseDescription;

    /**
     * 接口的请求方法，例如: GET,HEAD,POST,PUT,PATCH,DELETE,OPTIONS,TRACE
    */
    
    @Schema(description = "接口的请求方法，例如: GET,HEAD,POST,PUT,PATCH,DELETE,OPTIONS,TRACE")
    @TableField("request_method")
    private String requestMethod;

    /**
     * 来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：扩展或继承）
     */

    @Schema(description = "来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：扩展或继承）")
    @TableField("source_type")
    private String sourceType;

    /**
     * 来源模型id（关联model_information表id），可能会有内置模型id
     */

    @Schema(description = "来源模型code（关联model_information表code），可能会有内置模型code")
    @TableField("source_code")
    private String sourceCode;

    /**
     * 分类
     */
    @Schema(description = "所属分类")
    @TableField("category")
    private String category;
}
