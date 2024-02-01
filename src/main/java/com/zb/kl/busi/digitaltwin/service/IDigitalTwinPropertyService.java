package com.zb.kl.busi.digitaltwin.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.digitaltwin.entity.DigitalTwinProperty2;
import com.zb.kl.busi.digitaltwin.vo.DigitalTwinPropertyDetailsVo;
import com.zb.kl.busi.digitaltwin.vo.DigitalTwinPropertyVo;
import org.springframework.web.multipart.MultipartFile;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;
import java.util.List;


/**
 * <p>
 * 孪生体属性和孪生体关系的表 服务类
 * </p>
 *
 * @author hhw
 * @since 2024-01-25 17:34:35
 */
public interface IDigitalTwinPropertyService extends IService<DigitalTwinProperty2> {

    /**
     * 分页查询列表
     * @param digitalTwinProperty 查询条件,包括当前页数的key: page,以及每页显示的条数的key: size
     * @return
     */
    APIResponse<PageInfo<DigitalTwinProperty2>> getDigitalTwinPropertyPageList(DigitalTwinPropertyVo digitalTwinProperty);

    /**
     * 按条件查询列表
     * @param digitalTwinProperty 查询的数据的字段名和字段值
     * @return
     */
    APIResponse<List<DigitalTwinProperty2>> getDigitalTwinPropertyList(DigitalTwinProperty2 digitalTwinProperty);

    /**
     * 获取孪生体详情信息
     * @param id  孪生体属性的id
     * @return
     */
    APIResponse<DigitalTwinPropertyDetailsVo> getTwinPropertyDetailsById(String id);

    /**
     * 新增或者更新
     * @param digitalTwinProperty 需要处理的对象
     * @return
     */
    APIResponse saveOrUpdateDigitalTwinProperty(DigitalTwinProperty2 digitalTwinProperty);

    /**
     * 按条件进行删除
     * @param ids 主键id,多个之间用逗号分隔
     * @return
     */
    APIResponse deleteDigitalTwinProperty(String ids);

   
}