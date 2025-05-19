package com.zb.kl.busi.twinArrange.entity;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.zb.kl.busi.twinArrange.enums.ExternalServiceState;
import com.zb.kl.kldtmetadata.metadata.FieldDefinition;
import com.zb.kl.kldtmetadata.metadata.ServiceDefinition;
import com.zb.kl.kldtmetadata.metadata.ServiceImplementationDefinition;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.apache.commons.collections4.CollectionUtils;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * <p>
 * 孪生体编排服务表对象
 * </p>
 *
 * @author gxc
 * @since 2024-01-18 14:39:59
 */
@Data
@TableName("arrange_digital_twin_service")
@Schema(title = "孪生体编排服务表对象", description = "孪生体编排服务表对象")
public class ArrangeDigitalTwinService implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
    */
    @Schema(description = "主键id")
    @TableId("id")
    private String id;


    /**
     * 所属孪生体(arrange_digital_twin_manage_menu表的id)
     */
    @Schema(description = "编排后孪生体id(arrange_digital_twin_manage_menu)")
    @TableField("arrange_twin_id")
    private String arrangeTwinId;

    /**
     * 孪生体的id(arrange_digital_twin_manage_menu的twin_id)
    */
    @Schema(description = "孪生体的id(arrange_digital_twin_manage_menu的twin_id)")
    @TableField("twin_id")
    private String twinId;

    /**
     * 能力中心id
    */
    @Schema(description = "能力中心id")
    @TableField("ability_id")
    private String abilityId;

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
     * 响应名称
    */
    @Schema(description = "响应名称")
    @TableField("response_name")
    private String responseName;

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
    @Schema(description = "创建时间")
    @TableField("create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /**
     * 修改时间
    */
    @Schema(description = "修改时间")
    @TableField("update_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    /**
     * 创建者的id
    */
    @Schema(description = "创建者的id")
    @TableField("create_user_id")
    private String createUserId;

    /**
     * 更新者的id
    */
    @Schema(description = "更新者的id")
    @TableField("update_user_id")
    private String updateUserId;

    /**
     * 创建者
     */
    @Schema(description = "创建者")
    @TableField(exist = false)
    private String createUserName;

    /**
     * 更新者
     */
    @Schema(description = "更新者")
    @TableField(exist = false)
    private String updateUserName;
    /**
     * 接口的请求方法，例如: GET,HEAD,POST,PUT,PATCH,DELETE,OPTIONS,TRACE
    */
    @Schema(description = "接口的请求方法，例如: GET,HEAD,POST,PUT,PATCH,DELETE,OPTIONS,TRACE")
    @TableField("request_method")
    private String requestMethod;

    /**
     * 类型: 1:自定义模型 2:孪生体服务 3:其他
    */
    @Schema(description = "类型: 1:自定义模型 2:孪生体服务 3:其他")
    @TableField("model")
    private String model;

    /**
     * 代码
     */
    @Schema(description = "代码")
    @TableField("source")
    private String source;

    /**
     * 前端编排的规则json
     */
    @Schema(description = "前端编排的规则json")
    @TableField("rule_json")
    private String ruleJson;

    /**
     * 代码语言类型
     */
    @Schema(description = "代码语言类型")
    @TableField("process_type")
    private String processType;

    /**
     * 额外信息
     */
    @Schema(description = "额外信息")
    @TableField("extra_info")
    private String extraInfo;


    /**
     * 额外信息
     */
    @Schema(description = "额外信息")
    @TableField(exist = false)
    private JSONObject extraInfos;

    /**
     * 对外服务，1：是，2不是
     */
    @Schema(description = "对外服务，1：是，2不是")
    @TableField("external_service")
    private Integer externalService;

//    /**
//     * 是否允许重写
//     */
//    @Schema(description = "是否允许重写")
//    @TableField(exist = false)
//    private Boolean override;
//
//
//    /**
//     * 是否异步执行
//     */
//    @Schema(description = "是否异步执行")
//    @TableField(exist = false)
//    private Boolean asyncExec;


    /**
     * 孪生体服务请求参数 list
     */
    @Schema(description = "孪生体服务请求参数 list")
    @TableField(exist = false)
    private List<ArrangeDigitalTwinServiceInfo> arrangeDigitalTwinServiceInfoList;


    public static List<ArrangeDigitalTwinService> getService(List<ServiceDefinition> serviceList, List<ServiceImplementationDefinition> serviceImplementations) {
        if (CollectionUtils.isEmpty(serviceList)) {
            return null;
        }
        Map<String, ServiceImplementationDefinition> definitionMap = new HashMap<>();
        if(CollectionUtils.isNotEmpty(serviceImplementations)){
            definitionMap = serviceImplementations
                    .stream()
                    .collect(Collectors.toMap(ServiceImplementationDefinition::getName, Function.identity(), (bean1, bean2) -> bean1));

        }
        Map<String, ServiceImplementationDefinition> finalDefinitionMap = definitionMap;
        return serviceList.stream().map(service -> {
            ArrangeDigitalTwinService twinService = BeanUtil.copyProperties(service, ArrangeDigitalTwinService.class);
            twinService.setExternalService(ExternalServiceState.OUTSIDE.getCode());
            if(Objects.nonNull(service.getResult())){
                twinService.setResponseDescribe(service.getResult().getDescription());
                twinService.setResponseName(service.getResult().getName());
                twinService.setResponseType(service.getResult().getDataType());
            }


            twinService.setArrangeDigitalTwinServiceInfoList(getServiceInfo(service.getParameters()));


            ServiceImplementationDefinition definition = finalDefinitionMap.get(service.getName());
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
            info.setExtraInfos(JSON.parseObject(JSON.toJSONString(param.getExtraInfos())));
            return info;
        }).collect(Collectors.toList());

    }
}