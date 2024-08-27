//package com.zb.kl.busi.aspectmodel.vo;
//
//import com.baomidou.mybatisplus.annotation.TableField;
//import com.baomidou.mybatisplus.annotation.TableId;
//import com.baomidou.mybatisplus.annotation.TableName;
//import com.fasterxml.jackson.annotation.JsonIgnore;
//import com.zb.kl.busi.aspectmodel.entity.AspectModelProperty;
//import io.swagger.annotations.ApiModel;
//import io.swagger.annotations.ApiModelProperty;
//import lombok.Data;
//
//import java.io.Serializable;
//import java.time.LocalDateTime;
//import java.util.List;
//
///**
// * <p>
// * 自定义模型列表对象
// * </p>
// *
// * @author hhw
// * @since 2024-01-17 17:16:28
// */
//@Data
//@ApiModel(value = "自定义模型列表响应对象", description = "自定义模型列表响应对象")
//public class ModelInformationVo implements Serializable {
//
//    private static final long serialVersionUID = 1L;
//
//    /**
//     * 主键id
//    */
//
//    @ApiModelProperty("主键id")
//    @TableId("id")
//    private String id;
//
//    /**
//     * 名称
//    */
//
//    @ApiModelProperty("名称")
//    private String name;
//
//    /**
//     * 显示名称
//    */
//
//    @ApiModelProperty("显示名称")
//    private String showName;
//
//    /**
//     * 模型分类(来源于aspect_model_type表的id字段)
//    */
//
//    @ApiModelProperty("模型分类(来源于aspect_model_type表的id字段)")
//    private String modelTypeId;
//
//    @ApiModelProperty("模型分类")
//    private String modelName;
//
//    /**
//     * 模型描述
//    */
//    @ApiModelProperty("模型描述")
//    private String description;
//
//    @ApiModelProperty("模型描述")
//    private List<AspectModelProperty> list;
//}