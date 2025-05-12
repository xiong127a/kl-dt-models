package com.zb.kl.busi.digitaltwin.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 孪生体服务的表对象
 * </p>
 *
 * @author hhw
 * @since 2024-01-23 10:57:52
 */
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
@TableName("digital_twin_service")
@Schema(title = "孪生体服务的表对象", description = "孪生体服务的表对象")
public class DigitalTwinService implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
    */
    
    @Schema(description = "主键id")
    @TableId("id")
    private String id;

    /**
     * 基本信息的id(aspect_model_information表的主键id)
    */
    
    @Schema(description = "基本信息的id(aspect_model_information表的主键id)")
    @TableField("ami_id")
    private String amiId;

    /**
     * 孪生体的id(digital_twin_manage_menu的id)
    */
    @JsonIgnore
    @Schema(description = "孪生体的id(digital_twin_manage_menu的id)")
    @TableField("twin_id")
    private String twinId;

    /**
     * 名称
    */
    
    @Schema(description = "名称")
    @TableField("name")
    private String name;

    /**
     * 请求地址的前缀(例如:http://10.11.3.14/kl-special/specialDisposition/)
    */
    
    @Schema(description = "请求地址的前缀(例如:http://10.11.3.14/kl-special/specialDisposition/)")
    @TableField("url_prefix")
    private String urlPrefix;

    /**
     * 显示名称
    */
    
    @Schema(description = "编码")
    @TableField("code")
    private String code;

    /**
     * 服务描述
    */
    
    @Schema(description = "服务描述")
    @TableField("description")
    private String description;

    /**
     * 响应类型
    */
    
    @Schema(description = "响应类型")
    @TableField("response_type")
    private String responseType;

    /**
     * 响应描述
    */
    
    @Schema(description = "响应描述")
    @TableField("response_describe")
    private String responseDescribe;

    /**
     * 创建时间
    */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间")
    @TableField("create_time")
    private LocalDateTime createTime;

    /**
     * 修改时间
    */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "修改时间")
    @TableField("update_time")
    private LocalDateTime updateTime;

    /**
     * 创建者的id
    */
    @JsonIgnore
    @Schema(description = "创建者的id")
    @TableField("create_user_id")
    private String createUserId;

    /**
     * 更新者的id
    */
    @JsonIgnore
    @Schema(description = "更新者的id")
    @TableField("update_user_id")
    private String updateUserId;

    /**
     * 接口的请求方法，例如: GET,HEAD,POST,PUT,PATCH,DELETE,OPTIONS,TRACE
    */
    
    @Schema(description = "接口的请求方法，例如: GET,HEAD,POST,PUT,PATCH,DELETE,OPTIONS,TRACE")
    @TableField("request_method")
    private String requestMethod;

    /**
     * 类型: 1:自定义模型 2:孪生体服务 3:其他
    */
    @JsonIgnore
    @Schema(description = "类型: 1:自定义模型 2:孪生体服务 3:其他")
    @TableField("model")
    private String model;


}