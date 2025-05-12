package com.zb.kl.busi.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 模型（孪生体、数字模型等）服务参数（输入）对象
 * </p>
 *
 * @author qianyue
 * @since 2024-08-29 14:27:47
 */
@Data
@TableName("model_service_info")
@Schema(title = "模型（孪生体、数字模型等）服务参数（输入）对象", description = "模型（孪生体、数字模型等）服务参数（输入）对象")
public class ModelServiceInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
    */
    
    @Schema(description = "主键id")
    @TableId("id")
    private String id;

    /**
     * 服务表的主键id(twinning_service表的id)
    */
    
    @Schema(description = "服务表的主键id(twinning_service表的id)")
    @TableField("service_id")
    private String serviceId;

    /**
     * 参数名称
    */
    
    @Schema(description = "参数名称")
    @TableField("name")
    private String name;

    /**
     * 参数唯一编码code
    */
    
    @Schema(description = "参数唯一编码code")
    @TableField("code")
    private String code;

    /**
     * 参数描述说明
    */
    
    @Schema(description = "参数描述说明")
    @TableField("description")
    private String description;

    /**
     * 参数类型（字段类型）
    */
    
    @Schema(description = "参数类型（字段类型）")
    @TableField("data_type")
    private String dataType;

    /**
     * 序号（从0开始）
    */
    
    @Schema(description = "序号（从0开始）")
    @TableField("ordinal")
    private Integer ordinal;

    /**
     * 示例
    */
    
    @Schema(description = "示例")
    @TableField("example")
    private String example;

    /**
     * 请求参数类型: params:请求参数 headers:请求头 body:请求体
    */
    
    @Schema(description = "请求参数类型: params:请求参数 headers:请求头 body:请求体")
    @TableField("request_type")
    private String requestType;

    /**
     * 扩展信息
    */
    
    @Schema(description = "扩展信息（JSON）")
    @TableField("extra_info")
    private String extraInfo;

    /**
     * 是否删除（0:否  1:是）
    */
    
    @Schema(description = "是否删除（0:否  1:是）")
    @TableField("deleted")
    private Boolean deleted;

    /**
     * 创建者的id
    */
    
    @Schema(description = "创建者的id")
    @TableField("creator_id")
    private String creatorId;

    /**
     * 更新者的id
    */
    
    @Schema(description = "更新者的id")
    @TableField("updater_id")
    private String updaterId;

    /**
     * 创建时间
    */
    
    @Schema(description = "创建时间")
    @TableField("create_time")
    private LocalDateTime createTime;

    /**
     * 修改时间
    */
    
    @Schema(description = "修改时间")
    @TableField("update_time")
    private LocalDateTime updateTime;


}