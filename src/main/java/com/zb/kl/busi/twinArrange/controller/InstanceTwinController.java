package com.zb.kl.busi.twinArrange.controller;

import com.alibaba.fastjson.JSONObject;
import com.zb.kl.busi.twinArrange.service.IInstanceTwinService;
import com.zb.kl.busi.twinArrange.vo.InstanceTwinVo;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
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
public class InstanceTwinController {

    @Autowired
    private IInstanceTwinService instanceTwinService;

    @ApiOperation(value = "查询列表",notes = "查询列表")
    @GetMapping(value = "/findPage")
    public APIResponse<PageInfo<InstanceTwinVo>> findPage(@RequestParam(defaultValue = "1") Integer pageNo,
                                                        @RequestParam(defaultValue = "10") Integer pageSize,
                                                        @RequestParam(required = false) String name,
                                                        @RequestParam() String twinId){
        log.info("InstanceTwinController.findPage:查询孪生体实体列表请求参数:pageNo:{}, pageSize:{}, twinId:{}, name:{}",  pageNo, pageSize, twinId, name);
        APIResponse<PageInfo<InstanceTwinVo>> response = APIResponse.success(instanceTwinService.findPage(pageNo, pageSize, twinId, name));
        log.info("InstanceTwinController.findPage:查询孪生体实体列表响应参数:{}", JSONObject.toJSONString(response));
        return response;
    }

}
