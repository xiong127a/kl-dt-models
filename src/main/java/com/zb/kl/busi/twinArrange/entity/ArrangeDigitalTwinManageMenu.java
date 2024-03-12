package com.zb.kl.busi.twinArrange.entity;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.zb.kl.busi.twinArrange.enums.ExternalServiceState;
import com.zb.kl.kldtcommons.metadata.FieldDefinition;
import com.zb.kl.kldtcommons.metadata.PropertyBindingDefinition;
import com.zb.kl.kldtcommons.metadata.PropertyDefinition;
import com.zb.kl.kldtcommons.metadata.ServiceImplementationDefinition;
import com.zb.kl.kldtcommons.metadata.TwinningDefinition;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.apache.commons.collections4.CollectionUtils;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * <p>
 * 孪生体编排表对象
 * </p>
 *
 * @author gxc
 * @since 2024-01-18 14:44:19
 */
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
@TableName("arrange_digital_twin_manage_menu")
@ApiModel(value = "孪生体编排表对象", description = "孪生体编排表对象")
public class ArrangeDigitalTwinManageMenu implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
    */
    
    @ApiModelProperty("主键id")
    @TableId("id")
    private String id;

    /**
     * 孪生体定义id
    */
    
    @ApiModelProperty("孪生体定义id")
    @TableField("twin_id")
    private String twinId;

    /**
     * 孪生体的父菜单ID，一级菜单为-1
    */
    @ApiModelProperty("孪生体的父菜单ID，一级菜单为-1,现在保留的是孪生体的parentId")
    @TableField("parent_id")
    private String parentId;

    /**
     * 菜单名称
    */
    
    @ApiModelProperty("菜单名称")
    @TableField("name")
    private String name;

    /**
     * 显示名称
    */
    
    @ApiModelProperty("显示名称")
    @TableField("show_name")
    private String showName;

    /**
     * 菜单URL
    */
    
    @ApiModelProperty("菜单URL")
    @TableField("url")
    private String url;

    /**
     * 发布撤回状态 1:未发布 2:已撤回 3:已发布 4:待更新
    */
    
    @ApiModelProperty("发布撤回状态 1:未发布 2:已撤回 3:已发布 4:待更新")
    @TableField("twin_state")
    private String twinState;

    /**
     * 孪生体编排状态 1:已保存 2:已发布
    */

    @ApiModelProperty("孪生体编排状态  1:已保存 2:已发布")
    @TableField("arrange_state")
    private Integer arrangeState;

    /**
     * 能力中心id
     */

    @ApiModelProperty("能力中心id")
    @TableField("ability_id")
    private String abilityId;

    /**
     * 菜单图标
    */
    
    @ApiModelProperty("菜单图标")
    @TableField("icon")
    private String icon;

    /**
     * 顺序
    */
    
    @ApiModelProperty("顺序")
    @TableField("order_num")
    private Integer orderNum;

    /**
     * 备注(孪生体描述)
    */
    
    @ApiModelProperty("备注(孪生体描述)")
    @TableField("description")
    private String description;

    /**
     * 模型类型：AspectModel(数字模型) DigitalTwin(孪生体模型)
    */
    
    @ApiModelProperty("模型类型：AspectModel(数字模型) DigitalTwin(孪生体模型)")
    @TableField("model_type")
    private String modelType;

    /**
     * 来源类型:UserDef
    */
    
    @ApiModelProperty("来源类型:UserDef")
    @TableField("origin_type")
    private String originType;

    /**
     * 版本号，后期需要更新到该字段
    */
    
    @ApiModelProperty("版本号，后期需要更新到该字段")
    @TableField("version")
    private String version;

    /**
     * 最后修改时间
    */
    
    @ApiModelProperty("最后修改时间")
    @TableField("last_modified_timestamp")
    private String lastModifiedTimestamp;

    /**
     * 创建时间
    */
    
    @ApiModelProperty("创建时间")
    @TableField("create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /**
     * 修改时间
    */
    
    @ApiModelProperty("修改时间")
    @TableField("update_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    /**
     * 创建者的id
    */
    
    @ApiModelProperty("创建者的id")
    @TableField("create_user_id")
    private String createUserId;

    /**
     * 更新者的id
    */
    @ApiModelProperty("更新者的id")
    @TableField("update_user_id")
    private String updateUserId;

    /**
     * 创建者
     */
    @ApiModelProperty("创建者")
    @TableField(exist = false)
    private String createUserName;

    /**
     * 更新者
     */
    @ApiModelProperty("更新者")
    @TableField(exist = false)
    private String updateUserName;

    /**
     * 逻辑删除状态 1：未删除；2：已删除
    */
    @ApiModelProperty("逻辑删除状态 1：未删除；2：已删除")
    @TableField("delete_flag")
    private String deleteFlag;

    /**
     * 代码
    */
    @ApiModelProperty("代码")
    @TableField("code")
    private String code;

    /**
     * 代码语言类型
    */
    @ApiModelProperty("代码语言类型")
    @TableField("process_type")
    private String processType;

    /**
     * 孪生体定义id
     */

    @ApiModelProperty("孪生体定义id")
    @TableField(exist = false)
    private String ArrangeTwinId;

    /**
     * 孪生体属性 list
     */
    @ApiModelProperty("孪生体属性 list")
    @TableField(exist = false)
    private List<ArrangeDigitalTwinProperty> arrangeDigitalTwinPropertyList;

    /**
     * 孪生体关系 list
     */
    @ApiModelProperty("孪生体关系 list")
    @TableField(exist = false)
    private List<ArrangeDigitalTwinRelation> arrangeDigitalTwinRelationList;

    /**
     * 孪生体服务 list
     */
    @ApiModelProperty("孪生体服务 list")
    @TableField(exist = false)
    private List<ArrangeDigitalTwinService> arrangeDigitalTwinServiceList;


    public static ArrangeDigitalTwinManageMenu fromTwinningDefinition(TwinningDefinition twinning){
        ArrangeDigitalTwinManageMenu twinManageMenu = BeanUtil.copyProperties(twinning, ArrangeDigitalTwinManageMenu.class);
        twinManageMenu.setArrangeDigitalTwinPropertyList(getPropertyList(twinning));
        twinManageMenu.setArrangeDigitalTwinServiceList(getService(twinning));
        return twinManageMenu;
    }

    private static List<ArrangeDigitalTwinService> getService(TwinningDefinition twinning) {
        if (Objects.isNull(twinning) || CollectionUtils.isEmpty(twinning.getServices())) {
            return null;
        }
        Map<String, ServiceImplementationDefinition> definitionMap =
                twinning.getServiceImplementations()
                        .stream()
                        .collect(Collectors.toMap(ServiceImplementationDefinition::getName, Function.identity(), (bean1, bean2) -> bean1));
        return twinning.getServices().stream().map(service -> {
            ArrangeDigitalTwinService twinService = BeanUtil.copyProperties(service, ArrangeDigitalTwinService.class);
            twinService.setExternalService(ExternalServiceState.OUTSIDE.getCode());
            if(Objects.nonNull(service.getResults())){
                twinService.setResponseDescribe(service.getResults().getDescription());
                twinService.setResponseName(service.getResults().getName());
                twinService.setResponseType(service.getResults().getDataType());
            }


            twinService.setArrangeDigitalTwinServiceInfoList(getServiceInfo(service.getParameters()));


            ServiceImplementationDefinition definition = definitionMap.get(service.getName());
            if (Objects.nonNull(definition)) {
                if (Objects.nonNull(definition.getExtraInfos())) {
                    twinService.setCode(definition.getExtraInfos().get("code").toString());
                }
                twinService.setProcessType(definition.getProcessType());
            }

            return twinService;
        }).collect(Collectors.toList());


    }


    private static List<ArrangeDigitalTwinServiceInfo> getServiceInfo(List<FieldDefinition> paramsList){
        if(CollectionUtils.isEmpty(paramsList)){
            return new ArrayList<>();
        }
        return paramsList.stream().map(param ->{
            ArrangeDigitalTwinServiceInfo info = new ArrangeDigitalTwinServiceInfo();
            info.setDataType(param.getDataType());
            info.setDescription(param.getDescription());
            info.setName(param.getName());
            info.setExtraInfoJson(JSONObject.parseObject(JSONObject.toJSONString(param.getExtraInfos())));
            return info;
        }).collect(Collectors.toList());

    }
    private static List<ArrangeDigitalTwinProperty> getPropertyList(TwinningDefinition twinning) {
        if (Objects.isNull(twinning) || CollectionUtils.isEmpty(twinning.getProperties())) {
            return null;
        }
        List<PropertyDefinition> properties = twinning.getProperties();
        Map<String, PropertyBindingDefinition> bindingDefinitionMap =
                twinning.getPropertyBindings()
                        .stream()
                        .collect(Collectors.toMap(PropertyBindingDefinition::getName, Function.identity(), (bean1, bean2) -> bean2));
        return properties.stream().map(property -> {
            ArrangeDigitalTwinProperty twinProperty = BeanUtil.copyProperties(property, ArrangeDigitalTwinProperty.class);
            twinProperty.setAbilityId(twinning.getCentre());
            PropertyBindingDefinition definition = bindingDefinitionMap.get(property.getName());
            if (Objects.nonNull(definition)) {
                twinProperty.setAspectId(definition.getAspectId());
                twinProperty.setDigitalSystemId(definition.getDigitalSystemID());
            }
            return twinProperty;
        }).collect(Collectors.toList());

    }

}