package com.zb.kl.busi.model.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.busi.model.entity.ModelInformation;
import com.zb.kl.busi.model.mapper.ModelInformationMapper;
import com.zb.kl.busi.model.service.IModelInformationService;
import com.zb.kl.busi.model.vo.ModelInformationVo;
import com.zb.kl.client.BuilderTwinningClient;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.config.MinioComponent;
import com.zb.kl.config.MinioConfig;
import com.zb.kl.constant.DefaultImageConst;
import com.zb.kl.enumerate.TwinningStatus;
import com.zb.kl.kldtmetadata.metadata.TwinningDefinition;
import com.zb.kl.kldtmetadata.types.ModelType;
import com.zb.kl.kldtmetadata.types.OriginType;
import com.zb.kl.util.ImageUtil;
import com.zb.kl.util.tree.Node;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.MimeTypeUtils;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * <p>
 * 模型（孪生体、数字模型）表 服务实现类
 * </p>
 *
 * @author qianyue
 * @since 2024-08-26 11:15:32
 */
@Slf4j
@Service
@Transactional
public class ModelInformationServiceImpl extends ServiceImpl<ModelInformationMapper, ModelInformation> implements IModelInformationService {

    @Autowired
    private  ObjectMapper objectMapper;
    @Resource
    private MinioComponent minioComponent;
    @Resource
    private MinioConfig minioConfig;
    @Resource
    private BuilderTwinningClient twinningClient;

