package com.zb.kl;

import com.baomidou.dynamic.datasource.spring.boot.autoconfigure.DataSourceProperty;
import com.baomidou.dynamic.datasource.spring.boot.autoconfigure.DynamicDataSourceProperties;
import com.mysql.cj.jdbc.MysqlDataSource;
import com.zb.kl.busi.twinArrange.service.IDigitalTwinEntityService;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * @date 2024/8/7 18:00
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@Slf4j
@RunWith(SpringRunner.class)
@SpringBootTest(classes = KlDtModelsApplication.class)
public class IDigitalTwinEntityServiceTest {

    @Resource
    private IDigitalTwinEntityService iDigitalTwinEntityService;
    @Resource
    private DynamicDataSourceProperties dataSource;

    @Test
    public void instanceTwinCount() {
        Long result = iDigitalTwinEntityService.instanceTwinCount(List.of("65dd6c2cb6e04042b0e533b6d56a2410_12771259453344"));

        log.info("Execute result is [{}]", result);
    }

    @Test
    public void dataSource() {
        Map<String, DataSourceProperty> datasource = dataSource.getDatasource();
        DataSourceProperty master = datasource.get("master");
        log.info("Execute result is [{}]", master.getUrl());
        log.info("Execute result is [{}]", master.getUsername());
        log.info("Execute result is [{}]", master.getPassword());

    }
}
