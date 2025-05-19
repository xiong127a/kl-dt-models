package com.zb.kl.busi.digital_thread.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.digital_thread.dto.DigitalThreadEntityDTO;
import com.zb.kl.busi.digital_thread.entity.DigitalThreadEntity;
import com.zb.kl.common.APIResponse;
import com.zb.kl.kldtcommons.enums.ExecutionTypeEnum;
import com.zb.kl.busi.digital_thread.vo.DigitalThreadInfoVo;
import com.zb.kl.busi.digital_thread.vo.DigitalThreadVo;
import com.zb.kl.common.PageInfo;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * @author: guo hao
 * @date: 2024/1/10 11:26
 * @description: 数字线程 service
 */
public interface IDigitalThreadService extends IService<DigitalThreadEntity> {

    /**
     * 分页查询数字线程
     *
     * @param currentPage
     * @param pageSize
     * @param searchContent
     * @param entityCode
     * @return
     */
    PageInfo<DigitalThreadEntity> listDigitalThreadPage(Long projectCode, Long currentPage, Long pageSize, String searchContent, String entityCode);

    /**
     * 获取数字线程列表，不分页
     * @param projectCode
     * @param digitalThreadName
     * @param belongEntityCode
     * @return
     */
    List<DigitalThreadEntity> getDigitalThreadList(Long projectCode, String digitalThreadName, String belongEntityCode);

    /**
     * 根据数字线程 code 获取详情
     * @param projectCode
     * @param code
     * @return
     */
    DigitalThreadInfoVo getDigitalThread(Long projectCode, Long code);

    /**
     * 数字线程列表
     * @param calculateCenterId
     * @param abilityCenterId
     * @param name
     * @return
     */
    List<DigitalThreadVo> listDigitalThread(Long calculateCenterId, Long abilityCenterId, String name);

    /**
     * 新增数字线程
     *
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
     * @return
     */
    APIResponse addDigitalThread(Long projectCode, String name, String belongEntityId, String belongEntityCode, String taskDefinitionJson, String relationJson, String locations,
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
    void updateDigitalThread(Long projectCode, String belongEntityId, String belongEntityCode, Long code, String name, String taskDefinitionJson, String relationJson, String locations,
                             ExecutionTypeEnum executionType, Integer timeout, String globalParams, String otherParamsJson, String description);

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

    /**
     * 孪生体树
     * @return
     */
    Object twinBodyTree(Long projectCode);

    /**
     * 数字线程列表,不分页,按前端要求格式化后的
     * @param projectCode
     * @param digitalThreadName
     * @param belongEntityCode
     * @return
     */
    List<DigitalThreadEntityDTO> getDigitalThreadListV2(Long projectCode, String digitalThreadName, String belongEntityCode);

}
