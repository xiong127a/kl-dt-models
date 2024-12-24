package com.zb.kl.busi.data.service.impl;

import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.busi.data.entity.BackupRestoreRecord;
import com.zb.kl.busi.data.vo.BackupRestoreRecordVo;
import com.zb.kl.busi.data.mapper.BackupRestoreRecordMapper;
import com.zb.kl.busi.data.service.IBackupRestoreRecordService;
import com.zb.kl.enumerate.ExecStatus;
import com.zb.util.ObjectValue.GetDataByObjectUtill;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.xxl.sso.core.util.UserInfoUtil;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.Constent;
import com.zb.kl.common.PageInfo;

/**
 * <p>
 * 备份恢复记录 服务实现类
 * </p>
 *
 * @author qianyue
 * @since 2024-12-06 17:30:40
 */
@Slf4j
@Service
public class BackupRestoreRecordServiceImpl extends ServiceImpl<BackupRestoreRecordMapper, BackupRestoreRecord> implements IBackupRestoreRecordService {

    @Autowired
    private  ObjectMapper objectMapper;

    @Override
    public APIResponse<List<BackupRestoreRecord>> getBackupRestoreRecordList(BackupRestoreRecord backupRestoreRecord){
        APIResponse<List<BackupRestoreRecord>> response=new APIResponse<>();
        try{
            log.info("BackupRestoreRecordServiceImpl.getBackupRestoreRecordList,备份恢复记录查询列表的请求参数为:{}",JSONObject.toJSONString(backupRestoreRecord));
            List<BackupRestoreRecord> list=new ArrayList<>();
            if(ObjectUtil.isNotEmpty(backupRestoreRecord)){
                Map<String, Object> map = objectMapper.convertValue(backupRestoreRecord, new TypeReference<Map<String, Object>>() {
                });
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue())).collect(Collectors.toMap(k -> StrUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                list = this.listByMap(columnMap);
                response=APIResponse.success(list);
            }
            log.info("BackupRestoreRecordServiceImpl.getBackupRestoreRecordList,备份恢复记录查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("BackupRestoreRecordServiceImpl.getBackupRestoreRecordList,备份恢复记录查询列表异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse<PageInfo<BackupRestoreRecord>> getBackupRestoreRecordPageList(BackupRestoreRecordVo backupRestoreRecord){
        APIResponse<PageInfo<BackupRestoreRecord>> response=new APIResponse<>();
        try{
            log.info("BackupRestoreRecordServiceImpl.getBackupRestoreRecordPageList,备份恢复记录分页查询列表的请求参数为:{}",JSONObject.toJSONString(backupRestoreRecord));
            if(ObjectUtil.isNotEmpty(backupRestoreRecord)){
                QueryWrapper<BackupRestoreRecord> qw=new QueryWrapper<>();
                Map<String, Object> map = objectMapper.convertValue(backupRestoreRecord, new TypeReference<Map<String, Object>>() {
                });
                String current = GetDataByObjectUtill.getStringToObject(map, Constent.PAGE_NO_KEY);
                current=StrUtil.isNotBlank(current)?current: Constent.PAGE_NO;
                String size=GetDataByObjectUtill.getStringToObject(map,Constent.PAGE_SIZE_KEY);
                size=StrUtil.isNotBlank(size)?size:Constent.PAGE_SIZE;
                Long pageNo = Long.parseLong(current); //开始页
                Long pageSize = Long.parseLong(size);  //每页显示多少条
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue())&&!v.getKey().equals(Constent.PAGE_NO_KEY)&&!v.getKey().equals(Constent.PAGE_SIZE_KEY)).collect(Collectors.toMap(k -> StrUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                for(Map.Entry<String,Object> mp:columnMap.entrySet()){
                    String key = mp.getKey();
                    Object value= mp.getValue();
                    if ("begin_time".equals(key) || "end_time".equals(key)) {
                        continue;
                    }
                    if(ObjectUtil.isNotEmpty(value)){
                        qw.eq(key,value);
                    }
                }
                if (backupRestoreRecord.getBeginTime() != null && backupRestoreRecord.getEndTime() != null) {
                    qw.between("create_time", backupRestoreRecord.getBeginTime(), backupRestoreRecord.getEndTime());
                }
                qw.orderByDesc("create_time");

                IPage<BackupRestoreRecord> page = new Page<>(pageNo, pageSize);
                IPage<BackupRestoreRecord> pageInfo = this.page(page, qw);
                PageInfo<BackupRestoreRecord> result = PageInfo.page(pageInfo);
                response=APIResponse.success(result);
            }
            log.info("BackupRestoreRecordServiceImpl.getBackupRestoreRecordPageList,备份恢复记录分页查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("BackupRestoreRecordServiceImpl.getBackupRestoreRecordPageList,备份恢复记录分页查询列表的异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse<BackupRestoreRecord> getBackupRestoreRecordDetailById(String id) {
        APIResponse<BackupRestoreRecord> response = new APIResponse<>();
        try {
            log.info("BackupRestoreRecordServiceImpl.getBackupRestoreRecordDetailById,备份恢复记录的详情的请求参数id为:{}", id);
            BackupRestoreRecord backupRestoreRecord = new BackupRestoreRecord();
            if (StrUtil.isNotBlank(id)) {
                backupRestoreRecord=this.getById(id);
            }
            response = APIResponse.success(backupRestoreRecord);
            log.info("BackupRestoreRecordServiceImpl.getBackupRestoreRecordDetailById,备份恢复记录的详情的请求参数id为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("BackupRestoreRecordServiceImpl.getBackupRestoreRecordDetailById,备份恢复记录的详情的请求异常,异常信息为:{}", e);
            response = APIResponse.failure(1, e.getMessage());
        }
        return response;
    }


    @Override
    public APIResponse saveOrUpdateBackupRestoreRecord(BackupRestoreRecord backupRestoreRecord){
        APIResponse response=new APIResponse();
        try{
            log.info("BackupRestoreRecordServiceImpl.saveOrUpdateBackupRestoreRecord,备份恢复记录新增或者修改的请求参数为:{}",JSONObject.toJSONString(backupRestoreRecord));
            if(StrUtil.isNotBlank(backupRestoreRecord.getId())){
                boolean flag = this.saveOrUpdate(backupRestoreRecord);
                if(flag){
                    response= APIResponse.success(0,"更新成功!");
                }else {
                    response=APIResponse.failure(1,"更新失败!");
                }
            }else {
                boolean flag = this.saveOrUpdate(backupRestoreRecord);
                if(flag){
                    response=APIResponse.success(0,"新增成功!");
                }else {
                    response=APIResponse.failure(1,"新增失败!");
                }
            }
            log.info("BackupRestoreRecordServiceImpl.saveOrUpdateBackupRestoreRecord,备份恢复记录新增或者修改的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("BackupRestoreRecordServiceImpl.saveOrUpdateBackupRestoreRecord,备份恢复记录新增或者修改的异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse deleteBackupRestoreRecord(String ids) {
        APIResponse response=new APIResponse();
        try{
            log.info("BackupRestoreRecordServiceImpl.deleteBackupRestoreRecord,备份恢复记录删除的请求参数为:{}",ids);
            if(StrUtil.isNotBlank(ids)){
                List<String> idList = StrUtil.split(ids, ",");
                boolean flag = this.removeByIds(idList);
                if(flag){
                    response=APIResponse.success(0,"删除成功!");
                }else {
                    response=APIResponse.failure(1,"删除失败!");

                }
            }
            log.info("BackupRestoreRecordServiceImpl.deleteBackupRestoreRecord,备份恢复记录删除的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("BackupRestoreRecordServiceImpl.deleteBackupRestoreRecord,备份恢复记录删除异常:",e);
        }
        return response;
    }

    public int makeUnfinishedOperationToFailed(long minute) {
        LambdaQueryWrapper<BackupRestoreRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BackupRestoreRecord::getStatus, ExecStatus.UNDERWAY);
        List<BackupRestoreRecord> list = this.list(wrapper);
        int count = 0;
        for (BackupRestoreRecord record : list) {
            LocalDateTime updateTime = record.getUpdateTime();
            if (updateTime == null) {
                updateTime = record.getCreateTime();
            }
            ZoneId zoneId = ZoneId.systemDefault();
            Date updateDate = Date.from(updateTime.atZone(zoneId).toInstant());
            long between = DateUtil.between(updateDate, new Date(), DateUnit.MINUTE);
            if (between > minute) {
                record.setStatus(ExecStatus.FAILED);
                this.updateById(record);
                count++;
            }
        }
        return count;
    }

    public static void main(String[] args) throws InterruptedException {
        LocalDateTime updateTime = LocalDateTime.now();
         updateTime = updateTime.minusMinutes(13);
//        Thread.sleep(500);
        ZoneId zoneId = ZoneId.systemDefault();
        Date updateDate = Date.from(updateTime.atZone(zoneId).toInstant());
        long between = DateUtil.between(updateDate, new Date(), DateUnit.MINUTE);
        System.out.println(between);
    }
}