package com.zb.kl.busi.digitaltwin.controller;


import com.alibaba.fastjson.JSON;
import com.zb.kl.common.PageInfo;
import com.zb.kl.busi.digitaltwin.entity.DigitalTwinManageMenu;
import com.zb.kl.busi.digitaltwin.vo.DigitalTwinManageMenuVo;
import com.zb.kl.busi.digitaltwin.service.IDigitalTwinManageMenuService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.util.tree.Node;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * <p>
 * 孪生体管理的树形菜单控制器
 * </p>
 *
 * @author hhw
 * @since 2024-01-25 14:44:23
 */
@Slf4j
@Tag(name = "孪生体管理的树形菜单控制器",description = "孪生体管理的树形菜单控制器")
@RestController
@RequestMapping("/digitalTwinManageMenu")
public class DigitalTwinManageMenuController {

    @Autowired
    private IDigitalTwinManageMenuService digitalTwinManageMenuService;

    @Operation(
            summary = "孪生体管理的树形菜单的加载",
            description = "孪生体管理的树形菜单的加载",
            parameters = {
                    @Parameter(name = "operationType", description = "操作类型: all:全部节点 part:部分节点（只加载已发布和待更新的）", required = true, example = "all")
            }
    )
    @GetMapping(value = "/getTreeNode")
    public APIResponse<List<Node>> getTreeNode(@RequestParam("operationType") String operationType){
        log.info("DigitalTwinManageMenuController.getTreeNode:孪生体管理的树形菜单的加载请求参数,operationType为:{}", operationType);
        APIResponse<List<Node>> response=new APIResponse<>();
        response=digitalTwinManageMenuService.getTreeNode("635d5aee09424c5eb0959c71e7a1ca25",operationType);
        log.info("DigitalTwinManageMenuController.getTreeNode:孪生体管理的树形菜单的加载响应参数为:{}", JSON.toJSONString(response));
        return response;
    }


    @Operation(summary = "孪生体管理的树形菜单的分页查询列表",description = "孪生体管理的树形菜单的分页查询列表")
    @GetMapping(value = "/getDigitalTwinManageMenuPageList")
    public APIResponse<PageInfo<DigitalTwinManageMenu>> getDigitalTwinManageMenuPageList(DigitalTwinManageMenuVo digitalTwinManageMenu){
        log.info("DigitalTwinManageMenuController.getDigitalTwinManageMenuPageList:孪生体管理的树形菜单的分页查询列表请求参数为:{}", JSON.toJSONString(digitalTwinManageMenu));
        APIResponse<PageInfo<DigitalTwinManageMenu>> response=new APIResponse<>();
        response=digitalTwinManageMenuService.getDigitalTwinManageMenuPageList(digitalTwinManageMenu);
        log.info("DigitalTwinManageMenuController.getDigitalTwinManageMenuPageList:孪生体管理的树形菜单的分页查询列表响应参数为:{}", JSON.toJSONString(response));
        return response;
    }

    @Operation(summary = "孪生体管理的树形菜单的查询列表",description = "孪生体管理的树形菜单的查询列表")
    @GetMapping(value = "/getDigitalTwinManageMenuList")
    public APIResponse<List<DigitalTwinManageMenu>> getDigitalTwinManageMenuList(DigitalTwinManageMenu digitalTwinManageMenu){
        log.info("DigitalTwinManageMenuController.getDigitalTwinManageMenuList:孪生体管理的树形菜单的查询列表请求参数为:{}", JSON.toJSONString(digitalTwinManageMenu));
        APIResponse<List<DigitalTwinManageMenu>> response=new APIResponse<>();
        response=digitalTwinManageMenuService.getDigitalTwinManageMenuList(digitalTwinManageMenu);
        log.info("DigitalTwinManageMenuController.getDigitalTwinManageMenuList:孪生体管理的树形菜单的查询列表响应参数为:{}", JSON.toJSONString(response));
        return response;
    }

