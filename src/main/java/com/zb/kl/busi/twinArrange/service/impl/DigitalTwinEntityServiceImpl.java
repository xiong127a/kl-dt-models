package com.zb.kl.busi.twinArrange.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinManageMenu;
import com.zb.kl.busi.twinArrange.mapper.DigitalTwinEntityMapper;
import com.zb.kl.busi.twinArrange.service.IArrangeDigitalTwinManageMenuService;
import com.zb.kl.busi.twinArrange.service.IDigitalTwinEntityService;
import com.zb.kl.busi.twinArrange.vo.InstanceTwinQueryVo;
import com.zb.kl.common.PageInfo;
import com.zb.kl.exception.GlobalException;
import com.zb.kl.kldtcommons.common.Constant;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntity;
import com.zb.kl.kldtcommons.utils.RedisUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 孪生体实体 服务实现类
 * </p>
 *
 * @author gxc
 * @since 2024-02-27 11:24:08
 */
@Slf4j
@Service
public class DigitalTwinEntityServiceImpl extends ServiceImpl<DigitalTwinEntityMapper, DigitalTwinEntity> implements IDigitalTwinEntityService {

//
//    @Value("${app.http.builder-instance-twin-url}")
//    private String instanceTwinPageUrl;

    @Autowired
    private IArrangeDigitalTwinManageMenuService menuService;


    @Override
    public PageInfo<DigitalTwinEntity> findPage(InstanceTwinQueryVo vo) {
        long pageSize = Objects.isNull(vo.getPageSize()) ? 10L : vo.getPageSize();
        long pageNo = Objects.isNull(vo.getPageNo()) ? 1L : vo.getPageNo();
        try {
            LambdaQueryWrapper<DigitalTwinEntity> wrapper = new LambdaQueryWrapper<>();

            if (StringUtils.isNotEmpty(vo.getAbilityId())) {
                wrapper.eq(DigitalTwinEntity::getCapacityCenterCode, vo.getAbilityId());
            }
            if (StringUtils.isNotEmpty(vo.getName())) {
                wrapper.like(DigitalTwinEntity::getEntityName, vo.getName());
            }
            if (StringUtils.isNotEmpty(vo.getArrangeTwinId())) {
                wrapper.eq(DigitalTwinEntity::getTwinId, vo.getArrangeTwinId());
            } else if (StringUtils.isNotEmpty(vo.getTwinId()) && StringUtils.isNotEmpty(vo.getAbilityId())) {
                ArrangeDigitalTwinManageMenu arrangeTwin = menuService.findArrangeTwinByTwinId(vo.getTwinId(), vo.getAbilityId());
                if (Objects.nonNull(arrangeTwin)) {
                    wrapper.eq(DigitalTwinEntity::getTwinId, arrangeTwin.getId());

                } else {
                    return new PageInfo<>(new ArrayList<>(), 0L, 0L, pageNo, pageSize);
                }
            }
            wrapper.orderByDesc(DigitalTwinEntity::getCreateTime);
            Page<DigitalTwinEntity> page = this.page(new Page<>(pageNo, pageSize), wrapper);
            return PageInfo.page(page);

        } catch (Exception e) {
            log.error("查询孪生体实体失败!", e);
            throw new GlobalException("查询孪生体实体失败");
        }

    }

    @Override
    public Long instanceTwinCount(List<String> arrangeTwinIdList) {
        LambdaQueryWrapper<DigitalTwinEntity> wrapper = new LambdaQueryWrapper<>();
        if (CollectionUtils.isNotEmpty(arrangeTwinIdList)) {
            wrapper.in(DigitalTwinEntity::getTwinId, arrangeTwinIdList);
        }
        return this.count(wrapper);
    }

    @Override
    public boolean deleteEntityCode(String id) {
        try {
            DigitalTwinEntity twinEntity = getById(id);

            String entityCode = twinEntity.getEntityCode();

            //remove already created entityCode of cache
            RedisUtil.setDelete(Constant.DIGITAL_TWIN_ENTITY_ID, entityCode);

            //remove dbEntityCode mapping entityCode relation
            RedisUtil.delete(Constant.RELATION_ENTITY_MAPPING_PRE + entityCode);

            //remove entityData of cache
            RedisUtil.delete(Constant.DIGITAL_TWIN_ENTITY_PRE + twinEntity.getCapacityCenterCode() +
                    ":" + twinEntity.getTwinName() + ":"  + twinEntity.getDigitalSystemEntityId());

            removeById(id);

            return true;
        } catch (Exception e) {
            log.error("Delete entityCode [{}] error !", id, e);

            throw new RuntimeException(String.format("Delete entityCode [%s] error !", id));
        }
    }
}
