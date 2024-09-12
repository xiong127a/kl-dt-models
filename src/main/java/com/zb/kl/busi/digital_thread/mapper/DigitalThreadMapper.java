package com.zb.kl.busi.digital_thread.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zb.kl.busi.digital_thread.entity.DigitalThreadEntity;
import org.apache.ibatis.annotations.Param;

/**
 * @author: guo hao
 * @date: 2024/1/10 11:25
 * @description: 数字线程 mapper
 */
public interface DigitalThreadMapper extends BaseMapper<DigitalThreadEntity> {

    /**
     * 查询数字线程分页列表
     * @param page
     * @param queryParam
     * @return
     */
    IPage<DigitalThreadEntity> getDigitalThreadPageList(IPage<DigitalThreadEntity> page, @Param("queryParam") DigitalThreadEntity queryParam);

}