    @Override
    public APIResponse<List<ModelInformation>> getModelInformationList(ModelInformation modelInformation){
        APIResponse<List<ModelInformation>> response=new APIResponse<>();
        try{
            log.info("ModelInformationServiceImpl.getModelInformationList,模型（孪生体、数字模型）表查询列表的请求参数为:{}",JSONObject.toJSONString(modelInformation));
            List<ModelInformation> list=new ArrayList<>();
            if(ObjectUtil.isNotEmpty(modelInformation)){
                Map<String, Object> map = objectMapper.convertValue(modelInformation, new TypeReference<Map<String, Object>>() {
                });
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue())).collect(Collectors.toMap(k -> StrUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                list = this.listByMap(columnMap);
                response=APIResponse.success(list);
            }
            log.info("ModelInformationServiceImpl.getModelInformationList,模型（孪生体、数字模型）表查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("ModelInformationServiceImpl.getModelInformationList,模型（孪生体、数字模型）表查询列表异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse<IPage<ModelInformation>> getModelInformationPageList(String parentId, String search, long current, long size){
        APIResponse<IPage<ModelInformation>> response = new APIResponse<>();
        try{
            log.info("ModelInformationServiceImpl.getModelInformationPageList,模型（孪生体、数字模型）表分页查询列表的请求参数为:{}，{}，{}", search, current, size);
            IPage<ModelInformation> page = null;
            LambdaQueryWrapper<ModelInformation> wrapper = new LambdaQueryWrapper<>();
            if (StrUtil.isNotEmpty(search)) {
                wrapper.like(ModelInformation::getName, search).or();
                wrapper.like(ModelInformation::getCode, search).or();
                wrapper.like(ModelInformation::getDescription, search);
            }
            wrapper.eq(ModelInformation::getParentId, parentId);
            page = this.page(new Page<>(current, size), wrapper);
            response=APIResponse.success(page);
            log.info("ModelInformationServiceImpl.getModelInformationPageList,模型（孪生体、数字模型）表分页查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            log.error("ModelInformationServiceImpl.getModelInformationPageList,模型（孪生体、数字模型）表分页查询列表的异常:",e);
        }
        return response;
    }

    public APIResponse<TwinningDefinition> getModelInformationDefinitionDetailById(String id) {
        APIResponse<TwinningDefinition> response = new APIResponse<>();
        try {
            log.info("ModelInformationServiceImpl.getModelInformationBuildDetailById,模型（孪生体、数字模型）的构建定义详情的请求参数id为:{}", id);
            TwinningDefinition detail = twinningClient.detail(id);
            response = APIResponse.success(detail);
            log.info("ModelInformationServiceImpl.getModelInformationBuildDetailById,模型（孪生体、数字模型）的构建定义详情的请求参数id为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            log.error("ModelInformationServiceImpl.getModelInformationBuildDetailById,模型（孪生体、数字模型）的构建定义详情的请求异常,异常信息为:{}", e.getMessage());
            response = APIResponse.failure(1, "获取模型定义详情失败！");
        }
        return response;
    }

    @Override
    public APIResponse<ModelInformation> getModelInformationDetailById(String id) {
        APIResponse<ModelInformation> response = new APIResponse<>();
        try {
            log.info("ModelInformationServiceImpl.getModelInformationDetailById,模型（孪生体、数字模型）表的详情的请求参数id为:{}", id);
            ModelInformation modelInformation = new ModelInformation();
            if (StrUtil.isNotBlank(id)) {
                modelInformation=this.getById(id);
            }
            response = APIResponse.success(modelInformation);
            log.info("ModelInformationServiceImpl.getModelInformationDetailById,模型（孪生体、数字模型）表的详情的请求参数id为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("ModelInformationServiceImpl.getModelInformationDetailById,模型（孪生体、数字模型）表的详情的请求异常,异常信息为:{}", e);
            response = APIResponse.failure(1, e.getMessage());
        }
        return response;
    }


    @Override
    public APIResponse<Object> saveOrUpdateModelInformation(ModelInformationVo modelInformationVo){
        APIResponse<Object> response=new APIResponse<>();
        try{
            log.info("ModelInformationServiceImpl.saveOrUpdateModelInformation,模型（孪生体、数字模型）表新增或者修改的请求参数为:{}", JSONObject.toJSONString(modelInformationVo));
            APIResponse<Object> checkResponse = checkModelInformation(modelInformationVo);
            if (!Objects.equals(ResponseCode.SUCCESS.getCode(), checkResponse.getCode())) {
                return checkResponse;
            }
            //保存图片到MinIO
            ModelInformation modelInformation = new ModelInformation();
            if (StrUtil.isNotEmpty(modelInformationVo.getId())) {
                modelInformation = this.getById(modelInformationVo.getId());
                modelInformation.setName(modelInformationVo.getName());
                modelInformation.setCode(modelInformationVo.getCode());
                modelInformation.setDescription(modelInformationVo.getDescription());
                modelInformation.setParentId(modelInformationVo.getParentId());
                modelInformation.setStatus(TwinningStatus.SAVE.getCode() + "");
                modelInformation.setOrdinal(modelInformationVo.getOrdinal());
                modelInformation.setUpdaterId("");
                modelInformation.setUpdateTime(LocalDateTime.now());
                // 重新保存时删除MinIO图片
                minioComponent.removeObject(minioConfig.getBucketName(), modelInformation.getIcon());
            } else {
                modelInformation.setId(IdUtil.simpleUUID());
                modelInformation.setName(modelInformationVo.getName());
                modelInformation.setCode(modelInformationVo.getCode());
                modelInformation.setDescription(modelInformationVo.getDescription());
                modelInformation.setParentId(modelInformationVo.getParentId());
                modelInformation.setStatus(TwinningStatus.SAVE.getCode() + "");
                modelInformation.setUrl(modelInformationVo.getUrl());
                modelInformation.setIcon(IdUtil.simpleUUID() + ".png");
                modelInformation.setOrdinal(modelInformationVo.getOrdinal());
                modelInformation.setModelType(ModelType.DigitalTwin.name());
                modelInformation.setOriginType(OriginType.UserDef.name());
                modelInformation.setDeleted(false);
                modelInformation.setCreatorId("");
                modelInformation.setUpdaterId("");
                modelInformation.setCreateTime(LocalDateTime.now());
                modelInformation.setUpdateTime(LocalDateTime.now());
            }
            String iconStr = modelInformationVo.getIconStr();
            if (StrUtil.isEmpty(iconStr)) {
                // 添加孪生体默认图片
                iconStr = DefaultImageConst.DEFAULT_IMG_TWINNING;
            }
            minioComponent.putObject(minioConfig.getBucketName(), modelInformation.getIcon(), ImageUtil.toInputStream(iconStr), MimeTypeUtils.IMAGE_PNG.getType());
            String iconUrl = minioComponent.getObjectURL(minioConfig.getBucketName(), modelInformation.getIcon());
            modelInformation.setUrl(iconUrl);
            boolean flag = this.saveOrUpdate(modelInformation);
            if(flag){
                response= APIResponse.success(0,"成功!");
            }else {
                response=APIResponse.failure(1,"失败!");
            }
            log.info("ModelInformationServiceImpl.saveOrUpdateModelInformation,模型（孪生体、数字模型）表新增或者修改的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            log.error("ModelInformationServiceImpl.saveOrUpdateModelInformation,模型（孪生体、数字模型）表新增或者修改的异常:",e);
        }
        return response;
    }

    private APIResponse<Object> checkModelInformation(ModelInformationVo modelInformationVo) {
        // 检查parentId是否填写
        if (StrUtil.isEmpty(modelInformationVo.getParentId())) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，[parentId]缺失！");
        }
        // 检查code是否填写
        if (StrUtil.isEmpty(modelInformationVo.getCode())) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，[code]缺失！");
        }
        // 检查code是否重复
        LambdaQueryWrapper<ModelInformation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ModelInformation::getCode, modelInformationVo.getCode());
        List<ModelInformation> list = this.list(wrapper);
        if (!list.isEmpty()) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，编码[code]已存在！");
        }
        // 检查默认图片
//        if (StrUtil.isEmpty(modelInformationVo.getIconStr())) {
//            return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，图片[iconStr]缺失！");
//        }
        return APIResponse.success();
    }

    @Override
    public APIResponse<String> deleteModelInformation(String ids) {
        APIResponse<String> response=new APIResponse<>();
        try{
            log.info("ModelInformationServiceImpl.deleteModelInformation,模型（孪生体、数字模型）表删除的请求参数为:{}",ids);
            if(StrUtil.isNotBlank(ids)){
                List<String> idList = StrUtil.split(ids, ",");
                boolean flag = this.removeByIds(idList);
                // TODO 需要删除属性、服务、订阅、事件、关系等，且需发布更新
                if(flag){
                    response=APIResponse.success(0,"删除成功!");
                }else {
                    response=APIResponse.failure(1,"删除失败!");

                }
            }
            log.info("ModelInformationServiceImpl.deleteModelInformation,模型（孪生体、数字模型）表删除的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            log.error("ModelInformationServiceImpl.deleteModelInformation,模型（孪生体、数字模型）表删除异常:",e);
        }
        return response;
    }

    private List<Node> getTreeNode2(String id) {
        LambdaQueryWrapper<ModelInformation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ModelInformation::getParentId, id);
        wrapper.orderByAsc(ModelInformation::getOrdinal);
        List<ModelInformation> modelInformationList = this.list(wrapper);
        List<Node> nodeList = modelInformationList.stream().map( e -> Node.builder()
                .id(e.getId())
                .label(e.getName())
                .name(e.getName())
                .code(e.getCode())
                .parentNodeId(e.getParentId())
                .orderNum(e.getOrdinal())
                .checked(true)
                .build()).toList();
        for (Node node : nodeList) {
            List<Node> tempNodeList = getTreeNode2(node.getId());
            node.setChildren(tempNodeList);
        }
        return nodeList;
    }

    @Override
    public APIResponse<List<Node>> getTreeNode(String id) {
        APIResponse<List<Node>> response = new APIResponse<>();
        try{
            log.info("ModelInformationServiceImpl.getTreeNode,孪生体管理的树形菜单加载的请求参数id为:{}", id);
//            if (StrUtil.isEmpty(id)) {
//                id = "c0771e783a83473c9d2bf1b627c9cc99";
//            }
            List<Node> list = getTreeNode2(id);
            response = APIResponse.success(list);
            log.info("ModelInformationServiceImpl.getTreeNode,孪生体管理的树形菜单加载的响应参数为:{}", JSON.toJSONString(response));
        }catch (Exception e){
            response=APIResponse.failure(1, "失败！");
            log.error("ModelInformationServiceImpl.getTreeNode,孪生体管理的树形菜单加载异常:", e);
        }
        return response;
    }

    @Override
    public APIResponse<Object> release() {
        System.out.println("发布成功了！");
        return APIResponse.success();
    }
}