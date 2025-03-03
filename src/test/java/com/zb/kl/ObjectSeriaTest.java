package com.zb.kl;

import cn.hutool.core.io.FileUtil;
import com.alibaba.fastjson2.JSON;
import com.zb.kl.busi.model.entity.ModelInformation;
import com.zb.kl.kldtmetadata.types.ModelType;

import java.io.*;
import java.util.List;

/**
 * .
 *
 * @author qianyue
 * @since 2025-02-18
 */
public class ObjectSeriaTest {

    String filename = "D:\\ModelInformation";

    public void write() {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(filename))) {
            ModelInformation modelInformation = new ModelInformation();
            modelInformation.setId("333");
            modelInformation.setModelType(ModelType.DigitalTwin.name());
            out.writeObject(modelInformation);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public ModelInformation read() {
        ModelInformation yourObject = null;
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(filename))) {
            yourObject = (ModelInformation) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        }
        return yourObject;
    }

    public void write2() {
        ModelInformation modelInformation = new ModelInformation();
        modelInformation.setId("333");
        modelInformation.setModelType(ModelType.DigitalTwin.name());
        FileUtil.writeUtf8String(JSON.toJSONString(modelInformation), filename);
    }

    public ModelInformation read2() {
        ModelInformation yourObject = null;
        List<String> strings = FileUtil.readUtf8Lines(filename);
        StringBuilder content = new StringBuilder();
        for (String line : strings) {
            content.append(line);
        }
        return JSON.parseObject(String.valueOf(content), ModelInformation.class);
    }

    public void test() {

    }

    public static void main(String[] args) {
        ObjectSeriaTest objectSeriaTest = new ObjectSeriaTest();
        objectSeriaTest.write2();
        ModelInformation readObj = objectSeriaTest.read2();
        System.out.println(JSON.toJSONString(readObj));
    }
}
