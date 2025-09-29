package com.zb.kl.busi.twinArrange.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.zb.kl.busi.model.entity.ModelService;
import com.zb.kl.busi.model.vo.ModelServiceVo;
import com.zb.kl.busi.twinArrange.dto.rule.RuleJsonNode;
import com.zb.kl.busi.twinArrange.dto.rule.RuleTextDto;
import com.zb.kl.busi.twinArrange.dto.rule.ValueTypes;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinService;
import com.zb.kl.busi.twinArrange.enums.DroolsUtilEnum;
import com.zb.kl.busi.twinArrange.enums.RuleConditionTypeEnum;
import com.zb.kl.busi.twinArrange.enums.RuleConditionTypeZwEnum;
import com.zb.kl.busi.twinArrange.service.RuleService;
import com.zb.kl.busi.twinArrange.service.RuleTextObjectService;
import com.zb.kl.busi.twinArrange.service.RuleTextService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.kldtcommons.common.Constant;
import com.zb.kl.kldtcommons.rule.RuleText;
import com.zb.kl.kldtcommons.rule.RuleTextObject;
import com.zb.kl.kldtcommons.utils.RedisUtil;
import com.zb.kl.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.kie.api.builder.Message;
import org.kie.api.builder.Results;
import org.kie.api.io.ResourceType;
import org.kie.internal.utils.KieHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import jakarta.annotation.Resource;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 规则引擎动态获取session工具类
 *
 * @version 1.0.0
 * @since 2022年6月15日10:20:24
 */
@Slf4j
@Transactional
@Service
public class RuleServiceImpl implements RuleService {


    //比较符、运算符:不要判断(、),因为有表达式=CA)
    private static final String[] operator = {">=","<=",">","<","==","!=","+","-","*","/","|","&"};
    //切割符
    private static final String SPLIT_OPERATOR = ">=|<=|>|<|==|!=|\\+|\\-|\\*|\\/|&";

    private static final String DATE_KEY_WORD = "Date()";

    //java关键字,判断规则文本用
    private static final String[] javaKeywords = {DATE_KEY_WORD,"List","Set","Map","Integer","String","Double","Float","Long","Boolean", "null"};

    private static final String PARENTHESIS_VALUE = "parenthesisValue";

    @Resource
    private RuleTextService ruleTextService;
    @Resource
    private RuleTextObjectService ruleTextObjectService;

    private static final String RULE_TEMPLATE = "package rules\n" +
            "\n" +
            "import java.util.Map\n" +
            "import java.util.Date\n" +
            "import org.slf4j.Logger\n" +
            "import org.slf4j.LoggerFactory\n" +
            "import com.zb.kl.kldtcommons.entity.dto.RuleObject\n" +
            "import com.zb.kl.kldtcommons.entity.dto.RuleResult\n" +
            "import com.zb.kl.kldtcommons.utils.DroolsUtil\n" +
            "\n" +
            "declare Param\n" +
            "    ~\n" +
            "end\n" +
            "\n" +
            "rule rule_name\n" +
            "    when\n" +
            "        p: Map()\n" +
            "        obj: RuleObject()\n" +
            "        param: Param(#)\n" +
            "        log: Logger()\n" +
            "        r: RuleResult()\n" +
            "    then\n" +
            "        p.clear();\n" +
            "        $\n" +
            "        r.setData(p);\n" +
            "end";

    /**
     * 生成规则DRL内容
     *
     * @param arrangeDigitalTwinService
     * @return
     */
    @Override
    public String generateDrl(ArrangeDigitalTwinService arrangeDigitalTwinService) {
        String ruleText = null;
        try {
            String serviceId  = arrangeDigitalTwinService.getId();
            String ruleJson = arrangeDigitalTwinService.getRuleJson();
            //条件项
            List<RuleText> ruleTextConditions = new ArrayList<>();
            //结果项
            List<RuleText> ruleTextResults = new ArrayList<>();
            //规则用到的对象:ruleTextObjectsMap用来遍历前端json中对象去重,最后转成ruleTextObjects,key为【孪生体名称】_【属性面】_【属性】
            Map<String, RuleTextObject> ruleTextObjectsMap = new HashMap<>();
            List<RuleTextObject> ruleTextObjects = new ArrayList<>();

            JSONObject ruleJsonObj = JSON.parseObject(ruleJson);
            //条件项
            Object whenObj = ruleJsonObj.get("if");
            //结果项
            Object thenObj = ruleJsonObj.get("so");
            //入参校验
            try {
                Assert.notNull(whenObj, "条件项不能为空！");
                Assert.notNull(thenObj, "结果项不能为空！");
            } catch (IllegalArgumentException e) {
                return null;
            }

            //条件项-when
            List<RuleJsonNode> whenList = JSONUtil.parseArray(whenObj).toList(RuleJsonNode.class);
            RuleJsonNode ruleJsonNodeWhen = whenList.get(0);
            //递归组装when条件
            dealWhenChildren(ruleTextConditions, ruleTextObjectsMap, ruleJsonNodeWhen.getChildren(), ruleJsonNodeWhen);

            //结果项-then
            JSONArray thenArr = (JSONArray) thenObj;
            List<RuleJsonNode> ruleJsonNodeThenList = JSONUtil.parseArray(thenArr).toList(RuleJsonNode.class);
            //组装then条件
            dealThenChildren(ruleTextResults, ruleTextObjectsMap, ruleJsonNodeThenList);

            //规则用到的数据项
            ruleTextObjects = ruleTextObjectsMap.values().stream().collect(Collectors.toList());

            RuleTextDto ruleTextDto = new RuleTextDto();
            ruleTextDto.setServiceId(arrangeDigitalTwinService.getId());
            ruleTextDto.setRuleTextConditions(ruleTextConditions);
            ruleTextDto.setRuleTextResults(ruleTextResults);
            ruleTextDto.setRuleTextObjects(ruleTextObjects);

            //1.生成规则文本drl内容,不操作表
            Map<String, String> prefixCheckMap = new HashMap<>();
            ruleText = this.generaRuleText(ruleTextDto);

            //校验规则格式是否正确
            APIResponse checkRes = this.checkRuleText(ruleText);
            if (!checkRes.getCode().equals(ResponseCode.SUCCESS.getCode())) {
                log.info("生成规则文本失败,ruleText={}", JSON.toJSON(ruleText), checkRes.getMsg());
                return null;
            }

            //2.保存规则文本，表rule_text
            ruleTextService.saveRuleText(ruleTextDto);

            //3.保存规则对象，表rule_text_object
            //arrangeDigitalTwinService.getExtraInfos().put("drools_rule_text_obj", )
            ruleTextObjectService.saveRuleObjects(ruleTextObjects, serviceId);

            //将规则关联的属性添加redis缓存
            List<RuleTextObject> ruleTextObjectList = ruleTextObjectService.list(Wrappers.lambdaQuery(RuleTextObject.class)
                    .eq(RuleTextObject::getServiceId, serviceId));
            //先根据规则集id删除相关数据再添加
            RedisUtil.delete(Constant.RULE_PROPERTY_RELATION.concat(serviceId));
            for (RuleTextObject ruleTextObject : ruleTextObjectList) {
                RedisUtil.leftPush(Constant.RULE_PROPERTY_RELATION.concat(serviceId), JSONUtil.toJsonStr(ruleTextObject));
            }

            JSONObject extraInfos = new JSONObject();
            //规则用到的属性
            extraInfos.putAll(ruleTextObjectsMap);
            arrangeDigitalTwinService.setExtraInfos(extraInfos);
            log.info("extraInfos={}", JSON.toJSON(extraInfos));

        } catch (Exception e) {
            log.error("generateDrl异常,e={}", e);
        }
        return ruleText;
    }

