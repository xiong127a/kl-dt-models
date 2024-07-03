package com.zb.kl.busi.digital_thread.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zb.kl.busi.digital_thread.entity.TaskDefinition;

/**
* @description 针对表【task_definition(任务定义表)】的数据库操作Mapper
*/
public interface TaskDefinitionMapper extends BaseMapper<TaskDefinition> {


    /**
     * 查询任务数
     * @return
     */
    Long countTaskNumber();

}
