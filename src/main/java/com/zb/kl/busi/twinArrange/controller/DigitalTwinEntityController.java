package com.zb.kl.busi.twinArrange.controller;

import com.alibaba.fastjson.JSONObject;
import com.zb.kl.busi.twinArrange.service.IDigitalTwinEntityService;
import com.zb.kl.busi.twinArrange.vo.InstanceTwinQueryVo;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntity;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * <p>
 * 孪生体实体-控制器
 * </p>
 *
 * @author guoxinchao
 * @since 2024-01-26 16:57:49
 */
@Slf4j
@Api(value = "孪生体实体",tags = "孪生体实体")
@RestController
@RequestMapping("/instanceTwin")
public class DigitalTwinEntityController {

    @Autowired
    private IDigitalTwinEntityService digitalTwinEntityService;

    @ApiOperation(value = "查询列表",notes = "查询列表")
    @GetMapping(value = "/findPage")
    public APIResponse<PageInfo<DigitalTwinEntity>> findPage(InstanceTwinQueryVo instanceTwinQueryVo){
        log.info("InstanceTwinController.findPage:查询孪生体实体列表请求参数:instanceTwinQueryVo:{}",  JSONObject.toJSONString(instanceTwinQueryVo));
        APIResponse<PageInfo<DigitalTwinEntity>> response = APIResponse.success(digitalTwinEntityService.findPage(instanceTwinQueryVo));
        log.info("InstanceTwinController.findPage:查询孪生体实体列表响应参数:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "根据实体id删除实体",notes = "根据实体id删除实体")
    @GetMapping(value = "/deleteById")
    public APIResponse<Boolean> deleteById(String id){
        //todo redis cache need remove
        log.info("InstanceTwinController.deleteById:根据实体id删除实体请求参数:id:{}",  id);
        APIResponse<Boolean> response = APIResponse.success(digitalTwinEntityService.removeById(id));
        log.info("InstanceTwinController.findPage:查询孪生体实体列表响应参数:{}", JSONObject.toJSONString(response));
        return response;
    }

}
