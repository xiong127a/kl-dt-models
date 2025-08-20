package com.zb.kl.busi.model.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zb.kl.busi.model.entity.ModelInformation;
import com.zb.kl.busi.model.entity.ModelVisual;
import com.zb.kl.busi.model.mapper.ModelVisualMapper;
import com.zb.kl.busi.model.service.IModelInformationService;
import com.zb.kl.busi.model.service.IModelVisualService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zb.kl.busi.model.vo.ModelVisualVo;
import com.zb.kl.client.AssemblyClient;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.exception.GlobalException;
import com.zb.kl.kldtcommons.entity.dto.MinIoUploadResDTO;
import com.zb.kl.kldtcommons.utils.MinIoUtils;
import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * <p>
 * 组件管理-基础信息 服务实现类
 * </p>
 *
 * @author qianyue
 * @since 2025-08-04
 */
@Slf4j
@Service
@Transactional
public class ModelVisualServiceImpl extends ServiceImpl<ModelVisualMapper, ModelVisual> implements IModelVisualService {

    private String MARKDOWN_IMAGE = "markdown_image/";

    @Value("${minio.endpoint}")
    private String endpoint;
    @Value("${minio.visualBucketName}")
    private String visualBucketName;
    @Resource
    private MinIoUtils minIoUtils;
    @Resource
    private MinioClient minioClient;
    @Resource
    private AssemblyClient assemblyClient;
    @Resource
    private IModelInformationService informationService;

    @Override
    public IPage<ModelVisual> getPage(ModelVisualVo vo) {
        LambdaQueryWrapper<ModelVisual> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotEmpty(vo.getName())) {
            wrapper.like(ModelVisual::getName, vo.getName());
        }
        if (StrUtil.isNotEmpty(vo.getTwinCode())) {
            wrapper.eq(ModelVisual::getTwinCode, vo.getTwinCode());
        }
        if (StrUtil.isNotEmpty(vo.getModelId())) {
            wrapper.eq(ModelVisual::getModelId, vo.getModelId());
        }
        wrapper.orderByDesc(ModelVisual::getCreateTime);
        return this.page(new Page<>(vo.getCurrent(), vo.getSize()), wrapper);
    }

    @Override
    public APIResponse<Object> saveOrUpdateModelVisual(ModelVisualVo modelVisual) {
        APIResponse<Object> response = new APIResponse<>();
        MinIoUploadResDTO resFile = null;
        try{
            log.info("模型可视化保存或更新的请求参数为:{}", JSONObject.toJSONString(modelVisual));
            APIResponse<Object> checkResp = check(modelVisual);
            if (!ResponseCode.SUCCESS.getCode().equals(checkResp.getCode())) {
                return checkResp;
            }
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            if(StrUtil.isNotBlank(modelVisual.getId())){
                modelVisual.setUpdateTime(LocalDateTime.now().format(formatter));
                ModelVisual entity = this.getById(modelVisual.getId());
                if(modelVisual.getMultipartFile() != null && modelVisual.getMultipartFile().getSize() > 0){
                    if(StrUtil.isNotEmpty(entity.getFileUrl())){
                        String[] split = entity.getFileUrl().split(",");
                        if(split.length == 2){
                            minIoUtils.removeObject(visualBucketName, split[1]);
                        }
                        modelVisual.setFileUrl("");
                    }
                    resFile = minIoUtils.upload(modelVisual.getMultipartFile(), visualBucketName, MARKDOWN_IMAGE);
                    String path = modelVisual.getMultipartFile().getOriginalFilename() + "," + resFile.getMinFileName();
                    modelVisual.setFileUrl(path);
                }
            }else {
                modelVisual.setId(IdUtil.simpleUUID());
                modelVisual.setStatus(0);
                modelVisual.setDeleted(false);
//                modelTag.setCreatorId();
//                modelTag.setUpdaterId();
                modelVisual.setCreateTime(LocalDateTime.now().format(formatter));
                modelVisual.setUpdateTime(LocalDateTime.now().format(formatter));
                if(modelVisual.getMultipartFile() != null && modelVisual.getMultipartFile().getSize() > 0){
                    resFile = minIoUtils.upload(modelVisual.getMultipartFile(), visualBucketName, MARKDOWN_IMAGE);
                    String path = modelVisual.getMultipartFile().getOriginalFilename() + "," + resFile.getMinFileName();
                    modelVisual.setFileUrl(path);
                }
            }
            boolean flag = this.saveOrUpdate(modelVisual);
            if(flag){
                ModelVisual data = this.getById(modelVisual.getId());
                response=APIResponse.success(0,"成功!", data);
            }else {
                response=APIResponse.failure(1,"失败!");
            }
            log.info("模型可视化保存或更新的响应参数为:{}", JSONObject.toJSONString(response));
        }catch (Exception e){
            response=APIResponse.failure(1,"更新失败!");
            log.error("模型可视化保存或更新的异常:{}", e.getMessage());
        }
        return response;
    }

    private APIResponse<Object> check(ModelVisualVo modelVisual) {
        if (StrUtil.isBlank(modelVisual.getName())) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，名称[name]缺失！");
        }
        if (StrUtil.isEmpty(modelVisual.getModelId())) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，模型id[modelId]缺失！");
        }
        ModelInformation modelInformation = informationService.getById(modelVisual.getModelId());
        if (modelInformation == null) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，模型id[modelId]对应模型不存在！");
        }
