package com.zb.kl.busi.digitaltwin.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.digitaltwin.entity.DigitalTwinRelation;
import com.zb.kl.busi.digitaltwin.vo.DigitalTwinRelationVo;
import org.springframework.web.multipart.MultipartFile;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;
import java.util.List;


/**
 * <p>
 * 孪生体关系的表 服务类
 * </p>
 *
 * @author hhw
 * @since 2024-01-25 17:35:15
 */
public interface IDigitalTwinRelationService extends IService<DigitalTwinRelation> {

    /**
     * 分页查询列表
     * @param digitalTwinRelation 查询条件,包括当前页数的key: page,以及每页显示的条数的key: size
     * @return
     */
    APIResponse<PageInfo<DigitalTwinRelation>> getDigitalTwinRelationPageList(DigitalTwinRelationVo digitalTwinRelation);

    /**
     * 按条件查询列表
     * @param digitalTwinRelation 查询的数据的字段名和字段值
     * @return
     */
    APIResponse<List<DigitalTwinRelation>> getDigitalTwinRelationList(DigitalTwinRelation digitalTwinRelation);

    /**
     * 新增或者更新
     * @param digitalTwinRelation 需要处理的对象
     * @return
     */
    APIResponse saveOrUpdateDigitalTwinRelation(DigitalTwinRelation digitalTwinRelation);

    /**
     * 按条件进行删除
     * @param ids 主键id,多个之间用逗号分隔
     * @return
     */
    APIResponse deleteDigitalTwinRelation(String ids);

   
}