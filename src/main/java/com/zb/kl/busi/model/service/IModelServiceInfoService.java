package com.zb.kl.busi.model.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.model.entity.ModelServiceInfo;
import com.zb.kl.busi.model.vo.ModelServiceInfoVo;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;

import java.util.List;


/**
 * <p>
 * 模型（孪生体、数字模型等）服务参数（输入） 服务类
 * </p>
 *
 * @author qianyue
 * @since 2024-08-29 14:27:47
 */
public interface IModelServiceInfoService extends IService<ModelServiceInfo> {

    /**
     * 分页查询列表
     * @param modelServiceInfo 查询条件,包括当前页数的key: page,以及每页显示的条数的key: size
     * @return
     */
    APIResponse<PageInfo<ModelServiceInfo>> getModelServiceInfoPageList(ModelServiceInfoVo modelServiceInfo);

    /**
     * 按条件查询列表
     * @param modelServiceInfo 查询的数据的字段名和字段值
     * @return
     */
    APIResponse<List<ModelServiceInfo>> getModelServiceInfoList(ModelServiceInfo modelServiceInfo);

    /**
     * 根据id查询详情
     * @param id 主键id
     * @return
     */
    APIResponse<ModelServiceInfo> getModelServiceInfoDetailById(String id);

    /**
     * 新增或者更新
     * @param modelServiceInfo 需要处理的对象
     * @return
     */
    APIResponse saveOrUpdateModelServiceInfo(ModelServiceInfo modelServiceInfo);

    /**
     * 按条件进行删除
     * @param ids 主键id,多个之间用逗号分隔
     * @return
     */
    APIResponse deleteModelServiceInfo(String ids);

    /**
     * 根据服务id删除服务信息（参数）
     * @param serviceId 服务id
     * @return 是否删除
     */
    boolean deleteByServiceId(String serviceId);

    /**
     * 根据服务id查询服务参数详情
     * @param serviceId 服务id
     * @return 服务参数详情
     */
    List<ModelServiceInfo> listByServiceId(String serviceId);
}