package com.zb.kl.busi.aspectmodel.controller;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.zb.kl.common.PageInfo;
import com.zb.kl.busi.aspectmodel.entity.AspectModelSubscription;
import com.zb.kl.busi.aspectmodel.vo.AspectModelSubscriptionVo;
import com.zb.kl.busi.aspectmodel.service.IAspectModelSubscriptionService;
import com.zb.kl.common.APIResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.util.List;

/**
 * <p>
 * 数字模型的事件订阅信息控制器
 * </p>
 *
 * @author hhw
 * @since 2024-04-22 14:14:11
 */
@Slf4j
@ApiIgnore
@Api(value = "数字模型的事件订阅信息控制器",tags = "数字模型的事件订阅信息控制器")
@RestController
@RequestMapping("/aspectModelSubscription")
public class AspectModelSubscriptionController {

    @Resource
    private IAspectModelSubscriptionService aspectModelSubscriptionService;

    @ApiOperation(value = "数字模型的事件订阅信息的分页查询列表",notes = "数字模型的事件订阅信息的分页查询列表")
    @GetMapping(value = "/getAspectModelSubscriptionPageList")
    public APIResponse<PageInfo<AspectModelSubscription>> getAspectModelSubscriptionPageList(AspectModelSubscriptionVo aspectModelSubscription){
        log.info("AspectModelSubscriptionController.getAspectModelSubscriptionPageList:数字模型的事件订阅信息的分页查询列表请求参数为:{}", JSON.toJSONString(aspectModelSubscription));
        APIResponse<PageInfo<AspectModelSubscription>> response=new APIResponse<>();
        response=aspectModelSubscriptionService.getAspectModelSubscriptionPageList(aspectModelSubscription);
        log.info("AspectModelSubscriptionController.getAspectModelSubscriptionPageList:数字模型的事件订阅信息的分页查询列表响应参数为:{}", JSON.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "数字模型的事件订阅信息的查询列表",notes = "数字模型的事件订阅信息的查询列表")
    @GetMapping(value = "/getAspectModelSubscriptionList")
    public APIResponse<List<AspectModelSubscription>> getAspectModelSubscriptionList(AspectModelSubscription aspectModelSubscription){
        log.info("AspectModelSubscriptionController.getAspectModelSubscriptionList:数字模型的事件订阅信息的查询列表请求参数为:{}", JSON.toJSONString(aspectModelSubscription));
        APIResponse<List<AspectModelSubscription>> response=new APIResponse<>();
        response=aspectModelSubscriptionService.getAspectModelSubscriptionList(aspectModelSubscription);
        log.info("AspectModelSubscriptionController.getAspectModelSubscriptionList:数字模型的事件订阅信息的查询列表响应参数为:{}", JSON.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "根据id查询数字模型的事件订阅信息的详情",notes = "根据id查询数字模型的事件订阅信息的详情")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "id",value = "主键id",dataType = "String",required = true,example = "11")
    })
    @GetMapping(value = "/getAspectModelSubscriptionDetailById")
    public APIResponse<AspectModelSubscription> getAspectModelSubscriptionDetailById(String id){
        log.info("AspectModelSubscriptionController.getAspectModelSubscriptionDetailById:根据id查询数字模型的事件订阅信息的详情的请求参数id为:{}", id);
        APIResponse<AspectModelSubscription> response=new APIResponse<>();
        response=aspectModelSubscriptionService.getAspectModelSubscriptionDetailById(id);
        log.info("AspectModelSubscriptionController.getAspectModelSubscriptionDetailById:根据id查询数字模型的事件订阅信息的详情的响应参数为:{}", JSON.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "数字模型的事件订阅信息的新增或者保存接口",notes = "数字模型的事件订阅信息的新增或者保存接口")
    @PostMapping(value = "/saveOrUpdateAspectModelSubscription")
    public APIResponse saveOrUpdateAspectModelSubscription(@RequestBody AspectModelSubscription aspectModelSubscription){
        log.info("AspectModelSubscriptionController.saveOrUpdateAspectModelSubscription:数字模型的事件订阅信息的新增或者保存接口请求参数为:{}", JSON.toJSONString(aspectModelSubscription));
        APIResponse<List<AspectModelSubscription>> response=new APIResponse<>();
        response=aspectModelSubscriptionService.saveOrUpdateAspectModelSubscription(aspectModelSubscription);
        log.info("AspectModelSubscriptionController.saveOrUpdateAspectModelSubscription:数字模型的事件订阅信息的新增或者保存接口响应参数为:{}", JSON.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "数字模型的事件订阅信息的删除接口",notes = "数字模型的事件订阅信息的删除接口")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "ids",value = "主键id,多个之间用逗号分隔",dataType = "String",required = true,example = "10,11")
    })
    @GetMapping(value = "/deleteAspectModelSubscription")
    public APIResponse deleteAspectModelSubscription(String ids){
        log.info("AspectModelSubscriptionController.deleteAspectModelSubscription:数字模型的事件订阅信息的删除接口请求参数为:{}", ids);
        APIResponse<List<AspectModelSubscription>> response=new APIResponse<>();
        response=aspectModelSubscriptionService.deleteAspectModelSubscription(ids);
        log.info("AspectModelSubscriptionController.deleteAspectModelSubscription:数字模型的事件订阅信息的删除接口响应参数为:{}", JSON.toJSONString(response));
        return response;
    }


   

}
