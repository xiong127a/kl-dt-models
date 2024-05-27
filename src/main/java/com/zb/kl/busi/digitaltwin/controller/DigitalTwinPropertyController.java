package com.zb.kl.busi.digitaltwin.controller;


import com.alibaba.fastjson.JSONObject;
import com.zb.kl.busi.digitaltwin.vo.DigitalTwinPropertyDetailsVo;
import com.zb.kl.common.PageInfo;
import com.zb.kl.busi.digitaltwin.entity.DigitalTwinProperty2;
import com.zb.kl.busi.digitaltwin.vo.DigitalTwinPropertyVo;
import com.zb.kl.busi.digitaltwin.service.IDigitalTwinPropertyService;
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
 * 孪生体属性和孪生体关系的表控制器
 * </p>
 *
 * @author hhw
 * @since 2024-01-25 17:34:35
 */
@Slf4j
@Api(value = "孪生体属性控制器",tags = "孪生体属性控制器")
@RestController
@RequestMapping("/digitalTwinProperty")
public class DigitalTwinPropertyController {

    @Resource
    private IDigitalTwinPropertyService digitalTwinPropertyService;

    @ApiOperation(value = "孪生体属性和孪生体关系的表的分页查询列表",notes = "孪生体属性和孪生体关系的表的分页查询列表")
    @GetMapping(value = "/getDigitalTwinPropertyPageList")
    public APIResponse<PageInfo<DigitalTwinProperty2>> getDigitalTwinPropertyPageList(DigitalTwinPropertyVo digitalTwinProperty){
        log.info("DigitalTwinPropertyController.getDigitalTwinPropertyPageList:孪生体属性和孪生体关系的表的分页查询列表请求参数为:{}", JSONObject.toJSONString(digitalTwinProperty));
        APIResponse<PageInfo<DigitalTwinProperty2>> response=new APIResponse<>();
        response=digitalTwinPropertyService.getDigitalTwinPropertyPageList(digitalTwinProperty);
        log.info("DigitalTwinPropertyController.getDigitalTwinPropertyPageList:孪生体属性和孪生体关系的表的分页查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

//    @ApiOperation(value = "孪生体属性的查询列表",notes = "孪生体属性的查询列表")
//    @GetMapping(value = "/getDigitalTwinPropertyList")
//    public APIResponse<List<DigitalTwinProperty2>> getDigitalTwinPropertyList(DigitalTwinProperty2 digitalTwinProperty){
//        log.info("DigitalTwinPropertyController.getDigitalTwinPropertyList:孪生体属性和孪生体关系的表的查询列表请求参数为:{}", JSONObject.toJSONString(digitalTwinProperty));
//        APIResponse<List<DigitalTwinProperty2>> response=new APIResponse<>();
//        response=digitalTwinPropertyService.getDigitalTwinPropertyList(digitalTwinProperty);
//        log.info("DigitalTwinPropertyController.getDigitalTwinPropertyList:孪生体属性和孪生体关系的表的查询列表响应参数为:{}", JSONObject.toJSONString(response));
//        return response;
//    }

    @ApiOperation(value = "孪生体属性的查看接口",notes = "孪生体属性的查看接口")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "id",value = "主键id",dataType = "String",required = true,example = "19fc81dd171447dbb494f9f76acf1ba6")
    })
    @GetMapping(value = "/getTwinPropertyDetailsById")
    public APIResponse<DigitalTwinPropertyDetailsVo> getTwinPropertyDetailsById(String id){
        log.info("DigitalTwinPropertyController.getTwinPropertyDetailsById:孪生体属性的详情接口请求参数id为:{}", id);
        APIResponse<DigitalTwinPropertyDetailsVo> response=new APIResponse<>();
        response=digitalTwinPropertyService.getTwinPropertyDetailsById(id);
        log.info("DigitalTwinPropertyController.getTwinPropertyDetailsById:孪生体属性的详情接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "孪生体属性和孪生体关系的表的新增或者保存接口",notes = "孪生体属性和孪生体关系的表的新增或者保存接口")
    @PostMapping(value = "/saveOrUpdateDigitalTwinProperty")
    public APIResponse saveOrUpdateDigitalTwinProperty(@RequestBody DigitalTwinProperty2 digitalTwinProperty){
        log.info("DigitalTwinPropertyController.saveOrUpdateDigitalTwinProperty:孪生体属性和孪生体关系的表的新增或者保存接口请求参数为:{}", JSONObject.toJSONString(digitalTwinProperty));
        APIResponse<List<DigitalTwinProperty2>> response=new APIResponse<>();
        response=digitalTwinPropertyService.saveOrUpdateDigitalTwinProperty(digitalTwinProperty);
        log.info("DigitalTwinPropertyController.saveOrUpdateDigitalTwinProperty:孪生体属性和孪生体关系的表的新增或者保存接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "孪生体属性和孪生体关系的表的删除接口",notes = "孪生体属性和孪生体关系的表的删除接口")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "ids",value = "主键id,多个之间用逗号分隔",dataType = "String",required = true,example = "10,11")
    })
    @GetMapping(value = "/deleteDigitalTwinProperty")
    public APIResponse deleteDigitalTwinProperty(String ids){
        log.info("DigitalTwinPropertyController.deleteDigitalTwinProperty:孪生体属性和孪生体关系的表的删除接口请求参数为:{}", ids);
        APIResponse<List<DigitalTwinProperty2>> response=new APIResponse<>();
        response=digitalTwinPropertyService.deleteDigitalTwinProperty(ids);
        log.info("DigitalTwinPropertyController.deleteDigitalTwinProperty:孪生体属性和孪生体关系的表的删除接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

}
