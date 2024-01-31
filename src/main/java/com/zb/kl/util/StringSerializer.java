package com.zb.kl.util;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;

import java.io.IOException;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

/**
 * @author: guo hao
 * @date: 2024/1/15 18:48
 * @description: String serializer
 */
public class StringSerializer {

    public static final Map<String,String> PUBLISH_OPERATION=new HashMap<String, String>(){
        private static final long serialVersionUID = -2385975523111302416L;
        {
            put("1","未发布");
            put("2","已撤回");
            put("3","已发布");
            put("4","待更新");
        }
    };

    public static class StringJsonToObjectSerializer extends JsonSerializer<String> {
        @Override
        public void serialize(String value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
            gen.writeRawValue(value);
        }
    }


    public static class PublishOrRevocationSerializer extends JsonSerializer<String>{

        @Override
        public void serialize(String value, JsonGenerator gen, SerializerProvider serializerProvider) throws IOException {
            String state;
            if((state=PUBLISH_OPERATION.get(value))!=null){
                gen.writeString(state);
            }else {
                gen.writeString(value);
            }
        }
    }

}
