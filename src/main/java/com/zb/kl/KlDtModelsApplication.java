package com.zb.kl;

import org.mybatis.spring.annotation.MapperScan;
import com.zb.kl.kldtskeleton.parser.annotations.EnableInternalModel;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

@MapperScan(basePackages = {"com.zb.kl.busi.**.mapper","com.zb.kl.**.mapper","com.zb.kl.exception"})
//@EnableSsoClient
@EnableInternalModel
@SpringBootApplication
@EnableSwagger2
public class KlDtModelsApplication {

    public static void main(String[] args) {
        SpringApplication.run(KlDtModelsApplication.class, args);
        System.out.println("模型定义编排启动成功！！！！--------------");
    }

}
