package com.zb.kl.busi.schema.service.impl;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xxl.sso.core.util.UserInfoUtil;
import com.zb.kl.busi.aspectmodel.entity.AspectModelProperty;
import com.zb.kl.busi.schema.dto.SchemaModelCmd;
import com.zb.kl.busi.schema.entity.SchemaModelInformation;
import com.zb.kl.busi.schema.entity.SchemaModelProperty;
import com.zb.kl.busi.schema.mapper.SchemaModelInformationMapper;
import com.zb.kl.busi.schema.service.ISchemaModelInformationService;
import com.zb.kl.busi.schema.service.ISchemaModelPropertyService;
import com.zb.kl.busi.schema.vo.SchemaModelInformationVo;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.Constent;
import com.zb.kl.common.PageInfo;
import com.zb.util.ObjectValue.GetDataByObjectUtill;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>
 * 自定义模型列表 服务实现类
 * </p>
 *
 * @author qianyue
 * @since 2024-09-13 14:22:05
 */
@Slf4j
@Service
public class SchemaModelInformationServiceImpl extends ServiceImpl<SchemaModelInformationMapper, SchemaModelInformation> implements ISchemaModelInformationService {

    @Autowired
    private ObjectMapper objectMapper;
    @Resource
    private ISchemaModelPropertyService propertyService;