    public String generateDrl(ModelServiceVo modelService) {
        String ruleText = null;
        try {
            String serviceId  = modelService.getId();
            String ruleJson = modelService.getRuleJson();
            //条件项
            List<RuleText> ruleTextConditions = new ArrayList<>();
            //结果项
            List<RuleText> ruleTextResults = new ArrayList<>();
            //规则用到的对象:ruleTextObjectsMap用来遍历前端json中对象去重,最后转成ruleTextObjects,key为【孪生体code】_【属性面code】_【属性code】
            Map<String, RuleTextObject> ruleTextObjectsMap = new HashMap<>();
            List<RuleTextObject> ruleTextObjects = new ArrayList<>();

            JSONObject ruleJsonObj = JSON.parseObject(ruleJson);
            //条件项
            Object whenObj = ruleJsonObj.get("if");
            //结果项
            Object thenObj = ruleJsonObj.get("so");
            //入参校验
            try {
                Assert.notNull(whenObj, "条件项不能为空！");
                Assert.notNull(thenObj, "结果项不能为空！");
            } catch (IllegalArgumentException e) {
                return null;
            }

            //条件项-when
            List<RuleJsonNode> whenList = JSONUtil.parseArray(whenObj).toList(RuleJsonNode.class);
            RuleJsonNode ruleJsonNodeWhen = whenList.get(0);
            //递归组装when条件
            dealWhenChildren(ruleTextConditions, ruleTextObjectsMap, ruleJsonNodeWhen.getChildren(), ruleJsonNodeWhen);

            //结果项-then
            JSONArray thenArr = (JSONArray) thenObj;
            List<RuleJsonNode> ruleJsonNodeThenList = JSONUtil.parseArray(thenArr).toList(RuleJsonNode.class);
            //组装then条件
            dealThenChildren(ruleTextResults, ruleTextObjectsMap, ruleJsonNodeThenList);

            //规则用到的数据项
            ruleTextObjects = ruleTextObjectsMap.values().stream().collect(Collectors.toList());

            RuleTextDto ruleTextDto = new RuleTextDto();
            ruleTextDto.setServiceId(modelService.getId());
            ruleTextDto.setRuleTextConditions(ruleTextConditions);
            ruleTextDto.setRuleTextResults(ruleTextResults);
            ruleTextDto.setRuleTextObjects(ruleTextObjects);

            //1.生成规则文本drl内容,不操作表
            Map<String, String> prefixCheckMap = new HashMap<>();
            ruleText = this.generaRuleText(ruleTextDto);

            //校验规则格式是否正确
            APIResponse checkRes = this.checkRuleText(ruleText);
            if (!checkRes.getCode().equals(ResponseCode.SUCCESS.getCode())) {
                log.info("生成规则文本失败,ruleText={}", JSON.toJSON(ruleText), checkRes.getMsg());
                return null;
            }

            //2.保存规则文本，表rule_text
            ruleTextService.saveRuleText(ruleTextDto);

            //3.保存规则对象，表rule_text_object
            //arrangeDigitalTwinService.getExtraInfos().put("drools_rule_text_obj", )
            ruleTextObjectService.saveRuleObjects(ruleTextObjects, serviceId);

            //将规则关联的属性添加redis缓存
            List<RuleTextObject> ruleTextObjectList = ruleTextObjectService.list(Wrappers.lambdaQuery(RuleTextObject.class)
                    .eq(RuleTextObject::getServiceId, serviceId));
            //先根据规则集id删除相关数据再添加
            RedisUtil.delete(Constant.RULE_PROPERTY_RELATION.concat(serviceId));
            for (RuleTextObject ruleTextObject : ruleTextObjectList) {
                RedisUtil.leftPush(Constant.RULE_PROPERTY_RELATION.concat(serviceId), JSONUtil.toJsonStr(ruleTextObject));
            }

            JSONObject extraInfo = new JSONObject();
            //规则用到的属性
            extraInfo.putAll(ruleTextObjectsMap);
            modelService.setExtraInfo(extraInfo.toJSONString());
            log.info("extraInfos={}", JSON.toJSON(extraInfo));

        } catch (Exception e) {
            log.error("generateDrl异常,e={}", e);
        }
        return ruleText;
    }

