package com.zb.kl.busi.twinArrange.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.zb.kl.common.APIResponse;
import com.zb.kl.kldtmetadata.types.DataType;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * <p>
 * 数据类型控制器
 * </p>
 *
 * @author gxc
 * @since 2024-01-18 14:44:19
 */
@Slf4j
@Api(value = "数据类型控制器", tags = "数据类型控制器")
@RestController
@RequestMapping("/dataType")
public class DataTypeController {

    @ApiOperation(value = "数据类型列表查询", notes = "数据类型列表查询")
    @GetMapping(value = "/dataTypeList")
    public APIResponse<Map<String, String>> dataTypeList(String name) {

        Pattern pattern = StringUtils.isEmpty(name) ? null : Pattern.compile(name.toLowerCase());
        Map<String, String> dataTypeMap = Arrays.stream(DataType.values())
                .filter(type -> {
                    if(Objects.isNull(pattern)){
                        return true;
                    }
                    return pattern.matcher(type.name().toLowerCase()).find();
                })
                .collect(Collectors.toMap(DataType::name, DataType::name));
        log.info("DataTypeController.dataTypeList:数据类型列表查询响应参数为:{}", JSON.toJSONString(dataTypeMap));
        return APIResponse.success(dataTypeMap);
    }
}
