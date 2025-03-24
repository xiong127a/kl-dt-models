package com.zb.kl.busi.table.controller;

import com.alibaba.fastjson.JSONObject;
import com.zb.kl.common.PageInfo;
import com.zb.kl.busi.table.entity.TableModelServiceParam;
import com.zb.kl.busi.table.vo.TableModelServiceParamVo;
import com.zb.kl.busi.table.service.ITableModelServiceParamService;
import com.zb.kl.common.APIResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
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
@Api(value = "[TABLE] 服务参数",tags = "[TABLE] 服务参数")
@RestController
@RequestMapping("/tableModelServiceParam")
public class TableModelServiceParamController {

    @Resource
    private ITableModelServiceParamService tableModelServiceParamService;

    @ApiOperation(value = "列表（分页）",notes = "列表（分页）接口")
    @GetMapping(value = "/page")
    public APIResponse<PageInfo<TableModelServiceParam>> page(TableModelServiceParamVo tableModelServiceParam){
        log.info("TableModelServiceParamController.page:列表（分页）接口请求参数为:{}", JSONObject.toJSONString(tableModelServiceParam));
        APIResponse<PageInfo<TableModelServiceParam>> response = new APIResponse<>();
        response = tableModelServiceParamService.getTableModelServiceParamPageList(tableModelServiceParam);
        log.info("TableModelServiceParamController.page:列表（分页）接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "列表",notes = "列表接口")
    @GetMapping(value = "/list")
    public APIResponse<List<TableModelServiceParam>> list(TableModelServiceParam tableModelServiceParam){
        log.info("TableModelServiceParamController.list:列表接口请求参数为:{}", JSONObject.toJSONString(tableModelServiceParam));
        APIResponse<List<TableModelServiceParam>> response = new APIResponse<>();
        response = tableModelServiceParamService.getTableModelServiceParamList(tableModelServiceParam);
        log.info("TableModelServiceParamController.list:列表接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "详情（id）",notes = "详情（id）接口")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "id",value = "主键id",dataType = "String",required = true,example = "11")
    })
    @GetMapping(value = "/detailById")
    public APIResponse<TableModelServiceParam> detailById(String id){
        log.info("TableModelServiceParamController.detailById:详情（id）接口请求参数id为:{}", id);
        APIResponse<TableModelServiceParam> response = new APIResponse<>();
        response = tableModelServiceParamService.getTableModelServiceParamDetailById(id);
        log.info("TableModelServiceParamController.detailById:详情（id）接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "新增或编辑",notes = "新增或编辑接口")
    @PostMapping(value = "/saveOrUpdate")
    public APIResponse<Object> saveOrUpdate(@RequestBody TableModelServiceParam tableModelServiceParam){
        log.info("TableModelServiceParamController.saveOrUpdate:新增或编辑接口请求参数为:{}", JSONObject.toJSONString(tableModelServiceParam));
        APIResponse<Object> response = new APIResponse<>();
        response = tableModelServiceParamService.saveOrUpdateTableModelServiceParam(tableModelServiceParam);
        log.info("TableModelServiceParamController.saveOrUpdate:新增或编辑接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "删除",notes = "删除接口")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "ids",value = "主键id,多个之间用逗号分隔",dataType = "String",required = true,example = "10,11")
    })
    @GetMapping(value = "/delete")
    public APIResponse<Object> delete(String ids){
        log.info("TableModelServiceParamController.delete:删除接口请求参数为:{}", ids);
        APIResponse<Object> response = new APIResponse<>();
        response = tableModelServiceParamService.deleteTableModelServiceParam(ids);
        log.info("TableModelServiceParamController.delete:删除接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }


   

}