    @Override
    public APIResponse<List<SchemaModelInformation>> getSchemaModelInformationList(SchemaModelInformation schemaModelInformation) {
        APIResponse<List<SchemaModelInformation>> response = new APIResponse<>();
        try {
            log.info("SchemaModelInformationServiceImpl.getSchemaModelInformationList,自定义模型列表查询列表的请求参数为:{}", JSONObject.toJSONString(schemaModelInformation));
            List<SchemaModelInformation> list = new ArrayList<>();
            if (ObjectUtil.isNotEmpty(schemaModelInformation)) {
                Map<String, Object> map = objectMapper.convertValue(schemaModelInformation, new TypeReference<Map<String, Object>>() {
                });
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue())).collect(Collectors.toMap(k -> StrUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                list = this.listByMap(columnMap);
                response = APIResponse.success(list);
            }
            log.info("SchemaModelInformationServiceImpl.getSchemaModelInformationList,自定义模型列表查询列表的响应参数为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("SchemaModelInformationServiceImpl.getSchemaModelInformationList,自定义模型列表查询列表异常:", e);
        }
        return response;
    }

    @Override
    public APIResponse<PageInfo<SchemaModelInformation>> getSchemaModelInformationPageList(SchemaModelInformationVo schemaModelInformation) {
        APIResponse<PageInfo<SchemaModelInformation>> response = new APIResponse<>();
        try {
            log.info("SchemaModelInformationServiceImpl.getSchemaModelInformationPageList,自定义模型列表分页查询列表的请求参数为:{}", JSONObject.toJSONString(schemaModelInformation));
            if (ObjectUtil.isNotEmpty(schemaModelInformation)) {
                QueryWrapper<SchemaModelInformation> qw = new QueryWrapper<>();
                Map<String, Object> map = objectMapper.convertValue(schemaModelInformation, new TypeReference<Map<String, Object>>() {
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

                IPage<SchemaModelInformation> page = new Page<>(pageNo, pageSize);
                IPage<SchemaModelInformation> pageInfo = this.page(page, qw);
                PageInfo<SchemaModelInformation> result = PageInfo.page(pageInfo);
                response = APIResponse.success(result);
            }
            log.info("SchemaModelInformationServiceImpl.getSchemaModelInformationPageList,自定义模型列表分页查询列表的响应参数为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("SchemaModelInformationServiceImpl.getSchemaModelInformationPageList,自定义模型列表分页查询列表的异常:", e);
        }
        return response;
    }

    @Override
    public APIResponse<SchemaModelInformation> getSchemaModelInformationDetailById(String id) {
        APIResponse<SchemaModelInformation> response = new APIResponse<>();
        try {
            log.info("SchemaModelInformationServiceImpl.getSchemaModelInformationDetailById,自定义模型列表的详情的请求参数id为:{}", id);
            SchemaModelInformation schemaModelInformation = new SchemaModelInformation();
            if (StrUtil.isNotBlank(id)) {
                schemaModelInformation = this.getById(id);
            }
            response = APIResponse.success(schemaModelInformation);
            log.info("SchemaModelInformationServiceImpl.getSchemaModelInformationDetailById,自定义模型列表的详情的请求参数id为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("SchemaModelInformationServiceImpl.getSchemaModelInformationDetailById,自定义模型列表的详情的请求异常,异常信息为:{}", e);
            response = APIResponse.failure(1, e.getMessage());
        }
        return response;
    }


    @Override
    public APIResponse saveOrUpdateSchemaModelInformation(SchemaModelCmd cmd) {
        APIResponse response = new APIResponse();
        try {
            log.info("SchemaModelInformationServiceImpl.saveOrUpdateSchemaModelInformation,自定义模型列表新增或者修改的请求参数为:{}", JSONObject.toJSONString(cmd));
            SchemaModelInformation schemaModelInformation = cmd.getModelInformation();
            if (ObjectUtil.isNotEmpty(schemaModelInformation)) {
                String modelId = schemaModelInformation.getId();
                if (StrUtil.isNotBlank(modelId)) {
                    String code = schemaModelInformation.getCode();
                    LambdaQueryWrapper<SchemaModelInformation> qw = new LambdaQueryWrapper<>();
                    qw.eq(SchemaModelInformation::getCode, code);
                    //判断编码是否重复
                    List<SchemaModelInformation> list = this.list(qw);
                    if (!CollectionUtils.isEmpty(list)) {
                        response = APIResponse.failure(1, "模型编码已经存在,请重新输入!");
                    } else {
                        schemaModelInformation.setId(IdUtil.simpleUUID());
                        schemaModelInformation.setUpdateTime(LocalDateTime.now());
                        if (ObjectUtil.isNotEmpty(UserInfoUtil.getUser())) {
                            schemaModelInformation.setUpdateUserId(String.valueOf(UserInfoUtil.getUser().getUserId()));
                        }
                        schemaModelInformation.setLastModifiedTimestamp(System.currentTimeMillis());

                        boolean flag = this.saveOrUpdate(schemaModelInformation);
                        if (flag) {
                            //操作属性的新增和修改
                            operateProperty(cmd.getPropertyList(), modelId);
                            response = APIResponse.success(0, "更新成功!");
                        } else {
                            response = APIResponse.failure(1, "更新失败!");
                        }
                    }
                } else {
                    String code = schemaModelInformation.getCode();
                    LambdaQueryWrapper<SchemaModelInformation> qw = new LambdaQueryWrapper<>();
                    qw.eq(SchemaModelInformation::getCode, code);
                    //判断编码是否重复
                    List<SchemaModelInformation> list = this.list(qw);
                    if (!CollectionUtils.isEmpty(list)) {
                        response = APIResponse.failure(1, "模型编码已经存在,请重新输入!");
                    } else {
                        modelId = IdUtil.simpleUUID();
                        schemaModelInformation.setId(modelId);
                        schemaModelInformation.setCreateTime(LocalDateTime.now());
                        schemaModelInformation.setUpdateTime(LocalDateTime.now());
                        if (ObjectUtil.isNotEmpty(UserInfoUtil.getUser())) {
                            schemaModelInformation.setCreateUserId(String.valueOf(UserInfoUtil.getUser().getUserId()));
                            schemaModelInformation.setUpdateUserId(String.valueOf(UserInfoUtil.getUser().getUserId()));
                        }
                        boolean flag = this.saveOrUpdate(schemaModelInformation);
                        if (flag) {
                            //操作属性的新增和修改
                            operateProperty(cmd.getPropertyList(), modelId);
                            response = APIResponse.success(0, "新增成功!");
                        } else {
                            response = APIResponse.failure(1, "新增失败!");
                        }
                    }
                }
                log.info("SchemaModelInformationServiceImpl.saveOrUpdateSchemaModelInformation,自定义模型列表新增或者修改的响应参数为:{}", JSONObject.toJSONString(response));
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("SchemaModelInformationServiceImpl.saveOrUpdateSchemaModelInformation,自定义模型列表新增或者修改的异常:", e);
        }
        return response;
    }

    /**
     * 操作属性的新增和修改
     *
     * @param propertyList 模型属性
     * @param modelId 模型id
     */
    public APIResponse operateProperty(List<SchemaModelProperty> propertyList, String modelId) {
        APIResponse response = new APIResponse();
        //保存或者更新属性的信息
        if (!CollectionUtils.isEmpty(propertyList)) {
            List<SchemaModelProperty> list = propertyList.stream().map(schemaModelProperty -> {
                SchemaModelProperty amp = new SchemaModelProperty();
                String id = schemaModelProperty.getId();
                if (CharSequenceUtil.isNotBlank(id)) {
                    schemaModelProperty.setUpdateTime(LocalDateTime.now());
                    if (ObjectUtil.isNotEmpty(UserInfoUtil.getUser())) {
                        schemaModelProperty.setUpdateUserId(String.valueOf(UserInfoUtil.getUser().getUserId()));
                    }
                } else {
                    id = IdUtil.simpleUUID();
                    schemaModelProperty.setId(id);
                    schemaModelProperty.setAmiId(modelId);
                    LocalDateTime localDateTime = LocalDateTime.now();
                    schemaModelProperty.setCreateTime(localDateTime);
                    schemaModelProperty.setUpdateTime(localDateTime);
                    if (ObjectUtil.isNotEmpty(UserInfoUtil.getUser())) {
                        schemaModelProperty.setCreateUserId(String.valueOf(UserInfoUtil.getUser().getUserId()));
                        schemaModelProperty.setUpdateUserId(String.valueOf(UserInfoUtil.getUser().getUserId()));
                    }
                }
                BeanUtils.copyProperties(schemaModelProperty, amp);
                return amp;
            }).collect(Collectors.toList());
            LambdaQueryWrapper<SchemaModelProperty> propertyWrapper = new LambdaQueryWrapper<>();
            propertyWrapper.eq(SchemaModelProperty::getAmiId, modelId);
            List<SchemaModelProperty> oldPropertyList = propertyService.list(propertyWrapper);
            if (!org.springframework.util.CollectionUtils.isEmpty(list)) {
                List<String> oldPropIdList = oldPropertyList.stream().map(SchemaModelProperty::getId).toList();
                if (!oldPropIdList.isEmpty()) {
                    List<String> idList = list.stream().map(SchemaModelProperty::getId).toList();
                    List<String> collectIdList = oldPropIdList.stream().filter(e -> !idList.contains(e)).toList();
                    propertyService.removeBatchByIds(collectIdList);
                }
                boolean b = propertyService.saveOrUpdateBatch(list);
                if (b) {
                    response = APIResponse.success(0, "保存成功!", modelId);
                } else {
                    response = APIResponse.failure(1, "保存失败!");
                }
            }
        }

        return response;
    }

    @Override
    public APIResponse deleteSchemaModelInformation(String ids) {
        APIResponse response = new APIResponse();
        try {
            log.info("SchemaModelInformationServiceImpl.deleteSchemaModelInformation,自定义模型列表删除的请求参数为:{}", ids);
            if (StrUtil.isNotBlank(ids)) {
                List<String> idList = StrUtil.split(ids, ",");
                boolean flag = this.removeByIds(idList);
                if (flag) {
                    List<String> pIds = CharSequenceUtil.split(ids, ",");
                    LambdaUpdateWrapper<SchemaModelProperty> qw = new LambdaUpdateWrapper<>();
                    qw.in(SchemaModelProperty::getAmiId, pIds);
                    propertyService.remove(qw); //批量删除属性信息
                    response = APIResponse.success(0, "删除成功!");
                } else {
                    response = APIResponse.failure(1, "删除失败!");

                }
            }
            log.info("SchemaModelInformationServiceImpl.deleteSchemaModelInformation,自定义模型列表删除的响应参数为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("SchemaModelInformationServiceImpl.deleteSchemaModelInformation,自定义模型列表删除异常:", e);
        }
        return response;
    }


}