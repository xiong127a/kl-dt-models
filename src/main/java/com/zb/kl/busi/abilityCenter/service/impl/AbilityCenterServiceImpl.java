package com.zb.kl.busi.abilityCenter.service.impl;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.norinrd.interfaces.api.CommonInterface;
import com.norinrd.interfaces.dto.UserDto;
import com.zb.kl.busi.abilityCenter.service.IAbilityCenterService;
import com.zb.kl.busi.abilityCenter.vo.*;
import com.zb.kl.busi.digital_thread.entity.*;
import com.zb.kl.busi.digital_thread.service.IDigitalThreadService;
import com.zb.kl.busi.digital_thread.service.IDigitalThreadTaskRelationService;
import com.zb.kl.busi.digital_thread.service.ITaskService;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinManageMenu;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinService;
import com.zb.kl.busi.twinArrange.enums.ArrangeTwinState;
import com.zb.kl.busi.twinArrange.service.IArrangeDigitalTwinManageMenuService;
import com.zb.kl.busi.twinArrange.service.IArrangeDigitalTwinServiceService;
import com.zb.kl.client.EngineClient;
import com.zb.kl.client.ProjectClient;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.Constants;
import com.zb.kl.common.Constent;
import com.zb.kl.common.PageInfo;
import com.zb.kl.config.MinioComponent;
import com.zb.kl.config.MinioConfig;
import com.zb.kl.exception.GlobalException;
import com.zb.kl.kldtcommons.ability_center.AbilityCenterStatisticsRequestParam;
import com.zb.kl.kldtcommons.enums.RunningStateEnum;
import com.zb.kl.kldtmetadata.types.ModelType;
import com.zb.util.ObjectValue.GetDataByObjectUtill;
import com.zb.util.http.Httpclient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.util.*;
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

    @Autowired
    private IArrangeDigitalTwinManageMenuService arrangeDigitalTwinManageMenuService;
    @Autowired
    private IDigitalThreadService digitalThreadService;
    @Resource
    private IDigitalThreadTaskRelationService digitalThreadTaskRelationService;
    @Resource
    private IArrangeDigitalTwinServiceService arrangeDigitalTwinServiceService;
    @Resource
    private ITaskService taskService;
    @Resource
    private ObjectMapper objectMapper;
    @Resource
    private ProjectClient projectClient;
    @Resource
    private CommonInterface commonInterface;
    @Resource
    private EngineClient engineClient;

