package com.zb.kl.busi.model.service;

import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * .
 *
 * @author qianyue
 * @since 2024-10-11
 */
public interface IModelCommonService<T> extends IService<T> {

    List<T> listByModelId(String modelId);

    boolean deleteByModelId(String modelId);
}
