package com.ruleengine.util;

import org.apache.http.NameValuePair;
import org.apache.http.client.utils.URIBuilder;

import java.util.Map;

/**
 * HTTP Utility Class
 * 
 * Provides helper methods for HTTP operations
 * 
 * @author Rule Engine Team
 * @version 1.0.0
 */
public class HttpUtils {

    private HttpUtils() {
        // Utility class - prevent instantiation
    }

    /**
     * Build URL with query parameters
     * 
     * @param baseUrl the base URL
     * @param params the query parameters
     * @return the complete URL
     */
    public static String buildUrlWithParams(String baseUrl, Map<String, String> params) {
        if (params == null || params.isEmpty()) {
            return baseUrl;
        }

        try {
            URIBuilder builder = new URIBuilder(baseUrl);
            for (Map.Entry<String, String> entry : params.entrySet()) {
                builder.addParameter(entry.getKey(), entry.getValue());
            }
            return builder.build().toString();
        } catch (Exception e) {
            throw new RuntimeException("Error building URL with params", e);
        }
    }

    /**
     * Build URL with query parameters
     * 
     * @param baseUrl the base URL
     * @param params the query parameters
     * @return the complete URL
     */
    public static String buildUrlWithParams(String baseUrl, NameValuePair[] params) {
        if (params == null || params.length == 0) {
            return baseUrl;
        }

        try {
            URIBuilder builder = new URIBuilder(baseUrl);
            for (NameValuePair pair : params) {
                builder.addParameter(pair.getName(), pair.getValue());
            }
            return builder.build().toString();
        } catch (Exception e) {
            throw new RuntimeException("Error building URL with params", e);
        }
    }

    /**
     * Encode URL component
     * 
     * @param value the value to encode
     * @return the encoded value
     */
    public static String encode(String value) {
        try {
            return java.net.URLEncoder.encode(value, "UTF-8");
        } catch (Exception e) {
            throw new RuntimeException("Error encoding URL component", e);
        }
    }

    /**
     * Decode URL component
     * 
     * @param value the value to decode
     * @return the decoded value
     */
    public static String decode(String value) {
        try {
            return java.net.URLDecoder.decode(value, "UTF-8");
        } catch (Exception e) {
            throw new RuntimeException("Error decoding URL component", e);
        }
    }

    /**
     * Check if a string is a valid URL
     * 
     * @param url the URL to check
     * @return true if valid URL
     */
    public static boolean isValidUrl(String url) {
        try {
            new java.net.URL(url);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
