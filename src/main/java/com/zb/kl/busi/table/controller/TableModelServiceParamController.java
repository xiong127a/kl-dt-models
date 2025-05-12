package com.zb.kl.busi.table.controller;

import com.alibaba.fastjson.JSONObject;
import com.zb.kl.common.PageInfo;
import com.zb.kl.busi.table.entity.TableModelServiceParam;
import com.zb.kl.busi.table.vo.TableModelServiceParamVo;
import com.zb.kl.busi.table.service.ITableModelServiceParamService;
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
 * 数据表模型服务参数控制器
 * </p>
 *
 * @author qianyue
 * @since 2024-12-27 16:10:07
 */
@Slf4j
@Tag(name = "[TABLE] 服务参数",description = "[TABLE] 服务参数")
@RestController
@RequestMapping("/tableModelServiceParam")
public class TableModelServiceParamController {

    @Resource
    private ITableModelServiceParamService tableModelServiceParamService;

    @Operation(summary = "列表（分页）",description = "列表（分页）接口")
    @GetMapping(value = "/page")
    public APIResponse<PageInfo<TableModelServiceParam>> page(TableModelServiceParamVo tableModelServiceParam){
        log.info("TableModelServiceParamController.page:列表（分页）接口请求参数为:{}", JSONObject.toJSONString(tableModelServiceParam));
        APIResponse<PageInfo<TableModelServiceParam>> response = new APIResponse<>();
        response = tableModelServiceParamService.getTableModelServiceParamPageList(tableModelServiceParam);
        log.info("TableModelServiceParamController.page:列表（分页）接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(summary = "列表",description = "列表接口")
    @GetMapping(value = "/list")
    public APIResponse<List<TableModelServiceParam>> list(TableModelServiceParam tableModelServiceParam){
        log.info("TableModelServiceParamController.list:列表接口请求参数为:{}", JSONObject.toJSONString(tableModelServiceParam));
        APIResponse<List<TableModelServiceParam>> response = new APIResponse<>();
        response = tableModelServiceParamService.getTableModelServiceParamList(tableModelServiceParam);
        log.info("TableModelServiceParamController.list:列表接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "详情（id）",
            description = "详情（id）接口",
            parameters = {
                    @Parameter(name = "id", description = "主键id", required = true, example = "11", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/detailById")
    public APIResponse<TableModelServiceParam> detailById(String id){
        log.info("TableModelServiceParamController.detailById:详情（id）接口请求参数id为:{}", id);
        APIResponse<TableModelServiceParam> response = new APIResponse<>();
        response = tableModelServiceParamService.getTableModelServiceParamDetailById(id);
        log.info("TableModelServiceParamController.detailById:详情（id）接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(summary = "新增或编辑",description = "新增或编辑接口")
    @PostMapping(value = "/saveOrUpdate")
    public APIResponse<Object> saveOrUpdate(@RequestBody TableModelServiceParam tableModelServiceParam){
        log.info("TableModelServiceParamController.saveOrUpdate:新增或编辑接口请求参数为:{}", JSONObject.toJSONString(tableModelServiceParam));
        APIResponse<Object> response = new APIResponse<>();
        response = tableModelServiceParamService.saveOrUpdateTableModelServiceParam(tableModelServiceParam);
        log.info("TableModelServiceParamController.saveOrUpdate:新增或编辑接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "删除",
            description = "删除接口",
            parameters = {
                    @Parameter(name = "ids", description = "主键id,多个之间用逗号分隔", required = true, example = "10,11", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/delete")
    public APIResponse<Object> delete(String ids){
        log.info("TableModelServiceParamController.delete:删除接口请求参数为:{}", ids);
        APIResponse<Object> response = new APIResponse<>();
        response = tableModelServiceParamService.deleteTableModelServiceParam(ids);
        log.info("TableModelServiceParamController.delete:删除接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }


   

}
