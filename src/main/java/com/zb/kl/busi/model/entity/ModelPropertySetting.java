package com.zb.kl.busi.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.JsonNode;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import org.json.JSONArray;

import java.util.Date;

/**
 * @Author: wyt
 * @CreateTime: 2024-12-06  15:19
 * @Description: TODO
 */
@Getter
@Setter
@TableName("model_property_setting")
@ApiModel(value = "模型面 属性、字段设置信息", description = "模型面 属性、字段设置信息")
public class ModelPropertySetting {
    @TableId("id")
    @ApiModelProperty("主键id")
    private String id;
    @ApiModelProperty("能力code")
    private String abilityCode;
    @ApiModelProperty("孪生体code")
    private String twinCode;
    @ApiModelProperty("属性面 排序，显示设置信息")
    private String attributeSetting;
    @ApiModelProperty("创建时间")
    private Date createTime;
    @ApiModelProperty("更新时间")
    private Date updateTime;

    @TableField(exist = false)
    private JsonNode attributeSettingObj;

}
