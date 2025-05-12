//package com.zb.kl.config;
//
//import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import springfox.documentation.builders.ApiInfoBuilder;
//import springfox.documentation.builders.PathSelectors;
//import springfox.documentation.builders.RequestHandlerSelectors;
//import springfox.documentation.builders.RequestParameterBuilder;
//import springfox.documentation.schema.ScalarType;
//import springfox.documentation.service.ApiInfo;
//import springfox.documentation.service.ParameterType;
//import springfox.documentation.service.RequestParameter;
//import springfox.documentation.spi.DocumentationType;
//import springfox.documentation.spring.web.plugins.Docket;
//import springfox.documentation.swagger2.annotations.EnableSwagger2;
//
//import java.util.ArrayList;
//import java.util.List;
//
//@Configuration
//@EnableSwagger2
//@ConditionalOnProperty(name = "swagger-show", havingValue = "true")
//public class Swagger2Config {
//    @Bean
//    public Docket api() {
//
////            RequestParameter ticketPar = new RequestParameter("token", null, "token", true, false, false,
////                    null, null, new ArrayList<>(), 0, new ArrayList<>(), 1);
//        RequestParameter build = new RequestParameterBuilder()
//                // 不能叫Authorization
//                .name("satoken")
//                .description("satoken")
//                .in(ParameterType.HEADER)
//                .required(true)
//                .query(q -> q.model(m -> m.scalarModel(ScalarType.STRING)))
//                .build();
//
//        List<RequestParameter> pars = new ArrayList<>();
//        pars.add(build);    //根据每个方法名也知道当前方法在设置什么参数
//
//        return new Docket(DocumentationType.SWAGGER_2).select()
//                .apis(RequestHandlerSelectors
//                        .basePackage("com.zb"))
//                .paths(PathSelectors.regex("/.*"))
//                .build().apiInfo(apiEndPointsInfo()).globalRequestParameters(pars);
//    }
//    private ApiInfo apiEndPointsInfo() {
//        return new ApiInfoBuilder().title("API")
//                .description(" REST API")
//                .version("1.0.0")
//                .build();
//    }
//}
