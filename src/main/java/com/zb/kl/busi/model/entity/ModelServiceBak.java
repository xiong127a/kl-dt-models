package com.zb.kl.busi.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 服务（孪生体、数字模型等）
 * </p>
 *
 * @author qianyue
 * @since 2025-08-20
 */
@Getter
@Setter
@ToString
@TableName("model_service_bak")
public class ModelServiceBak implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 模型服务主键id
     */
    @TableId("id")
    private String id;

    /**
     * 名称
     */
    @TableField("name")
    private String name;

    /**
     * 编码
     */
    @TableField("code")
    private String code;

    /**
     * 服务描述
     */
    @TableField("description")
    private String description;

    /**
     * 基本信息的id(aspect_model_information表的主键id)
     */
    @TableField("aspect_id")
    private String aspectId;

    /**
     * 模型（孪生体、数字模型等）的id(model_information的id)
     */
    @TableField("model_id")
    private String modelId;

    /**
     * 响应（输出）名称
     */
    @TableField("response_name")
    private String responseName;

    /**
     * 响应（输出）类型
     */
    @TableField("response_type")
    private String responseType;

    /**
     * 响应（输出）描述
     */
    @TableField("response_description")
    private String responseDescription;

    /**
     * 接口的请求方法，例如: GET,HEAD,POST,PUT,PATCH,DELETE,OPTIONS,TRACE
     */
    @TableField("request_method")
    private String requestMethod;

    /**
     * 类型: 1:自定义模型 2:孪生体服务 3:其他
     */
    @TableField("model")
    private String model;

    /**
     * 自定义源码（自定义服务源码、规则服务源码）
     */
    @TableField("source")
    private String source;

    /**
     * 规则JSON，前端回显规则服务样式
     */
    @TableField("rule_json")
    private String ruleJson;

    /**
     * 辅助代码类型（js、drools）
     */
    @TableField("process_type")
    private String processType;

    /**
     * 所属分类
     */
    @TableField("category")
    private String category;

    /**
     * 来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：扩展或继承）
     */
    @TableField("source_type")
    private String sourceType;

    /**
     * 来源模型code（关联model_information表code），可能会有内置模型code
     */
    @TableField("source_code")
    private String sourceCode;

    /**
     * 对外服务（是否对外开放服务，0:否  1:是）
     */
    @TableField("external")
    private Boolean external;

    /**
     * 对外服务（MCP，是否对外开放服务，0:否  1:是)
     */
    @TableField("external_mcp")
    private Boolean externalMcp;

    /**
     * 扩展信息
     */
    @TableField("extra_info")
    private String extraInfo;

    /**
     * 是否删除 （0:否 1:是）
     */
    @TableField("deleted")
    private Boolean deleted;

    /**
     * 创建者的id
     */
    @TableField("creator_id")
    private String creatorId;

    /**
     * 更新者的id
     */
    @TableField("updater_id")
    private String updaterId;

    /**
     * 创建时间
     */
    @TableField("create_time")
    private LocalDateTime createTime;

    /**
     * 修改时间
     */
    @TableField("update_time")
    private LocalDateTime updateTime;
}
