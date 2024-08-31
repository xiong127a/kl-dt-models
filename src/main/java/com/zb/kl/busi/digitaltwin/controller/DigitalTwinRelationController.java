package com.zb.kl.busi.digitaltwin.controller;


import com.alibaba.fastjson.JSON;
import com.zb.kl.busi.digitaltwin.dto.TwinRelation;
import com.zb.kl.busi.digitaltwin.service.IDigitalTwinRelationService;
import com.zb.kl.busi.digitaltwin.vo.DigitalTwinRelationVo;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;
import com.zb.kl.kldtcommons.entity.DigitalTwinRelation;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * <p>
 * 孪生体关系的表控制器
 * </p>
 *
 * @author hhw
 * @since 2024-01-25 17:35:15
 */
@Slf4j
@Api(value = "孪生体关系的表控制器", tags = "孪生体关系的表控制器")
@RestController
@RequestMapping("/digitalTwinRelation")
public class DigitalTwinRelationController {

    @Resource
    private IDigitalTwinRelationService digitalTwinRelationService;

    @ApiOperation(value = "孪生体关系的表的分页查询列表", notes = "孪生体关系的表的分页查询列表")
    @GetMapping(value = "/getDigitalTwinRelationPageList")
    public APIResponse<PageInfo<DigitalTwinRelation>> getDigitalTwinRelationPageList(DigitalTwinRelationVo digitalTwinRelation) {
        log.info("DigitalTwinRelationController.getDigitalTwinRelationPageList:孪生体关系的表的分页查询列表请求参数为:{}", JSON.toJSONString(digitalTwinRelation));
        APIResponse<PageInfo<DigitalTwinRelation>> response = new APIResponse<>();
        response = digitalTwinRelationService.getDigitalTwinRelationPageList(digitalTwinRelation);
        log.info("DigitalTwinRelationController.getDigitalTwinRelationPageList:孪生体关系的表的分页查询列表响应参数为:{}", JSON.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "根据孪生体id查询孪生体关系列表", notes = "根据孪生体id查询孪生体关系列表")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "twinId", value = "孪生体id", dataType = "String", required = true, example = "0424816c476c408e8ec15729851fcd70")
    })
    @GetMapping(value = "/getDigitalTwinRelationByTwinId")
    public APIResponse<List<DigitalTwinRelation>> getDigitalTwinRelationByTwinId(@RequestParam("twinId") String twinId) {
        log.info("DigitalTwinRelationController.getDigitalTwinRelationByTwinCode:根据能力中心code与孪生体code查询孪生体关系列表: twinId [{}]", twinId);
        APIResponse<List<DigitalTwinRelation>> response = digitalTwinRelationService.getDigitalTwinRelationByTwinId(twinId);
        log.info("DigitalTwinRelationController.getDigitalTwinRelationByTwinCode:根据能力中心code与孪生体code查询孪生体关系列表:{}", JSON.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "孪生体关系图的接口", notes = "孪生体关系图的接口")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "twinId", value = "左侧孪生体的树节点的id", dataType = "String", required = true, example = "31efe86e734a412e9ee204f820e1fad1")
    })
    @GetMapping(value = "/getDigitalTwinRelationList")
    public APIResponse<List<DigitalTwinRelation>> getDigitalTwinRelationList(@RequestParam("twinId") String twinId) {
        log.info("DigitalTwinRelationController.getDigitalTwinRelationList:孪生体关系图的接口的请求参数twinId为:{}", twinId);
        APIResponse<List<DigitalTwinRelation>> response = new APIResponse<>();
        response = digitalTwinRelationService.getDigitalTwinRelationList(twinId);
        log.info("DigitalTwinRelationController.getDigitalTwinRelationList:孪生体关系图的接口的响应参数为:{}", JSON.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "孪生体关系的查看接口", notes = "孪生体关系的查看接口")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "id", value = "主键id", dataType = "String", required = true, example = "da0e1b1938d74f88a304c3be070bd737")
    })
    @GetMapping(value = "/getRelationDetailById")
    public APIResponse<DigitalTwinRelation> getRelationDetailById(@RequestParam("id") String id) {
        log.info("DigitalTwinRelationController.getRelationDetailById:孪生体关系的查看接口请求参数为:{}", id);
        APIResponse<DigitalTwinRelation> response = new APIResponse<>();
        response = digitalTwinRelationService.getRelationDetailById(id);
        log.info("DigitalTwinRelationController.getRelationDetailById:孪生体关系的查看接口响应参数为:{}", JSON.toJSONString(response));
        return response;

    }

    @ApiOperation(value = "孪生体关系的表的新增或者保存接口", notes = "孪生体关系的表的新增或者保存接口")
    @PostMapping(value = "/saveOrUpdateDigitalTwinRelation")
    public APIResponse saveOrUpdateDigitalTwinRelation(@RequestBody DigitalTwinRelation digitalTwinRelation) {
        log.info("DigitalTwinRelationController.saveOrUpdateDigitalTwinRelation:孪生体关系的表的新增或者保存接口请求参数为:{}", JSON.toJSONString(digitalTwinRelation));
        APIResponse<List<DigitalTwinRelation>> response = new APIResponse<>();
        response = digitalTwinRelationService.saveOrUpdateDigitalTwinRelation(digitalTwinRelation);
        log.info("DigitalTwinRelationController.saveOrUpdateDigitalTwinRelation:孪生体关系的表的新增或者保存接口响应参数为:{}", JSON.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "孪生体关系的表的删除接口", notes = "孪生体关系的表的删除接口")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "ids", value = "主键id,多个之间用逗号分隔", dataType = "String", required = true, example = "10,11")
    })
    @GetMapping(value = "/deleteDigitalTwinRelation")
    public APIResponse deleteDigitalTwinRelation(@RequestParam("ids") String ids) {
        log.info("DigitalTwinRelationController.deleteDigitalTwinRelation:孪生体关系的表的删除接口请求参数为:{}", ids);
        APIResponse<List<DigitalTwinRelation>> response = new APIResponse<>();
        response = digitalTwinRelationService.deleteDigitalTwinRelation(ids);
        log.info("DigitalTwinRelationController.deleteDigitalTwinRelation:孪生体关系的表的删除接口响应参数为:{}", JSON.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "根据孪生体code和关联孪生体code获取关联信息", notes = "根据孪生体code和关联孪生体code获取关联信息")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "twinCode", value = "孪生体code", dataType = "String", required = true),
            @ApiImplicitParam(paramType = "query", name = "twinRelationCode", value = "关联孪生体code", dataType = "String", required = true)
    })
    @GetMapping(value = "/getOrganizationRelation")
    public APIResponse<List<TwinRelation>> getOrganizationRelation(String twinCode, String twinRelationCode){
        if(StringUtils.isEmpty(twinCode) || StringUtils.isEmpty(twinRelationCode)){
            return APIResponse.failure(7,"孪生体code和孪生体关系code不能为空");
        }
        return APIResponse.success(digitalTwinRelationService.getOrganizationRelation(twinCode, twinRelationCode));
    }

//    @ApiOperation(value = "根据组织孪生体code获取所关联的所有孪生体",notes = "根据组织孪生体code获取所关联的所有孪生体")
//    @ApiImplicitParams({
//            @ApiImplicitParam(paramType = "query", name = "twinCode", value = "孪生体code", dataType = "String", required = true)
//    })
//    @GetMapping(value = "/getRelationTwin")
//    public APIResponse<List<TwinRelation>> getRelationTwin(String twinCode){
//        if(StringUtils.isEmpty(twinCode)){
//            return APIResponse.failure(7,"孪生体code");
//        }
//        return APIResponse.success(digitalTwinRelationService.getRelationTwin(twinCode));
//    }
}
