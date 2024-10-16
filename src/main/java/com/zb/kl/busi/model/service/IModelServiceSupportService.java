package com.zb.kl.busi.model.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.model.entity.ModelServiceSupport;
import com.zb.kl.busi.model.vo.ModelServiceSupportVo;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;

import java.util.List;


/**
 * <p>
 * 模型（孪生体、数字模型等）服务支撑表 服务类
 * </p>
 *
 * @author qianyue
 * @since 2024-09-20 16:11:28
 */
public interface IModelServiceSupportService extends IService<ModelServiceSupport> {

    /**
     * 分页查询列表
     * @param modelServiceSupport 查询条件,包括当前页数的key: page,以及每页显示的条数的key: size
     * @return
     */
    APIResponse<PageInfo<ModelServiceSupport>> getModelServiceSupportPageList(ModelServiceSupportVo modelServiceSupport);

    /**
     * 按条件查询列表
     * @param modelServiceSupport 查询的数据的字段名和字段值
     * @return
     */
    APIResponse<List<ModelServiceSupport>> getModelServiceSupportList(ModelServiceSupport modelServiceSupport);

    /**
     * 根据id查询详情
     * @param id 主键id
     * @return
     */
    APIResponse<ModelServiceSupport> getModelServiceSupportDetailById(String id);

    /**
     * 根据服务id和能力code查询支撑列表
     * @param serviceId 服务id
     * @param abilityCode 能力code
     * @return 支撑列表
     */
    List<ModelServiceSupport> listByCondition(String serviceId, String abilityCode);

    /**
     * 新增或者更新
     * @param modelServiceSupport 需要处理的对象
     * @return
     */
    APIResponse saveOrUpdateModelServiceSupport(ModelServiceSupport modelServiceSupport);

    /**
     * 按条件进行删除
     * @param ids 主键id,多个之间用逗号分隔
     * @return
     */
    APIResponse deleteModelServiceSupport(String ids);

    /**
     * 根据服务id删除所有服务支撑数据（能力相关）
     * @param serviceId 服务id
     * @return 是否删除
     */
    boolean deleteByServiceId(String serviceId);
}