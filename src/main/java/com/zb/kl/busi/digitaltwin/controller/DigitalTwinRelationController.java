package com.zb.kl.busi.digitaltwin.controller;


import com.alibaba.fastjson.JSONObject;
import com.zb.kl.common.PageInfo;
import com.zb.kl.busi.digitaltwin.entity.DigitalTwinRelation;
import com.zb.kl.busi.digitaltwin.vo.DigitalTwinRelationVo;
import com.zb.kl.busi.digitaltwin.service.IDigitalTwinRelationService;
import com.zb.kl.common.APIResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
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
@Api(value = "孪生体关系的表控制器",tags = "孪生体关系的表控制器")
@RestController
@RequestMapping("/digitalTwinRelation")
public class DigitalTwinRelationController {

    @Resource
    private IDigitalTwinRelationService digitalTwinRelationService;

    @ApiOperation(value = "孪生体关系的表的分页查询列表",notes = "孪生体关系的表的分页查询列表")
    @GetMapping(value = "/getDigitalTwinRelationPageList")
    public APIResponse<PageInfo<DigitalTwinRelation>> getDigitalTwinRelationPageList(DigitalTwinRelationVo digitalTwinRelation){
        log.info("DigitalTwinRelationController.getDigitalTwinRelationPageList:孪生体关系的表的分页查询列表请求参数为:{}", JSONObject.toJSONString(digitalTwinRelation));
        APIResponse<PageInfo<DigitalTwinRelation>> response=new APIResponse<>();
        response=digitalTwinRelationService.getDigitalTwinRelationPageList(digitalTwinRelation);
        log.info("DigitalTwinRelationController.getDigitalTwinRelationPageList:孪生体关系的表的分页查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "孪生体关系的表的查询列表",notes = "孪生体关系的表的查询列表")
    @GetMapping(value = "/getDigitalTwinRelationList")
    public APIResponse<List<DigitalTwinRelation>> getDigitalTwinRelationList(DigitalTwinRelation digitalTwinRelation){
        log.info("DigitalTwinRelationController.getDigitalTwinRelationList:孪生体关系的表的查询列表请求参数为:{}", JSONObject.toJSONString(digitalTwinRelation));
        APIResponse<List<DigitalTwinRelation>> response=new APIResponse<>();
        response=digitalTwinRelationService.getDigitalTwinRelationList(digitalTwinRelation);
        log.info("DigitalTwinRelationController.getDigitalTwinRelationList:孪生体关系的表的查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "孪生体关系的表的新增或者保存接口",notes = "孪生体关系的表的新增或者保存接口")
    @PostMapping(value = "/saveOrUpdateDigitalTwinRelation")
    public APIResponse saveOrUpdateDigitalTwinRelation(@RequestBody DigitalTwinRelation digitalTwinRelation){
        log.info("DigitalTwinRelationController.saveOrUpdateDigitalTwinRelation:孪生体关系的表的新增或者保存接口请求参数为:{}", JSONObject.toJSONString(digitalTwinRelation));
        APIResponse<List<DigitalTwinRelation>> response=new APIResponse<>();
        response=digitalTwinRelationService.saveOrUpdateDigitalTwinRelation(digitalTwinRelation);
        log.info("DigitalTwinRelationController.saveOrUpdateDigitalTwinRelation:孪生体关系的表的新增或者保存接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "孪生体关系的表的删除接口",notes = "孪生体关系的表的删除接口")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "ids",value = "主键id,多个之间用逗号分隔",dataType = "String",required = true,example = "10,11")
    })
    @GetMapping(value = "/deleteDigitalTwinRelation")
    public APIResponse deleteDigitalTwinRelation(String ids){
        log.info("DigitalTwinRelationController.deleteDigitalTwinRelation:孪生体关系的表的删除接口请求参数为:{}", ids);
        APIResponse<List<DigitalTwinRelation>> response=new APIResponse<>();
        response=digitalTwinRelationService.deleteDigitalTwinRelation(ids);
        log.info("DigitalTwinRelationController.deleteDigitalTwinRelation:孪生体关系的表的删除接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }


   

}
