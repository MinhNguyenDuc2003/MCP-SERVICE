package com.minh.admin.ingestion.utils;

import org.springframework.stereotype.Component;

import java.net.InetAddress;
import java.net.URI;
import java.net.UnknownHostException;
import java.util.Set;

@Component
public class UrlSafetyValidator {

    private static final int UNSIGNED_BYTE_MASK = 0xFF;
    private static final Set<String> ALLOWED_SCHEMES = Set.of("http", "https");
    private static final int PRIVATE_A = 10;
    private static final int PRIVATE_B = 172;
    private static final int PRIVATE_B_SECOND_MIN = 16;
    private static final int PRIVATE_B_SECOND_MAX = 31;
    private static final int PRIVATE_C = 192;
    private static final int PRIVATE_C_SECOND = 168;

    public void validate(String rawUrl) {
        URI uri = parseUrl(rawUrl);
        validateScheme(uri);
        String host = extractHost(uri);
        validateAddresses(host);
    }

    private URI parseUrl(String raw) {
        try {
            return URI.create(raw).normalize();
        } catch (IllegalArgumentException ex) {
            throw new WebPageFetchException("Invalid URL: " + raw, ex);
        }
    }

    private void validateScheme(URI uri) {
        String scheme = uri.getScheme();
        if (scheme == null) throw new WebPageFetchException("Missing URL scheme: " + uri);
        if (!ALLOWED_SCHEMES.contains(scheme))
            throw new WebPageFetchException("Only " + ALLOWED_SCHEMES + " allowed: " + uri);
    }

    private String extractHost(URI uri) {
        String host = uri.getHost();
        if (host == null) throw new WebPageFetchException("Missing URL host: " + uri);
        return host;
    }

    private void validateAddresses(String host) {
        InetAddress[] addresses;
        try {
            addresses = InetAddress.getAllByName(host);
        } catch (UnknownHostException ex) {
            throw new WebPageFetchException("Cannot resolve host: " + host, ex);
        } catch (SecurityException ex) {
            throw new WebPageFetchException("Security manager blocked host lookup: " + host, ex);
        }

        for (InetAddress addr : addresses) {
            if (isLocal(addr) || isPrivate(addr))
                throw new WebPageFetchException("Blocked private/internal address: " + host + " (" + addr + ")");
        }
    }

    private boolean isLocal(InetAddress addr) {
        return addr.isAnyLocalAddress() || addr.isLoopbackAddress() ||
               addr.isLinkLocalAddress() || addr.isSiteLocalAddress();
    }

    private boolean isPrivate(InetAddress addr) {
        byte[] octets = addr.getAddress();
        if (octets == null) return false;
        int first = octets[0] & UNSIGNED_BYTE_MASK;
        int second = octets[1] & UNSIGNED_BYTE_MASK;
        return switch (first) {
            case PRIVATE_A -> true;
            case PRIVATE_B -> second >= PRIVATE_B_SECOND_MIN && second <= PRIVATE_B_SECOND_MAX;
            case PRIVATE_C -> second == PRIVATE_C_SECOND;
            default -> false;
        };
    }
}
