package com.zb.kl.busi.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.JsonNode;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * @Author: wyt
 * @CreateTime: 2024-12-06  15:19
 * @Description: TODO
 */
@Getter
@Setter
@TableName("model_property_setting")
@Schema(title = "模型面 属性、字段设置信息", description = "模型面 属性、字段设置信息")
public class ModelPropertySetting {
    @TableId("id")
    @Schema(description = "主键id")
    private String id;
    @Schema(description = "能力code")
    private String abilityCode;
    @Schema(description = "孪生体code")
    private String twinCode;
    @Schema(description = "属性面 排序，显示设置信息")
    private String attributeSetting;
    @Schema(description = "创建时间")
    private Date createTime;
    @Schema(description = "更新时间")
    private Date updateTime;

    @TableField(exist = false)
    private JsonNode attributeSettingObj;

}
