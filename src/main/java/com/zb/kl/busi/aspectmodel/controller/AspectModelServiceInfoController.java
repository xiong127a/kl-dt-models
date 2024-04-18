package com.zb.kl.busi.aspectmodel.controller;


import com.alibaba.fastjson.JSONObject;
import com.zb.kl.common.PageInfo;
import com.zb.kl.busi.aspectmodel.entity.AspectModelServiceInfoEntity;
import com.zb.kl.busi.aspectmodel.vo.AspectModelServiceInfoVo;
import com.zb.kl.busi.aspectmodel.service.IAspectModelServiceInfoService;
import com.zb.kl.common.APIResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * <p>
 * 自定义模型的服务实现表控制器
 * </p>
 *
 * @author hhw
 * @since 2024-04-18 10:37:13
 */
@Slf4j
@Api(value = "自定义模型的服务实现表控制器",tags = "自定义模型的服务实现表控制器")
@RestController
@RequestMapping("/aspectModelServiceInfo")
public class AspectModelServiceInfoController {

    @Resource
    private IAspectModelServiceInfoService aspectModelServiceInfoService;

    @ApiOperation(value = "自定义模型的服务实现表的分页查询列表",notes = "自定义模型的服务实现表的分页查询列表")
    @GetMapping(value = "/getAspectModelServiceInfoPageList")
    public APIResponse<PageInfo<AspectModelServiceInfoEntity>> getAspectModelServiceInfoPageList(AspectModelServiceInfoVo aspectModelServiceInfo){
        log.info("AspectModelServiceInfoController.getAspectModelServiceInfoPageList:自定义模型的服务实现表的分页查询列表请求参数为:{}", JSONObject.toJSONString(aspectModelServiceInfo));
        APIResponse<PageInfo<AspectModelServiceInfoEntity>> response=new APIResponse<>();
        response=aspectModelServiceInfoService.getAspectModelServiceInfoPageList(aspectModelServiceInfo);
        log.info("AspectModelServiceInfoController.getAspectModelServiceInfoPageList:自定义模型的服务实现表的分页查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "自定义模型的服务实现表的查询列表",notes = "自定义模型的服务实现表的查询列表")
    @GetMapping(value = "/getAspectModelServiceInfoList")
    public APIResponse<List<AspectModelServiceInfoEntity>> getAspectModelServiceInfoList(AspectModelServiceInfoEntity aspectModelServiceInfo){
        log.info("AspectModelServiceInfoController.getAspectModelServiceInfoList:自定义模型的服务实现表的查询列表请求参数为:{}", JSONObject.toJSONString(aspectModelServiceInfo));
        APIResponse<List<AspectModelServiceInfoEntity>> response=new APIResponse<>();
        response=aspectModelServiceInfoService.getAspectModelServiceInfoList(aspectModelServiceInfo);
        log.info("AspectModelServiceInfoController.getAspectModelServiceInfoList:自定义模型的服务实现表的查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "根据id查询自定义模型的服务实现表的详情",notes = "根据id查询自定义模型的服务实现表的详情")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "id",value = "主键id",dataType = "String",required = true,example = "11")
    })
    @GetMapping(value = "/getAspectModelServiceInfoDetailById")
    public APIResponse<AspectModelServiceInfoEntity> getAspectModelServiceInfoDetailById(String id){
        log.info("AspectModelServiceInfoController.getAspectModelServiceInfoDetailById:根据id查询自定义模型的服务实现表的详情的请求参数id为:{}", id);
        APIResponse<AspectModelServiceInfoEntity> response=new APIResponse<>();
        response=aspectModelServiceInfoService.getAspectModelServiceInfoDetailById(id);
        log.info("AspectModelServiceInfoController.getAspectModelServiceInfoDetailById:根据id查询自定义模型的服务实现表的详情的响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "自定义模型的服务实现表的新增或者保存接口",notes = "自定义模型的服务实现表的新增或者保存接口")
    @PostMapping(value = "/saveOrUpdateAspectModelServiceInfo")
    public APIResponse saveOrUpdateAspectModelServiceInfo(@RequestBody AspectModelServiceInfoEntity aspectModelServiceInfo){
        log.info("AspectModelServiceInfoController.saveOrUpdateAspectModelServiceInfo:自定义模型的服务实现表的新增或者保存接口请求参数为:{}", JSONObject.toJSONString(aspectModelServiceInfo));
        APIResponse<List<AspectModelServiceInfoEntity>> response=new APIResponse<>();
        response=aspectModelServiceInfoService.saveOrUpdateAspectModelServiceInfo(aspectModelServiceInfo);
        log.info("AspectModelServiceInfoController.saveOrUpdateAspectModelServiceInfo:自定义模型的服务实现表的新增或者保存接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "自定义模型的服务实现表的删除接口",notes = "自定义模型的服务实现表的删除接口")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "ids",value = "主键id,多个之间用逗号分隔",dataType = "String",required = true,example = "10,11")
    })
    @GetMapping(value = "/deleteAspectModelServiceInfo")
    public APIResponse deleteAspectModelServiceInfo(String ids){
        log.info("AspectModelServiceInfoController.deleteAspectModelServiceInfo:自定义模型的服务实现表的删除接口请求参数为:{}", ids);
        APIResponse<List<AspectModelServiceInfoEntity>> response=new APIResponse<>();
        response=aspectModelServiceInfoService.deleteAspectModelServiceInfo(ids);
        log.info("AspectModelServiceInfoController.deleteAspectModelServiceInfo:自定义模型的服务实现表的删除接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }


   

}
