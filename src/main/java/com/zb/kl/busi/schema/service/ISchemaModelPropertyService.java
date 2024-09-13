package com.zb.kl.busi.schema.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.schema.entity.SchemaModelProperty;
import com.zb.kl.busi.schema.vo.SchemaModelPropertyVo;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;

import java.util.List;


/**
 * <p>
 * 自定义模型中的模型定义表 服务类
 * </p>
 *
 * @author qianyue
 * @since 2024-09-13 14:26:44
 */
public interface ISchemaModelPropertyService extends IService<SchemaModelProperty> {

    /**
     * 分页查询列表
     * @param schemaModelProperty 查询条件,包括当前页数的key: page,以及每页显示的条数的key: size
     * @return
     */
    APIResponse<PageInfo<SchemaModelProperty>> getSchemaModelPropertyPageList(SchemaModelPropertyVo schemaModelProperty);

    /**
     * 按条件查询列表
     * @param schemaModelProperty 查询的数据的字段名和字段值
     * @return
     */
    APIResponse<List<SchemaModelProperty>> getSchemaModelPropertyList(SchemaModelProperty schemaModelProperty);

    /**
     * 根据id查询详情
     * @param id 主键id
     * @return
     */
    APIResponse<SchemaModelProperty> getSchemaModelPropertyDetailById(String id);

    /**
     * 新增或者更新
     * @param schemaModelProperty 需要处理的对象
     * @return
     */
    APIResponse saveOrUpdateSchemaModelProperty(SchemaModelProperty schemaModelProperty);

    /**
     * 按条件进行删除
     * @param ids 主键id,多个之间用逗号分隔
     * @return
     */
    APIResponse deleteSchemaModelProperty(String ids);

    
}