package com.zb.kl.busi.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 模型服务源码
 * </p>
 *
 * @author qianyue
 * @since 2025-08-18
 */
@Getter
@Setter
@ToString
@TableName("model_service_source")
public class ModelServiceSource implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键唯一id
     */
    @TableField("id")
    private String id;

    /**
     * 所属服务id（关联model_service表id）
     */
    @TableField("service_id")
    private String serviceId;

    /**
     * 所属模型id
     */
    @TableField("model_id")
    private String modelId;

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
     * 对外服务（是否对外开放服务，0:否  1:是）
     */
    @TableField("external")
    private Boolean external;

    /**
     * 对外服务（是否对外开放服务，0:否  1:是）
     */
    @TableField("external_mcp")
    private Boolean externalMcp;

    /**
     * 扩展信息
     */
    @TableField("extra_info")
    private String extraInfo;

    /**
     * 来源模型code（关联model_information表code），可能会有内置模型code
     */
    @TableField("source_code")
    private String sourceCode;

    @TableField("source_type")
    private String sourceType;

    /**
     * 是否删除（0:否，1:是）
     */
    @TableField("deleted")
    private Boolean deleted;

    /**
     * 创建人id
     */
    @TableField("creator_id")
    private String creatorId;

    /**
     * 更新者id
     */
    @TableField("updater_id")
    private String updaterId;

    /**
     * 创建时间
     */
    @TableField("create_time")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField("update_time")
    private LocalDateTime updateTime;
}
