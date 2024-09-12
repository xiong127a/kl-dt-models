package com.zb.kl.busi.aspectmodel.controller;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.zb.kl.common.PageInfo;
import com.zb.kl.busi.aspectmodel.entity.AspectModelType;
import com.zb.kl.busi.aspectmodel.vo.AspectModelTypeVo;
import com.zb.kl.busi.aspectmodel.service.IAspectModelTypeService;
import com.zb.kl.common.APIResponse;
import io.swagger.annotations.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * <p>
 * 自定义模型的树形菜单控制器
 * </p>
 *
 * @author hhw
 * @since 2024-01-17 14:34:00
 */
@Slf4j
@Api(value = "自定义模型分类的树形菜单控制器",tags = "自定义模型分类的树形菜单控制器")
@RestController
@RequestMapping("/aspectModelType")
public class AspectModelTypeController {

    @Resource
    private IAspectModelTypeService aspectModelTypeService;


    @ApiOperation(value = "自定义模型的树形菜单的分页查询列表",notes = "自定义模型的树形菜单的分页查询列表")
    @GetMapping(value = "/getAspectModelTypePageList")
    public APIResponse<PageInfo<AspectModelType>> getAspectModelTypePageList(AspectModelTypeVo aspectModelType){
        log.info("AspectModelTypeController.getAspectModelTypePageList:自定义模型的树形菜单的分页查询列表请求参数为:{}", JSON.toJSONString(aspectModelType));
        APIResponse<PageInfo<AspectModelType>> response=new APIResponse<>();
        response=aspectModelTypeService.getAspectModelTypePageList(aspectModelType);
        log.info("AspectModelTypeController.getAspectModelTypePageList:自定义模型的树形菜单的分页查询列表响应参数为:{}", JSON.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "自定义模型的树形菜单的查询列表",notes = "自定义模型的树形菜单的查询列表")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(paramType = "query",name = "name", value = "菜单名称", required = false, dataType = "String"),
            @ApiImplicitParam(paramType = "query",name = "aspectModelType", value = "数字模型类型", required = true, dataType = "String")
    })
    @GetMapping(value = "/getAspectModelTypeList")
    public APIResponse<List<AspectModelType>> getAspectModelTypeList(String name, String aspectModelType){
        log.info("AspectModelTypeController.getAspectModelTypeList:自定义模型的树形菜单的查询列表请求参数为:{}", name);
        APIResponse<List<AspectModelType>> response=new APIResponse<>();
        response=aspectModelTypeService.getAspectModelTypeList(name, aspectModelType);
        log.info("AspectModelTypeController.getAspectModelTypeList:自定义模型的树形菜单的查询列表响应参数为:{}", JSON.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "自定义模型分类的查看接口",notes = "自定义模型分类的查看接口")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(paramType = "query",name = "id", value = "主键id", required = true, dataType = "String",example = "a6ab22f7edd44c0d9acbe3e9e5374240")
    })
    @GetMapping(value = "/getAspectModelTypeDetailsById")
    public APIResponse<AspectModelType> getAspectModelTypeDetailsById(String id){
        log.info("AspectModelTypeController.getAspectModelTypeDetailsById:自定义模型分类的查看接口的请求参数id为:{}", id);
        APIResponse<AspectModelType> response=new APIResponse<>();
        response=aspectModelTypeService.getAspectModelTypeDetailsById(id);
        log.info("AspectModelTypeController.getAspectModelTypeDetailsById:自定义模型分类的查看接口的响应参数为:{}", JSON.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "自定义模型的树形菜单的新增或者保存接口",notes = "自定义模型的树形菜单的新增或者保存接口")
    @PostMapping(value = "/saveOrUpdateAspectModelType")
    public APIResponse saveOrUpdateAspectModelType(@RequestBody AspectModelType aspectModelType){
        log.info("AspectModelTypeController.saveOrUpdateAspectModelType:自定义模型的树形菜单的新增或者保存接口请求参数为:{}", JSON.toJSONString(aspectModelType));
        APIResponse<List<AspectModelType>> response=new APIResponse<>();
        response=aspectModelTypeService.saveOrUpdateAspectModelType(aspectModelType);
        log.info("AspectModelTypeController.saveOrUpdateAspectModelType:自定义模型的树形菜单的新增或者保存接口响应参数为:{}", JSON.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "自定义模型的树形菜单的删除接口",notes = "自定义模型的树形菜单的删除接口")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "ids",value = "主键id,多个之间用逗号分隔",dataType = "String",required = true,example = "10,11")
    })
    @GetMapping(value = "/deleteAspectModelType")
    public APIResponse deleteAspectModelType(@RequestParam("ids") String ids){
        log.info("AspectModelTypeController.deleteAspectModelType:自定义模型的树形菜单的删除接口请求参数为:{}", ids);
        APIResponse<List<AspectModelType>> response=new APIResponse<>();
        response=aspectModelTypeService.deleteAspectModelType(ids);
        log.info("AspectModelTypeController.deleteAspectModelType:自定义模型的树形菜单的删除接口响应参数为:{}", JSON.toJSONString(response));
        return response;
    }
}
