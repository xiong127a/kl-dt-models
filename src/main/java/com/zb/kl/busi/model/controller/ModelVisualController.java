package com.zb.kl.busi.model.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zb.kl.busi.model.entity.ModelVisual;
import com.zb.kl.busi.model.service.IModelVisualService;
import com.zb.kl.busi.model.vo.ModelVisualVo;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.ResponseCode;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.formula.functions.T;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;

import java.util.Map;

/**
 * <p>
 * 组件管理-基础信息 前端控制器
 * </p>
 *
 * @author qianyue
 * @since 2025-08-04
 */
@Slf4j
@Tag(name = "[MODEL] 可视化（孪生体）",description = "[MODEL] 可视化（孪生体）")
@RestController
@RequestMapping("/modelVisual")
public class ModelVisualController {

    @Resource
    private IModelVisualService visualService;

    @Operation(summary = "列表（分页）",description = "组件管理基本信息分页列表")
    @GetMapping(value = "/page")
    public APIResponse<IPage<ModelVisual>> getPageList(ModelVisualVo query){
        return APIResponse.success(visualService.getPage(query));
    }

    @Operation(summary = "保存或更新", description = "保存或更新")
    @RequestMapping(value = "/saveOrUpdate", method = RequestMethod.POST, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
//    @PostMapping()
    public APIResponse<Object> saveOrUpdate(ModelVisualVo modelVisualVo, @RequestPart(value = "multipartFile", required = false) MultipartFile multipartFile) {
        modelVisualVo.setMultipartFile(multipartFile);
        return visualService.saveOrUpdateModelVisual(modelVisualVo);
    }

    @Operation(summary = "删除",description = "删除可视化",
            parameters = {
                    @Parameter(name = "ids", description = "主键id,多个之间用逗号分隔", required = true, example = "10,11", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/delete")
    public APIResponse<Object> delete(String ids){
        return visualService.delete(ids);
    }

    @Operation(summary = "详情",description = "可视化详情",
            parameters = {
                    @Parameter(name = "id", description = "主键id", required = true, example = "11", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/detail")
    public APIResponse<Object> detail(String id){
        return visualService.detail(id);
    }

    @Operation(summary = "同步", description = "可视化同步",
            parameters = {
                    @Parameter(name = "id", description = "主键id", required = true, example = "11", in = ParameterIn.QUERY)
            }
    )
    @PostMapping(value = "/sync")
    public APIResponse<Object> sync(@RequestBody Map<String, Object> params) {
        String id = (String) params.get("id");
        if (id == null || id.trim().isEmpty()) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "id 参数不能为空");
        }
        return visualService.sync(id);
    }

    @Operation(summary = "取消", description = "可视化取消",
            parameters = {
                    @Parameter(name = "id", description = "主键id", required = true, example = "11", in = ParameterIn.QUERY)
            }
    )
    @PostMapping(value = "/cancel")
    public APIResponse<Object> cancel(@RequestBody Map<String, Object> params) {
        String id = (String) params.get("id");
        if (id == null || id.trim().isEmpty()) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "id 参数不能为空");
        }
        return visualService.cancel(id);
    }

    @RequestMapping(value = "/markdown/{id}", method = RequestMethod.POST, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Markdown图片上传", description = "组件管理-markdown图片上传")
    public APIResponse<String> uploadMarkdownImage(@RequestPart("multipartFile") MultipartFile multipartFile, @PathVariable String id){
        return APIResponse.success(visualService.uploadMarkdownImage(multipartFile, id));
    }

    @GetMapping(value = "/markdown/{imageName}")
    @Operation(summary = "Markdown图片请求", description = "组件管理-markdown图片请求")
    public void downloadMarkdownImage(@PathVariable String imageName,  HttpServletResponse response){
        visualService.downloadMarkdownImage(imageName, response);
    }

    @DeleteMapping(value = "/markdown/{id}/{imageName}")
    @Operation(summary = "Markdown图片删除", description = "组件管理-markdown图片删除")
    public APIResponse<T> removeMarkdownImage(@PathVariable String id, @PathVariable String imageName){
        visualService.removeMarkdownImage(id, imageName);
        return APIResponse.success();
    }



}

class Param {
    private String id;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }
}
