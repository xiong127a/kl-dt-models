package com.zb.kl.busi.aspectmodel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zb.kl.busi.aspectmodel.entity.AspectModelInformation;
import com.zb.kl.busi.aspectmodel.vo.AspectModelInformationVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;


/**
 * <p>
 * 自定义模型列表 Mapper 接口
 * </p>
 *
 * @author hhw
 * @since 2024-01-17 17:16:28
 */
public interface AspectModelInformationMapper extends BaseMapper<AspectModelInformation>{
    /**
     * 分页获取模型定义的基本信息
      * @param page
     * @param modelInformationVo
     * @return
     */
   IPage<AspectModelInformation> getModelInformationPageList(IPage<AspectModelInformation> page,@Param("model") AspectModelInformationVo modelInformationVo);

    /**
     * 获取模型定义的基本信息
     * @param modelInformationVo
     * @return
     */
    List<AspectModelInformation> getAspectModelList(@Param("model") AspectModelInformationVo modelInformationVo);

    /**
     * 模型定义的详情列表
     * @param id
     * @return
     */
    AspectModelInformation getModelInformationList(@Param("id") String id);
}