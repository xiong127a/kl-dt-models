package com.zb.kl.busi.twinArrange.dto.rule;

import com.zb.kl.busi.digital_thread.entity.BaseEntity;
import com.zb.kl.kldtcommons.rule.RuleText;
import com.zb.kl.kldtcommons.rule.RuleTextObject;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.util.Date;
import java.util.List;

/**
 * @description: 规则文本信息
 * @date: 2022/9/15 15:08
 * @author: chenghuikang
 * @version: 1.0
 **/
@Schema(title = "规则文本数据")
@Data
public class RuleTextDto extends BaseEntity {

    @Schema(description = "分类id", example="f7a8a0c22316496eb3307a911776e780")
    private String treeId;
    @Schema(description = "服务id", example="3654654546365436546654")
    private String serviceId;
    @Schema(description = "规则类型:1-复杂规则;2-简版规则", example = "1")
    private String ruleType;
    @Schema(description = "规则名称", example="超时未落")
    private String ruleName;
    @Schema(description = "规则描述", example="航班起飞时间+飞行计划飞行时间+15分钟（阈值可调）仍未收到航班落地报，则触发告警")
    private String remark;
    @Schema(description = "规则drools文本", example="")
    private String ruleText;
    @Schema(description = "操作人", example="11515")
    private String operator;
    private String updateUser;
    private Integer ruleStatus = 0;
    @Schema(description = "规则json内容入参", example="")
    private String ruleJson;
    @Schema(description = "任务模式", example="1-实时;2-延时;3-轮训")
    private Integer isCycle  = 0;
    private String cycle;
    @Schema(description = "规则条件项")
    private List<RuleText> ruleTextConditions;
    @Schema(description = "规则结果项")
    private List<RuleText> ruleTextResults;
    @Schema(description = "规则对象")
    private List<RuleTextObject> ruleTextObjects;
    @Schema(description = "使用方式:1-公共;2-个人;")
    private Integer useType;
    @Schema(description = "生效开始时间")
    private Date startTime;
    @Schema(description = "生效结束时间")
    private Date endTime;
    @Schema(description = "当前登陆用户id")
    private String userId;
}
