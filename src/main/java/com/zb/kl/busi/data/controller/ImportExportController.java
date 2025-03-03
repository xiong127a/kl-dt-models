package com.zb.kl.busi.data.controller;

import com.alibaba.fastjson.JSONObject;
import com.zb.kl.busi.data.service.IImportExportService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.util.ExportUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 导入导出控制器
 *
 * @author qianyue
 * @since 2024-12-26
 */
@Slf4j
@Api(tags = "导入导出")
@RestController
@RequestMapping("/importExport")
public class ImportExportController {

    @Resource
    private IImportExportService importExportService;

    @ApiOperation(value = "导入（上传）", notes = "导入（上传）")
    @PostMapping("/import")
    public APIResponse<Object> uploadAndRestore(@RequestParam(value = "multipartFile") @RequestPart MultipartFile multipartFile) throws Exception {
        if (multipartFile == null || multipartFile.isEmpty()) {
            return APIResponse.failure(1, "upload 参数为null");
        }
        return importExportService.mainImport(multipartFile);
    }

    @ApiOperation(value = "导出")
//    @ApiImplicitParams(value = {
//            @ApiImplicitParam(name = "json", value = "版本号JSON", paramType = "query", dataType = "JSON")
//    })
    @GetMapping("/export")
//    public APIResponse<Object> backup(@RequestParam(value = "version", required = false) String version) {
    public void export(HttpServletResponse response, @RequestParam List<String> codes, boolean isRelation) {
        log.info("enter ImportExportController.export::");
        File file = importExportService.mainExport(codes, isRelation);
        ExportUtil.export(response, file);
    }

    @ApiOperation(value = "导出测试")
//    @ApiImplicitParams(value = {
//            @ApiImplicitParam(name = "json", value = "版本号JSON", paramType = "query", dataType = "JSON")
//    })
    @GetMapping("/export2")
//    public APIResponse<Object> backup(@RequestParam(value = "version", required = false) String version) {
    public void export2(HttpServletResponse response) {
        log.info("enter ImportExportController.export2::");
//        String s = "D:\\vvl\\zb\\孪生体\\临时图片\\数据连接器-Thrift.png";
        String s = "/opt/model_dump.kld";
        ExportUtil.export(response, s);
    }

    public static void main(String[] args) {
        String s = "D:\\vvl\\zb\\孪生体\\临时图片\\数据连接器-Thrift.png";
        File file = new File(s);
        System.out.println(file.getName());
    }
}