    /**
     * 递归遍历When的children节点
     * @param ruleTextConditions 规则when
     * @param ruleTextObjectsMap 规则用到的对象
     * @param childrenList 规则配置文本节点
     * @param ruleJsonNode 连接条件:并且、或者
     */
    private void dealWhenChildren(List<RuleText> ruleTextConditions, Map<String ,RuleTextObject> ruleTextObjectsMap, List<RuleJsonNode> childrenList, RuleJsonNode ruleJsonNode ) {
        //递归结束条件
        if (CollUtil.isEmpty(childrenList)){
            return;
        }
        for (int i = 0; i < childrenList.size(); i++) {
            RuleJsonNode child = childrenList.get(i);

            StringBuffer leftExpressionBuffer = new StringBuffer();
            if (CollUtil.isNotEmpty(child.getChildren())){
                List<RuleText> ruleTextConditionsTmp = new ArrayList<>();
                //有子项时继续处理
                dealChildren2(ruleTextConditionsTmp, true, ruleTextObjectsMap, child.getChildren(), child, "when");

                if (CollUtil.isNotEmpty(ruleTextConditionsTmp)){
                    RuleText firstRuleText = ruleTextConditionsTmp.get(0);
                    RuleText lastRuleText = ruleTextConditionsTmp.stream().reduce((first, second) -> second).orElse(null);
                    //加上左、右括号
                    firstRuleText.setLeftExpression("("+firstRuleText.getLeftExpression());
                    lastRuleText.setRightExpression(lastRuleText.getRightExpression()+")");
                    String relation = "并且".equals(ruleJsonNode.getUniteConditionLabel())?"且":"或";
                    lastRuleText.setRelation(relation);
                    ruleTextConditions.addAll(ruleTextConditionsTmp);
                }
            }

            RuleText ruleText = new RuleText();
            List<ValueTypes> valueTypes1List = child.getValueTypes1();
            List<ValueTypes> valueTypes2List = child.getValueTypes2();
            StringBuffer rightExpressionBuffer = new StringBuffer();
            if (CollUtil.isEmpty(valueTypes1List) || CollUtil.isEmpty(valueTypes2List)){
                continue;
            }
            //连接符左侧表达式
            if (CollUtil.isNotEmpty(valueTypes1List)) {
                for (ValueTypes valueTypes1 : valueTypes1List) {
                    //处理括号,有括号得加括号
                    if (PARENTHESIS_VALUE.equalsIgnoreCase(valueTypes1.getValueTypeMode())){
                        leftExpressionBuffer.append("(");
                        for (ValueTypes valueTypes1Child : valueTypes1.getChildren()) {
                            dealValueTypes(valueTypes1Child, leftExpressionBuffer, true, ruleTextObjectsMap, "when");
                        }
                        leftExpressionBuffer.append(")");
                    }else{
                        //无括号情况
                        dealValueTypes(valueTypes1, leftExpressionBuffer, true, ruleTextObjectsMap, "when");
                    }
                }
                ruleText.setLeftExpression(leftExpressionBuffer.toString());
            }
            //连接符:
            ruleText.setConditionType(RuleConditionTypeZwEnum.getByType(child.getCompareOperatorLabel().trim()));
            //连接符右侧表达式
            if (CollUtil.isNotEmpty(valueTypes2List)) {
                for (ValueTypes valueTypes2 : valueTypes2List) {
                    //处理括号,有括号得加括号
                    if (PARENTHESIS_VALUE.equalsIgnoreCase(valueTypes2.getValueTypeMode())){
                        rightExpressionBuffer.append("(");
                        for (ValueTypes valueTypes2Child : valueTypes2.getChildren()) {
                            dealValueTypes(valueTypes2Child, rightExpressionBuffer, true, ruleTextObjectsMap, "when");
                        }
                        rightExpressionBuffer.append(")");
                    }else{
                        //无括号情况
                        dealValueTypes(valueTypes2, rightExpressionBuffer, true, ruleTextObjectsMap, "when");
                    }
                }
            }

            ruleText.setRightExpression(rightExpressionBuffer.toString());
            String relation = "并且".equals(ruleJsonNode.getUniteConditionLabel())?"且":"或";
            ruleText.setRelation(relation);
            ruleText.setExpressionOrder(ruleTextConditions.size()+1);
            ruleTextConditions.add(ruleText);
            log.info("ruleTextConditions={}", JSON.toJSON(ruleTextConditions));
        }
    }

    /**
     * 递归遍历then的children节点
     * @param ruleTextResults 规则when
     * @param ruleTextObjectsMap 规则用到的对象
     * @param childrenList 规则配置文本节点
     * then数据格式："so":[{"children":[],"compareOperatorLabel":null,"nodeId":1677136725663,"nodeType":"condition","parentNodeId":null,"uniteConditionLabel":null,"valueTypes1":[{"fieldName":null,"fieldType":null,"inputStatus":false,"nodeCode":null,"nodeValue":null,"objectName":null,"operatorLabel":null,"origin":true,"valueType":"input","valueTypeMode":"assignValue","valueTypeName":"alterMsg","children":[{"children":[],"fieldName":"CallSign","fieldType":"String","inputStatus":false,"nodeCode":"last_flight_plan_CallSign","objectName":"last_flight_plan","operatorLabel":"+","origin":true,"valueType":"variate","valueTypeMode":"value","valueTypeName":"航班号"},{"children":[],"fieldName":null,"fieldType":null,"inputStatus":false,"nodeCode":null,"nodeValue":null,"objectName":null,"operatorLabel":null,"origin":false,"valueType":"input","valueTypeMode":"value","valueTypeName":"出现了告警"}]}],"valueTypes2":[]}]
     * 处理后的格式："ruleTextResults":[{"leftExpression":"code","conditionType":"=","rightExpression":"CSWL"},{"leftExpression":"msg","conditionType":"=","rightExpression":"超时未落"}]
     *
     */
    private void dealThenChildren(List<RuleText> ruleTextResults, Map<String ,RuleTextObject> ruleTextObjectsMap, List<RuleJsonNode> childrenList) {
        //递归结束条件
        if (CollUtil.isEmpty(childrenList)){
            return;
        }
        for (int i = 0; i < childrenList.size(); i++) {
            RuleJsonNode child = childrenList.get(i);

            RuleText ruleText = new RuleText();
            List<ValueTypes> valueTypes1List = child.getValueTypes1();
            if (CollUtil.isEmpty(valueTypes1List)){
                continue;
            }
            //结果项只有valueTypes1List,没有valueTypes2List
            for (ValueTypes valueTypes1 : valueTypes1List) {
                //左侧值,不用解析变量,只存key
                StringBuffer leftExpressionBuffer = new StringBuffer();
                dealValueTypes(valueTypes1, leftExpressionBuffer, true, ruleTextObjectsMap, "then");
                ruleText.setLeftExpression(leftExpressionBuffer.toString());

                //连接符,结果项赋值都是=,注意值比较是==,then里面只有赋值,没有比较
                ruleText.setConditionType("=");

                //右侧值
                StringBuffer rightExpressionBuffer = new StringBuffer();
                for (ValueTypes valueTypes1Child : valueTypes1.getChildren()) {
                    //处理括号,有括号得加括号
                    if (PARENTHESIS_VALUE.equalsIgnoreCase(valueTypes1Child.getValueTypeMode())){
                        rightExpressionBuffer.append("(");
                        for (ValueTypes valueTypes1ChildChild : valueTypes1Child.getChildren()) {
                            dealValueTypes(valueTypes1ChildChild, rightExpressionBuffer, true, ruleTextObjectsMap, "then");
                        }
                        rightExpressionBuffer.append(")");
                        //操作符(+、-、*、/、>、>=、<、<=)不为空时要累加
                        //无括号情况
                        if (valueTypes1Child.getOperatorLabel() != null){
                            rightExpressionBuffer.append(valueTypes1Child.getOperatorLabel());
                        }
                    }else{
                        dealValueTypes(valueTypes1Child, rightExpressionBuffer, true, ruleTextObjectsMap, "then");
                    }
                }
                ruleText.setRightExpression(rightExpressionBuffer.toString());
                ruleTextResults.add(ruleText);
            }

        }
        log.info("ruleTextResults={}", JSON.toJSON(ruleTextResults));
    }

