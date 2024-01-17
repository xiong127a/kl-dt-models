package com.zb.kl.busi.aspectmodel.controller;


import com.alibaba.fastjson.JSONObject;
import com.zb.kl.common.PageInfo;
import com.zb.kl.busi.aspectmodel.entity.AspectModelProperty;
import com.zb.kl.busi.aspectmodel.vo.AspectModelPropertyVo;
import com.zb.kl.busi.aspectmodel.service.IAspectModelPropertyService;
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
 * 自定义模型中的属性定义表控制器
 * </p>
 *
 * @author hhw
 * @since 2024-01-17 17:40:45
 */
@Slf4j
@Api(value = "自定义模型中的属性定义表控制器",tags = "自定义模型中的属性定义表控制器")
@RestController
@RequestMapping("/aspectModelProperty")
public class AspectModelPropertyController {

    @Resource
    private IAspectModelPropertyService aspectModelPropertyService;

    @ApiOperation(value = "自定义模型中的属性定义表的分页查询列表",notes = "自定义模型中的属性定义表的分页查询列表")
    @GetMapping(value = "/getAspectModelPropertyPageList")
    public APIResponse<PageInfo<AspectModelProperty>> getAspectModelPropertyPageList(AspectModelPropertyVo aspectModelProperty){
        log.info("AspectModelPropertyController.getAspectModelPropertyPageList:自定义模型中的属性定义表的分页查询列表请求参数为:{}", JSONObject.toJSONString(aspectModelProperty));
        APIResponse<PageInfo<AspectModelProperty>> response=new APIResponse<>();
        response=aspectModelPropertyService.getAspectModelPropertyPageList(aspectModelProperty);
        log.info("AspectModelPropertyController.getAspectModelPropertyPageList:自定义模型中的属性定义表的分页查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "自定义模型中的属性定义表的查询列表",notes = "自定义模型中的属性定义表的查询列表")
    @GetMapping(value = "/getAspectModelPropertyList")
    public APIResponse<List<AspectModelProperty>> getAspectModelPropertyList(AspectModelProperty aspectModelProperty){
        log.info("AspectModelPropertyController.getAspectModelPropertyList:自定义模型中的属性定义表的查询列表请求参数为:{}", JSONObject.toJSONString(aspectModelProperty));
        APIResponse<List<AspectModelProperty>> response=new APIResponse<>();
        response=aspectModelPropertyService.getAspectModelPropertyList(aspectModelProperty);
        log.info("AspectModelPropertyController.getAspectModelPropertyList:自定义模型中的属性定义表的查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "自定义模型中的属性定义表的新增或者保存接口",notes = "自定义模型中的属性定义表的新增或者保存接口")
    @PostMapping(value = "/saveOrUpdateAspectModelProperty")
    public APIResponse saveOrUpdateAspectModelProperty(@RequestBody AspectModelProperty aspectModelProperty){
        log.info("AspectModelPropertyController.saveOrUpdateAspectModelProperty:自定义模型中的属性定义表的新增或者保存接口请求参数为:{}", JSONObject.toJSONString(aspectModelProperty));
        APIResponse<List<AspectModelProperty>> response=new APIResponse<>();
        response=aspectModelPropertyService.saveOrUpdateAspectModelProperty(aspectModelProperty);
        log.info("AspectModelPropertyController.saveOrUpdateAspectModelProperty:自定义模型中的属性定义表的新增或者保存接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "自定义模型中的属性定义表的删除接口",notes = "自定义模型中的属性定义表的删除接口")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "ids",value = "主键id,多个之间用逗号分隔",dataType = "String",required = true,example = "10,11")
    })
    @GetMapping(value = "/deleteAspectModelProperty")
    public APIResponse deleteAspectModelProperty(String ids){
        log.info("AspectModelPropertyController.deleteAspectModelProperty:自定义模型中的属性定义表的删除接口请求参数为:{}", ids);
        APIResponse<List<AspectModelProperty>> response=new APIResponse<>();
        response=aspectModelPropertyService.deleteAspectModelProperty(ids);
        log.info("AspectModelPropertyController.deleteAspectModelProperty:自定义模型中的属性定义表的删除接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }


   

}
