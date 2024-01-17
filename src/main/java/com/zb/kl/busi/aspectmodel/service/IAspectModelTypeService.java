package com.zb.kl.busi.aspectmodel.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.aspectmodel.entity.AspectModelType;
import com.zb.kl.busi.aspectmodel.vo.AspectModelTypeVo;
import org.springframework.web.multipart.MultipartFile;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;
import java.util.List;


/**
 * <p>
 * 自定义模型的树形菜单 服务类
 * </p>
 *
 * @author hhw
 * @since 2024-01-17 14:34:00
 */
public interface IAspectModelTypeService extends IService<AspectModelType> {

    /**
     * 分页查询列表
     * @param aspectModelType 查询条件,包括当前页数的key: page,以及每页显示的条数的key: size
     * @return
     */
    APIResponse<PageInfo<AspectModelType>> getAspectModelTypePageList(AspectModelTypeVo aspectModelType);

    /**
     * 按条件查询列表
     * @param name 查询的数据的字段名和字段值
     * @return
     */
    APIResponse<List<AspectModelType>> getAspectModelTypeList(String name);

    /**
     * 新增或者更新
     * @param aspectModelType 需要处理的对象
     * @return
     */
    APIResponse saveOrUpdateAspectModelType(AspectModelType aspectModelType);

    /**
     * 按条件进行删除
     * @param ids 主键id,多个之间用逗号分隔
     * @return
     */
    APIResponse deleteAspectModelType(String ids);

   
}