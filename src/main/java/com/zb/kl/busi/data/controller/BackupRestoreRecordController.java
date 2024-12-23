package com.zb.kl.busi.data.controller;


import com.alibaba.fastjson.JSONObject;
import com.zb.kl.common.PageInfo;
import com.zb.kl.busi.data.entity.BackupRestoreRecord;
import com.zb.kl.busi.data.vo.BackupRestoreRecordVo;
import com.zb.kl.busi.data.service.IBackupRestoreRecordService;
import com.zb.kl.common.APIResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.util.List;

/**
 * <p>
 * 备份恢复记录控制器
 * </p>
 *
 * @author qianyue
 * @since 2024-12-06 17:30:40
 */
@Slf4j
@Api(value = "备份恢复",tags = "备份恢复")
@RestController
@RequestMapping("/backupRestoreRecord")
public class BackupRestoreRecordController {

    @Resource
    private IBackupRestoreRecordService backupRestoreRecordService;

    @ApiOperation(value = "列表(分页)",notes = "备份恢复记录的分页查询列表")
    @GetMapping(value = "/page")
    public APIResponse<PageInfo<BackupRestoreRecord>> page(BackupRestoreRecordVo backupRestoreRecord){
        log.info("BackupRestoreRecordController.page:备份恢复记录的分页查询列表请求参数为:{}", JSONObject.toJSONString(backupRestoreRecord));
        APIResponse<PageInfo<BackupRestoreRecord>> response=new APIResponse<>();
        response=backupRestoreRecordService.getBackupRestoreRecordPageList(backupRestoreRecord);
        log.info("BackupRestoreRecordController.page:备份恢复记录的分页查询列表响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "列表",notes = "备份恢复记录的查询列表")
    @GetMapping(value = "/list")
    public APIResponse<List<BackupRestoreRecord>> list(BackupRestoreRecord backupRestoreRecord){
        log.info("BackupRestoreRecordController.list:备份恢复记录的查询列表请求参数为:{}", JSONObject.toJSONString(backupRestoreRecord));
        APIResponse<List<BackupRestoreRecord>> response=new APIResponse<>();
        response=backupRestoreRecordService.getBackupRestoreRecordList(backupRestoreRecord);
        log.info("BackupRestoreRecordController.list:备份恢复记录的查询列表响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "详情(id)",notes = "根据id查询备份恢复记录的详情")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "id",value = "主键id",dataType = "String",required = true,example = "11")
    })
    @GetMapping(value = "/detailById")
    public APIResponse<BackupRestoreRecord> detailById(String id){
        log.info("BackupRestoreRecordController.detailById:根据id查询备份恢复记录的详情的请求参数id为:{}", id);
        APIResponse<BackupRestoreRecord> response=new APIResponse<>();
        response=backupRestoreRecordService.getBackupRestoreRecordDetailById(id);
        log.info("BackupRestoreRecordController.detailById:根据id查询备份恢复记录的详情的响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "新增或编辑",notes = "备份恢复记录的新增或者编辑接口")
    @PostMapping(value = "/saveOrUpdate")
    public APIResponse saveOrUpdate(@RequestBody BackupRestoreRecord backupRestoreRecord){
        log.info("BackupRestoreRecordController.saveOrUpdate:备份恢复记录的新增或者保存接口请求参数为:{}", JSONObject.toJSONString(backupRestoreRecord));
        APIResponse<List<BackupRestoreRecord>> response=new APIResponse<>();
        response=backupRestoreRecordService.saveOrUpdateBackupRestoreRecord(backupRestoreRecord);
        log.info("BackupRestoreRecordController.saveOrUpdate:备份恢复记录的新增或者保存接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "删除",notes = "备份恢复记录的删除接口")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "ids",value = "主键id,多个之间用逗号分隔",dataType = "String",required = true,example = "10,11")
    })
    @GetMapping(value = "/delete")
    public APIResponse delete(String ids){
        log.info("BackupRestoreRecordController.delete:备份恢复记录的删除接口请求参数为:{}", ids);
        APIResponse<List<BackupRestoreRecord>> response=new APIResponse<>();
        response=backupRestoreRecordService.deleteBackupRestoreRecord(ids);
        log.info("BackupRestoreRecordController.delete:备份恢复记录的删除接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }


   

}
