package com.zb.kl.busi.model.entity;

import cn.afterturn.easypoi.excel.annotation.Excel;
import cn.afterturn.easypoi.excel.annotation.ExcelIgnore;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.zb.kl.kldtmetadata.types.OriginType;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.util.*;
import java.io.Serializable;
import java.time.LocalDateTime;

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
@ApiModel(value = "服务（孪生体、数字模型等）对象", description = "服务（孪生体、数字模型等）对象")
public class ModelService extends ModelBaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 基本信息的id(aspect_model_information表的主键id)
    */
    
    @ApiModelProperty("基本信息的id(aspect_model_information表的主键id)")
    @TableField("aspect_id")
    private String aspectId;

    /**
     * 响应（输出）名称
    */
    
    @ApiModelProperty("响应（输出）名称")
    @TableField("response_name")
    private String responseName;

    /**
     * 响应（输出）类型
    */
    
    @ApiModelProperty("响应（输出）类型")
    @TableField("response_type")
    private String responseType;

    /**
     * 响应（输出）描述
    */
    
    @ApiModelProperty("响应（输出）描述")
    @TableField("response_description")
    private String responseDescription;

    /**
     * 接口的请求方法，例如: GET,HEAD,POST,PUT,PATCH,DELETE,OPTIONS,TRACE
    */
    
    @ApiModelProperty("接口的请求方法，例如: GET,HEAD,POST,PUT,PATCH,DELETE,OPTIONS,TRACE")
    @TableField("request_method")
    private String requestMethod;

    /**
     * 类型: 1:自定义模型 2:孪生体服务 3:其他
    */
    
    @ApiModelProperty("类型: 1:自定义模型 2:孪生体服务 3:其他")
    @TableField("model")
    private String model;

    /**
     * 自定义源码（自定义服务源码、规则服务源码）
    */
    
    @ApiModelProperty("自定义源码（自定义服务源码、规则服务源码）")
    @TableField("source")
    private String source;

    /**
     * 规则JSON，前端回显规则服务样式
    */
    
    @ApiModelProperty("规则JSON，前端回显规则服务样式")
    @TableField("rule_json")
    private String ruleJson;

    /**
     * 辅助代码类型（js、drools）
    */
    
    @ApiModelProperty("辅助代码类型（js、drools）")
    @TableField("process_type")
    private String processType;

    /**
     * 对外服务（是否对外开放服务，0:否  1:是）
    */
    
    @ApiModelProperty("对外服务（是否对外开放服务，0:否  1:是）")
    @TableField("external")
    private Boolean external;

    /**
     * 扩展信息
    */
    
    @ApiModelProperty("扩展信息（JSON）")
    @TableField("extra_info")
    private String extraInfo;

    /**
     * 来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：扩展或继承）
     */

    @ApiModelProperty("来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：扩展或继承）")
    @TableField("source_type")
    private String sourceType;

    /**
     * 来源模型id（关联model_information表id），可能会有内置模型id
     */

    @ApiModelProperty("来源模型code（关联model_information表code），可能会有内置模型code")
    @TableField("source_code")
    private String sourceCode;
}