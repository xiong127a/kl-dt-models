package com.zb.kl.busi.abilityCenter.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.busi.abilityCenter.service.IAbilityCenterService;
import com.zb.kl.busi.abilityCenter.vo.AbilityCenterDigitalTwinDbVo;
import com.zb.kl.busi.abilityCenter.vo.AbilityCenterVo;
import com.zb.kl.busi.abilityCenter.vo.QueryAbilityCenterVo;
import com.zb.kl.busi.abilityCenter.vo.SaveAbilityCenterVo;
import com.zb.kl.busi.digital_thread.entity.DigitalThreadEntity;
import com.zb.kl.busi.digital_thread.entity.TaskEntity;
import com.zb.kl.busi.digital_thread.service.IDigitalThreadService;
import com.zb.kl.busi.digital_thread.service.ITaskService;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinManageMenu;
import com.zb.kl.busi.twinArrange.service.IArrangeDigitalTwinManageMenuService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.Constent;
import com.zb.kl.common.PageInfo;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.exception.GlobalException;
import com.zb.kl.kldtcommons.ability_center.AbilityCenterStatisticsRequestParam;
import com.zb.util.ObjectValue.GetDataByObjectUtill;
import com.zb.util.http.Httpclient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * <p>
 * 能力中心 服务实现类
 * </p>
 *
 * @author gxc
 * @since 2024-01-31 11:24:08
 */
@Slf4j
@Service
public class AbilityCenterServiceImpl implements IAbilityCenterService {


    @Value("${app.http.builder-find-project-page-url}")
    private String projectListUrl;
    @Value("${app.http.builder-save-project-url}")
    private String projectSaveUrl;
    @Value("${out.url.online-statistics-url}")
    private String onlineStatisticsUrl;

    @Autowired
    private IArrangeDigitalTwinManageMenuService arrangeDigitalTwinManageMenuService;

    @Autowired
    private IDigitalThreadService digitalThreadService;

    @Autowired
    private ITaskService taskService;

    @Autowired
    private ObjectMapper objectMapper;

    /**
     * 调用外部接口
     *
     * @return Httpclient
     */
    private Httpclient httpclient() {
        return new Httpclient(new HashMap<>());
    }

    @Override
    public PageInfo<AbilityCenterVo> findAbilityCenterPageCount(QueryAbilityCenterVo queryAbilityCenterVo) {
        PageInfo<AbilityCenterVo> abilityCenterPage = findAbilityCenterPage(queryAbilityCenterVo);
        List<AbilityCenterVo> totalList = abilityCenterPage.getTotalList();
        if (CollectionUtils.isEmpty(totalList)) {
            return abilityCenterPage;
        }
        List<String> abilityIds = totalList.stream().map(AbilityCenterVo::getId).collect(Collectors.toList());
        //查找孪生体定义数
        Integer twinDefitinition = getTwinDefinition();
        //查找线程定义数
        Map<String, Integer> threadDefinition = getThreadDefinition(abilityIds);
        //查找任务定义数
        Map<String, Integer> taskDefinition = getTaskDefinition(abilityIds);
        totalList.forEach(ability -> {
            ability.setTwinDefinition(twinDefitinition);
            ability.setTaskDefinition(Objects.isNull(taskDefinition.get(ability.getId())) ? 0 : taskDefinition.get(ability.getId()));
            ability.setThreadDefinition(Objects.isNull(threadDefinition.get(ability.getId())) ? 0 : threadDefinition.get(ability.getId()));
        });
        return abilityCenterPage;

    }

    private Integer getTwinDefinition() {
        LambdaQueryWrapper<ArrangeDigitalTwinManageMenu> wrapper = new LambdaQueryWrapper<>();
        wrapper.isNull(ArrangeDigitalTwinManageMenu::getAbilityId);
        wrapper.eq(ArrangeDigitalTwinManageMenu::getTwinState, Constent.PUBLISH_FINISH_STATE);
        return Integer.parseInt(arrangeDigitalTwinManageMenuService.count(wrapper) + "");
    }

    private Map<String, Integer> getTaskDefinition(List<String> abilityIds) {
        LambdaQueryWrapper<TaskEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(TaskEntity::getProjectCode, abilityIds);
        List<TaskEntity> list = taskService.list(wrapper);

        Map<String, Integer> map = new HashMap<>();
        list.forEach(entity -> {
            Integer count = map.get(entity.getProjectCode() + "");
            if (Objects.isNull(count)) {
                count = 0;
            }
            map.put(entity.getProjectCode() + "", count + 1);
        });
        return map;
    }

    private Map<String, Integer> getThreadDefinition(List<String> abilityIds) {
        LambdaQueryWrapper<DigitalThreadEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(DigitalThreadEntity::getProjectCode, abilityIds);
        List<DigitalThreadEntity> list = digitalThreadService.list(wrapper);

        Map<String, Integer> map = new HashMap<>();

        list.forEach(entity -> {

            Integer count = map.get(entity.getProjectCode() + "");
            if (Objects.isNull(count)) {
                count = 0;
            }

            map.put(entity.getProjectCode() + "", count + 1);
        });
        return map;
    }