    /**
     * 递归处理后面children
     * @param ruleTextConditions
     * @param ruleTextObjectsMap
     * @param childrenList
     * @param ruleJsonNode
     * @param whenThenFlag 条件结果项标志:when-条件;then-结果
     */
    private void dealChildren2(List<RuleText> ruleTextConditions, Boolean flag, Map<String ,RuleTextObject> ruleTextObjectsMap,
                               List<RuleJsonNode> childrenList,RuleJsonNode ruleJsonNode, String whenThenFlag) {
        //递归结束条件
        if (CollUtil.isEmpty(childrenList)){
            return;
        }
        for (int i = 0; i < childrenList.size(); i++) {
            RuleJsonNode child = childrenList.get(i);
            StringBuffer leftExpressionBuffer = new StringBuffer();
            if (CollUtil.isNotEmpty(child.getChildren())){
                List<RuleText> ruleTextConditionsTmp = new ArrayList<>();
                //有子项时递归处理
                dealChildren2(ruleTextConditionsTmp, flag, ruleTextObjectsMap, child.getChildren(), child, whenThenFlag);

                if (CollUtil.isNotEmpty(ruleTextConditionsTmp)){
                    RuleText firstRuleText = ruleTextConditionsTmp.get(0);
                    RuleText lastRuleText = ruleTextConditionsTmp.stream().reduce((first, second) -> second).orElse(null);
                    firstRuleText.setLeftExpression("("+firstRuleText.getLeftExpression());
                    lastRuleText.setRightExpression(lastRuleText.getRightExpression()+")");
                    String relation = "并且".equals(ruleJsonNode.getUniteConditionLabel())?"且":"或";
                    lastRuleText.setRelation(relation);
                    ruleTextConditions.addAll(ruleTextConditionsTmp);
                }
            }

            //继续处理
            RuleText ruleText = new RuleText();
            StringBuffer rightExpressionBuffer = new StringBuffer();
            List<ValueTypes> valueTypes1List = child.getValueTypes1();
            List<ValueTypes> valueTypes2List = child.getValueTypes2();
            if (CollUtil.isEmpty(valueTypes1List) || CollUtil.isEmpty(valueTypes2List)){
                continue;
            }
            //连接符左侧表达式
            if (CollUtil.isNotEmpty(valueTypes1List)) {
                for (ValueTypes valueTypes1 : valueTypes1List) {
                    //处理括号,有括号得加括号
                    if (PARENTHESIS_VALUE.equalsIgnoreCase(valueTypes1.getValueTypeMode())){
                        leftExpressionBuffer.append("(");
                        for (ValueTypes valueTypes1Child : valueTypes1.getChildren()) {
                            dealValueTypes(valueTypes1Child, leftExpressionBuffer, flag, ruleTextObjectsMap, whenThenFlag);
                        }
                        leftExpressionBuffer.append(")");
                    }else{
                        //无括号情况
                        dealValueTypes(valueTypes1, leftExpressionBuffer, flag, ruleTextObjectsMap, whenThenFlag);
                    }
                }
                ruleText.setLeftExpression(leftExpressionBuffer.toString());
            }
            //连接符:
            ruleText.setConditionType(RuleConditionTypeZwEnum.getByType(child.getCompareOperatorLabel().trim()));
            //连接符右侧表达式
            if (CollUtil.isNotEmpty(valueTypes2List)) {
                for (ValueTypes valueTypes2 : valueTypes2List) {
                    //处理括号,有括号得加括号
                    if (PARENTHESIS_VALUE.equalsIgnoreCase(valueTypes2.getValueTypeMode())){
                        rightExpressionBuffer.append("(");
                        for (ValueTypes valueTypes2Child : valueTypes2.getChildren()) {
                            dealValueTypes(valueTypes2Child, rightExpressionBuffer, flag, ruleTextObjectsMap, whenThenFlag);
                        }
                        rightExpressionBuffer.append(")");
                    }else{
                        //无括号情况
                        dealValueTypes(valueTypes2, rightExpressionBuffer, flag, ruleTextObjectsMap, whenThenFlag);
                    }
                }
            }

            ruleText.setRightExpression(rightExpressionBuffer.toString());
            String relation = "并且".equals(ruleJsonNode.getUniteConditionLabel())?"且":"或";
            ruleText.setRelation(relation);
            ruleText.setExpressionOrder(ruleTextConditions.size()+1);
            ruleTextConditions.add(ruleText);
        }
    }

    /**
     * 处理ValueTypes，即前端配置的每一项
     * @param valueTypes
     * @param expressionBuffer
     * @param flag 是否解析变量:true-是;false-否
     * @param ruleTextObjectsMap
     * @param whenThenFlag 条件项还是结果项：when-条件项;then-结果项
     */
    private void dealValueTypes(ValueTypes valueTypes, StringBuffer expressionBuffer, Boolean flag, Map<String, RuleTextObject> ruleTextObjectsMap, String whenThenFlag) {
        //下级还有括号就递归处理
        if (PARENTHESIS_VALUE.equalsIgnoreCase(valueTypes.getValueTypeMode())) {
            expressionBuffer.append("(");
            for (ValueTypes valueTypesChild : valueTypes.getChildren()) {
                dealValueTypes(valueTypesChild, expressionBuffer, flag, ruleTextObjectsMap, whenThenFlag);
            }
            expressionBuffer.append(")");
        }
        if ("variate".equals(valueTypes.getValueType())) {
            //变量
            RuleTextObject ruleTextObject = new RuleTextObject();
            expressionBuffer.append(valueTypes.getNodeCode());
            ruleTextObject.setTwinName(valueTypes.getTwinName());
            ruleTextObject.setPropertyName(valueTypes.getPropertyName());
            ruleTextObject.setAspectPropName(valueTypes.getAspectPropName());
            ruleTextObject.setTwinCode(valueTypes.getTwinCode());
            ruleTextObject.setPropertyCode(valueTypes.getPropertyCode());
            ruleTextObject.setAspectPropCode(valueTypes.getAspectPropCode());
            ruleTextObject.setObjectType(valueTypes.getFieldType());
            ruleTextObject.setItemRange(whenThenFlag);

            /**
             * 是否要解析对象,then里面key不需要,value需要,key为alermObject：
             * 如"alermObject":DroolsUtil.parseDouble(obj.params("mix_ewins_object_metar_m_CloudHeight"));
             */
            if (flag){
                ruleTextObjectsMap.put(StringUtils.uncapitalize(valueTypes.getNodeCode()), ruleTextObject);
            }
        }else if ("dict".equals(valueTypes.getValueType())) {
            //字典
            expressionBuffer.append(valueTypes.getNodeValue());
        } else if ("input".equals(valueTypes.getValueType())) {
            //输入值
            expressionBuffer.append(valueTypes.getValueTypeName());
        } else if ("function".equals(valueTypes.getValueType())) {
            //函数:min、max、avg,组装成格式如：min(30,50)
            expressionBuffer.append(valueTypes.getValueTypeName());
            //是函数时,函数的数据在child中,递归调用
            expressionBuffer.append("(");
            for (ValueTypes valueTypeChild : valueTypes.getChildren()) {
                dealFunctionValueTypes(valueTypeChild, expressionBuffer, flag, ruleTextObjectsMap);
            }
            expressionBuffer.append(")");
        }
        //操作符(+、-、*、/、>、>=、<、<=)不为空时要累加
        if (valueTypes.getOperatorLabel() != null){
            expressionBuffer.append(valueTypes.getOperatorLabel());
        }
    }

