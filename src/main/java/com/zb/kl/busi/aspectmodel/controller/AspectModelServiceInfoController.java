package com.zb.kl.busi.aspectmodel.controller;


import com.alibaba.fastjson.JSON;
import com.zb.kl.common.PageInfo;
import com.zb.kl.busi.aspectmodel.entity.AspectModelServiceParam;
import com.zb.kl.busi.aspectmodel.vo.AspectModelServiceParamVo;
import com.zb.kl.busi.aspectmodel.service.IAspectModelServiceParamService;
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
 * 数字模型的服务实现表控制器
 * </p>
 *
 * @author hhw
 * @since 2024-04-18 10:37:13
 */
@Slf4j
@Tag(name = "数字模型的服务实现表控制器",description = "数字模型的服务实现表控制器")
@RestController
@RequestMapping("/aspectModelServiceInfo")
public class AspectModelServiceInfoController {

    @Resource
    private IAspectModelServiceParamService aspectModelServiceInfoService;

    @Operation(summary = "数字模型的服务实现表的分页查询列表",description = "数字模型的服务实现表的分页查询列表")
    @GetMapping(value = "/getAspectModelServiceInfoPageList")
    public APIResponse<PageInfo<AspectModelServiceParam>> getAspectModelServiceInfoPageList(AspectModelServiceParamVo aspectModelServiceInfo){
        log.info("AspectModelServiceInfoController.getAspectModelServiceInfoPageList:数字模型的服务实现表的分页查询列表请求参数为:{}", JSON.toJSONString(aspectModelServiceInfo));
        APIResponse<PageInfo<AspectModelServiceParam>> response=new APIResponse<>();
        response=aspectModelServiceInfoService.getAspectModelServiceInfoPageList(aspectModelServiceInfo);
        log.info("AspectModelServiceInfoController.getAspectModelServiceInfoPageList:数字模型的服务实现表的分页查询列表响应参数为:{}", JSON.toJSONString(response));
        return response;
    }

    @Operation(summary = "数字模型的服务实现表的查询列表",description = "数字模型的服务实现表的查询列表")
    @GetMapping(value = "/getAspectModelServiceInfoList")
    public APIResponse<List<AspectModelServiceParam>> getAspectModelServiceInfoList(AspectModelServiceParam aspectModelServiceParam){
        log.info("AspectModelServiceInfoController.getAspectModelServiceInfoList:数字模型的服务实现表的查询列表请求参数为:{}", JSON.toJSONString(aspectModelServiceParam));
        APIResponse<List<AspectModelServiceParam>> response=new APIResponse<>();
        response=aspectModelServiceInfoService.getAspectModelServiceInfoList(aspectModelServiceParam);
        log.info("AspectModelServiceInfoController.getAspectModelServiceInfoList:数字模型的服务实现表的查询列表响应参数为:{}", JSON.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "根据id查询数字模型的服务实现表的详情",
            description = "根据id查询数字模型的服务实现表的详情",
            parameters = {
                    @Parameter(name = "id", description = "主键id", required = true, example = "11")
            }
    )
    @GetMapping(value = "/getAspectModelServiceInfoDetailById")
    public APIResponse<AspectModelServiceParam> getAspectModelServiceInfoDetailById(String id){
        log.info("AspectModelServiceInfoController.getAspectModelServiceInfoDetailById:根据id查询数字模型的服务实现表的详情的请求参数id为:{}", id);
        APIResponse<AspectModelServiceParam> response=new APIResponse<>();
        response=aspectModelServiceInfoService.getAspectModelServiceInfoDetailById(id);
        log.info("AspectModelServiceInfoController.getAspectModelServiceInfoDetailById:根据id查询数字模型的服务实现表的详情的响应参数为:{}", JSON.toJSONString(response));
        return response;
    }

    @Operation(summary = "数字模型的服务实现表的新增或者保存接口",description = "数字模型的服务实现表的新增或者保存接口")
    @PostMapping(value = "/saveOrUpdateAspectModelServiceInfo")
    public APIResponse saveOrUpdateAspectModelServiceInfo(@RequestBody AspectModelServiceParam aspectModelServiceParam){
        log.info("AspectModelServiceInfoController.saveOrUpdateAspectModelServiceInfo:数字模型的服务实现表的新增或者保存接口请求参数为:{}", JSON.toJSONString(aspectModelServiceParam));
        APIResponse<List<AspectModelServiceParam>> response=new APIResponse<>();
        response=aspectModelServiceInfoService.saveOrUpdateAspectModelServiceInfo(aspectModelServiceParam);
        log.info("AspectModelServiceInfoController.saveOrUpdateAspectModelServiceInfo:数字模型的服务实现表的新增或者保存接口响应参数为:{}", JSON.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "数字模型的服务实现表的删除接口",
            description = "数字模型的服务实现表的删除接口",
            parameters = {
                    @Parameter(name = "ids", description = "主键id,多个之间用逗号分隔", required = true, example = "10,11")
            }
    )
    @GetMapping(value = "/deleteAspectModelServiceInfo")
    public APIResponse deleteAspectModelServiceInfo(String ids){
        log.info("AspectModelServiceInfoController.deleteAspectModelServiceInfo:数字模型的服务实现表的删除接口请求参数为:{}", ids);
        APIResponse<List<AspectModelServiceParam>> response=new APIResponse<>();
        response=aspectModelServiceInfoService.deleteAspectModelServiceInfo(ids);
        log.info("AspectModelServiceInfoController.deleteAspectModelServiceInfo:数字模型的服务实现表的删除接口响应参数为:{}", JSON.toJSONString(response));
        return response;
    }


   

}