    @Override
    public PageInfo<AbilityCenterVo> findAbilityCenterPage(QueryAbilityCenterVo query) {
        try {

            log.info("AbilityCenterServiceImpl.AbilityCenterPage,分页查询能力中心列表接口请求参数:{}", JSONObject.toJSONString(query));
            String url = projectListUrl;
            if (StringUtils.isEmpty(query.getProjectName())) {
                url = url + "?pageSize=" + query.getPageSize() + "&pageNo=" + query.getPageNo();
            } else {
                url = url + "?pageSize=" + query.getPageSize() + "&pageNo=" + query.getPageNo() + "&projectName=" + query.getProjectName();

            }
            String result = httpclient().get(url);
            log.info("abilityCenterPage.result:{}", result);
            if (StrUtil.isNotBlank(result)) {
                JSONObject responseJson = JSONObject.parseObject(result);

                String invokeResMsg = GetDataByObjectUtill.getStringToObject(responseJson, "msg");
                String invokeResCode = GetDataByObjectUtill.getStringToObject(responseJson, "code");
                if (ObjectUtil.isEmpty(responseJson) || !Objects.equals(ResponseCode.SUCCESS.getCode().toString(), invokeResCode)) {
                    log.error("调用接口失败!响应码为:{},错误原因为:{}", invokeResCode, invokeResMsg);
                    throw new GlobalException("分页查询能力中心列表失败" + result);
                }

                return this.objectMapper.readValue(responseJson.getString("data"), new TypeReference<PageInfo<AbilityCenterVo>>() {
                });
            }
        } catch (Exception e) {
            log.error("查询能力中心列表失败!", e);
            throw new GlobalException("查询能力中心列表失败");
        }
        return null;

    }


    @Override
    public void saveAbilityCenter(SaveAbilityCenterVo abilityCenterVo) {

            log.info("AbilityCenterServiceImpl.saveAbilityCenter,保存能力中心接口请求参数:{}", JSONObject.toJSONString(abilityCenterVo));
            Map<String, Object> param = new HashMap<>();
            param.put("projectName", abilityCenterVo.getProjectName());
            param.put("description", abilityCenterVo.getDescription());
            String result = httpclient().postJSON(projectSaveUrl, param);
            log.info("saveAbilityCenter.result:{}", result);
            if (StrUtil.isNotBlank(result)) {
                JSONObject responseJson = JSONObject.parseObject(result);

                String invokeResMsg = GetDataByObjectUtill.getStringToObject(responseJson, "msg");
                String invokeResCode = GetDataByObjectUtill.getStringToObject(responseJson, "code");
                if (ObjectUtil.isEmpty(responseJson) || !Objects.equals(ResponseCode.SUCCESS.getCode().toString(), invokeResCode)) {
                    log.error("调用接口失败!响应码为:{},错误原因为:{}", invokeResCode, invokeResMsg);
                    throw new GlobalException(invokeResMsg);
                }
            }


    }

    @Override
    public List<Map<String, String>> listAbilityCenterByIds(Set<String> ids) {
        return null;
    }

    @Override
    public APIResponse<AbilityCenterDigitalTwinDbVo> digitalTwinStatistics(AbilityCenterStatisticsRequestParam request) {
        APIResponse<AbilityCenterDigitalTwinDbVo> response = new APIResponse<>();
        try {
            log.info("AbilityCenterServiceImpl.digitalTwinStatistics,孪生体库统计请求参数为:{}", JSONObject.toJSONString(request));
            //此处需要调用新潮的id转换方法，转换成刘成能够识别的孪生体编排的id
            List<String> arrangeTwinIds = arrangeDigitalTwinManageMenuService.getArrangeTwinIdList(request); //获取编排过后的id的集合
            request.setArrangeTwinIds(arrangeTwinIds);
            AbilityCenterDigitalTwinDbVo dbVo = new AbilityCenterDigitalTwinDbVo();
            // 此处需要调用孪生体和实体统计的方法
            dbVo=arrangeDigitalTwinManageMenuService.twinStatistics(request);


            String newIds="";
            request.setTwinIds(newIds);
            Integer onLineRunCount;  //在线运行统计数量
            Integer onLineServiceCount; //在线服务统计数量
            Map<String, Object> map = objectMapper.convertValue(request, Map.class);
            String result = httpclient().postJSON(onlineStatisticsUrl, map);
            if (StrUtil.isNotBlank(result)) {
                JSONObject responseJson = JSONObject.parseObject(result);

                String invokeResMsg = GetDataByObjectUtill.getStringToObject(responseJson, "msg"); //调用响应消息
                String invokeResCode = GetDataByObjectUtill.getStringToObject(responseJson, "code"); //调用响应码

                if (ObjectUtil.isEmpty(responseJson) || !invokeResCode.equals("0")) {
                    log.error("调用接口失败!错误原因为:{}", invokeResMsg);
                } else {
                    JSONObject data = responseJson.getJSONObject("data");  //响应内容
                    if(ObjectUtil.isNotEmpty(data)){
                        onLineRunCount = data.getInteger("onlineRunCount");  //在线运行统计数量
                        onLineServiceCount = data.getInteger("onlineServiceCount"); //在线服务统计数量
                        dbVo.setOnLineRunCount(onLineRunCount);
                        dbVo.setOnLineServiceCount(onLineServiceCount);
                    }
                }
            }
            response = APIResponse.success(dbVo);
            log.info("AbilityCenterServiceImpl.digitalTwinStatistics,孪生体库统计响应参数为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            response = APIResponse.failure(1, e.getMessage());
            log.error("AbilityCenterServiceImpl.digitalTwinStatistics,孪生体库统计异常,异常信息为:{}", e);
        }
        return response;
    }
}