    /**
     * 处理函数的值
     * @param valueTypes
     * @param expressionBuffer
     * @param flag 是否解析对象:true-是;false-否
     * @param ruleTextObjectsMap
     */
    private void dealFunctionValueTypes(ValueTypes valueTypes, StringBuffer expressionBuffer, Boolean flag, Map<String, RuleTextObject> ruleTextObjectsMap) {
        //下级还有括号就递归处理
        if (PARENTHESIS_VALUE.equalsIgnoreCase(valueTypes.getValueTypeMode())) {
            expressionBuffer.append("(");
            for (ValueTypes valueTypesChild : valueTypes.getChildren()) {
                dealFunctionValueTypes(valueTypesChild, expressionBuffer, flag, ruleTextObjectsMap);
            }
            expressionBuffer.append(")");
        }
        if ("variate".equals(valueTypes.getValueType()) && flag) {
            //变量
            RuleTextObject ruleTextObject = new RuleTextObject();
            expressionBuffer.append(valueTypes.getNodeCode());
            ruleTextObject.setTwinName(valueTypes.getTwinName());
            ruleTextObject.setPropertyName(valueTypes.getPropertyName());
            ruleTextObject.setAspectPropName(valueTypes.getAspectPropName());
            ruleTextObject.setObjectType(valueTypes.getFieldType());
            //利用nodeCode唯一进行去重:nodeCode是【对象】_【字段】
            ruleTextObjectsMap.put(valueTypes.getNodeCode(), ruleTextObject);
        }else if ("dict".equals(valueTypes.getValueType())) {
            //字典
            expressionBuffer.append(valueTypes.getNodeValue());
        } else if ("input".equals(valueTypes.getValueType())) {
            //输入值
            expressionBuffer.append(valueTypes.getValueTypeName());
        }
        //函数的连接符都为,
        if (valueTypes.getOperatorLabel() != null){
            expressionBuffer.append(",");
        }
    }

    /**
     * 校验规则是否有问题
     *
     * @param ruleText 规则文本
     */
    public APIResponse checkRuleText(String ruleText) {
        KieHelper helper = new KieHelper();
        Results results = helper.addContent(ruleText, ResourceType.DRL).verify();
        List<Message> messages = results.getMessages();
        if (messages.isEmpty()) {
            return APIResponse.success(true);
        }

        log.error("verify result: {}", results);
        String errorMsg = messages.stream().map(Message::getText).collect(Collectors.joining("\n"));
        return APIResponse.failure(-1, "规则文本："+ JSON.toJSON(ruleText) +",\n错误原因："+errorMsg);
    }

    /**
     * 生成规则文本
     * @param ruleTextDto
     * @return
     */
    public String generaRuleText(RuleTextDto ruleTextDto) {
        StringBuilder paramDeclare = new StringBuilder();
        //条件项
        StringBuilder condition = new StringBuilder();
        //结果项
        StringBuilder result = new StringBuilder();

        //规则条件项
        List<RuleText> ruleTextConditions = ruleTextDto.getRuleTextConditions();
        //规则结果项
        List<RuleText> ruleTextResults = ruleTextDto.getRuleTextResults();
        //规则用到的对象
        List<RuleTextObject> ruleTextObjectList = ruleTextDto.getRuleTextObjects();
        //转换成Map：key=【对象.属性】,value=RuleTextObject
        Map<String,RuleTextObject> ruleTextObjectMap = null;
        if (!CollectionUtils.isEmpty(ruleTextObjectList)){
            ruleTextObjectMap = ruleTextObjectList.stream().collect(Collectors.toMap(k -> k.getTwinCode()+"_"+k.getPropertyCode()+(StringUtils.isNotEmpty(k.getAspectPropCode()) ? "_"+k.getAspectPropCode() : ""), Function.identity(), (entity1, entity2) -> entity1));
        }

        //处理参数声明declare,按照对象类型声明
        if (!CollectionUtils.isEmpty(ruleTextObjectList)){
            for (RuleTextObject r : ruleTextObjectList) {
                //Param中参数都定义成String类型的，后台通过对象类型进行统一转换
                paramDeclare.append(StringUtils.uncapitalize(r.getTwinCode())).append("_").append(r.getPropertyCode());
                if (StringUtils.isNotEmpty(r.getAspectPropCode())) {
                    paramDeclare.append("_").append(r.getAspectPropCode());
                }
                paramDeclare.append(": String ").append("\n");
            }
        }
        //处理条件when
        String conditionStr = "";
        if (!CollectionUtils.isEmpty(ruleTextConditions)){
            Map<String, RuleTextObject> finalRuleTextObjectMap1 = ruleTextObjectMap;
            Map<String, String> nullMap = new HashMap<>();
            for (RuleText r : ruleTextConditions) {
                //解析表达式中公式，有用到的转换为公式计算,没用到公式会返回空串
                if (CollUtil.isNotEmpty(ruleTextObjectList)){
                    //解析左、右侧表达式
                    ruleTextObjectList.forEach(ruleTextObject -> {
                        r.setLeftExpression(dealExpression(r.getLeftExpression(), ruleTextObject, finalRuleTextObjectMap1, "when"));
                        r.setRightExpression(dealExpression(r.getRightExpression(), ruleTextObject, finalRuleTextObjectMap1, "when"));
                    });
                    //处理表达式中的字符串固定值，加上双引号
                    r.setLeftExpression(dealFixedValue(r.getLeftExpression(), finalRuleTextObjectMap1));
                    r.setRightExpression(dealFixedValue(r.getRightExpression(), finalRuleTextObjectMap1));
                }
                //处理时间类型对象,只要一边是日期就转换成工具类方法比较
                dealDateObject(r, finalRuleTextObjectMap1);

                //处理连接符:包含、不包含等
                dealConditionType(r);
                //处理函数
                String leftExpression = r.getLeftExpression();
                String rightExpression = r.getRightExpression();
                r.setLeftExpression(dealFunction(leftExpression));
                r.setRightExpression(dealFunction(rightExpression));

                //组装处理好的数据,组装且(&&)、或(||)条件
                condition.append(r.getLeftExpression()).append(" ")
                        .append(r.getConditionType()).append(" ")
                        .append(r.getRightExpression());
                condition.append(RuleConditionTypeEnum.getByType(r.getRelation())).append(" ");
            }
            //去年末尾多余的&& 、|| ,
            conditionStr = condition.substring(0, condition.toString().length() - 4);
        }

        //处理结果then
        String resultStr = "";
        if (!CollectionUtils.isEmpty(ruleTextResults)){
            Map<String, RuleTextObject> finalRuleTextObjectMap = ruleTextObjectMap;
            //遍历结果中每项表达式,进行解析
            ruleTextResults.forEach(r -> {

                //目前结果中只有value需要解析公式，key在Map都是字符串
                if (CollUtil.isNotEmpty(ruleTextObjectList)){
                    //遍历对象数据解析表达式中的对象,变成对象取值形式:obj.params("对象_字段名")
                    ruleTextObjectList.forEach(ruleTextObject -> {
                        //解析右侧表达式
                        r.setRightExpression(dealExpression(r.getRightExpression(), ruleTextObject, finalRuleTextObjectMap, "then"));
                    });
                }else{
                    //没有用到对象数据时
                    r.setRightExpression(dealExpression(r.getRightExpression(), null, finalRuleTextObjectMap, "then"));
                }
                //处理函数运算:最大值、最小值那些
                r.setRightExpression(dealFunction(r.getRightExpression()));
                //处理输入值,加上引号
                r.setRightExpression(dealFixedValue(r.getRightExpression(), finalRuleTextObjectMap));

                //将解析出的结果放到map中
                result.append("p.put(\"").append(r.getLeftExpression()).append("\",").append(r.getRightExpression()).append(");");

            });

            //去掉末尾多余的&& 、|| ,
            resultStr = result.toString();
        }

        String ruleContent = RULE_TEMPLATE.replace("~", paramDeclare).replace("#", conditionStr).replace("$", resultStr);

        log.info("规则文本={}", ruleContent);
        return ruleContent;
    }

