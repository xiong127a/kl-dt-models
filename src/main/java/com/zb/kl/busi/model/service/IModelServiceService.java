package com.zb.kl.busi.model.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.model.entity.ModelService;
import com.zb.kl.busi.model.vo.ModelServiceVo;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;

import java.util.List;


/**
 * <p>
 * 服务（孪生体、数字模型等） 服务类
 * </p>
 *
 * @author qianyue
 * @since 2024-08-29 14:26:31
 */
public interface IModelServiceService extends IService<ModelService> {

    /**
     * 分页查询列表
     * @param modelService 查询条件,包括当前页数的key: page,以及每页显示的条数的key: size
     * @return 列表
     */
    APIResponse<PageInfo<ModelService>> getModelServicePageList(ModelServiceVo modelService);

    /**
     * 按条件查询列表
     * @param modelService 查询的数据的字段名和字段值
     * @return 列表
     */
    APIResponse<List<ModelService>> getModelServiceList(ModelService modelService);

    /**
     * 根据id查询详情
     * @param id 主键id
     * @return 详情信息
     */
    APIResponse<ModelServiceVo> getModelServiceDetailById(String id);

    /**
     * 新增或者更新
     * @param modelServiceVo 需要处理的对象
     * @return 是否成功
     */
    APIResponse<Object> saveOrUpdateModelService(ModelServiceVo modelServiceVo);

    /**
     * 按条件进行删除
     * @param ids 主键id,多个之间用逗号分隔
     * @return 是否成功
     */
    APIResponse<Object> deleteModelService(String ids);

    
}