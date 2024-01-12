package com.zb.kl.busi.digital_thread.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zb.kl.busi.digital_thread.entity.DigitalThreadLogEntity;
import com.zb.kl.busi.digital_thread.mapper.DigitalThreadLogMapper;
import com.zb.kl.busi.digital_thread.service.IDigitalThreadLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

/**
 * @author: guo hao
 * @date: 2024/1/12 9:34
 * @description: 数字线程日志 service impl
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DigitalThreadLogServiceImpl extends ServiceImpl<DigitalThreadLogMapper, DigitalThreadLogEntity>
        implements IDigitalThreadLogService {

    private final DigitalThreadLogMapper digitalThreadLogMapper;

    @Override
    public Integer getMaxVersionByCode(Long code) {
        log.info("enter DigitalThreadLogServiceImpl.getMaxVersionByCode() code = {}", code);

        DigitalThreadLogEntity entity = this.digitalThreadLogMapper.selectOne(new QueryWrapper<DigitalThreadLogEntity>()
                .select("max(version)")
                .eq("code", code));

        return ObjectUtils.isEmpty(entity) ? null : entity.getVersion();
    }
}