    /**
     * 处理函数:最小值、最大值、取年月日、格式化日期等
     * @param expression
     * @return
     */
    private String dealFunction(String expression){
        String expressionRtn = expression;
        if (expression.contains("min(")){
            //最小值
            expressionRtn = expression.replace("min", "DroolsUtil.min");
        }else if (expression.contains("max(")){
            //最大值
            expressionRtn = expression.replace("max", "DroolsUtil.max");
        }else if (expression.contains("avg(")){
            //平均值
            expressionRtn = expression.replace("avg", "DroolsUtil.avg");
        }else if (expression.contains("formatYMD(")){
            //取年月日
            expressionRtn = expression.replace("formatYMD", "DroolsUtil.formatYMD");
        }else if (expression.contains("formatMD(")){
            //取月日
            expressionRtn = expression.replace("formatMD", "DroolsUtil.formatMD");
        }else if (expression.contains("formatHM(")){
            //取时分
            expressionRtn = expression.replace("formatHM", "DroolsUtil.formatHM");
        }else if (expression.contains("formatDate(")){
            //格式化日期,将20230530113600格式化为2023-05-30 11:36:00,方便查看
            expressionRtn = expression.replace("formatDate", "DroolsUtil.formatDate");
        }

        return expressionRtn;
    }

    /**
     * 条件中逻辑符号
     *
     * @param ruleText
     * @return
     */
    private String dealConditionType(RuleText ruleText){
        String leftExpression = ruleText.getLeftExpression();
        String rightExpression = ruleText.getRightExpression();
        String conditionType = ruleText.getConditionType().trim();
        String leftExpressionReplace = StrUtil.removeLeftAndRightStr(leftExpression,"(",")").trim();
        String rightExpressionReplace = StrUtil.removeLeftAndRightStr(rightExpression,"(",")").trim();
        conditionType = conditionType.trim();
        if("=".equals(conditionType)){
            ruleText.setConditionType("==");
        }

        /*if("==".equals(conditionType)){
            //== 转化成 equals比较
            leftExpression = leftExpression.replace(leftExpressionReplace, "DroolsUtil.equals(" + leftExpressionReplace);
            ruleText.setLeftExpression(leftExpression);
            ruleText.setConditionType(",");
            rightExpression = rightExpression.replace(rightExpressionReplace, rightExpressionReplace+")");
            ruleText.setRightExpression(rightExpression);
        }else*/ if(RuleConditionTypeEnum.CONTAINS.getDesc().trim().equals(conditionType)){
            //包含
            leftExpression = leftExpression.replace(leftExpressionReplace, "DroolsUtil.contains(" + leftExpressionReplace);
            ruleText.setLeftExpression(leftExpression);
            ruleText.setConditionType(",");
            rightExpression = rightExpression.replace(rightExpressionReplace, rightExpressionReplace+")");
            ruleText.setRightExpression(rightExpression);
        }else if(RuleConditionTypeEnum.NOT_CONTAINS.getDesc().trim().equals(conditionType)){
            //不包含
            leftExpression = leftExpression.replace(leftExpressionReplace, "DroolsUtil.noContains(" + leftExpressionReplace);
            ruleText.setLeftExpression(leftExpression);
            ruleText.setConditionType(",");
            rightExpression = rightExpression.replace(rightExpressionReplace, rightExpressionReplace+")");
            ruleText.setRightExpression(rightExpression);
        }else if(RuleConditionTypeEnum.PREFIX_CONTAINS.getDesc().trim().equals(conditionType)){
            //前缀包含
            leftExpression = leftExpression.replace(leftExpressionReplace, "DroolsUtil.prefixContains(" + leftExpressionReplace);
            ruleText.setLeftExpression(leftExpression);
            ruleText.setConditionType(",");
            rightExpression = rightExpression.replace(rightExpressionReplace, rightExpressionReplace+")");
            ruleText.setRightExpression(rightExpression);
        }
        return conditionType;
    }

