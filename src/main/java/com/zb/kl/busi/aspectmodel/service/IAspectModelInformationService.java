package com.zb.kl.busi.aspectmodel.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.aspectmodel.entity.AspectModelInformation;
import com.zb.kl.busi.aspectmodel.vo.AspectModelInformationVo;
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
 * @author hhw
 * @since 2024-01-17 17:24:08
 */
public interface IAspectModelInformationService extends IService<AspectModelInformation> {

    /**
     * 分页查询列表
     * @param aspectModelInformation 查询条件,包括当前页数的key: page,以及每页显示的条数的key: size
     * @return
     */
    APIResponse<PageInfo<AspectModelInformation>> getAspectModelInformationPageList(AspectModelInformationVo aspectModelInformation);

    /**
     * 按条件查询列表
     * @param aspectModelInformation 查询的数据的字段名和字段值
     * @return
     */
    APIResponse<List<AspectModelInformation>> getAspectModelInformationList(AspectModelInformation aspectModelInformation);

    /**
     * 新增或者更新
     * @param aspectModelInformation 需要处理的对象
     * @return
     */
    APIResponse saveOrUpdateAspectModelInformation(AspectModelInformation aspectModelInformation);

    /**
     * 按条件进行删除
     * @param ids 主键id,多个之间用逗号分隔
     * @return
     */
    APIResponse deleteAspectModelInformation(String ids);

   
}