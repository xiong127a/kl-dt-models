package com.zb.kl.busi.aspectmodel.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.aspectmodel.entity.DigitalTwinService;
import com.zb.kl.busi.aspectmodel.vo.DigitalTwinServiceVo;
import org.springframework.web.multipart.MultipartFile;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;
import java.util.List;


/**
 * <p>
 * 孪生体服务的表 服务类
 * </p>
 *
 * @author hhw
 * @since 2024-01-23 10:57:52
 */
public interface IDigitalTwinServiceService extends IService<DigitalTwinService> {

    /**
     * 分页查询列表
     * @param digitalTwinService 查询条件,包括当前页数的key: page,以及每页显示的条数的key: size
     * @return
     */
    APIResponse<PageInfo<DigitalTwinService>> getDigitalTwinServicePageList(DigitalTwinServiceVo digitalTwinService);

    /**
     * 按条件查询列表
     * @param digitalTwinService 查询的数据的字段名和字段值
     * @return
     */
    APIResponse<List<DigitalTwinService>> getDigitalTwinServiceList(DigitalTwinService digitalTwinService);

    /**
     * 新增或者更新
     * @param digitalTwinService 需要处理的对象
     * @return
     */
    APIResponse saveOrUpdateDigitalTwinService(DigitalTwinService digitalTwinService);

    /**
     * 按条件进行删除
     * @param ids 主键id,多个之间用逗号分隔
     * @return
     */
    APIResponse deleteDigitalTwinService(String ids);

   
}