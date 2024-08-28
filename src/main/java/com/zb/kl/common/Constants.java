package com.zb.kl.common;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * @author Ray
 */
@Component
public class Constants {


    @Value("${out.url.modelDefinetion}")
    public String modelDefinetionUrl;

    @Value("${out.url.modelServerUrl}")
    public String modelServerUrl;

    @Value("${out.url.twinServerUrl}")
    public String twinServerUrl;

    @Value("${twin.link-info-prefix}")
    public String linkInfoPrefixUrl;

    @Value("${app.http.builder-twinning-delete-url}")
    public String builderTwinningDelete;

    @Value("${app.http.builder-digital-system-list-models-url}")
    public String digitalSystemListModels;

    @Value("${app.http.builder-digital-system-model-url}")
    public String digitalSystemModel;

    /**
     * session user
     */
    public static final String SESSION_USER = "session.user";
    public static final String DOLPHIN_TOKEN = "token";

    //redis,存储初始化后的孪生体服务所在机器IP
    public static final String DT_CLUSTER = "dt_gateway_cluster_";

    public static final String MINIO_BUCKET_FILE_PATH = "ability-file";

}
