package com.zb.kl.busi.model.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.model.entity.ModelEventParam;
import com.zb.kl.busi.model.entity.ModelServiceInfo;
import com.zb.kl.busi.model.vo.ModelEventParamVo;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;

import java.util.List;


/**
 * <p>
 * 模型（孪生体模型）事件参数 服务类
 * </p>
 *
 * @author qianyue
 * @since 2024-09-12 11:07:33
 */
public interface IModelEventParamService extends IService<ModelEventParam> {

    /**
     * 分页查询列表
     * @param modelEventParam 查询条件,包括当前页数的key: page,以及每页显示的条数的key: size
     * @return
     */
    APIResponse<PageInfo<ModelEventParam>> getModelEventParamPageList(ModelEventParamVo modelEventParam);

    /**
     * 按条件查询列表
     * @param modelEventParam 查询的数据的字段名和字段值
     * @return
     */
    APIResponse<List<ModelEventParam>> getModelEventParamList(ModelEventParam modelEventParam);

    /**
     * 根据id查询详情
     * @param id 主键id
     * @return
     */
    APIResponse<ModelEventParam> getModelEventParamDetailById(String id);

    /**
     * 新增或者更新
     * @param modelEventParam 需要处理的对象
     * @return
     */
    APIResponse saveOrUpdateModelEventParam(ModelEventParam modelEventParam);

    /**
     * 按条件进行删除
     * @param ids 主键id,多个之间用逗号分隔
     * @return
     */
    APIResponse deleteModelEventParam(String ids);


    /**
     * 根据事件id查询事件参数详情
     * @param eventId 事件id
     * @return 事件参数详情
     */
    List<ModelEventParam> listByEventId(String eventId);

    /**
     * 根据事件id删除事件参数
     * @param eventId 事件id
     * @return 是否删除成功
     */
    boolean deleteByEventId(String eventId);
}