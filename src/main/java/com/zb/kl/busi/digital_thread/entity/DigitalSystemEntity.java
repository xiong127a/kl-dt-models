package com.zb.kl.busi.digital_thread.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zb.kl.kldtcommons.enums.DbType;
import com.zb.kl.kldtcommons.enums.DigitalSystemType;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.io.Serial;
import java.util.Map;

/**
 * @author: guo hao
 * @date: 2024/2/21 17:10
 * @description: digital system entity
 */
@Data
@ToString(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("digital_system")
public class DigitalSystemEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 269358483906272176L;

    /**
     * 名称
     */
    private String name;

    /**
     * 类型
     */
    private DbType type;

    /**
     * 数字系统类型 0: 数据源; 1: 数据服务; 2: 数据共享
     */
    private DigitalSystemType digitalSystemType;

    /**
     * 描述
     */
    private String note;

    /**
     * 创建者用户 id
     */
    private Long userId;

    /**
     * 创建者用户名
     */
    private String username;

    /**
     * 连接参数
     */
    private String connectionParams;

    /**
     * host
     */
    @TableField(exist = false)
    private String host;

    /**
     * port
     */
    @TableField(exist = false)
    private Integer port;

    /**
     * 其它参数
     */
    @TableField(exist = false)
    private Map<String, Object> other;

    /**
     * 查询内容
     */
    @TableField(exist = false)
    private String searchVal;

}
