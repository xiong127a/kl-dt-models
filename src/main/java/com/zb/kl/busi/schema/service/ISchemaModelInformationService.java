package com.zb.kl.busi.schema.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.schema.entity.SchemaModelInformation;
import com.zb.kl.busi.schema.vo.SchemaModelInformationVo;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;

import java.util.List;


/**
 * <p>
 * 自定义模型列表 服务类
 * </p>
 *
 * @author qianyue
 * @since 2024-09-13 14:22:05
 */
public interface ISchemaModelInformationService extends IService<SchemaModelInformation> {

    /**
     * 分页查询列表
     * @param schemaModelInformation 查询条件,包括当前页数的key: page,以及每页显示的条数的key: size
     * @return
     */
    APIResponse<PageInfo<SchemaModelInformation>> getSchemaModelInformationPageList(SchemaModelInformationVo schemaModelInformation);

    /**
     * 按条件查询列表
     * @param schemaModelInformation 查询的数据的字段名和字段值
     * @return
     */
    APIResponse<List<SchemaModelInformation>> getSchemaModelInformationList(SchemaModelInformation schemaModelInformation);

    /**
     * 根据id查询详情
     * @param id 主键id
     * @return
     */
    APIResponse<SchemaModelInformation> getSchemaModelInformationDetailById(String id);

    /**
     * 新增或者更新
     * @param schemaModelInformation 需要处理的对象
     * @return
     */
    APIResponse saveOrUpdateSchemaModelInformation(SchemaModelInformation schemaModelInformation);

    /**
     * 按条件进行删除
     * @param ids 主键id,多个之间用逗号分隔
     * @return
     */
    APIResponse deleteSchemaModelInformation(String ids);

    
}