package com.zb.kl.busi.aspectmodel.controller;


import com.alibaba.fastjson.JSONObject;
import com.zb.kl.busi.aspectmodel.request.AspectModelInformationRequest;
import com.zb.kl.busi.aspectmodel.service.IAspectModelInformationService;
import com.zb.kl.busi.aspectmodel.entity.AspectModelInformation;
import com.zb.kl.busi.aspectmodel.vo.AspectModelInformationVo;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;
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
 * 自定义模型列表控制器
 * </p>
 *
 * @author hhw
 * @since 2024-01-17 17:16:28
 */
@Slf4j
@Api(value = "自定义模型列表控制器",tags = "自定义模型列表控制器")
@RestController
@RequestMapping("/aspectModelInformation")
public class AspectModelInformationController {

    @Resource
    private IAspectModelInformationService aspectModelInformationService;


    @ApiOperation(value = "根据id查询自定义模型的详情",notes = "根据id查询自定义模型的详情")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "id",value = "主键id",dataType = "String",required = true,example = "1e5f443fd27e46bc93569155613ffc60")
    })
    @GetMapping(value = "/getModelAndPropertyDetailById")
    public APIResponse<AspectModelInformationRequest> getModelAndPropertyDetailById(@RequestParam("id") String id){
        log.info("AspectModelInformationController.getModelAndPropertyDetailById:根据id查询自定义模型的详情的请求参数为:{}", id);
        APIResponse<AspectModelInformationRequest> response=new APIResponse<>();
        response=aspectModelInformationService.getModelAndPropertyDetailById(id);
        log.info("AspectModelInformationController.getModelAndPropertyDetailById:根据id查询自定义模型的详情的响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "自定义模型列表的分页查询列表",notes = "自定义模型列表的分页查询列表")
    @GetMapping(value = "/getAspectModelInformationPageList")
    public APIResponse<PageInfo<AspectModelInformation>> getAspectModelInformationPageList(AspectModelInformationVo aspectModelInformation){
        log.info("AspectModelInformationController.getAspectModelInformationPageList:自定义模型列表的分页查询列表请求参数为:{}", JSONObject.toJSONString(aspectModelInformation));
        APIResponse<PageInfo<AspectModelInformation>> response=new APIResponse<>();
        response=aspectModelInformationService.getAspectModelInformationPageList(aspectModelInformation);
        log.info("AspectModelInformationController.getAspectModelInformationPageList:自定义模型列表的分页查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "自定义模型列表的新增或者保存接口",notes = "自定义模型列表的新增或者保存接口")
    @PostMapping(value = "/saveOrUpdateAspectModelInformation")
    public APIResponse saveOrUpdateAspectModelInformation(@RequestBody AspectModelInformationRequest aspectModelInformation){
        log.info("AspectModelInformationController.saveOrUpdateAspectModelInformation:自定义模型列表的新增或者保存接口请求参数为:{}", JSONObject.toJSONString(aspectModelInformation));
        APIResponse<List<AspectModelInformation>> response=new APIResponse<>();
        response=aspectModelInformationService.saveOrUpdateAspectModelInformation(aspectModelInformation);
        log.info("AspectModelInformationController.saveOrUpdateAspectModelInformation:自定义模型列表的新增或者保存接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "自定义模型列表的删除接口",notes = "自定义模型列表的删除接口")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "ids",value = "主键id,多个之间用逗号分隔",dataType = "String",required = true,example = "1e5f443fd27e46bc93569155613ffc60")
    })
    @GetMapping(value = "/deleteAspectModelInformation")
    public APIResponse deleteAspectModelInformation(String ids){
        log.info("AspectModelInformationController.deleteAspectModelInformation:自定义模型列表的删除接口请求参数为:{}", ids);
        APIResponse<List<AspectModelInformation>> response=new APIResponse<>();
        response=aspectModelInformationService.deleteAspectModelInformation(ids);
        log.info("AspectModelInformationController.deleteAspectModelInformation:自定义模型列表的删除接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }




}
