package com.cycads.common.serializer.jackson;

import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.StreamReadConstraints;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jdk8.Jdk8Module;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.cycads.common.core.serializer.ConvertItem;
import com.cycads.common.serializer.jackson.support.ItemConvertSerializer;
import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.boot.jackson2.autoconfigure.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;

@Configuration
public class JacksonCustomConfiguration {

    @Bean
    JsonMapperBuilderCustomizer jsonMapperBuilderCustomizer() {
        return builder -> {

        };
    }

    @Bean
    public Jackson2ObjectMapperBuilderCustomizer jackson2ObjectMapperBuilderCustomizer() {
        return builder -> {
            // 1. 注册自定义序列化器
            configureMapperBuilder(builder);
            // 2. 配置全局反序列化/序列化特性
            configureGlobalFeatures(builder);
            // 3. 注册Java 8特性模块（日期、Optional等）
            registerJava8Modules(builder);
            // 4. 调整字符串长度限制
            adjustStreamReadConstraints(builder);
        };
    }

    private void configureMapperBuilder(Jackson2ObjectMapperBuilder jackson2ObjectMapperBuilder) {
        jackson2ObjectMapperBuilder.serializers(convertSerializer());
    }

    @Bean
    public ItemConvertSerializer convertSerializer() {
        return new ItemConvertSerializer(ConvertItem.class);
    }

    /**
     * 调整流读取约束（解决字符串长度超限问题）
     */
    private void adjustStreamReadConstraints(Jackson2ObjectMapperBuilder builder) {
        StreamReadConstraints streamReadConstraints = StreamReadConstraints.builder()
                .maxStringLength(500_000_000) // 更大的字符串长度限制
                .build();
        // 明确使用Supplier<JsonFactory>接口，确保lambda目标类型是接口
        JsonFactory factory = new JsonFactory();
        factory.setStreamReadConstraints(streamReadConstraints);
        builder.factory(factory);
    }

    /**
     * 配置全局序列化/反序列化特性
     */
    private void configureGlobalFeatures(Jackson2ObjectMapperBuilder builder) {
        // 反序列化时忽略未知属性
        builder.featuresToDisable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
        // 禁用日期序列化为时间戳（使用ISO格式）
        builder.featuresToDisable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    /**
     * 注册Java 8特性模块（支持LocalDateTime、Optional等）
     */
    private void registerJava8Modules(Jackson2ObjectMapperBuilder builder) {
        builder.modules(new JavaTimeModule(), new Jdk8Module());
    }
}
