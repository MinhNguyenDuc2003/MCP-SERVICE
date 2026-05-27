package com.minh.mcpserver.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.minh.mcpserver.constants.McpServerConstants;
import com.minh.mcpserver.viewmodel.GoogleSearchResponseVm;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.messages.ToolResponseMessage;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class SearchOnlineTool {

    private static final Logger logger = LoggerFactory.getLogger(SearchOnlineTool.class);

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${google.api.key}")
    private String apiKey;

    @Value("${google.search.engine.id}")
    private String searchEngineId;

    @Value("${google.search.endpoint}")
    private String endpoint;

    @Value("${google.search.sort}")
    private String sortParam;

    public SearchOnlineTool(RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    @Tool(description = """
            Search the web for up-to-date information.
            ALWAYS use this tool when the user asks about current events, real-time data, or information like prices, weather, news, etc.
            """)
    public ToolResponseMessage.ToolResponse searchOnline(String query) {
        final String resultToolName = "Result of searchOnline tool";
        List<GoogleSearchResponseVm> results = callGoogleSearchAPI(query);

        if (results.isEmpty()) {
            return new ToolResponseMessage.ToolResponse(
                    UUID.randomUUID().toString(),
                    resultToolName,
                    "No relevant results found."
            );
        }

        String summary = results.stream()
                .map(item -> {
                    String title = item.getTitle() != null ? item.getTitle() : "No title";
                    String snippet = item.getSnippet() != null ? item.getSnippet() : "No snippet";
                    String link = item.getLink() != null ? item.getLink() : "";
                    return "**" + title + "**\n" + snippet + "\n" + link;
                })
                .collect(Collectors.joining("\n\n"));

        String formattedAnswer = "Search results for \"" + query + "\":\n\n" + summary + "\n\n(Source: Google Search)";

        return new ToolResponseMessage.ToolResponse(
                UUID.randomUUID().toString(),
                resultToolName,
                formattedAnswer
        );
    }

    public List<GoogleSearchResponseVm> callGoogleSearchAPI(String query) {
        UriComponentsBuilder builder = UriComponentsBuilder
                .fromUriString(endpoint)
                .queryParam("key", apiKey)
                .queryParam("cx", searchEngineId)
                .queryParam("q", query)
                .queryParam("num", McpServerConstants.NUMBER_RESULT_TAKEN);

        if (sortParam != null && !sortParam.isBlank()) {
            builder.queryParam("sort", sortParam);
        }

        URI uri = builder.build().toUri();

        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> response = restTemplate.getForObject(uri, Map.class);
            if (response == null) return Collections.emptyList();

            Object items = response.get("items");
            if (items == null) return Collections.emptyList();

            return objectMapper.convertValue(items, new TypeReference<List<GoogleSearchResponseVm>>() {});
        } catch (HttpClientErrorException ex) {
            logger.error("HTTP error from Google API: {} - {}", ex.getStatusCode(), ex.getResponseBodyAsString(), ex);
            return Collections.emptyList();
        } catch (ResourceAccessException ex) {
            logger.error("Network error when calling Google API", ex);
            return Collections.emptyList();
        } catch (IllegalArgumentException ex) {
            logger.error("Unexpected error while jackson converting", ex);
            return Collections.emptyList();
        }
    }
}
