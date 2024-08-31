package com.zb.kl.busi.model.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.model.entity.ModelRelation;
import com.zb.kl.busi.model.vo.ModelRelationVo;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;

import java.util.List;


/**
 * <p>
 * 关系（孪生体） 服务类
 * </p>
 *
 * @author qianyue
 * @since 2024-08-31 10:25:53
 */
public interface IModelRelationService extends IService<ModelRelation> {

    /**
     * 分页查询列表
     * @param modelRelation 查询条件,包括当前页数的key: page,以及每页显示的条数的key: size
     * @return
     */
    APIResponse<PageInfo<ModelRelation>> getModelRelationPageList(ModelRelationVo modelRelation);

    /**
     * 按条件查询列表
     * @param modelRelation 查询的数据的字段名和字段值
     * @return
     */
    APIResponse<List<ModelRelation>> getModelRelationList(ModelRelation modelRelation);

    /**
     * 根据id查询详情
     * @param id 主键id
     * @return
     */
    APIResponse<ModelRelation> getModelRelationDetailById(String id);

    /**
     * 新增或者更新
     * @param modelRelation 需要处理的对象
     * @return
     */
    APIResponse saveOrUpdateModelRelation(ModelRelation modelRelation);

    /**
     * 按条件进行删除
     * @param ids 主键id,多个之间用逗号分隔
     * @return
     */
    APIResponse deleteModelRelation(String ids);

    
}