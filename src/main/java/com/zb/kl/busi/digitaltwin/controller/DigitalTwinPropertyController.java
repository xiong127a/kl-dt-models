package com.zb.kl.busi.digitaltwin.controller;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.zb.kl.busi.digitaltwin.vo.DigitalTwinPropertyDetailsVo;
import com.zb.kl.common.PageInfo;
import com.zb.kl.busi.digitaltwin.entity.DigitalTwinProperty2;
import com.zb.kl.busi.digitaltwin.vo.DigitalTwinPropertyVo;
import com.zb.kl.busi.digitaltwin.service.IDigitalTwinPropertyService;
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
 * 孪生体属性和孪生体关系的表控制器
 * </p>
 *
 * @author hhw
 * @since 2024-01-25 17:34:35
 */
@Slf4j
@Tag(name = "孪生体属性控制器",description = "孪生体属性控制器")
@RestController
@RequestMapping("/digitalTwinProperty")
public class DigitalTwinPropertyController {

    @Resource
    private IDigitalTwinPropertyService digitalTwinPropertyService;

    @Operation(summary = "孪生体属性和孪生体关系的表的分页查询列表",description = "孪生体属性和孪生体关系的表的分页查询列表")
    @GetMapping(value = "/getDigitalTwinPropertyPageList")
    public APIResponse<PageInfo<DigitalTwinProperty2>> getDigitalTwinPropertyPageList(DigitalTwinPropertyVo digitalTwinProperty){
        log.info("DigitalTwinPropertyController.getDigitalTwinPropertyPageList:孪生体属性和孪生体关系的表的分页查询列表请求参数为:{}", JSON.toJSONString(digitalTwinProperty));
        APIResponse<PageInfo<DigitalTwinProperty2>> response=new APIResponse<>();
        response=digitalTwinPropertyService.getDigitalTwinPropertyPageList(digitalTwinProperty);
        log.info("DigitalTwinPropertyController.getDigitalTwinPropertyPageList:孪生体属性和孪生体关系的表的分页查询列表响应参数为:{}", JSON.toJSONString(response));
        return response;
    }

//    @ApiOperation(value = "孪生体属性的查询列表",notes = "孪生体属性的查询列表")
//    @GetMapping(value = "/getDigitalTwinPropertyList")
//    public APIResponse<List<DigitalTwinProperty2>> getDigitalTwinPropertyList(DigitalTwinProperty2 digitalTwinProperty){
//        log.info("DigitalTwinPropertyController.getDigitalTwinPropertyList:孪生体属性和孪生体关系的表的查询列表请求参数为:{}", JSON.toJSONString(digitalTwinProperty));
//        APIResponse<List<DigitalTwinProperty2>> response=new APIResponse<>();
//        response=digitalTwinPropertyService.getDigitalTwinPropertyList(digitalTwinProperty);
//        log.info("DigitalTwinPropertyController.getDigitalTwinPropertyList:孪生体属性和孪生体关系的表的查询列表响应参数为:{}", JSON.toJSONString(response));
//        return response;
//    }

    @Operation(
            summary = "孪生体属性的查看接口",
            description = "孪生体属性的查看接口",
            parameters = {
                    @Parameter(name = "id", description = "主键id", required = true, example = "19fc81dd171447dbb494f9f76acf1ba6")
            }
    )
    @GetMapping(value = "/getTwinPropertyDetailsById")
    public APIResponse<DigitalTwinPropertyDetailsVo> getTwinPropertyDetailsById(String id){
        log.info("DigitalTwinPropertyController.getTwinPropertyDetailsById:孪生体属性的详情接口请求参数id为:{}", id);
        APIResponse<DigitalTwinPropertyDetailsVo> response=new APIResponse<>();
        response=digitalTwinPropertyService.getTwinPropertyDetailsById(id);
        log.info("DigitalTwinPropertyController.getTwinPropertyDetailsById:孪生体属性的详情接口响应参数为:{}", JSON.toJSONString(response));
        return response;
    }

    @Operation(summary = "孪生体属性和孪生体关系的表的新增或者保存接口",description = "孪生体属性和孪生体关系的表的新增或者保存接口")
    @PostMapping(value = "/saveOrUpdateDigitalTwinProperty")
    public APIResponse saveOrUpdateDigitalTwinProperty(@RequestBody DigitalTwinProperty2 digitalTwinProperty){
        log.info("DigitalTwinPropertyController.saveOrUpdateDigitalTwinProperty:孪生体属性和孪生体关系的表的新增或者保存接口请求参数为:{}", JSON.toJSONString(digitalTwinProperty));
        APIResponse<List<DigitalTwinProperty2>> response=new APIResponse<>();
        response=digitalTwinPropertyService.saveOrUpdateDigitalTwinProperty(digitalTwinProperty);
        log.info("DigitalTwinPropertyController.saveOrUpdateDigitalTwinProperty:孪生体属性和孪生体关系的表的新增或者保存接口响应参数为:{}", JSON.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "孪生体属性和孪生体关系的表的删除接口",
            description = "孪生体属性和孪生体关系的表的删除接口",
            parameters = {
                    @Parameter(name = "ids", description = "主键id,多个之间用逗号分隔", required = true, example = "10,11")
            }
    )
    @GetMapping(value = "/deleteDigitalTwinProperty")
    public APIResponse deleteDigitalTwinProperty(String ids){
        log.info("DigitalTwinPropertyController.deleteDigitalTwinProperty:孪生体属性和孪生体关系的表的删除接口请求参数为:{}", ids);
        APIResponse<List<DigitalTwinProperty2>> response=new APIResponse<>();
        response=digitalTwinPropertyService.deleteDigitalTwinProperty(ids);
        log.info("DigitalTwinPropertyController.deleteDigitalTwinProperty:孪生体属性和孪生体关系的表的删除接口响应参数为:{}", JSON.toJSONString(response));
        return response;
    }

}
