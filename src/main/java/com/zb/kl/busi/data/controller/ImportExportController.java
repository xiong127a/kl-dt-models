package com.zb.kl.busi.data.controller;

import com.zb.kl.busi.data.service.IImportExportService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.util.ExportUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import java.io.File;
import java.util.List;

/**
 * 导入导出控制器
 *
 * @author qianyue
 * @since 2024-12-26
 */
@Slf4j
@Tag(name = "导入导出")
@RestController
@RequestMapping("/importExport")
public class ImportExportController {

    @Resource
    private IImportExportService importExportService;

    @Operation(summary = "导入（上传）", description = "导入（上传）")
    @PostMapping("/import")
    public APIResponse<Object> uploadAndRestore(@RequestParam(value = "multipartFile") @RequestPart MultipartFile multipartFile) throws Exception {
        if (multipartFile == null || multipartFile.isEmpty()) {
            return APIResponse.failure(1, "upload 参数为null");
        }
        return importExportService.mainImport(multipartFile);
    }

    @Operation(summary = "导出", description = "导出")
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

    @Operation(summary = "导出测试", description = "导出测试")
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
