package com.minh.mcpserver.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.minh.mcpserver.service.DatetimeTool;
import com.minh.mcpserver.service.SearchOnlineTool;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.web.client.RestTemplate;

@AutoConfiguration
@ComponentScan("com.minh.mcpserver")
public class McpAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    @Bean
    @ConditionalOnMissingBean
    public ObjectMapper objectMapper() {
        return new ObjectMapper();
    }

    @Bean
    public ToolCallbackProvider mcpToolCallbackProvider(DatetimeTool datetimeTool,
                                                         SearchOnlineTool searchOnlineTool) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(datetimeTool, searchOnlineTool)
                .build();
    }
}
