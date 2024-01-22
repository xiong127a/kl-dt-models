package com.zb.kl.busi.twinArrange.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinManageMenu;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinRelation;
import com.zb.kl.busi.twinArrange.mapper.ArrangeDigitalTwinRelationMapper;
import com.zb.kl.busi.twinArrange.service.IArrangeDigitalTwinManageMenuService;
import com.zb.kl.busi.twinArrange.service.IArrangeDigitalTwinRelationService;
import com.zb.kl.busi.twinArrange.vo.ArrangeDigitalTwinRelationVo;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.Constent;
import com.zb.kl.common.PageInfo;
import com.zb.util.ObjectValue.GetDataByObjectUtill;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>
 * 孪生体编排关系表 服务实现类
 * </p>
 *
 * @author gxc
 * @since 2024-01-18 14:40:27
 */
@Slf4j
@Service
public class ArrangeDigitalTwinRelationServiceImpl extends ServiceImpl<ArrangeDigitalTwinRelationMapper, ArrangeDigitalTwinRelation> implements IArrangeDigitalTwinRelationService {

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private IArrangeDigitalTwinManageMenuService arrangeDigitalTwinManageMenuService;

    @Override
    public APIResponse<List<ArrangeDigitalTwinRelation>> getArrangeDigitalTwinRelationList(ArrangeDigitalTwinRelation arrangeDigitalTwinRelation) {
        APIResponse<List<ArrangeDigitalTwinRelation>> response = new APIResponse<>();
        try {
            log.info("ArrangeDigitalTwinRelationServiceImpl.getArrangeDigitalTwinRelationList,孪生体编排关系表查询列表的请求参数为:{}", JSONObject.toJSONString(arrangeDigitalTwinRelation));
            if (ObjectUtil.isNotEmpty(arrangeDigitalTwinRelation)) {
                Map<String, Object> map = objectMapper.convertValue(arrangeDigitalTwinRelation, new TypeReference<Map<String, Object>>() {
                });
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue())).collect(Collectors.toMap(k -> StrUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                List<ArrangeDigitalTwinRelation> arrangeDigitalTwinRelations = this.listByMap(columnMap);
                List<String> twinIdList = arrangeDigitalTwinRelations.stream().map(ArrangeDigitalTwinRelation::getTwinRelationId).collect(Collectors.toList());
                twinIdList.addAll(arrangeDigitalTwinRelations.stream().map(ArrangeDigitalTwinRelation::getTwinId).collect(Collectors.toSet()));
                twinIdList.add(arrangeDigitalTwinRelation.getTwinId());
                List<ArrangeDigitalTwinManageMenu> arrangeTwinList = arrangeDigitalTwinManageMenuService.findArrangeTwinList(twinIdList);
                Map<String, String> twinMap = arrangeTwinList.stream()
                        .collect(Collectors.toMap(ArrangeDigitalTwinManageMenu::getTwinId, ArrangeDigitalTwinManageMenu::getShowName, (name1, name2) -> name2));
                arrangeDigitalTwinRelations.forEach(relation->{
                    relation.setTwinName(twinMap.get(relation.getTwinId()));
                    relation.setTwinRelationName(twinMap.get(relation.getTwinRelationId()));
                });
                response = APIResponse.success(arrangeDigitalTwinRelations);
            }
            log.info("ArrangeDigitalTwinRelationServiceImpl.getArrangeDigitalTwinRelationList,孪生体编排关系表查询列表的响应参数为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("ArrangeDigitalTwinRelationServiceImpl.getArrangeDigitalTwinRelationList,孪生体编排表查询列表异常:", e);
        }
        return response;
    }

    @Override
    public APIResponse<PageInfo<ArrangeDigitalTwinRelation>> getArrangeDigitalTwinRelationPageList(ArrangeDigitalTwinRelationVo arrangeDigitalTwinRelation) {
        APIResponse<PageInfo<ArrangeDigitalTwinRelation>> response = new APIResponse<>();
        try {
            log.info("ArrangeDigitalTwinRelationServiceImpl.getArrangeDigitalTwinRelationPageList,孪生体编排表分页查询列表的请求参数为:{}", JSONObject.toJSONString(arrangeDigitalTwinRelation));
            if (ObjectUtil.isNotEmpty(arrangeDigitalTwinRelation)) {
                QueryWrapper<ArrangeDigitalTwinRelation> qw = new QueryWrapper<>();
                Map<String, Object> map = objectMapper.convertValue(arrangeDigitalTwinRelation, new TypeReference<Map<String, Object>>() {
                });
                String current = GetDataByObjectUtill.getStringToObject(map, Constent.PAGE_NO_KEY);
                current = StrUtil.isNotBlank(current) ? current : Constent.PAGE_NO;
                String size = GetDataByObjectUtill.getStringToObject(map, Constent.PAGE_SIZE_KEY);
                size = StrUtil.isNotBlank(size) ? size : Constent.PAGE_SIZE;
                Long pageNo = Long.parseLong(current); //开始页
                Long pageSize = Long.parseLong(size);  //每页显示多少条
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue()) && !v.getKey().equals(Constent.PAGE_NO_KEY) && !v.getKey().equals(Constent.PAGE_SIZE_KEY)).collect(Collectors.toMap(k -> StrUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                for (Map.Entry<String, Object> mp : columnMap.entrySet()) {
                    String key = mp.getKey();
                    Object value = mp.getValue();
                    if (ObjectUtil.isNotEmpty(value)) {
                        qw.eq(key, value);
                    }
                }

                IPage<ArrangeDigitalTwinRelation> page = new Page<>(pageNo, pageSize);
                IPage<ArrangeDigitalTwinRelation> pageInfo = this.page(page, qw);
                PageInfo<ArrangeDigitalTwinRelation> result = PageInfo.page(pageInfo);
                response = APIResponse.success(result);
            }
            log.info("ArrangeDigitalTwinRelationServiceImpl.getArrangeDigitalTwinRelationPageList,孪生体编排表分页查询列表的响应参数为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("ArrangeDigitalTwinRelationServiceImpl.getArrangeDigitalTwinRelationPageList,孪生体编排表分页查询列表的异常:", e);
        }
        return response;
    }

    @Override
    public APIResponse saveOrUpdateArrangeDigitalTwinRelation(ArrangeDigitalTwinRelation arrangeDigitalTwinRelation) {
        APIResponse response = new APIResponse();
        try {
            log.info("ArrangeDigitalTwinRelationServiceImpl.saveOrUpdateArrangeDigitalTwinRelation,孪生体编排表新增或者修改的请求参数为:{}", JSONObject.toJSONString(arrangeDigitalTwinRelation));
            if (StrUtil.isNotBlank(arrangeDigitalTwinRelation.getId())) {
                boolean flag = this.saveOrUpdate(arrangeDigitalTwinRelation);
                if (flag) {
                    response = APIResponse.success(0, "更新成功!");
                } else {
                    response = APIResponse.failure(1, "更新失败!");
                }
            } else {
                boolean flag = this.saveOrUpdate(arrangeDigitalTwinRelation);
                if (flag) {
                    response = APIResponse.success(0, "新增成功!");
                } else {
                    response = APIResponse.failure(1, "新增失败!");
                }
            }
            log.info("ArrangeDigitalTwinRelationServiceImpl.saveOrUpdateArrangeDigitalTwinRelation,孪生体编排表新增或者修改的响应参数为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("ArrangeDigitalTwinRelationServiceImpl.saveOrUpdateArrangeDigitalTwinRelation,孪生体编排表新增或者修改的异常:", e);
        }
        return response;
    }

    @Override
    public APIResponse deleteArrangeDigitalTwinRelation(String ids) {
        APIResponse response = new APIResponse();
        try {
            log.info("ArrangeDigitalTwinRelationServiceImpl.deleteArrangeDigitalTwinRelation,孪生体编排表删除的请求参数为:{}", ids);
            if (StrUtil.isNotBlank(ids)) {
                List<String> idList = StrUtil.split(ids, ",");
                boolean flag = this.removeByIds(idList);
                if (flag) {
                    response = APIResponse.success(0, "删除成功!");
                } else {
                    response = APIResponse.failure(1, "删除失败!");

                }
            }
            log.info("ArrangeDigitalTwinRelationServiceImpl.deleteArrangeDigitalTwinRelation,孪生体编排表删除的响应参数为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("ArrangeDigitalTwinRelationServiceImpl.deleteArrangeDigitalTwinRelation,孪生体编排表删除异常:", e);
        }
        return response;
    }

    @Override
    public void saveList(List<ArrangeDigitalTwinRelation> list, String twinId){
        LambdaQueryWrapper<ArrangeDigitalTwinRelation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ArrangeDigitalTwinRelation::getTwinId, twinId);
        this.remove(wrapper);

        if(CollectionUtils.isEmpty(list)){
            return;
        }
        this.saveBatch(list);
    }

}