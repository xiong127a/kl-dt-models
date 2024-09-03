package com.zb.kl.client;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.busi.abilityCenter.vo.AbilityCenterVo;
import com.zb.kl.busi.abilityCenter.vo.QueryAbilityCenterVo;
import com.zb.kl.busi.abilityCenter.vo.SaveAbilityCenterVo;
import com.zb.kl.common.Constants;
import com.zb.kl.common.PageInfo;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.config.MinioComponent;
import com.zb.kl.config.MinioConfig;
import com.zb.kl.exception.GlobalException;
import com.zb.kl.kldtcommons.entity.dto.MinIoUploadResDTO;
import com.zb.kl.kldtcommons.utils.HttpClient;
import com.zb.util.ObjectValue.GetDataByObjectUtill;
import com.zb.util.http.Httpclient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * <p>
 * 能力中心客户端
 * </p>
 *
 * @author gxc
 * @since 2024-03-13 14:40:27
 */
@Slf4j
@Component
public class ProjectClient {

    @Value("${app.http.builder-find-project-page-url}")
    private String projectListUrl;
    @Value("${app.http.builder-save-project-url}")
    private String projectSaveUrl;
    @Value("${app.http.builder-update-project-url}")
    private String projectUpdateUrl;
    @Value("${app.http.builder-delete-project-url}")
    private String projectDeleteUrl;

    @Resource
    private MinioComponent minioComponent;

    @Resource
    private MinioConfig minioConfig;


    @Autowired
    private ObjectMapper objectMapper;

    /**
     * 调用外部接口
     *
     * @return Httpclient
     */
    private Httpclient httpclient() {
        return new Httpclient(new HashMap<>());
    }


    /**
     * 分页查询能力中心列表
     * @param query 查询条件
     * @return 能力对象列表
     */
    public PageInfo<AbilityCenterVo> findAbilityCenterPage(QueryAbilityCenterVo query) {
        try {

            log.info("ProjectClient.AbilityCenterPage,分页查询能力中心列表接口请求参数:{}", JSON.toJSONString(query));
            String url = projectListUrl+ "?pageSize=" + query.getPageSize() + "&pageNo=" + query.getPageNo();
            if (StringUtils.isNotEmpty(query.getProjectName())) {
                url = url + "&projectName=" + query.getProjectName();
            }
            if (StringUtils.isNotEmpty(query.getIds())) {
                url = url + "&ids=" + query.getIds();
            }
            if (StringUtils.isNotEmpty(query.getCodes())) {
                url = url + "&codes=" + query.getCodes();
            }
            String result = httpclient().get(url);
            log.info("abilityCenterPage.result:{}", result);
            if (CharSequenceUtil.isNotBlank(result)) {
                JSONObject responseJson = JSON.parseObject(result);

                String invokeResMsg = GetDataByObjectUtill.getStringToObject(responseJson, "msg");
                String invokeResCode = GetDataByObjectUtill.getStringToObject(responseJson, "code");
                if (ObjectUtil.isEmpty(responseJson) || !Objects.equals(ResponseCode.SUCCESS.getCode().toString(), invokeResCode)) {
                    log.error("调用接口失败!响应码为:{},错误原因为:{}", invokeResCode, invokeResMsg);
                    throw new GlobalException("分页查询能力中心列表失败" + result);
                }

                return this.objectMapper.readValue(responseJson.getString("data"), new TypeReference<PageInfo<AbilityCenterVo>>() {
                });
            }
        } catch (Exception e) {
            log.error("查询能力中心列表失败!", e);
            throw new GlobalException("查询能力中心列表失败");
        }
        return null;

    }

    /**
     * 保存或更新能力中心
     * @param abilityCenterVo 能力中心保存对象
     */
    public void saveAbilityCenter(SaveAbilityCenterVo abilityCenterVo) {

        String code = abilityCenterVo.getCode();
        String projectName = abilityCenterVo.getProjectName();
        String description = abilityCenterVo.getDescription();

        Map<String, Object> param = new HashMap<>();
        MultipartFile multipartFile = abilityCenterVo.getMultipartFile();
        if(multipartFile != null && multipartFile.getSize() > 0){
            try {
                String fileName = multipartFile.getOriginalFilename();
                log.info("上传图片 :{}", fileName);
                // 上传
                MinIoUploadResDTO resFile = minioComponent.upload(multipartFile, minioConfig.getBucketName(), Constants.MINIO_BUCKET_FILE_PATH);
                String path = fileName+","+resFile.getMinFileName();
                log.info("图片地址 :{}", path);
                param.put("fileName", path);
            }catch (Exception e){
                throw new GlobalException("图片上传失败！");
            }
        }

        String requestUrl;
        if (StrUtil.isNotEmpty(code) && StrUtil.isNotEmpty(projectName)) {
            param.put("code", code);
            param.put("projectName", projectName);
            param.put("description", description);
            requestUrl = projectUpdateUrl;
        } else if (StrUtil.isNotEmpty(projectName)) {
            param.put("projectName", projectName);
            param.put("description", description);
            requestUrl = projectSaveUrl;
        } else {
            throw new GlobalException("参数错误！");
        }
        String result = httpclient().postJSON(requestUrl, param);
        log.info("saveAbilityCenter.result:{}", result);
        if (CharSequenceUtil.isNotBlank(result)) {
            JSONObject responseJson = JSON.parseObject(result);

            String invokeResMsg = GetDataByObjectUtill.getStringToObject(responseJson, "msg");
            String invokeResCode = GetDataByObjectUtill.getStringToObject(responseJson, "code");
            if (ObjectUtil.isEmpty(responseJson) || !Objects.equals(ResponseCode.SUCCESS.getCode().toString(), invokeResCode)) {
                log.error("调用接口失败!响应码为:{},错误原因为:{}", invokeResCode, invokeResMsg);
                throw new GlobalException(invokeResMsg);
            }
        }
    }

    /**
     * 删除能力中心
     * @param id 能力中心id
     */
    public void deleteAbilityCenter(String id ) {

        log.info("ProjectClient.deleteAbilityCenter,删除能力中心接口请求参数id:{}", id);
        Map<String, Object> param = new HashMap<>();
        String result = httpclient().get(projectDeleteUrl+"?id="+id);
        log.info("deleteAbilityCenter.result:{}", result);
        if (CharSequenceUtil.isNotBlank(result)) {
            JSONObject responseJson = JSON.parseObject(result);

            String invokeResMsg = GetDataByObjectUtill.getStringToObject(responseJson, "msg");
            String invokeResCode = GetDataByObjectUtill.getStringToObject(responseJson, "code");
            if (ObjectUtil.isEmpty(responseJson) || !Objects.equals(ResponseCode.SUCCESS.getCode().toString(), invokeResCode)) {
                log.error("删除能力中心失败!响应码为:{},错误原因为:{}", invokeResCode, invokeResMsg);
                throw new GlobalException(invokeResMsg);
            }
        }


    }
}