    /**
     * 处理表达式中的日期类型运算
     * 如日期类型的flightDynamic_ATOT+flightPlan_STFT+15转换成DroolsUtil.getDateTimeAfter(flightDynamic_ATOT,flightPlan_STFT,15)
     * @param expression 表达式
     * @param ruleTextObject 当前对象
     * @param ruleTextObjectMap
     * @param whenOrthen 条件项还是结果项
     */
    private String dealExpression(String expression, RuleTextObject ruleTextObject, Map<String,RuleTextObject> ruleTextObjectMap, String whenOrthen) {
        //没有用到数据项时直接返回原数据
        if (ruleTextObject == null){
            return expression;
        }
        String twinCode = ruleTextObject.getTwinCode();
        //【孪生体名】_【属性面】_【属性】,对象首字母转成小写,大写在drools会有取值问题
        //ruleTextObject.setTwinCode(StringUtils.uncapitalize(twinCode));
        String objectAndField = StringUtils.uncapitalize(twinCode) + "_" + ruleTextObject.getPropertyCode();
        if (StrUtil.isNotEmpty(ruleTextObject.getAspectPropCode())){
            objectAndField += "_" + ruleTextObject.getAspectPropCode();
        }
        //要替换的字符串
        String objectAndFieldReplace = objectAndField;
        //对象类型:Date、String、Double
        String objectType = ruleTextObject.getObjectType();

        //【对象_属性】数组
        String[] objectAndFieldArr = expression.replace("(","").replace(")","").split(SPLIT_OPERATOR);
        /*if(!ArrayUtils.contains(objectAndFieldArr, objectAndField)){
            return expression;
        }*/
        //表达式中是否包含对象,包含就继续处理
        boolean containObjectFlag = false;
        for (String objectAndFieldStr : objectAndFieldArr) {
            if (StringUtils.uncapitalize(objectAndFieldStr).contains(objectAndField)) {
                containObjectFlag = true;
                //如果表达式中包含变量，则将其替换成首字母小写的
                expression = expression.replaceAll(objectAndFieldStr, StringUtils.uncapitalize(objectAndFieldStr));
                break;
            }
        }
        //遍历完后不包含函数时直接返回原表达式
        if (!containObjectFlag){
            return expression;
        }

        /**
         * 处理字符串日期+、-,如20221210110000+15
         * 将表达式进行切割,20221210+15切割成[20221210,15],再转换成DroolsUtil.getDateTimeAfter("20221210110000",15)
         */
        String[] expressionItem = expression.replaceAll("(\\(|\\))", "").split("\\+|\\-|\\*|/");
        Boolean dateStrFlag = false;
        //循环表达式进行处理
        for (String item : expressionItem) {
            //检查是否是日期字符串,只要有一个是就返回Date
            if (StrUtil.isValidDate(item)) {
                objectType = "Date";
                objectAndField = item;
                //日期字符串要带上引号:"20221210110000",转换成:DroolsUtil.getDateTimeAfter("20221210110000",15)
                objectAndFieldReplace = "\""+item+"\"";
                break;
            }
            //判断是否是DroolsUtil.bjDate、DroolsUtil.utcDate
            if(StrUtil.isBjOrUTCDate(item)){
                objectType = "Date";
                objectAndField = item + "()";
                objectAndFieldReplace = item;
                break;
            }
        }
        //如果表达式中不包含该数据项或没有日期字符串时不处理
        if (!expression.contains(objectAndField) && !dateStrFlag) {
            return expression;
        }

        if (StringUtils.isEmpty(objectType)){
            log.error("有对象objectType未在rule_mix_standard_object表中维护类型,对象数据={}", JSON.toJSONString(ruleTextObject, SerializerFeature.WRITE_MAP_NULL_FEATURES));
        }

        /**
         * 根据不同数据类型处理数据运算
         * 替换时要注意要\b全词匹配,用正则匹配后面不为_的,如test_a_b和test_a都有test_a，不能将test_a_b替换成obj.params("test_a")_b
         */
        String regex = "\\b" + objectAndField + "\\b";
        switch (objectType.toLowerCase()) {
            case "string" -> expression = expression.replaceAll(regex, "obj.params(\"" + objectAndFieldReplace + "\")");
            case "integer" ->
                    expression = expression.replaceAll(regex, "DroolsUtil.parseInt(obj.params(\"" + objectAndFieldReplace + "\"))");
            case "double" ->
                    expression = expression.replaceAll(regex, "DroolsUtil.parseDouble(obj.params(\"" + objectAndFieldReplace + "\"))");
            case "date" -> {
                //TODO 结果项中的“&&”号是字符串拼接,字符串拼接里默认没有运算,目前也不支持拼接里运算
                if ("then".equalsIgnoreCase(whenOrthen) && expression.contains("&&")) {
                    //expression = expression.replaceAll(regex, "obj.params(\"" + objectAndFieldReplace + "\")");
                    //格式化日期格式为yyyy-MM-dd HH:mm:ss，因为采集的日期全是20231101120000的，在客户端展示不太友好
                    String dateShowFormat = ruleTextObject.getDateShowFormat();
                    if (CharSequenceUtil.isEmpty(dateShowFormat)) {
                        //空时默认为yyyy-MM-dd HH:mm:ss
                        dateShowFormat = DatePattern.NORM_DATETIME_PATTERN;
                    }
                    //格式化后：DroolsUtil.formatDate2(obj.params("weiqifeihangban_ETOT_SOBT"),"yyyy-MM-dd HH:mm:ss"));
                    expression = expression.replaceAll(regex, "DroolsUtil.formatDate2(obj.params(\"" + objectAndFieldReplace + "\"),\"" + dateShowFormat + "\")");
                    break;
                }
                //查找该字符串后下一个运算符,用于判断是日期加还是减
                String nextChar = StrUtil.subNextChar(expression, objectAndField);
                //日期进行加操作，目前支持日期连加或连减
                //TODO 目前不支持日期混合+、-运算
                if ("+".equals(nextChar)) {
                    expression = expression.replaceAll(regex, "DroolsUtil.getDateTimeAfter(obj.params(\"" + objectAndFieldReplace + "\")").replace("+", ",") + (")");
                } else if ("-".equals(nextChar)) {
                    //日期相减计算出相减分钟数
                    /**
                     * 再判断-号后下个符号是固定值还是对象，固定值则为计算日期偏移量getDateTimeBefore,结果是日期
                     * 日期则为两个日期之间时间差dateRange,结果是时间差值
                     */
                    String nextObjectName = StrUtil.getNextObject(expression, objectAndField);
                    //判断连接符的下一个字段的类型,两个日期相减是算相差分钟数
                    RuleTextObject ruleTextObjectNext = ruleTextObjectMap.get(nextObjectName);
                    if (ruleTextObjectNext != null && "Date".equalsIgnoreCase(ruleTextObjectNext.getObjectType())) {
                        //expression = expression.replaceAll(regex, "DroolsUtil.dateRange(" + objectAndFieldReplace).replace("-", ",") + (")");
                        /*expression = expression.replaceAll(regex, "DroolsUtil.dateRange(obj.params(\"" + objectAndFieldReplace + "\")").replace("-", ",") + (")");
                        String nextObjectAndField = ruleTextObjectNext.getObject()+"_"+ruleTextObjectNext.getAttribute();
                        String regexNext = "\\b" + nextObjectAndField + "\\b";
                        expression = expression.replaceAll(regexNext, "obj.params(\"" + nextObjectAndField + "\")");*/

                        //将a_b-c_d替换成DroolsUtil.dateRange(obj.params("a_b"),obj.params("c_d"))
                        //下一个【对象】_【字段】
                        //String nextObjectAndField = ruleTextObjectNext.getObject()+"_"+ruleTextObjectNext.getAttribute();
                        String nextObjectAndField = ruleTextObjectNext.getTwinName() + "_" + ruleTextObjectNext.getPropertyName() + "_" + ruleTextObjectNext.getAspectPropName();
                        expression = expression.replaceAll(regex + "-", "DroolsUtil.dateRange(obj.params(\"" + objectAndFieldReplace + "\"),");
                        String regexNext = "\\b" + nextObjectAndField + "\\b";
                        expression = expression.replaceAll(regexNext, "obj.params(\"" + nextObjectAndField + "\"))");
                    } else if ("DroolsUtil.bjDate".equalsIgnoreCase(nextObjectName)) {
                        //北京时间也是日期类型
                        //expression = expression.replaceAll(regex, "obj.params(\"" + objectAndFieldReplace + "\")");
                        //expression = expression.replaceAll(regex, "DroolsUtil.dateRange(obj.params(\"" + objectAndFieldReplace + "\")").replace("-", ",") + (")");
                        //将a_b-c_d替换成DroolsUtil.dateRange(obj.params("a_b"),DroolsUtil.bjDate())
                        expression = expression.replaceAll(regex + "-", "DroolsUtil.dateRange(obj.params(\"" + objectAndFieldReplace + "\"),");
                        expression = expression.replaceAll("DroolsUtil.bjDate()", "DroolsUtil.bjDate())");
                    } else {
                        //固定值
                        expression = expression.replaceAll(regex, "DroolsUtil.getDateTimeBefore(" + objectAndFieldReplace).replace("-", ",") + (")");
                    }
                }
            }
            default -> {}
        }
        return expression;
    }

