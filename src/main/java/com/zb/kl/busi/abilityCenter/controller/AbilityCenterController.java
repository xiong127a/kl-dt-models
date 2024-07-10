package com.zb.kl.busi.abilityCenter.controller;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zb.kl.busi.abilityCenter.service.IAbilityCenterService;
import com.zb.kl.busi.abilityCenter.vo.*;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;
import com.zb.kl.kldtcommons.ability_center.AbilityCenterStatisticsRequestParam;
import com.zb.kl.kldtmetadata.types.ModelType;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 * 能力中心控制器
 * </p>
 *
 * @author gxc
 * @since 2024-01-31 11:16:28
 */
@Slf4j
@Api(value = "能力中心控制器",tags = "能力中心控制器")
@RestController
@RequestMapping("/ability")
public class AbilityCenterController {

    @Autowired
    public IAbilityCenterService abilityCenterService;

    @ApiOperation(value = "保存能力中心",notes = "保存能力中心")
    @PostMapping(value = "/saveAbilityCenter")
    public APIResponse<String> saveAbilityCenter(@RequestBody SaveAbilityCenterVo abilityCenterVo){
//    public APIResponse<String> saveAbilityCenter(@RequestParam String projectName,
//                                                 @RequestParam String description){
//        SaveAbilityCenterVo abilityCenterVo = new SaveAbilityCenterVo();
//        abilityCenterVo.setDescription(description);
//        abilityCenterVo.setProjectName(projectName);
        log.info("AbilityCenterController.saveAbilityCenter:保存能力中心的请求参数为:{}", JSON.toJSONString(abilityCenterVo));
        abilityCenterService.saveAbilityCenter(abilityCenterVo);
        return APIResponse.success("保存成功");
    }

    @ApiOperation(value = "查询能力中心列表",notes = "查询能力中心列表")
    @GetMapping(value = "/findAbilityCenterPage")
    public APIResponse<PageInfo<AbilityCenterVo>> findAbilityCenterPage(QueryAbilityCenterVo abilityCenterVo){
        log.info("AbilityCenterController.findAbilityCenterPage:查询能力中心列表的请求参数为:{}", JSON.toJSONString(abilityCenterVo));
        APIResponse<PageInfo<AbilityCenterVo>> response = APIResponse.success(abilityCenterService.findAbilityCenterPageCount(abilityCenterVo));
        log.info("AbilityCenterController.findAbilityCenterPage:查询能力中心列表的请求参数为:{}", JSON.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "孪生体库的统计",notes = "孪生体库的统计")
    @GetMapping(value = "/digitalTwinStatistics")
    public APIResponse<AbilityCenterDigitalTwinDbVo> digitalTwinStatistics(AbilityCenterStatisticsRequestParam request){
        log.info("AbilityCenterController.digitalTwinStatistics:孪生体库的统计的请求参数为:{}", JSON.toJSONString(request));
        APIResponse<AbilityCenterDigitalTwinDbVo> response =new APIResponse<>();
        response = abilityCenterService.digitalTwinStatistics(request);
        log.info("AbilityCenterController.digitalTwinStatistics:孪生体库的统计的响应参数为:{}", JSON.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "删除项目",notes = "删除项目")
    @GetMapping(value = "/deleteProject")
    public APIResponse<Void> deleteProject(String id){
        log.info("AbilityCenterController.deleteProject:删除项目的请求参数id:{}", id);
        abilityCenterService.deleteProject(id);
        return APIResponse.success();
    }

    @ApiOperation(value = "服务查看",notes = "能力中心的整体服务查看功能")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "code", value = "能力中心code", dataType = "String", required = true, example = "12771259453344"),
            @ApiImplicitParam(paramType = "query", name = "modelType", value = "服务类型", dataType = "ModelType", required = false, example = ""),
            @ApiImplicitParam(paramType = "query", name = "serviceName", value = "服务名字", dataType = "String", required = false, example = ""),
            @ApiImplicitParam(paramType = "query", name = "current", value = "当前第几页", dataType = "Integer", required = true, example = "1"),
            @ApiImplicitParam(paramType = "query", name = "size", value = "当前页大小", dataType = "Integer", required = true, example = "10")
    })
    @GetMapping(value = "/services")
    public APIResponse<IPage<AbilityCenterServiceVo>> services(String code,
                                                               ModelType modelType,
                                                               String serviceName,
                                                               @RequestParam(defaultValue = "1") Integer current,
                                                               @RequestParam(defaultValue = "10") Integer size){
        log.info("AbilityCenterController.services:服务查看的请求参数code:{}", code);
        IPage<AbilityCenterServiceVo> services = abilityCenterService.services(code, modelType, serviceName, current, size);
        log.info("AbilityCenterController.services:服务查看的结果:{}", JSON.toJSONString(services));
        return APIResponse.success(services);
    }

    @ApiOperation(value = "服务类型列表",notes = "服务类型列表")
    @GetMapping(value = "/serviceTypeList")
    public APIResponse<JSONArray> serviceTypeList(){
        JSONArray arr = new JSONArray();
        JSONObject obj = new JSONObject();
        obj.put("type", ModelType.DigitalTwin.name());
        obj.put("name", "孪生体");
        arr.add(obj);
        JSONObject obj2 = new JSONObject();
        obj2.put("type", ModelType.DigitalThread.name());
        obj2.put("name", "数字线程");
        arr.add(obj2);
        return APIResponse.success(arr);
    }
}
