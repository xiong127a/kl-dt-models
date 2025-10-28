package com.zb.kl.busi.model.controller;

import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zb.kl.busi.model.entity.ModelInformation;
import com.zb.kl.busi.model.entity.ModelRelation;
import com.zb.kl.busi.model.service.IModelInformationService;
import com.zb.kl.busi.model.service.IModelRelationService;
import com.zb.kl.busi.model.vo.ModelInformationVo;
import com.zb.kl.busi.model.vo.ModelRelationInsertVo;
import com.zb.kl.busi.model.vo.ModelRelationVo;
import com.zb.kl.busi.model.vo.ModelRelationVo2;
import com.zb.kl.busi.model.vo.full.ModelRelationSVo;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.exception.GlobalException;
import com.zb.kl.kldtmetadata.types.LinkType;
import com.zb.kl.kldtmetadata.types.RelationshipType;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static cn.hutool.core.date.DatePattern.ISO8601_PATTERN;
import static cn.hutool.core.date.DatePattern.PURE_DATETIME_MS_PATTERN;

/**
 * .
 *
 * @author qianyue
 * @since 2025-09-24
 */
@Slf4j
@Tag(name = "[精简][MODEL] 关系（孪生体）",description = "[MODEL] 关系（孪生体）")
@RestController
@RequestMapping("/modelRelationS")
public class ModelRelationSController {

    @Resource
    private IModelRelationService modelRelationService;
    @Resource
    private IModelInformationService modelInformationService;

