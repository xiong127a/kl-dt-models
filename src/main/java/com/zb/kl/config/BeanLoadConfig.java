package com.zb.kl.config;

import com.zb.kl.kldtcommons.utils.MinIoUtils;
import io.minio.MinioClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @Author: wyt
 * @Date: 2023/10/24
 * @Description: bean注入
 */
@Configuration
public class BeanLoadConfig {

    @Value("${minio.endpoint}")
    private String host;
    @Value("${minio.accessKey}")
    private String username;
    @Value("${minio.secretKey}")
    private String password;

    @Bean
    public MinIoUtils createMinIoUtils(@Autowired MinioClient client) {
        return new MinIoUtils(client);
    }

    @Bean
    public MinioClient initMinioClient(){
        return MinioClient.builder()
                .endpoint(host)
                .credentials(username, password)
                .build();
    }
}
