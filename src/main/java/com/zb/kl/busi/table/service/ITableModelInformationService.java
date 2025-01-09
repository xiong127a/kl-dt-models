package com.zb.kl.busi.table.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.table.entity.TableModelInformation;
import com.zb.kl.busi.table.vo.TableModelInformationVo;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;

import java.util.List;


/**
 * <p>
 * table_model_information 服务类
 * </p>
 *
 * @author qianyue
 * @since 2024-12-27 16:07:47
 */
public interface ITableModelInformationService extends IService<TableModelInformation>, IBaseModelService<TableModelInformation> {

    /**
     * 分页查询列表
     * @param tableModelInformation 查询条件,包括当前页数的key: page,以及每页显示的条数的key: size
     * @return 响应
     */
    APIResponse<PageInfo<TableModelInformation>> getTableModelInformationPageList(TableModelInformationVo tableModelInformation);

    /**
     * 按条件查询列表
     * @param tableModelInformation 查询的数据的字段名和字段值
     * @return 响应
     */
    APIResponse<List<TableModelInformation>> getTableModelInformationList(TableModelInformation tableModelInformation);

    /**
     * 根据id查询详情
     * @param id 主键id
     * @return 响应
     */
    APIResponse<TableModelInformationVo> getTableModelInformationDetailById(String id);

    /**
     * 新增或者更新
     * @param modelInformationVo 需要处理的对象
     * @return 响应
     */
    APIResponse<Object> saveOrUpdateTableModelInformation(TableModelInformationVo modelInformationVo);

    /**
     * 按条件进行删除
     * @param ids 主键id,多个之间用逗号分隔
     * @return 响应
     */
    APIResponse<Object> deleteTableModelInformation(String ids);

    
}