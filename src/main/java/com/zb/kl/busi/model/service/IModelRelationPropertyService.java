package com.zb.kl.busi.model.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.model.entity.ModelRelationProperty;
import com.zb.kl.busi.model.vo.ModelRelationPropertyVo;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;

import java.util.List;


/**
 * <p>
 * 关系（孪生体）属性 服务类
 * </p>
 *
 * @author qianyue
 * @since 2024-08-31 10:26:26
 */
public interface IModelRelationPropertyService extends IService<ModelRelationProperty> {

    /**
     * 分页查询列表
     * @param modelRelationProperty 查询条件,包括当前页数的key: page,以及每页显示的条数的key: size
     * @return
     */
    APIResponse<PageInfo<ModelRelationProperty>> getModelRelationPropertyPageList(ModelRelationPropertyVo modelRelationProperty);

    /**
     * 按条件查询列表
     * @param modelRelationProperty 查询的数据的字段名和字段值
     * @return
     */
    APIResponse<List<ModelRelationProperty>> getModelRelationPropertyList(ModelRelationProperty modelRelationProperty);

    /**
     * 根据id查询详情
     * @param id 主键id
     * @return
     */
    APIResponse<ModelRelationProperty> getModelRelationPropertyDetailById(String id);

    /**
     * 新增或者更新
     * @param modelRelationProperty 需要处理的对象
     * @return
     */
    APIResponse saveOrUpdateModelRelationProperty(ModelRelationProperty modelRelationProperty);

    /**
     * 按条件进行删除
     * @param ids 主键id,多个之间用逗号分隔
     * @return
     */
    APIResponse deleteModelRelationProperty(String ids);

    /**
     * 根据关系id删除模型关系属性
     * @param relationId 关系id
     * @return 是否删除
     */
    boolean deleteByRelationId(String relationId);

    /**
     * 根据关系id查询该关系的所有属性
     * @param relationId 关系id
     * @param isAsc 是否升序
     * @return 关系的所有属性
     */
    List<ModelRelationProperty> listByRelationId(String relationId, boolean isAsc);
}