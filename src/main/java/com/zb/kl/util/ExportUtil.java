package com.zb.kl.util;

import org.apache.tomcat.util.http.fileupload.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.servlet.http.HttpServletResponse;
import java.io.*;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * .
 *
 * @author qianyue
 * @since 2024-12-26
 */
public class ExportUtil {

    private final static Logger log = LoggerFactory.getLogger(ExportUtil.class);

    public static void export(HttpServletResponse response, String fileName) {
        File file = new File(fileName);
        export(response, file);
    }

    public static void export(HttpServletResponse response, File file) {

        try (
                InputStream inputStream = new FileInputStream(file);
                OutputStream outputStream = response.getOutputStream()
        ) {
            setResponse(response, file.getName());
            response.setContentLength((int) file.length());
            byte[] bytes = new byte[1024];
            int len;
            while ((len = inputStream.read(bytes)) != -1) {
                outputStream.write(bytes, 0, len);
            }

        } catch (Exception e) {
            log.error("Failed to export file!", e);
        }
    }

    public static void export2(HttpServletResponse response, String fileName) {
        File file = new File(fileName);
        try (
                FileInputStream fis = new FileInputStream(file)
        ) {
//            response.setContentType("application/octet-stream");
//            response.setHeader("Content-Disposition", "attachment;filename="
//                    .concat(String.valueOf(URLEncoder.encode("fileName", StandardCharsets.UTF_8))));
//            response.setCharacterEncoding("utf-8");
            setResponse(response, file.getName());
//            OutputStream os = response.getOutputStream();
            IOUtils.copy(fis, response.getOutputStream());
        } catch (Exception e) {
            log.error("Failed to export file!", e);
        }
    }

    public static void setResponse(HttpServletResponse response, String name) throws UnsupportedEncodingException {
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode(name, StandardCharsets.UTF_8);
        response.setHeader("Content-Disposition", "attachment; filename=\"" + fileName + "\"");
//        response.setContentType("application/octet-stream");
        response.setContentType("application/force-download");
//        response.setContentType("image/png");
    }
}
