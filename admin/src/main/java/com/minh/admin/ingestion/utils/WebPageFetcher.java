package com.minh.admin.ingestion.utils;

import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
@RequiredArgsConstructor
public class WebPageFetcher {

    public static final int MAX_PAGE_SIZE_BYTES = 2 * 1024 * 1024; // 2MB

    private final RestClient webFetcherRestClient;
    private final UrlSafetyValidator urlSafetyValidator;

    public String fetch(String url) {
        urlSafetyValidator.validate(url);

        try {
            ResponseEntity<byte[]> response = webFetcherRestClient.get()
                    .uri(url)
                    .retrieve()
                    .toEntity(byte[].class);

            validateContentType(url, response.getHeaders().getContentType());

            byte[] body = response.getBody() != null ? response.getBody() : new byte[0];
            validateSize(url, body);

            return new String(body, java.nio.charset.StandardCharsets.UTF_8);
        } catch (RestClientException ex) {
            throw new WebPageFetchException("HTTP error while fetching " + url + ": " + ex.getMessage(), ex);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            throw new WebPageFetchException("Client error while fetching " + url + ": " + ex.getMessage(), ex);
        }
    }

    private void validateContentType(String url, MediaType contentType) {
        boolean ok = contentType != null &&
                (contentType.includes(MediaType.TEXT_HTML) ||
                 contentType.includes(MediaType.APPLICATION_XHTML_XML));
        if (!ok) throw new WebPageFetchException("Unsupported content-type for " + url + ": " + contentType);
    }

    private void validateSize(String url, byte[] body) {
        if (body.length > MAX_PAGE_SIZE_BYTES)
            throw new WebPageFetchException("Page too large for " + url + ": " + body.length +
                    " bytes (max=" + MAX_PAGE_SIZE_BYTES + ")");
    }
}
