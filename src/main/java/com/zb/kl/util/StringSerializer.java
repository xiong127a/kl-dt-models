package com.zb.kl.util;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;

import java.io.IOException;

/**
 * @author: guo hao
 * @date: 2024/1/15 18:48
 * @description: String serializer
 */
public class StringSerializer {

    public static class StringJsonToObjectSerializer extends JsonSerializer<String> {
        @Override
        public void serialize(String value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
            gen.writeRawValue(value);
        }
    }

}