//        if (modelVisual.getMultipartFile() == null) {
//            return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，请上传缩略图！");
//        }
        if (StrUtil.isEmpty(modelVisual.getKey())) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，组件Key缺失！");
        }
        APIResponse<Object> resp = APIResponse.success();
        LambdaQueryWrapper<ModelVisual> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ModelVisual::getModelId, modelVisual.getModelId());
        wrapper.eq(ModelVisual::getName, modelVisual.getName());
        List<ModelVisual> list = this.list(wrapper);
        if (list.size() > 1) {
            resp = APIResponse.failure(ResponseCode.FAILED.getCode(), "可视化[" + modelVisual.getName() + "]已存在，请更换！");
        }
        return resp;
    }

    @Override
    public APIResponse<Object> delete(String ids) {
        APIResponse<Object> response=new APIResponse<>();
        try{
            log.info("模型可视化删除的请求参数为:{}",ids);
            if(StrUtil.isNotBlank(ids)){
                List<String> idList = StrUtil.split(ids, ",");
                HashSet<String> modelIdSet = new HashSet<>();
                for (String id : idList) {
                    ModelVisual tmpVisual = this.getById(id);
                    if (tmpVisual == null) {
                        throw new GlobalException("删除失败！可视化[id:" + id + "]不存在！");
                    }
                    modelIdSet.add(tmpVisual.getModelId());
                }
                if (modelIdSet.size() != 1) {
                    return APIResponse.failure(1,"删除失败！集合中包含不同模型的可视化id！");
                }
                for (String id : idList) {
                    ModelVisual tmpVisual = this.getById(id);
                    if(StrUtil.isNotEmpty(tmpVisual.getFileUrl())){
                        String[] array = tmpVisual.getFileUrl().split(",");
                        String filePath = array[1];
                        minIoUtils.removeObject(visualBucketName, filePath);
                    }
                    if(StrUtil.isNotEmpty(tmpVisual.getImageName())){
                        List<String> imageNameList = StrUtil.split(tmpVisual.getImageName(), ',', -1, true, true);
                        for(String imageName : imageNameList){
                            String filePath = MARKDOWN_IMAGE + "/" + imageName;
                            minIoUtils.removeObject(visualBucketName, filePath);
                        }
                    }
                }
                boolean flag = this.removeByIds(idList);
                if(flag){
                    response = APIResponse.success(0,"删除成功!");
                }else {
                    response = APIResponse.failure(1,"删除失败!");
                }
            }
            log.info("模型可视化删除的响应参数为:{}", JSONObject.toJSONString(response));
        }catch (Exception e){
            response=APIResponse.failure(1,"删除失败!");
            log.error("模型可视化删除异常:{}", e.getMessage());
            throw new GlobalException(e.getMessage());
        }
        return response;
    }

    @Override
    public APIResponse<Object> detail(String id) {
        APIResponse<Object> response = APIResponse.failure();
        try {
            log.info("模型可视化详情的请求参数id为:{}", id);
            ModelVisual entity = null;
            if (StrUtil.isNotBlank(id)) {
                entity = this.getById(id);
                String entityStr = JSON.toJSONString(entity);
                ModelVisualVo vo = JSON.parseObject(entityStr, ModelVisualVo.class);
                if (StrUtil.isNotEmpty(vo.getFileUrl()) && vo.getFileUrl().contains(",")) {
                    String[] split = vo.getFileUrl().split(",");
                    vo.setImageUrl(endpoint + "/" + visualBucketName + "/" + split[1]);
                }
                response = APIResponse.success(vo);
                log.info("模型可视化详情的请求参数id为:{}", JSONObject.toJSONString(response));
            }
        } catch (Exception e) {
            log.error("模型可视化详情的请求异常,异常信息为:{}", e.getMessage());
            response = APIResponse.failure(1, "可视化详情异常！");
        }
        return response;
    }

    @Override
    public APIResponse<Object> sync(String id) {
        APIResponse<Object> response = APIResponse.failure();
        ModelVisual modelVisual = this.getById(id);
        if (modelVisual == null) {
            return response;
        }
        if (StrUtil.isEmpty(modelVisual.getModelId())) {
            return response;
        }
        ModelInformation modelInformation = informationService.getById(modelVisual.getModelId());
        if (modelInformation == null) {
            return response;
        }
        Map<String, Object> paramsMap = BeanUtil.beanToMap(modelVisual);
        paramsMap.put("twinCode", modelInformation.getCode());
        paramsMap.put("twinName", modelInformation.getName());
        paramsMap.put("status", 0);
        paramsMap.put("modelName", modelVisual.getName());
        String fileUrl = modelVisual.getFileUrl();
        if (StrUtil.isNotEmpty(fileUrl) && fileUrl.contains(",")) {
            String[] split = fileUrl.split(",");
//            Path filePath = Paths.get(endpoint, visualBucketName, split[1]);
//            File file = filePath.toFile();

//            StringBuilder sb = new StringBuilder();
//            sb.append(endpoint).append("/").append(visualBucketName).append("/").append(split[1]);
//            String string = sb.toString();
//            File file = new File(string);
//            paramsMap.put("multipartFile", file);

            try {
                // 从MinIO获取文件输入流
                InputStream inputStream = minioClient.getObject(
                        GetObjectArgs.builder()
                                .bucket(visualBucketName)
                                .object(split[1])
                                .build()
                );
                paramsMap.put("multipartFile", inputStreamToFile(inputStream, split[0]));
//                paramsMap.put("multipartFile", endpoint + "/" + visualBucketName + "/" + split[1]);
            } catch (Exception e) {
                log.error("从MinIO获取文件失败: {}", e.getMessage());
                return APIResponse.failure(1, "文件获取失败");
            }
        }
        APIResponse<Object> syncResp = assemblyClient.sync(paramsMap, true);
        if (ResponseCode.SUCCESS.getCode().equals(syncResp.getCode())) {
            modelVisual.setStatus(1);
            this.saveOrUpdate(modelVisual);
            return APIResponse.success();
        }
        return APIResponse.failure();
    }

    @Override
    public APIResponse<Object> cancel(String id) {
        APIResponse<Object> response = APIResponse.failure();
        ModelVisual modelVisual = this.getById(id);
        if (modelVisual == null) {
            return response;
        }
        APIResponse<Object> detailResp = assemblyClient.detail(id);
        if (ResponseCode.SUCCESS.getCode().equals(detailResp.getCode())) {
            JSONObject dataObj = (JSONObject) detailResp.getData();
            if (dataObj == null) {
                return APIResponse.failure(ResponseCode.FAILED.getCode(), "[取消失败] 该组件不存在！");
            }
            int status = dataObj.getIntValue("status");
            if (status == 1) {
                return APIResponse.failure(ResponseCode.FAILED.getCode(), "[取消失败] 该组件已发布！");
            }
            APIResponse<Object> cancelResp = assemblyClient.cancel(id);
            if (ResponseCode.SUCCESS.getCode().equals(cancelResp.getCode())) {
                modelVisual.setStatus(0);
                this.saveOrUpdate(modelVisual);
                return APIResponse.success();
            }
        }
        return APIResponse.failure();
    }

    @Override
    public String uploadMarkdownImage(MultipartFile multipartFile, String id) {
        if(multipartFile == null || multipartFile.getSize() <= 0){
            throw new RuntimeException("上传图片不能为null");
        }
        MinIoUploadResDTO resFile = null;
        try{
            // 上传图片
            resFile = minIoUtils.upload(multipartFile, visualBucketName, MARKDOWN_IMAGE);
            String[] arrayData = resFile.getMinFileName().split("/");
            String imageName = arrayData[arrayData.length - 1];
            // 更新组件markdown图片名称
            ModelVisual entity = this.getById(id);
            List<String> imageNameList;
            if(StrUtil.isNotEmpty(entity.getImageName())){
                imageNameList = StrUtil.split(entity.getImageName(), ',', -1, true, true);
            }else{
                imageNameList = new ArrayList<>();
            }
            imageNameList.add(imageName);
            String imageNames = CollUtil.join(imageNameList, ",");
            LambdaUpdateWrapper<ModelVisual> wrapper = new LambdaUpdateWrapper<>();
            wrapper.eq(ModelVisual::getId, id);
            wrapper.set(ModelVisual::getImageName, imageNames);
            this.update(wrapper);
            // 返回图片地址
            return endpoint + "/" +
                    visualBucketName + "/" +
                    MARKDOWN_IMAGE +
                    imageName;
        }catch (Exception e){
            if(resFile != null){
                minIoUtils.removeObject(visualBucketName, resFile.getMinFileName());
            }
            throw new RuntimeException("上传图片异常");
        }
    }

    @Override
    public void downloadMarkdownImage(String imageName, HttpServletResponse response) {
        String filePath = MARKDOWN_IMAGE + "/" + imageName;
        minIoUtils.download(response, visualBucketName, filePath);
    }

    @Override
    public void removeMarkdownImage(String id, String imageName) {
        String filePath = MARKDOWN_IMAGE + "/" + imageName;
        minIoUtils.removeObject(visualBucketName, filePath);

        // 更新组件markdown图片名称
        ModelVisual entity = this.getById(id);
        List<String> imageNameList = new ArrayList<>();
        if(StrUtil.isNotEmpty(entity.getImageName())){
            imageNameList = StrUtil.split(entity.getImageName(), ',', -1, true, true);
        }
        imageNameList.remove(imageName);
        String imageNames = CollUtil.join(imageNameList, ",");
        LambdaUpdateWrapper<ModelVisual> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(ModelVisual::getId, id);
        wrapper.set(ModelVisual::getImageName, imageNames);
        this.update(wrapper);
    }

    // 添加辅助方法将InputStream转换为文件
    private File inputStreamToFile(InputStream inputStream, String fileName) throws IOException {
        // 创建临时文件
        File tempFile = File.createTempFile("visual_", "__" + fileName);

        try (inputStream; FileOutputStream outputStream = new FileOutputStream(tempFile)) {
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
        }

        return tempFile;
    }

    private String getImageUrl(String imageName) {
        return endpoint + "/" +
                visualBucketName + "/" +
                MARKDOWN_IMAGE +
                imageName;
    }
}
