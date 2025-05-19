package com.zb.kl.busi.table.controller;


import com.alibaba.fastjson.JSONObject;
import com.zb.kl.common.PageInfo;
import com.zb.kl.busi.table.entity.TableModelInformation;
import com.zb.kl.busi.table.vo.TableModelInformationVo;
import com.zb.kl.busi.table.service.ITableModelInformationService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.kldtmetadata.metadata.BaseModelDefinition;
import com.zb.kl.kldtmetadata.types.ModelType;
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
 * 数据表模型控制器
 * </p>
 *
 * @author qianyue
 * @since 2024-12-27 16:07:47
 */
@Slf4j
@Tag(name = "[TABLE] 模型",description = "[TABLE] 模型")
@RestController
@RequestMapping("/tableModelInformation")
public class TableModelInformationController {

    @Resource
    private ITableModelInformationService tableModelInformationService;

    @Operation(summary = "列表（分页）",description = "列表（分页）接口")
    @GetMapping(value = "/page")
    public APIResponse<PageInfo<TableModelInformation>> page(TableModelInformationVo tableModelInformation){
        log.info("TableModelInformationController.page:列表（分页）接口请求参数为:{}", JSONObject.toJSONString(tableModelInformation));
        APIResponse<PageInfo<TableModelInformation>> response = new APIResponse<>();
        tableModelInformation.setModelType(ModelType.AspectModel);
        response = tableModelInformationService.getTableModelInformationPageList(tableModelInformation);
        log.info("TableModelInformationController.page:列表（分页）接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(summary = "列表",description = "列表接口")
    @GetMapping(value = "/list")
    public APIResponse<List<TableModelInformation>> list(TableModelInformation tableModelInformation){
        log.info("TableModelInformationController.list:列表接口请求参数为:{}", JSONObject.toJSONString(tableModelInformation));
        APIResponse<List<TableModelInformation>> response = new APIResponse<>();
        response = tableModelInformationService.getTableModelInformationList(tableModelInformation);
        log.info("TableModelInformationController.list:列表接口响应结果为:{}", JSONObject.toJSONString(response));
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
    public APIResponse<TableModelInformationVo> detailById(String id){
        log.info("TableModelInformationController.detailById:详情（id）接口请求参数id为:{}", id);
        APIResponse<TableModelInformationVo> response = new APIResponse<>();
        response = tableModelInformationService.getTableModelInformationDetailById(id);
        log.info("TableModelInformationController.detailById:详情（id）接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(summary = "新增或编辑",description = "新增或编辑接口")
    @PostMapping(value = "/saveOrUpdate")
    public APIResponse<Object> saveOrUpdate(@RequestBody TableModelInformationVo modelInformationVo){
        log.info("TableModelInformationController.saveOrUpdate:新增或编辑接口接口请求参数为:{}", JSONObject.toJSONString(modelInformationVo));
        APIResponse<Object> response = new APIResponse<>();
        modelInformationVo.setModelType(ModelType.AspectModel);
        response = tableModelInformationService.saveOrUpdateTableModelInformation(modelInformationVo);
        log.info("TableModelInformationController.saveOrUpdate:新增或编辑接口响应结果为:{}", JSONObject.toJSONString(response));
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
        log.info("TableModelInformationController.delete:删除接口请求参数为:{}", ids);
        APIResponse<Object> response = new APIResponse<>();
        response = tableModelInformationService.deleteTableModelInformation(ids);
        log.info("TableModelInformationController.delete:删除接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "测试-模型原始定义生成",
            description = "数据表模型的定义生成接口",
            parameters = {
                    @Parameter(name = "id", description = "模型id", required = true, example = "44d41970353849fd816352badbfc1017", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/definitionGen")
    public APIResponse<BaseModelDefinition> definitionGen(String id){
        log.info("TableModelInformationController.definitionGen:模型（数据表模型）的定义接口请求参数为:{}", id);
        APIResponse<BaseModelDefinition> response = APIResponse.success(tableModelInformationService.definitionGen(id));
        log.info("TableModelInformationController.definitionGen:模型（数据表模型）的定义接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "发布",
            description = "模型（数据表模型）的发布接口",
            parameters = {
                    @Parameter(name = "id", description = "模型id", required = true, example = "0f70ee0b1eb049b7993f4f54bf637eed", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/release")
    public APIResponse<Object> release(String id){
        log.info("TableModelInformationController.release:模型（数据表模型）的发布接口请求参数为:{}", id);
        APIResponse<Object> response = tableModelInformationService.release(id);
        log.info("TableModelInformationController.release:模型（数据表模型）的发布接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }
   

}
