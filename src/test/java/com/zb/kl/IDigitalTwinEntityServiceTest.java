package com.zb.kl;

import com.zb.kl.busi.twinArrange.service.IDigitalTwinEntityService;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import javax.annotation.Resource;
import java.util.List;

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

    @Test
    public void instanceTwinCount() {
        Long result = iDigitalTwinEntityService.instanceTwinCount(List.of("65dd6c2cb6e04042b0e533b6d56a2410_12771259453344"));

        log.info("Execute result is [{}]", result);
    }
}