//    @Autowired
//    private MinIoUtils minIoUtils;

    @Resource
    private MinioComponent minioComponent;

    @Resource
    private MinioConfig minioConfig;

    @Value("${out.url.online-statistics-url}")
    private String onlineStatisticsUrl;
    @Value("${app.http.count-entity-by-ability-code}")
    private String countEntityByAbilityCode;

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
        return findAbilityCenterPage(queryAbilityCenterVo);
    }

    /**
     * 根据能力中心code统计运行任务数
     * @param projectCode 能力中心code
     * @return 运行任务数
     */
    private Integer getTaskRunCount(String projectCode) {
        LambdaQueryWrapper<DigitalThreadEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DefinitionEntity::getProjectCode, projectCode);
        wrapper.eq(DigitalThreadEntity::getRunningState, RunningStateEnum.RUNNING);
        List<DigitalThreadEntity> threadList = digitalThreadService.list(wrapper);
        long sumCount = 0;
        for (DigitalThreadEntity threadEntity : threadList) {
            LambdaQueryWrapper<DigitalThreadTaskRelationEntity> relationWrapper = new LambdaQueryWrapper<>();
            relationWrapper.eq(RelationEntity::getProjectCode, projectCode);
            relationWrapper.eq(DigitalThreadTaskRelationEntity::getDigitalThreadCode, threadEntity.getCode());
            long count = digitalThreadTaskRelationService.count(relationWrapper);
            sumCount += count;
        }
        return Integer.parseInt(sumCount + "");
    }

    /**
     * 根据能力中心code统计运行线程数
     * @param projectCode 能力中心code
     * @return 运行线程数
     */
    private Integer getThreadRunCount(String projectCode) {
        LambdaQueryWrapper<DigitalThreadEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DefinitionEntity::getProjectCode, projectCode);
        wrapper.eq(DigitalThreadEntity::getRunningState, RunningStateEnum.RUNNING);
        List<DigitalThreadEntity> list = digitalThreadService.list(wrapper);
        return list == null ? 0 : list.size();
    }

    private Integer getTwinCount() {
        LambdaQueryWrapper<ArrangeDigitalTwinManageMenu> wrapper = new LambdaQueryWrapper<>();
        wrapper.isNull(ArrangeDigitalTwinManageMenu::getAbilityId);
        wrapper.eq(ArrangeDigitalTwinManageMenu::getTwinState, Constent.PUBLISH_FINISH_STATE);
        return Integer.parseInt(arrangeDigitalTwinManageMenuService.count(wrapper) + "");
    }

    private Integer getTwinRunCount(String abilityId) {
        LambdaQueryWrapper<ArrangeDigitalTwinManageMenu> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ArrangeDigitalTwinManageMenu::getAbilityId, abilityId);
        wrapper.eq(ArrangeDigitalTwinManageMenu::getTwinState, Constent.PUBLISH_FINISH_STATE);
        return Integer.parseInt(arrangeDigitalTwinManageMenuService.count(wrapper) + "");
    }

    private Map<String, Integer> getTaskCount(List<String> abilityIds) {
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

    private Map<String, Integer> getThreadCount(List<String> abilityIds) {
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
        return projectClient.findAbilityCenterPage(query);

    }


    @Override
    public void saveAbilityCenter(SaveAbilityCenterVo abilityCenterVo) {
        //调用DS创建能力中心
        projectClient.saveAbilityCenter(abilityCenterVo);

        //调用Nebula创建能力中心(space)
        engineClient.saveAbilityCenterInNebula(abilityCenterVo);

    }

    @Override
    public List<Map<String, String>> listAbilityCenterByIds(Set<String> ids) {
        return null;
    }

    @Override
    public APIResponse<AbilityCenterDigitalTwinDbVo> digitalTwinStatistics(AbilityCenterStatisticsRequestParam request) {
        APIResponse<AbilityCenterDigitalTwinDbVo> response = new APIResponse<>();
        try {
            log.info("AbilityCenterServiceImpl.digitalTwinStatistics,孪生体库统计请求参数为:{}", JSON.toJSONString(request));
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
            if (CharSequenceUtil.isNotBlank(result)) {
                JSONObject responseJson = JSON.parseObject(result);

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
            log.info("AbilityCenterServiceImpl.digitalTwinStatistics,孪生体库统计响应参数为:{}", JSON.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            response = APIResponse.failure(1, e.getMessage());
            log.error("AbilityCenterServiceImpl.digitalTwinStatistics,孪生体库统计异常,异常信息为:{}", e);
        }
        return response;
    }

    @Override
    public void deleteProject(String id){
        if(StringUtils.isEmpty(id)){
            throw new GlobalException("删除参数不能为空");
        }
        String url = countEntityByAbilityCode+"?abilityCode="+id;
        String response = HttpUtil.get(url);
        System.out.println("deleteProject = "+response);
        if(StrUtil.isNotEmpty(response)){
            JSONObject jsonObject = JSON.parseObject(response);
            int data = jsonObject.getIntValue("data");
            if(data > 0){
                throw new GlobalException("本能力中心下存在实体,不能删除");
            }
        }

        //存在孪生体不能删除
        LambdaQueryWrapper<ArrangeDigitalTwinManageMenu> twinWrapper = new LambdaQueryWrapper<>();
        twinWrapper.eq(ArrangeDigitalTwinManageMenu::getAbilityId, id);
        List<ArrangeDigitalTwinManageMenu> twinList = arrangeDigitalTwinManageMenuService.list(twinWrapper);
        if(CollectionUtils.isNotEmpty(twinList)){
            throw new GlobalException("本能力中心下存在孪生体,不能删除");
        }
        //存在线程不能删除
        LambdaQueryWrapper<DigitalThreadEntity> threadWrapper = new LambdaQueryWrapper<>();
        threadWrapper.eq(DigitalThreadEntity::getProjectCode, id);
        List<DigitalThreadEntity> threadList = digitalThreadService.list(threadWrapper);
        if(CollectionUtils.isNotEmpty(threadList)){
            throw new GlobalException("本能力中心下存在数字线程,不能删除");
        }
        //存在任务不能删除
        LambdaQueryWrapper<TaskEntity> taskWrapper = new LambdaQueryWrapper<>();
        taskWrapper.eq(TaskEntity::getProjectCode, id);
        List<TaskEntity> taskList = taskService.list(taskWrapper);
        if(CollectionUtils.isNotEmpty(taskList)){
            throw new GlobalException("本能力中心下存在任务,不能删除");
        }

        QueryAbilityCenterVo vo = new QueryAbilityCenterVo();
        vo.setProjectName(id);
        vo.setPageNo(1L);
        vo.setPageSize(15L);
        PageInfo<AbilityCenterVo> pageInfo = findAbilityCenterPage(vo);
        if(pageInfo != null && pageInfo.getTotalList() != null && !pageInfo.getTotalList().isEmpty()){
            AbilityCenterVo vo1 = pageInfo.getTotalList().get(0);
            if(StrUtil.isNotEmpty(vo1.getFileUrl())){
                String[] array = vo1.getFileUrl().split(",");
                String filePath = array[1];
                minioComponent.removeObject(minioConfig.getBucketName(), filePath);
            }

        }

        //删除DS项目
        projectClient.deleteAbilityCenter(id);

        //调用Nebula创建能力中心(space)
        engineClient.deleteAbilityCenter(id);


    }

    @Override
    public void fileDownload(String imageName, HttpServletResponse response) {
        String filePath = Constants.MINIO_BUCKET_FILE_PATH + "/" + imageName;
        minioComponent.download(response, minioConfig.getBucketName(), filePath);
    }

    @Override
    public IPage<AbilityCenterServiceVo> services(String code, ModelType modelType, String serviceName, int current, int size) {
        LambdaQueryWrapper<ArrangeDigitalTwinManageMenu> twinWrapper = new LambdaQueryWrapper<>();
        twinWrapper.eq(ArrangeDigitalTwinManageMenu::getAbilityId, code);
        twinWrapper.eq(ArrangeDigitalTwinManageMenu::getArrangeState, ArrangeTwinState.PUBLISH.getCode());
        List<ArrangeDigitalTwinManageMenu> twinList = arrangeDigitalTwinManageMenuService.list(twinWrapper);
        List<String> twinIdList = twinList.stream().map(ArrangeDigitalTwinManageMenu::getId).toList();
        LambdaQueryWrapper<ArrangeDigitalTwinService> serviceWrapper = new LambdaQueryWrapper<>();
        serviceWrapper.in(ArrangeDigitalTwinService::getArrangeTwinId, twinIdList);
        if (StrUtil.isNotEmpty(serviceName)) {
            serviceWrapper.like(ArrangeDigitalTwinService::getName, serviceName);
            serviceWrapper.or();
            serviceWrapper.like(ArrangeDigitalTwinService::getCode, serviceName);
        }
        serviceWrapper.orderByDesc(ArrangeDigitalTwinService::getCreateTime);
        Page<ArrangeDigitalTwinService> page = arrangeDigitalTwinServiceService.page(new Page<>(current, size), serviceWrapper);
        List<AbilityCenterServiceVo> serviceVoList = new ArrayList<>();
        if (page.getRecords() != null) {
            page.getRecords().forEach(e -> {
                AbilityCenterServiceVo serviceVo = new AbilityCenterServiceVo();
                serviceVo.setId(e.getId());
                serviceVo.setArrangeTwinId(e.getArrangeTwinId());
                serviceVo.setCode(e.getCode());
                serviceVo.setName(e.getName());
                serviceVo.setModelType(ModelType.DigitalTwin);
                UserDto realTimeUser = commonInterface.getRealTimeUsersById(e.getCreateUserId());
                if (realTimeUser != null) {
                    serviceVo.setCreator(realTimeUser.getUserName());
                }
                serviceVo.setCreateTime(e.getCreateTime());
                serviceVo.setUpdateTime(e.getUpdateTime());
                serviceVoList.add(serviceVo);
            });
        }
        Page<AbilityCenterServiceVo> servicePage = new Page<>();
        servicePage.setRecords(serviceVoList);
        servicePage.setCurrent(page.getCurrent());
        servicePage.setSize(page.getSize());
        servicePage.setTotal(page.getTotal());
        return servicePage;
    }
}
