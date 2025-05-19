package com.zb.kl.util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import lombok.extern.slf4j.Slf4j;

import jakarta.servlet.http.HttpServletResponse;
import java.io.*;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Slf4j
public class FileUtil {

    public static void exportJson(HttpServletResponse response, Object obj, String fileName) {

        File file = new File(fileName);
        String jsonString = JSON.toJSONString(obj,
                SerializerFeature.PrettyFormat,
                SerializerFeature.WriteMapNullValue,
                SerializerFeature.WriteDateUseDateFormat);

        try (
            FileOutputStream fileOutputStream = new FileOutputStream(file);
            Writer write = new OutputStreamWriter(fileOutputStream, StandardCharsets.UTF_8);
            FileInputStream fis = new FileInputStream(file);
        ) {
            write.write(jsonString);
            write.flush();
            response.setContentType("application/force-download");
            response.setHeader("Content-Disposition", "attachment;filename="
                    .concat(String.valueOf(URLEncoder.encode(fileName, StandardCharsets.UTF_8))));
            response.setCharacterEncoding("utf-8");

            OutputStream os = response.getOutputStream();
            byte[] buf = new byte[1024];
            int len;
            while ((len = fis.read(buf)) != -1) {
                os.write(buf, 0, len);
            }
        } catch (Exception e) {
            log.error("Failed to export json-data!", e);
        }
    }

}
