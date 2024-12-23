package com.zb.kl;

import com.zb.kl.config.MinioComponent;
import io.minio.Result;
import io.minio.errors.*;
import io.minio.messages.Item;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import javax.annotation.Resource;
import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.List;

/**
 * .
 *
 * @author qianyue
 * @since 2024-12-19
 */
@Slf4j
@RunWith(SpringRunner.class)
@SpringBootTest(classes = KlDtModelsApplication.class)
public class MinioTest {

    @Resource
    private MinioComponent minioComponent;

    @Test
    public void testDelBucket() {
        minioComponent.delBucket("aaa333");
    }

    @Test
    @SneakyThrows
    public void testListObject() {
        Iterable<Result<Item>> results = minioComponent.listObjects("aaa333", true);
        for (Result<Item> result : results) {
            Item item = result.get();
            System.out.println(item.objectName());
        }
    }

    @Test
    @SneakyThrows
    public void testListObject2() {
        List<String> results = minioComponent.listObjectNames("aaa333");
        for (String result : results) {
            System.out.println(result);
        }
    }
}
