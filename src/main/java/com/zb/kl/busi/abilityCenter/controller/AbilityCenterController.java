package com.zb.kl.busi.abilityCenter.controller;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.zb.kl.busi.abilityCenter.service.IAbilityCenterService;
import com.zb.kl.busi.abilityCenter.vo.*;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;
import com.zb.kl.kldtcommons.ability_center.AbilityCenterStatisticsRequestParam;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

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
//    public APIResponse<String> saveAbilityCenter(@RequestBody SaveAbilityCenterVo abilityCenterVo){
    public APIResponse<String> saveAbilityCenter(@RequestParam String projectName,
                                                 @RequestParam String description){
        SaveAbilityCenterVo abilityCenterVo = new SaveAbilityCenterVo();
        abilityCenterVo.setDescription(description);
        abilityCenterVo.setProjectName(projectName);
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
        log.info("ProjectController.deleteProject:删除项目的请求参数id:{}", id);
        abilityCenterService.deleteProject(id);
        return APIResponse.success();
    }
}
