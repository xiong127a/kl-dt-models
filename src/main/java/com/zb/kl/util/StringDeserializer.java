package com.zb.kl.util;

import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.TextNode;
import com.zb.kl.busi.digital_thread.enums.TimeoutNotifyStrategyEnum;
import org.springframework.util.StringUtils;

import java.io.IOException;

/**
 * @author: guo hao
 * @date: 2024/1/12 11:07
 * @description: String deserializer
 */
public class StringDeserializer {

    public static class TimeoutNotifyStrategyEnumDeserializer extends JsonDeserializer<TimeoutNotifyStrategyEnum> {

        @Override
        public TimeoutNotifyStrategyEnum deserialize(JsonParser jsonParser, DeserializationContext deserializationContext) throws IOException, JacksonException {
            if (!StringUtils.hasText(jsonParser.getText())) {
                return TimeoutNotifyStrategyEnum.NONE;
            }

            return TimeoutNotifyStrategyEnum.getEnumByValue(jsonParser.getText());
        }
    }

    public static class ObjectToStringDeserializer extends JsonDeserializer<String> {

        @Override
        public String deserialize(JsonParser jsonParser, DeserializationContext deserializationContext) throws IOException, JacksonException {
            JsonNode node = jsonParser.getCodec().readTree(jsonParser);
            if (node instanceof TextNode) {
                return node.asText();
            }
            return node.toString();
        }
    }

}
