package com.zb.kl.busi.model.controller;

import com.alibaba.fastjson.JSONObject;
import com.zb.kl.busi.model.entity.ModelService;
import com.zb.kl.busi.model.service.IModelServiceBakService;
import com.zb.kl.common.APIResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * <p>
 * 服务（孪生体、数字模型等） 前端控制器
 * </p>
 *
 * @author qianyue
 * @since 2025-08-20
 */
@Slf4j
@Tag(name = "[MODEL] 服务（数据同步）",description = "[MODEL] 服务（实现独立后数据同步）")
@RestController
@RequestMapping("/modelServiceBak")
public class ModelServiceBakController {

    @Resource
    private IModelServiceBakService serviceBakService;

    @Operation(summary = "数据同步",description = "服务实现独立后数据同步方法")
    @GetMapping(value = "/sync")
    public APIResponse<Object> sync(){
        return serviceBakService.sync();
    }
}
