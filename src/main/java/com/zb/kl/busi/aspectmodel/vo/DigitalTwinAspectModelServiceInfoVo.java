package com.zb.kl.busi.aspectmodel.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 自定义模型中的模型定义表对象
 * </p>
 *
 * @author hhw
 * @since 2024-01-23 10:58:16
 */
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
@ApiModel(value = "自定义模型中的模型定义表对象", description = "自定义模型中的模型定义表对象")
public class DigitalTwinAspectModelServiceInfoVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
    */
    
    @ApiModelProperty("主键id")
    private String id;

    /**
     * 服务表的主键id(digital_twin_service表的id)
    */
    
    @ApiModelProperty("服务表的主键id(digital_twin_service表的id)")
    private String dtsId;

    /**
     * 参数名称
    */
    
    @ApiModelProperty("参数名称")
    private String name;

    /**
     * 参数说明
    */
    
    @ApiModelProperty("参数说明")
    private String description;

    /**
     * 对应模型字段
    */
    
    @ApiModelProperty("对应模型字段")
    private String modelFieldName;

    /**
     * 对应模型字段类型
    */
    
    @ApiModelProperty("对应模型字段类型")
    private String modelFieldTypemodelFieldType;

    /**
     * 参数与字段关系
    */
    
    @ApiModelProperty("参数与字段关系")
    private String paramFieldRelation;

    /**
     * 创建时间
    */
    @JsonIgnore
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("创建时间")
    private LocalDateTime createTime;

    /**
     * 修改时间
    */
    @JsonIgnore
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("修改时间")
    private LocalDateTime updateTime;

    /**
     * 创建者的id
    */
    @JsonIgnore
    @ApiModelProperty("创建者的id")
    private String createUserId;

    /**
     * 更新者的id
    */
    @JsonIgnore
    @ApiModelProperty("更新者的id")
    private String updateUserId;

    /**
     * 示例
    */
    
    @ApiModelProperty("示例")
    private String exampleData;

    /**
     * 请求参数类型: params:请求参数 headers:请求头 body:请求体
    */
    
    @ApiModelProperty("请求参数类型: params:请求参数 headers:请求头 body:请求体")
    private String requestType;

    /**
     * 类型: 1:自定义模型 2:孪生体服务
    */
    
    @ApiModelProperty("类型: 1:自定义模型 2:孪生体服务")
    private String model;

    /**
     * 备注
    */
    
    @ApiModelProperty("备注")
    private String remark;


}