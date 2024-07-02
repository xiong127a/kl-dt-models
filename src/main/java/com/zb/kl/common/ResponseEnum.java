package com.zb.kl.common;

/**
 * @author: guo hao
 * @date: 2024/1/10 17:19
 * @description: api response enum
 */
public enum ResponseEnum {

    /**
     * 全局
     */
    SUCCESS(0, "successful!", "请求成功！"),
    FAILED(1, "failure!", "请求失败！"),
    LIST(2, "Exception in obtaining data list!", "获取数据列表异常！"),
    GET(3, "Exception in obtaining data info!", "获取数据详情异常！"),
    ADD(4, "Exception in adding data!", "新增数据异常！"),
    DELETE(5, "Exception in deleting data!", "删除数据异常！"),
    UPDATE(6, "Exception in updating data!", "更新数据异常！"),
    PARSE_ERROR(7, "Exception in parsing data!", "解析数据异常！"),
    DOWNLOAD_ERROR(8, "Exception in downloading file!", "文件下载异常！"),

    DATA_DOES_NOT_EXIST(1000, "The data {0} does not exist!", "数据[{0}]不存在！"),

    DATA_INVALID(50017, "Data {0} is invalid!", "数据[{0}]无效！"),
    REQUEST_PARAMETER_INVALID(10001, "Request parameter {0} is invalid!", "请求参数[{0}]无效！"),
    CURRENT_USER_NO_PERMISSIONS(30001, "The current user {0} does not have operation permissions!", "当前用户[{0}]无操作权限！"),

    /**
     * 数字线程
     */
    DIGITAL_THREAD_NAME_EXIST(10168, "Digital-thread name {0} already exists！", "数字线程名称[{0}]已存在！"),
    DIGITAL_THREAD_DEFINITION_NOT_EXIST(50003, "Digital-thread definition {0} does not exist!", "数字线程[{0}]定义不存在！"),
    DIGITAL_THREAD_IS_ALREADY_ONLINE(50021, "Digital-thread {0} is already online!", "数字线程已上线！"),
    DIGITAL_THREAD_IS_RUNNING(10163, "The digital-thread {0} is running!", "当前数字线程[{0}]正在运行！"),
    DIGITAL_THREAD_NODE_HAS_LOOP(50019, "The digital-thread {0} has loop!", "当前数字线程[{0}]任务节点存在环！"),
    DIGITAL_THREAD_RELEASE_FAILURE(51000, "Failed to release digital-thread {0}!", "发布数字线程[{0}]失败！"),
    DIGITAL_THREAD_ONLINE_FAILURE(51001, "Failed to online digital-thread {0}!", "上线数字线程[{0}]失败！"),
    DIGITAL_THREAD_OFFLINE_FAILURE(51002, "Failed to offline digital-thread {0}!", "下线数字线程[{0}]失败！"),
    DIGITAL_THREAD_START_FAILURE(51003, "Failed to start digital-thread {0}!", "执行数字线程[{0}]失败！"),


    /**
     * 任务
     */
    TASK_DEFINITION_NOT_EXIST(50030, "Task definition {0} does not exist!", "任务[{0}]定义不存在！"),
    TASK_IS_ALREADY_ONLINE(50050, "The task {0} is already online!", "当前任务[{0}]已上线！"),
    TASK_HAS_DOWNSTREAM_NODE(50051, "The task {0} has downstream node!", "当前任务[{0}]存在下游任务节点！"),
    NOT_SUPPORT_UPDATE_TASK_DEFINITION(50056, "The task {0} state does not support modification!", "当前任务[{0}]状态不支持修改！"),

    /**
     * 孪生计算中心
     */
    TWIN_CALCULATE_CENTER_NAME_EXIST(2000, "The twin-calculate-center name {0} exist!", "孪生计算中心 [{0}] 名称已存在！"),
    POST_BUILDER_LIST_ABILITY_CENTER_BY_IDS(2001, "Failed to post builder-list-ability-center-by-ids {0}!",
            "请求 builder 服务-根据能力中心 ids [{0}]获取能力中心简介列表失败！"),

    /**
     * 数字线程实例
     */
    DIGITAL_THREAD_INSTANCE_NOT_EXIST(50001, "The digital-thread-instance {0} does not exist!", "当前数字线程实例[{0}]不存在！"),
    DIGITAL_THREAD_INSTANCE_INCOMPLETE(50006, "The digital-thread-instance {0} incomplete!", "当前数字线程实例[{0}]未完成！"),
    DIGITAL_THREAD_INSTANCE_IS_ALREADY_EXIST(51000, "The digital-thread-instance {0} is already exist!", "当前数字线程实例[{0}]已存在！"),
    POST_DOLPHIN_LIST_DIGITAL_THREAD_INSTANCE_PAGE(51001, "Failed to post dolphin-list-digital-thread-instance-page {0}!",
            "请求 dolphin [{0}] 失败！"),

    /**
     * 任务实例
     */
    POST_DOLPHIN_LIST_TASK_INSTANCE_PAGE(4001, "Failed to post dolphin-list-task-instance-page {0}!",
            "请求 dolphin [{0}] 失败！"),

    /**
     * 数字系统
     */
    DIGITAL_SYSTEM_NOT_EXIST(11001, "The digital-system {0} does not exist!", "当前数字系统[{0}]不存在！"),
    DIGITAL_SYSTEM_NAME_IS_ALREADY_EXIST(11002, "The digital-system-name {0} is already exist!", "当前数字系统名称[{0}]已存在！"),
    DIGITAL_SYSTEM_PARAM_IS_INVALID(11003, "The digital-system-param {0} is invalid!", "当前数字系统请求参数[{0}]无效！"),
    DIGITAL_SYSTEM_CHECK_FAILURE(11004, "Failed to check digital-system {0}!", "校验当前数字系统[{0}]失败！"),

    /**
     * 孪生体
     */
    TWIN_BODY_GET_ERROR(22001, "Failed to query twin-body!", "查找孪生体失败！"),
    TWIN_BODY_VERSION_GET_ERROR(22002, "Failed to get twin-body-version!", "孪生体版本查询失败！"),
    TWIN_BODY_ENTITY_ERROR(22003, "Failed to query the entity of twin-body!", "孪生体实体数量查询失败"),

    /**
     * 孪生体服务
     */
    TWIN_BODY_UPDATE_SUCCESSFUL(33001, "Twin-body server update successful!", "更新成功！")

    ;

    private final Integer code;

    private final String enMsg;

    private final String zhMsg;

    ResponseEnum(Integer code, String enMsg, String zhMsg) {
        this.code = code;
        this.enMsg = enMsg;
        this.zhMsg = zhMsg;
    }

    public Integer getCode() {
        return code;
    }

    public String getEnMsg() {
        return enMsg;
    }

    public String getZhMsg() {
        return zhMsg;
    }
}
