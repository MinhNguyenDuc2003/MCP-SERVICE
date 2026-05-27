package com.minh.admin.dto;

import java.util.Map;

public interface ExternalToolDto {
    String getBaseUrl();
    Map<String, Object> getConfig();
}
