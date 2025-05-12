package com.zb.kl.busi.aspectmodel.controller;


import com.alibaba.fastjson.JSON;
import com.zb.kl.common.PageInfo;
import com.zb.kl.busi.aspectmodel.entity.AspectModelSubscription;
import com.zb.kl.busi.aspectmodel.vo.AspectModelSubscriptionVo;
import com.zb.kl.busi.aspectmodel.service.IAspectModelSubscriptionService;
import com.zb.kl.common.APIResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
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
@Tag(name = "数字模型的事件订阅信息控制器",description = "数字模型的事件订阅信息控制器")
@RestController
@RequestMapping("/aspectModelSubscription")
public class AspectModelSubscriptionController {

    @Resource
    private IAspectModelSubscriptionService aspectModelSubscriptionService;

    @Operation(summary = "数字模型的事件订阅信息的分页查询列表",description = "数字模型的事件订阅信息的分页查询列表")
    @GetMapping(value = "/getAspectModelSubscriptionPageList")
    public APIResponse<PageInfo<AspectModelSubscription>> getAspectModelSubscriptionPageList(AspectModelSubscriptionVo aspectModelSubscription){
        log.info("AspectModelSubscriptionController.getAspectModelSubscriptionPageList:数字模型的事件订阅信息的分页查询列表请求参数为:{}", JSON.toJSONString(aspectModelSubscription));
        APIResponse<PageInfo<AspectModelSubscription>> response=new APIResponse<>();
        response=aspectModelSubscriptionService.getAspectModelSubscriptionPageList(aspectModelSubscription);
        log.info("AspectModelSubscriptionController.getAspectModelSubscriptionPageList:数字模型的事件订阅信息的分页查询列表响应参数为:{}", JSON.toJSONString(response));
        return response;
    }

    @Operation(summary = "数字模型的事件订阅信息的查询列表",description = "数字模型的事件订阅信息的查询列表")
    @GetMapping(value = "/getAspectModelSubscriptionList")
    public APIResponse<List<AspectModelSubscription>> getAspectModelSubscriptionList(AspectModelSubscription aspectModelSubscription){
        log.info("AspectModelSubscriptionController.getAspectModelSubscriptionList:数字模型的事件订阅信息的查询列表请求参数为:{}", JSON.toJSONString(aspectModelSubscription));
        APIResponse<List<AspectModelSubscription>> response=new APIResponse<>();
        response=aspectModelSubscriptionService.getAspectModelSubscriptionList(aspectModelSubscription);
        log.info("AspectModelSubscriptionController.getAspectModelSubscriptionList:数字模型的事件订阅信息的查询列表响应参数为:{}", JSON.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "根据id查询数字模型的事件订阅信息的详情",
            description = "根据id查询数字模型的事件订阅信息的详情",
            parameters = {
                    @Parameter(name = "id", description = "主键id", required = true, example = "11")
            }
    )
    @GetMapping(value = "/getAspectModelSubscriptionDetailById")
    public APIResponse<AspectModelSubscription> getAspectModelSubscriptionDetailById(String id){
        log.info("AspectModelSubscriptionController.getAspectModelSubscriptionDetailById:根据id查询数字模型的事件订阅信息的详情的请求参数id为:{}", id);
        APIResponse<AspectModelSubscription> response=new APIResponse<>();
        response=aspectModelSubscriptionService.getAspectModelSubscriptionDetailById(id);
        log.info("AspectModelSubscriptionController.getAspectModelSubscriptionDetailById:根据id查询数字模型的事件订阅信息的详情的响应参数为:{}", JSON.toJSONString(response));
        return response;
    }

    @Operation(summary = "数字模型的事件订阅信息的新增或者保存接口",description = "数字模型的事件订阅信息的新增或者保存接口")
    @PostMapping(value = "/saveOrUpdateAspectModelSubscription")
    public APIResponse saveOrUpdateAspectModelSubscription(@RequestBody AspectModelSubscription aspectModelSubscription){
        log.info("AspectModelSubscriptionController.saveOrUpdateAspectModelSubscription:数字模型的事件订阅信息的新增或者保存接口请求参数为:{}", JSON.toJSONString(aspectModelSubscription));
        APIResponse<List<AspectModelSubscription>> response=new APIResponse<>();
        response=aspectModelSubscriptionService.saveOrUpdateAspectModelSubscription(aspectModelSubscription);
        log.info("AspectModelSubscriptionController.saveOrUpdateAspectModelSubscription:数字模型的事件订阅信息的新增或者保存接口响应参数为:{}", JSON.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "数字模型的事件订阅信息的删除接口",
            description = "数字模型的事件订阅信息的删除接口",
            parameters = {
                    @Parameter(name = "ids", description = "主键id,多个之间用逗号分隔", required = true, example = "10,11")
            }
    )
    @GetMapping(value = "/deleteAspectModelSubscription")
    public APIResponse deleteAspectModelSubscription(String ids){
        log.info("AspectModelSubscriptionController.deleteAspectModelSubscription:数字模型的事件订阅信息的删除接口请求参数为:{}", ids);
        APIResponse<List<AspectModelSubscription>> response=new APIResponse<>();
        response=aspectModelSubscriptionService.deleteAspectModelSubscription(ids);
        log.info("AspectModelSubscriptionController.deleteAspectModelSubscription:数字模型的事件订阅信息的删除接口响应参数为:{}", JSON.toJSONString(response));
        return response;
    }


   

}
