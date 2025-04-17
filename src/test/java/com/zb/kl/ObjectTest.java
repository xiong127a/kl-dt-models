package com.zb.kl;

import com.alibaba.fastjson.JSON;
import com.zb.kl.kldtmetadata.metadata.annotations.KLConfigurationTable;
import com.zb.kl.kldtmetadata.metadata.annotations.KLConfigurationTables;
import com.zb.kl.kldtskeleton.skeleton.AIAgent;
import com.zb.kl.kldtskeleton.skeleton.MagicAIAgent;
import org.springframework.core.annotation.AliasFor;
import org.springframework.core.annotation.AnnotationUtils;

import java.lang.annotation.*;
import java.lang.reflect.AnnotatedType;
import java.util.ArrayList;
import java.util.List;

/**
 * .
 *
 * @author qianyue
 * @since 2025-03-03
 */
public class ObjectTest {


//    public AAA test(BBB b) {
//        return b;
//    }

    public AAA test(BBB b) {
        return b;
    }

    public AAA test(AAA b) {
        return b;
    }

    public static void main(String[] args) {
//        BBB b1 = new BBB();
//        b1.a = "1111111111";
//        b1.b = "2222222222222";
//
//        AAA a1 = new AAA();
//        a1.a = "1111111111";
//
//        ObjectTest test = new ObjectTest();
//        AAA test1 = test.test(b1);
////        AAA test2 = test.test(a1);
////        List<AAA> list = new ArrayList<>();
////        list.add((AAA)test1);
////        list.add(test2);
////        System.out.println(JSON.toJSONString(list));
////
////        AAA t2 = (AAA) test1;
////        System.out.println(JSON.toJSONString(t2));
//
//        String s = JSON.toJSONString(test1);
//        System.out.println(s);
//        AAA tempAAA = JSON.parseObject(s, AAA.class);
//
//        System.out.println(JSON.toJSONString(tempAAA));
//    }


//        KLConfigurationTables annotation = AAA.class.getAnnotation(KLConfigurationTables.class);
//        System.out.println("1---------");
//        AnnotatedType annotatedSuperclass = AAA.class.getAnnotatedSuperclass();
//        System.out.println(annotatedSuperclass.getAnnotatedOwnerType());
//        System.out.println("2---------");
//        System.out.println(annotatedSuperclass.getType().getTypeName());
//        System.out.println("3---------");
//        AnnotatedType annotatedSuperclass2 = MagicAIAgent.class.getAnnotatedSuperclass();
//        System.out.println(annotatedSuperclass2);
//        for (KLConfigurationTable klConfigurationTable : annotation.definitions()) {
//            System.out.println(klConfigurationTable.name());
//        }

        MyAnnotation annotation = AnnotationUtils.getAnnotation(CCC.class, MyAnnotation.class);
        System.out.println(annotation.value());
        System.out.println(annotation.name());
//        System.out.println(annotation.code());
    }
}

class AAA extends MagicAIAgent {
    public String a = "1";

}


class BBB extends AAA {
    public String b = "2";
}

@MyAnnotation("aaaaaa")
class CCC extends BBB {
    public String c = "3";
}

