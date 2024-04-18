package com.zb.kl.busi.digitaltwin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.digitaltwin.entity.DigitalTwinServiceInfo;
import com.zb.kl.busi.digitaltwin.vo.DigitalTwinServiceInfoVo;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;
import java.util.List;


/**
 * <p>
 * 自定义模型中的模型定义表 服务类
 * </p>
 *
 * @author hhw
 * @since 2024-01-23 10:58:16
 */
public interface IDigitalTwinServiceInfoService extends IService<DigitalTwinServiceInfo> {

    /**
     * 分页查询列表
     * @param digitalTwinServiceInfo 查询条件,包括当前页数的key: page,以及每页显示的条数的key: size
     * @return
     */
    APIResponse<PageInfo<DigitalTwinServiceInfo>> getDigitalTwinServiceInfoPageList(DigitalTwinServiceInfoVo digitalTwinServiceInfo);

    /**
     * 按条件查询列表
     * @param digitalTwinServiceInfo 查询的数据的字段名和字段值
     * @return
     */
    APIResponse<List<DigitalTwinServiceInfo>> getDigitalTwinServiceInfoList(DigitalTwinServiceInfo digitalTwinServiceInfo);

    /**
     * 新增或者更新
     * @param digitalTwinServiceInfo 需要处理的对象
     * @return
     */
    APIResponse saveOrUpdateDigitalTwinServiceInfo(DigitalTwinServiceInfo digitalTwinServiceInfo);

    /**
     * 按条件进行删除
     * @param ids 主键id,多个之间用逗号分隔
     * @return
     */
    APIResponse deleteDigitalTwinServiceInfo(String ids);

   
}