    /**
     * 处理表达式中的固定字符串,加上双引号
     * CA -> "CA"
     * CA) -> "CA")
     * @param expression
     * @param ruleTextObjectMap
     */
    private String dealFixedValue(String expression, Map<String,RuleTextObject> ruleTextObjectMap) {

        //去除括号、空格后再判断:注意new Date()不能去括号
        String expressionReplace = null;
        if (!expression.contains("new Date")) {
            expressionReplace = expression.replace("(", "").replace(")", "").trim();
        }else{
            expressionReplace = expression;
        }
        //如果是数据项时直接返回,不加双引号
        if (ruleTextObjectMap != null && ruleTextObjectMap.get(expressionReplace) != null) {
            return expression;
        }

        /**
         * 1.包含数学公式时直接返回,如：1*2+3
         * 2.只是字符串时,加上双引号返回:应答机编码告警、ADS告警
         *   !expression.contains("\"")判断是为了防止重复加双引号
         * 3.是数字时直接返回,不加双引号:如4324
         * 4.是new Date()这种时带java关键字及DroolsUtil工具类的直接返回,也不能加双引号
         */
        if (!CharSequenceUtil.isNumeric(expressionReplace) && !expression.contains("\"") && !expressionReplace.contains("DroolsUtil")
                && !CharSequenceUtil.containsAnyIgnoreCase(expressionReplace, operator)
                && !CharSequenceUtil.containsAnyIgnoreCase(expressionReplace, javaKeywords)) {
            expression = expression.replace(expressionReplace, "\"" + expressionReplace + "\"");
        }

        /**
         * 检查是否有字符串拼接,没有双引号包围时加上双引号,字符串拼接使用&&
         * 如flightplan_AirlineIATA+flightplan_CallSign+航班延误 -> flightplan_AirlineIATA+flightplan_CallSign+\"航班延误\"
         */
        if (expression.contains("&&")){
            StringBuffer stringBuffer = new StringBuffer();
            String[] expressionItem = expression.split("&&");
            for (String item : expressionItem) {
                if (!item.contains("\"")){
                    //纯字符串,带上双引号
                    expression = expression.replace(item, "\"" + item + "\"");
                    stringBuffer.append("\"" + item + "\"");
                }else{
                    //变量,如obj.params("ods_fltplandyn_std")
                    stringBuffer.append(item);
                }
                stringBuffer.append("+");
            }
            //去掉最后一个+号
            expression = StrUtil.removeRightStr(stringBuffer.toString(), "+");
        }
        return expression;
    }

    /**
     * 处理日期类型比较，转换为函数
     * 如20221220104000+15 < new Date() -> DroolsUtil.dateCompareLess(20221220104000+15,new Date())
     * @param ruleText
     * @param ruleTextObjectMap
     * @return
     */
    private RuleText dealDateObject(RuleText ruleText, Map<String, RuleTextObject> ruleTextObjectMap) {
        String leftExpression = ruleText.getLeftExpression();
        String rightExpression = ruleText.getRightExpression();
        String conditionType = ruleText.getConditionType().trim();

        //输入new Date()时也按时间处理
        if (leftExpression.contains(DATE_KEY_WORD) || rightExpression.contains(DATE_KEY_WORD)){
            if (CharSequenceUtil.containsAny(conditionType,"<","<=",">",">=")){
                String replaceStr = DroolsUtilEnum.getByType(conditionType);
                leftExpression = leftExpression.replace(leftExpression, replaceStr + leftExpression);
                ruleText.setLeftExpression(leftExpression);
                ruleText.setConditionType(",");
                rightExpression = rightExpression.replace(rightExpression, rightExpression+")");
                ruleText.setRightExpression(rightExpression);
                return ruleText;
            }
        }
        //检查左右侧是不是日期格式的单对象,替换的对象要去除字符串开始、结尾括号,不能替换中间括号,有DroolsUtils方法时带括号
        String leftExpressionReplace = StrUtil.removeLeftAndRightStr(leftExpression.trim(), "(", ")");
        String rightExpressionReplace = StrUtil.removeLeftAndRightStr(rightExpression.trim(), "(", ")");
        //RuleTextObject leftRuleTextObject = ruleTextObjectMap.get(leftExpressionReplace);
        //RuleTextObject rightRuleTextObject = ruleTextObjectMap.get(rightExpressionReplace);

        RuleTextObject leftRuleTextObject = (RuleTextObject) Optional.ofNullable(ruleTextObjectMap).map(d -> d.get(leftExpressionReplace)).orElse(null);
        RuleTextObject rightRuleTextObject = (RuleTextObject) Optional.ofNullable(ruleTextObjectMap).map(d -> d.get(rightExpressionReplace)).orElse(null);

        //表达式为空、右边是null时不处理(如判断时间=null)
        if(StringUtils.isEmpty(leftExpression) || StringUtils.isEmpty(rightExpression) || "null".equalsIgnoreCase(rightExpression)){
            return ruleText;
        }
        //判断左侧表达式是否是日期
        if ((leftRuleTextObject != null && "Date".equalsIgnoreCase(leftRuleTextObject.getObjectType()))){
            if ("Date".equalsIgnoreCase(leftRuleTextObject.getObjectType())) {
                if (CharSequenceUtil.containsAny(conditionType,"<","<=",">",">=")){
                    String replaceStr = DroolsUtilEnum.getByType(conditionType);
                    leftExpression = leftExpression.replace(leftExpressionReplace, replaceStr + leftExpressionReplace);
                    ruleText.setLeftExpression(leftExpression);
                    ruleText.setConditionType(",");
                    rightExpression = rightExpression.replace(rightExpressionReplace, rightExpressionReplace+")");
                    ruleText.setRightExpression(rightExpression);
                    return ruleText;
                }
            }
        }
        //判断右侧表达式是否是日期
        if ((rightRuleTextObject != null && "Date".equalsIgnoreCase(rightRuleTextObject.getObjectType()))) {
            if ("Date".equalsIgnoreCase(rightRuleTextObject.getObjectType())) {
                if (CharSequenceUtil.containsAny(conditionType,"<","<=",">",">=")){
                    String replaceStr = DroolsUtilEnum.getByType(conditionType);
                    leftExpression = leftExpression.replace(leftExpressionReplace, replaceStr + leftExpressionReplace);
                    ruleText.setLeftExpression(leftExpression);
                    ruleText.setConditionType(",");
                    rightExpression = rightExpression.replace(rightExpressionReplace, rightExpressionReplace+")");
                    ruleText.setRightExpression(rightExpression);
                    return ruleText;
                }
            }
        }
        return ruleText;
    }

}
