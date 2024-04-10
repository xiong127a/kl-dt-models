package com.zb.kl.common;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * @author Ray
 */
@Component
public class Constants {

    @Value("${app.http.builder-twinning-delete-url}")
    public String builderTwinningDelete;

}
