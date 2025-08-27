package com.zb.kl.busi.model.service;

import com.zb.kl.busi.model.entity.ModelServiceBak;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.common.APIResponse;

/**
 * <p>
 * 服务（孪生体、数字模型等） 服务类
 * </p>
 *
 * @author qianyue
 * @since 2025-08-20
 */
public interface IModelServiceBakService extends IService<ModelServiceBak> {

    APIResponse<Object> sync();
}
