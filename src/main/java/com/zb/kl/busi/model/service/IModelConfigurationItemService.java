package com.zb.kl.busi.model.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.model.entity.ModelConfigurationItem;
import com.zb.kl.busi.model.vo.ModelConfigurationItemVo;
import com.zb.kl.busi.table.entity.TableModelServiceParam;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;

import java.util.List;


/**
 * <p>
 * 模型（孪生体模型）配置项 服务类
 * </p>
 *
 * @author qianyue
 * @since 2025-03-23 16:53:05
 */
public interface IModelConfigurationItemService extends IService<ModelConfigurationItem> {

    /**
     * 分页查询列表
     * @param modelConfigurationItem 查询条件,包括当前页数的key: page,以及每页显示的条数的key: size
     * @return
     */
    APIResponse<PageInfo<ModelConfigurationItem>> getModelConfigurationItemPageList(ModelConfigurationItemVo modelConfigurationItem);

    /**
     * 按条件查询列表
     * @param modelConfigurationItem 查询的数据的字段名和字段值
     * @return
     */
    APIResponse<List<ModelConfigurationItem>> getModelConfigurationItemList(ModelConfigurationItem modelConfigurationItem);

    /**
     * 根据id查询详情
     * @param id 主键id
     * @return
     */
    APIResponse<ModelConfigurationItem> getModelConfigurationItemDetailById(String id);

    /**
     * 新增或者更新
     * @param modelConfigurationItem 需要处理的对象
     * @return
     */
    APIResponse saveOrUpdateModelConfigurationItem(ModelConfigurationItem modelConfigurationItem);

    /**
     * 按条件进行删除
     * @param ids 主键id,多个之间用逗号分隔
     * @return
     */
    APIResponse deleteModelConfigurationItem(String ids);

    /**
     * 根据外键id删除服务信息（参数）
     * @param fid 外键id
     * @return 是否删除
     */
    boolean deleteByFid(String fid);

    /**
     * 根据外键id查询服务参数详情
     * @param fid 外键id
     * @return 服务参数详情
     */
    List<ModelConfigurationItem> listByFid(String fid);
}