    @Operation(
            summary = "列表（分页）",
            description = "模型关系（孪生体）的分页查询列表",
            parameters = {
                    @Parameter(name = "modelId", description = "模型id", required = false, example = "c0771e783a83473c9d2bf1b627c9cc99", in = ParameterIn.QUERY),
                    @Parameter(name = "search", description = "搜索关键字（名称、编码、描述）", required = false, example = "小学", in = ParameterIn.QUERY),
                    @Parameter(name = "current", description = "当前页", required = true, example = "1", in = ParameterIn.QUERY),
                    @Parameter(name = "size", description = "页大小", required = true, example = "20", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/list")
    public APIResponse<IPage<ModelInformationVo>> list(String modelId, String search,
                                                                              @RequestParam(value = "current", defaultValue = "1") long current,
                                                                              @RequestParam(value = "size", defaultValue = "10") long size){
        log.info("ModelInformationSController.list:模型关系（孪生体）的分页查询列表请求参数为:{}，{}，{}", search, current, size);
        APIResponse<IPage<ModelInformationVo>> response = new APIResponse<>();
        log.info("ModelInformationSController.list:模型关系（孪生体）的分页查询列表响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "详情（id）",
            description = "根据id查询关系（孪生体）的详情",
            parameters = {
                    @Parameter(name = "id", description = "主键id", required = true, example = "11", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/detailById")
    public APIResponse<ModelRelationInsertVo> detailById(String id){
        log.info("ModelRelationController.detailById:根据id查询关系（孪生体）的详情的请求参数id为:{}", id);
        APIResponse<ModelRelationInsertVo> response=new APIResponse<>();
        response = modelRelationService.getModelRelationDetailById(id);
        log.info("ModelRelationController.detailById:根据id查询关系（孪生体）的详情的响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(summary = "保存",description = "关系（孪生体）的保存接口")
    @PostMapping(value = "/save")
    public APIResponse save(@RequestBody ModelRelationSVo modelRelationSVo){
        log.info("ModelRelationSController.save:关系（孪生体）的保存接口请求参数为:{}", JSONObject.toJSONString(modelRelationSVo));
        APIResponse response = APIResponse.failure();
        ModelRelationInsertVo vo = new ModelRelationInsertVo();
        vo.setCode(modelRelationSVo.getCode());
        vo.setName(modelRelationSVo.getName());
        vo.setModelId(modelRelationSVo.getModelId());
        vo.setRelationId(modelRelationSVo.getRelationId());
        if (modelRelationSVo.getExtraInfos() != null) {
            vo.setExtraInfos(JSON.toJSONString(modelRelationSVo.getExtraInfos()));
        }
        vo.setLinkType(LinkType.O2M);
        vo.setRelationType(RelationshipType.ASSOCIATION);
        if (StrUtil.isEmpty(vo.getModelId())) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "属性[modelId]不能为空！");
        }
        if (StrUtil.isEmpty(vo.getRelationId())) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "属性[relationId]不能为空！");
        }
        ModelInformation sourceModel = modelInformationService.getById(vo.getModelId());
        if (sourceModel == null) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "起始本体不存在！");
        }
        ModelInformation targetModel = modelInformationService.getById(vo.getRelationId());
        if (targetModel == null) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "终止本体不存在！");
        }
        vo.setModelCode(sourceModel.getCode());
        vo.setModelName(sourceModel.getName());
        vo.setRelationCode(targetModel.getCode());
        vo.setRelationName(targetModel.getName());
        response = modelRelationService.saveOrUpdateModelRelation(vo);
        if (ResponseCode.SUCCESS.getCode().equals(response.getCode())) {
            if (response.getData() != null && response.getData() instanceof String dataStr) {
                String[] split = dataStr.split(",");
                String modelId = split[0];
                String relationId = split[1];
                JSONObject dataObj = new JSONObject();
                dataObj.put("modelId", modelId);
                dataObj.put("relationId", relationId);
                response = APIResponse.success(dataObj);
            }
        }
        log.info("ModelRelationSController.save:关系（孪生体）的保存接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "删除（ids）",
            description = "关系（孪生体）的删除接口",
            parameters = {
                    @Parameter(name = "ids", description = "主键id,多个之间用逗号分隔", required = true, example = "10,11", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/delete")
    public APIResponse<Object> delete(String ids){
        log.info("ModelRelationController.delete:关系（孪生体）的删除接口请求参数为:{}", ids);
        APIResponse<Object> response = APIResponse.failure();
        response = modelRelationService.deleteModelRelation(ids);
        log.info("ModelRelationController.delete:关系（孪生体）的删除接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(summary = "导出（本体关系）", parameters = {
            @Parameter(name = "parentId", description = "指定孪生体 id（若未指定 则返回所有关系）", in = ParameterIn.QUERY)
    })
    @GetMapping("/relationExport")
    public APIResponse<Void> relationExport(HttpServletResponse response,
                                            @RequestParam(name = "parentId", required = false) String parentId) {

        IPage<ModelRelationVo2> page = this.modelRelationService.listAllChildrenRelation(parentId, null, 1, 111111);
        if (page == null || page.getRecords() == null || page.getRecords().isEmpty()) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "未找到本体关系数据！");
        }
        String content = JSON.toJSONString(page.getRecords());
        byte[] contentBytes = content.getBytes();
        try (
                InputStream inputStream = new ByteArrayInputStream(contentBytes);
                OutputStream outputStream = response.getOutputStream()
        ) {
            response.setCharacterEncoding("utf-8");
            String name = String.format("本体关系数据导出_%s.json", DateUtil.format(new Date(), PURE_DATETIME_MS_PATTERN));
            String filename = URLEncoder.encode(name, StandardCharsets.UTF_8);
            response.setHeader("Content-Disposition", "attachment; filename=\"" + filename + "\"");
            response.setContentType("application/force-download");
            response.setContentLength(contentBytes.length);
            byte[] bytes = new byte[1024];
            int len;
            while ((len = inputStream.read(bytes)) != -1) {
                outputStream.write(bytes, 0, len);
            }
        } catch (Exception e) {
            log.error("文件导出失败", e);
            throw new GlobalException("文件导出失败！");
        }
        return APIResponse.success();
    }

    @Operation(summary = "导入（本体关系）", description = "导入（本体关系）")
    @PostMapping("/relationImport")
    public APIResponse<String> relationImport(@RequestPart MultipartFile multipartFile) {
        try {
            byte[] fileBytes = multipartFile.getBytes();
            String content = new String(fileBytes, StandardCharsets.UTF_8);
            log.info("导入（本体关系）文件内容（length:" + content.length() + "）:\n" + content);
            List<ModelRelationSVo> modelRelationSVoList = this.parseArray(content);
            log.info("导入（转换后）关系对象集合内容（size:" + modelRelationSVoList.size() + "）:\n" + JSON.toJSONString(modelRelationSVoList));
            for (ModelRelationSVo modelRelationSVo : modelRelationSVoList) {
                modelRelationSVo.setId(null);
                this.save(modelRelationSVo);
            }

        } catch (Exception e) {
            throw new GlobalException("文件读取失败!");
        }
        return APIResponse.success();
    }

    private List<ModelRelationSVo> parseArray(String jsonArrayStr) {
        JSONArray jsonArray = JSONArray.parseArray(jsonArrayStr);
        for (int i = 0; i < jsonArray.size(); i++) {
            JSONObject jsonObject = jsonArray.getJSONObject(i);
            JSONArray extraInfosArr = jsonObject.getJSONArray("extraInfos");
            jsonObject.put("extraInfos", extraInfosArr);
        }
        return JSON.parseArray(jsonArray.toJSONString(), ModelRelationSVo.class);
    }

    private String checkRelation(ModelRelationVo modelRelationVo) {
        return null;
    }

    public static void main(String[] args) {
        String s = """
                [{
                    "id": "1977984442122080256",
                    "code": "REF_dangpailingdaoren",
                    "name": "党派领导人",
                    "description": null,
                    "modelId": "b97f804e30e14aff9ff4ca6905e63cdf",
                    "modelCode": "DT_767601516",
                    "modelName": "党派",
                    "relationId": "92ac88ab6806403d9049acda290b46b2",
                    "relationCode": "DT_1881995221",
                    "relationName": "政要人物",
                    "extraInfos": "[{\\"code\\":\\"abilityCode\\",\\"label\\":\\"能力中心code\\",\\"value\\":\\"\\"},{\\"code\\":\\"relationCode\\",\\"label\\":\\"关联code\\",\\"value\\":\\"\\"},{\\"code\\":\\"relationName\\",\\"label\\":\\"关联名称\\",\\"value\\":\\"\\"},{\\"code\\":\\"linkType\\",\\"label\\":\\"关联类型\\",\\"value\\":\\"\\"},{\\"code\\":\\"REF_guanxileixing\\",\\"label\\":\\"关系类型\\",\\"value\\":\\"\\"},{\\"code\\":\\"REF_xianxingyinxing\\",\\"label\\":\\"显性隐性\\",\\"value\\":\\"\\"},{\\"code\\":\\"REF_kaishishijian\\",\\"label\\":\\"开始时间\\",\\"value\\":\\"\\"},{\\"code\\":\\"REF_jieshushijian\\",\\"label\\":\\"结束时间\\",\\"value\\":\\"\\"},{\\"code\\":\\"REF_guanxiquanzhong\\",\\"label\\":\\"关系权重\\",\\"value\\":\\"\\"},{\\"code\\":\\"test\\",\\"label\\":\\"test\\",\\"value\\":\\"\\"},{\\"code\\":\\"REF_ceshiguanxiheshuxingdingyi1010\\",\\"label\\":\\"测试关系和属性定义1010\\",\\"value\\":\\"\\"}]",
                    "createTime": "2025-10-14 14:26:55",
                    "updateTime": "2025-10-14 14:26:55"
                },{
                    "id": "1977984442122080256",
                    "code": "REF_dangpailingdaoren",
                    "name": "党派领导人",
                    "description": null,
                    "modelId": "b97f804e30e14aff9ff4ca6905e63cdf",
                    "modelCode": "DT_767601516",
                    "modelName": "党派",
                    "relationId": "92ac88ab6806403d9049acda290b46b2",
                    "relationCode": "DT_1881995221",
                    "relationName": "政要人物",
                    "extraInfos": "",
                    "createTime": "2025-10-14 14:26:55",
                    "updateTime": "2025-10-14 14:26:55"
                }]
                """;

        List<ModelRelationSVo> modelRelationSVos = new ModelRelationSController().parseArray(s);
        System.out.println(JSON.toJSONString(modelRelationSVos));
    }
}
