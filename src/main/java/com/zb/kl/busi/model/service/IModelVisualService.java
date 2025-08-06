package com.zb.kl.busi.model.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zb.kl.busi.model.entity.ModelVisual;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.model.vo.ModelVisualVo;
import com.zb.kl.common.APIResponse;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;

/**
 * <p>
 * 组件管理-基础信息 服务类
 * </p>
 *
 * @author qianyue
 * @since 2025-08-04
 */
public interface IModelVisualService extends IService<ModelVisual> {

    IPage<ModelVisual> getPage(ModelVisualVo vo);

    APIResponse<Object> saveOrUpdateModelVisual(ModelVisualVo modelVisual);

    APIResponse<Object> delete(String ids);

    APIResponse<ModelVisual> detail(String id);

    APIResponse<Object> sync(String id);

    APIResponse<Object> cancel(String id);

    String uploadMarkdownImage(MultipartFile multipartFile, String id);

    void downloadMarkdownImage(String imageName, HttpServletResponse response);

    void removeMarkdownImage(String id, String imageName);
}
