package com.zb.kl.busi.data.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.data.entity.BackupRestoreRecord;
import com.zb.kl.busi.data.vo.BackupRestoreRecordVo;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;

import java.util.List;


/**
 * <p>
 * 备份恢复记录 服务类
 * </p>
 *
 * @author qianyue
 * @since 2024-12-06 17:30:40
 */
public interface IBackupRestoreRecordService extends IService<BackupRestoreRecord> {

    /**
     * 分页查询列表
     * @param backupRestoreRecord 查询条件,包括当前页数的key: page,以及每页显示的条数的key: size
     * @return
     */
    APIResponse<PageInfo<BackupRestoreRecord>> getBackupRestoreRecordPageList(BackupRestoreRecordVo backupRestoreRecord);

    /**
     * 按条件查询列表
     * @param backupRestoreRecord 查询的数据的字段名和字段值
     * @return
     */
    APIResponse<List<BackupRestoreRecord>> getBackupRestoreRecordList(BackupRestoreRecord backupRestoreRecord);

    /**
     * 根据id查询详情
     * @param id 主键id
     * @return
     */
    APIResponse<BackupRestoreRecord> getBackupRestoreRecordDetailById(String id);

    /**
     * 新增或者更新
     * @param backupRestoreRecord 需要处理的对象
     * @return
     */
    APIResponse saveOrUpdateBackupRestoreRecord(BackupRestoreRecord backupRestoreRecord);

    /**
     * 按条件进行删除
     * @param ids 主键id,多个之间用逗号分隔
     * @return
     */
    APIResponse deleteBackupRestoreRecord(String ids);

    /**
     * 把未完成（意外中断）的操作标识成失败状态
     * @param minute 分钟数  超过此分钟数就标识
     * @return 影响的数据行数
     */
    int makeUnfinishedOperationToFailed(long minute);
}