package com.zb.kl.busi.digital_thread.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.digital_thread.entity.DigitalThreadEntity;
import com.zb.kl.busi.digital_thread.enums.ExecutionTypeEnum;
import com.zb.kl.busi.digital_thread.vo.DigitalThreadInfoVo;
import com.zb.kl.busi.digital_thread.vo.DigitalThreadVo;
import com.zb.kl.common.PageInfo;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * @author: guo hao
 * @date: 2024/1/10 11:26
 * @description: 数字线程 service
 */
public interface IDigitalThreadService extends IService<DigitalThreadEntity> {

    /**
     * 分页查询数字线程
     * @param currentPage
     * @param pageSize
     * @param searchContent
     * @return
     */
    PageInfo<DigitalThreadEntity> listDigitalThreadPage(Long projectCode, Long currentPage, Long pageSize, String searchContent);

    /**
     * 根据数字线程 code 获取详情
     * @param projectCode
     * @param code
     * @return
     */
    DigitalThreadInfoVo getDigitalThread(Long projectCode, Long code);

    /**
     * 数字线程列表
     * @param projectCode
     * @param name
     * @return
     */
    List<DigitalThreadVo> listDigitalThread(Long projectCode, String name);

    /**
     * 新增数字线程
     * @param projectCode
     * @param name
     * @param taskDefinitionJson
     * @param relationJson
     * @param locations
     * @param executionType
     * @param timeout
     * @param globalParams
     * @param otherParamsJson
     * @param description
     */
    void addDigitalThread(Long projectCode, String name, String taskDefinitionJson, String relationJson, String locations,
                          ExecutionTypeEnum executionType, Integer timeout, String globalParams, String otherParamsJson, String description);

    /**
     * 删除数字线程
     * @param projectCode
     * @param code
     */
    void deleteDigitalThread(Long projectCode, Long code);

    /**
     * 批量删除数字线程
     * @param projectCode
     * @param codes
     */
    void batchDeleteDigitalThread(Long projectCode, String codes);

    /**
     * 更新数字线程
     * @param projectCode
     * @param code
     * @param name
     * @param taskDefinitionJson
     * @param relationJson
     * @param locations
     * @param executionType
     * @param timeout
     * @param globalParams
     * @param otherParamsJson
     * @param description
     */
    void updateDigitalThread(Long projectCode, Long code, String name, String taskDefinitionJson, String relationJson, String locations,
                             ExecutionTypeEnum executionType, Integer timeout, String globalParams, String otherParamsJson, String description);

    /**
     * 发布数字线程
     * @param projectCode
     * @param code
     */
    void releaseDigitalThread(Long projectCode, Long code);

    /**
     * 撤销数字线程
     * @param projectCode
     * @param code
     */
    void revokeDigitalThread(Long projectCode, Long code);

    /**
     * 上线数字线程
     * @param projectCode
     * @param code
     */
    void onlineDigitalThread(Long projectCode, Long code);

    /**
     * 下线数字线程
     * @param projectCode
     * @param code
     */
    void offlineDigitalThread(Long projectCode, Long code);

    /**
     * 批量复制数字线程定义
     * @param projectCode
     * @param codes
     * @param targetProjectCode
     */
    void batchCopyDigitalThread(Long projectCode, String codes, Long targetProjectCode);

    /**
     * 导出数字线程
     * @param projectCode
     * @param codes
     * @param response
     */
    void exportDigitalThread(Long projectCode, String codes, HttpServletResponse response);

    /**
     * 导入数字线程
     * @param projectCode
     * @param file
     */
    void importDigitalThread(Long projectCode, MultipartFile file);

}
