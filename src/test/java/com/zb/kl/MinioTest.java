package com.zb.kl;

import cn.hutool.crypto.digest.MD5;
import com.alibaba.fastjson.JSONObject;
import com.zb.kl.config.MinioComponent;
import com.zb.kl.util.ImageUtil;
import io.minio.Result;
import io.minio.StatObjectResponse;
import io.minio.messages.Item;
import jakarta.annotation.Resource;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.tika.Tika;
import org.apache.tika.exception.TikaException;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.util.MimeTypeUtils;

import java.io.*;
import java.nio.charset.StandardCharsets;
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
        Iterable<Result<Item>> results = minioComponent.listObjects("aaa", true);
        for (Result<Item> result : results) {
            Item item = result.get();
            System.out.println(item.isDir() + ", " + item.objectName());
        }
    }

    @Test
    @SneakyThrows
    public void testListObject2() {
        List<String> results = minioComponent.listObjectNames("aaa");
        for (String result : results) {
            System.out.println(result);
        }
    }

    @Test
    @SneakyThrows
    public void testPutObject() {
        String iconStr = "data:image/png;base64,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";
        minioComponent.putObject("digital-twin-icon", "e13b4caea14541b0b99af606299439c8.png", ImageUtil.toInputStream(iconStr), MimeTypeUtils.IMAGE_PNG_VALUE);
    }

    @Test
    @SneakyThrows
    public void testGetObject() {
        System.out.println("--------------------------------------------------------");
        InputStream is = minioComponent.getObject("file-repository", "FileRepository/ENTITY_filerepositorytest/sansan4/690F54D56110496BA3E2F0C604999DD0.txt");
        System.out.println("testGetObject: " + is.available());
    }

    @Test
    @SneakyThrows
    public void testGetObjectStream() {
        System.out.println("--------------------------------------------------------");
        InputStream inputStream = minioComponent.getObject("aaa", "tettttt/111.txt");
        StringBuilder content = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
        }
        System.out.println("----------------\n" + content.toString());
    }

    @Test
    @SneakyThrows
    public void testGetObjectURL() {
        System.out.println("--------------------------------------------------------");
//        String url = minioComponent.getObjectURL("aaa", "tettttt/111.txt");
        String url = minioComponent.getObjectURL("aaa", "tettttt/监控配置文档.docx");
        System.out.println(url);
    }

    @Test
    @SneakyThrows
    public void testStatObject() {
        System.out.println("--------------------------------------------------------");
//        String url = minioComponent.getObjectURL("aaa", "tettttt/111.txt");
        StatObjectResponse resp = minioComponent.statObject("aaa", "tettttt/监控配置文档.docx");
        if (resp == null) {
            System.out.println("当前文档不存在！");
        } else {
            System.out.println(resp.object());
        }
    }

    @Test
    @SneakyThrows
    public void testRemoveObject() {
        System.out.println("--------------------------------------------------------");
        minioComponent.removeObject("file-repository", "FileRepository/ENTITY_filerepotest/sansan6/3211C8AED1E14007AFBA35782A3CDA00____.txt");
    }

    public static void main(String[] args) {
//        String url = "http://192.168.5.224/digital-twin-icon/0477c050d2b54aca8a02c6819cf58568.png?X-Amz-Algorithm=AWS4-HMAC-SHA256&X-Amz-Credential=root%2F20250116%2Fus-east-1%2Fs3%2Faws4_request&X-Amz-Date=20250116T074007Z&X-Amz-Expires=604800&X-Amz-SignedHeaders=host&X-Amz-Signature=7251ee0e46d1009104fd9d22268c796eafe22882d9e096c890bc729752f8e95b";
//        System.out.println(url.substring(0, url.indexOf("?")));

//        String s = MD5.create().digestHex16("aaatettttt");
//        System.out.println(s);

//        String s = JSONObject.toJSONString(null);
//        System.out.println(s);

        Tika tika = new Tika();
        try {
            String parse = tika.parseToString(new File("C:\\Users\\lenovo\\Desktop\\111.txt"));
            System.out.println(parse);
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (TikaException e) {
            throw new RuntimeException(e);
        }
    }
}