    @Operation(summary = "孪生体管理的树形菜单表的新增或者保存接口",description = "孪生体管理的树形菜单表的新增或者保存接口")
    @PostMapping(value = "/saveOrUpdateDigitalTwinManageMenu")
    public APIResponse saveOrUpdateDigitalTwinManageMenu(@RequestBody DigitalTwinManageMenu digitalTwinManageMenu){
        log.info("DigitalTwinManageMenuController.saveOrUpdateDigitalTwinManageMenu:自定义模型中的模型定义表的新增或者保存接口请求参数为:{}", JSON.toJSONString(digitalTwinManageMenu));
        APIResponse<List<DigitalTwinManageMenu>> response=new APIResponse<>();
        response=digitalTwinManageMenuService.saveOrUpdateDigitalTwinManageMenu(digitalTwinManageMenu);
        log.info("DigitalTwinManageMenuController.saveOrUpdateDigitalTwinManageMenu:自定义模型中的模型定义表的新增或者保存接口响应参数为:{}", JSON.toJSONString(response));
        return response;
    }



    @Operation(
            summary = "孪生体管理的树形菜单的详情接口",
            description = "孪生体管理的树形菜单的详情接口",
            parameters = {
                    @Parameter(name = "id", description = "主键id", required = true, example = "10,11")
            }
    )
    @GetMapping(value = "/getDigitalTwinManageMenuById")
    public APIResponse<DigitalTwinManageMenu> getDigitalTwinManageMenuById(@RequestParam("id") String id){
        log.info("DigitalTwinManageMenuController.getDigitalTwinManageMenuById:孪生体管理的树形菜单的详情接口请求参数为:{}",id);
        APIResponse<DigitalTwinManageMenu> response=new APIResponse<>();
        response=digitalTwinManageMenuService.getDigitalTwinManageMenuById(id);
        log.info("DigitalTwinManageMenuController.getDigitalTwinManageMenuById:孪生体管理的树形菜单的详情接口响应参数为:{}", JSON.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "孪生体管理的树形菜单的删除接口",
            description = "孪生体管理的树形菜单的删除接口",
            parameters = {
                    @Parameter(name = "ids", description = "主键id,多个之间用逗号分隔", required = true, example = "10,11")
            }
    )
    @GetMapping(value = "/deleteDigitalTwinManageMenu")
    public APIResponse deleteDigitalTwinManageMenu(String ids){
        log.info("DigitalTwinManageMenuController.deleteDigitalTwinManageMenu:孪生体管理的树形菜单的删除接口请求参数为:{}", ids);
        APIResponse<List<DigitalTwinManageMenu>> response=new APIResponse<>();
        response=digitalTwinManageMenuService.deleteDigitalTwinManageMenu(ids);
        log.info("DigitalTwinManageMenuController.deleteDigitalTwinManageMenu:孪生体管理的树形菜单的删除接口响应参数为:{}", JSON.toJSONString(response));
        return response;
    }


    @Operation(
            summary = "孪生体管理的树形菜单的发布接口",
            description = "孪生体管理的树形菜单的发布接口",
            parameters = {
                    @Parameter(name = "ids", description = "主键id,多个之间以逗号分隔", required = true, example = "31efe86e734a412e9ee204f820e1fad1"),
                    @Parameter(name = "operateType", description = "操作类型: 发布:publish 、撤回:revocation 、更新:renewal、编辑:edit ", required = true, example = "publish")
            }
    )
    @GetMapping(value = "/twinPublishOperate")
    public APIResponse twinPublishOperate(String ids,String operateType){
        log.info("DigitalTwinManageMenuController.twinPublishOperate:孪生体管理的树形菜单的发布接口请求参数的id为:{},操作类型为:{}", ids,operateType);
        APIResponse response=new APIResponse<>();
        response=digitalTwinManageMenuService.twinPublishOrRevocation(ids,operateType);
        log.info("DigitalTwinManageMenuController.twinPublishOperate:孪生体管理的树形菜单的发布接口响应参数为:{}", JSON.toJSONString(response));
        return response;
    }

}
