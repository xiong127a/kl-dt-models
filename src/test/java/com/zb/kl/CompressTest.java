package com.zb.kl;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.compress.CompressUtil;
import org.apache.commons.compress.archivers.ArchiveStreamFactory;

import java.io.File;

/**
 * .
 *
 * @author qianyue
 * @since 2024-11-27
 */
public class CompressTest {

    private static void test() {
        File dirFile = new File("D:\\testtest\\in");
        File zipFile = new File("D:\\testtest\\in.zip");
        CompressUtil.createArchiver(CharsetUtil.CHARSET_UTF_8, ArchiveStreamFactory.ZIP, zipFile)
                .add(FileUtil.file("d:/testtest/in/test.docx"))
                .add(FileUtil.file("d:/testtest/in/test.pdf"))
                .add(FileUtil.file("d:/testtest/in/test.pdf"))
                .add(FileUtil.file("d:/testtest/in/工无可奈何花落去"))
                .finish()
                .close();
    }

    public static void main(String[] args) {
        test();
    }
}
