package com.zb.kl.busi.table.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.table.entity.TableModelServiceParam;
import com.zb.kl.busi.table.vo.TableModelServiceParamVo;

import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;

import java.util.List;


/**
 * <p>
 * table_model_service_param 服务类
 * </p>
 *
 * @author qianyue
 * @since 2024-12-27 16:10:07
 */
public interface ITableModelServiceParamService extends IService<TableModelServiceParam> {

    /**
     * 分页查询列表
     * @param tableModelServiceParam 查询条件,包括当前页数的key: page,以及每页显示的条数的key: size
     * @return 响应
     */
    APIResponse<PageInfo<TableModelServiceParam>> getTableModelServiceParamPageList(TableModelServiceParamVo tableModelServiceParam);

    /**
     * 按条件查询列表
     * @param tableModelServiceParam 查询的数据的字段名和字段值
     * @return 响应
     */
    APIResponse<List<TableModelServiceParam>> getTableModelServiceParamList(TableModelServiceParam tableModelServiceParam);

    /**
     * 根据id查询详情
     * @param id 主键id
     * @return 响应
     */
    APIResponse<TableModelServiceParam> getTableModelServiceParamDetailById(String id);

    /**
     * 新增或者更新
     * @param tableModelServiceParam 需要处理的对象
     * @return 响应
     */
    APIResponse<Object> saveOrUpdateTableModelServiceParam(TableModelServiceParam tableModelServiceParam);

    /**
     * 按条件进行删除
     * @param ids 主键id,多个之间用逗号分隔
     * @return 响应
     */
    APIResponse<Object> deleteTableModelServiceParam(String ids);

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
    List<TableModelServiceParam> listByServiceId(String serviceId);
}