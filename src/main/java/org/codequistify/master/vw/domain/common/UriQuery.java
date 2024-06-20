package org.codequistify.master.vw.domain.common;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.StringJoiner;

public final class UriQuery {
    private final String fullQueryString;

    private UriQuery(String fullQueryString) {
        this.fullQueryString = fullQueryString;
    }

    public static UriQuery of(Parameter... parameters) {
        StringJoiner query = new StringJoiner("&", "?", "").setEmptyValue("");
        for (Parameter parameter : parameters) {
            query.add(encode(parameter.name()) + "=" + encode(parameter.value()));
        }
        return new UriQuery(query.toString());
    }

    public String fullQueryString() {
        return fullQueryString;
    }

    public String appendTo(String baseUrl) {
        return baseUrl + fullQueryString;
    }

    private static String encode(String component) {
        return URLEncoder.encode(component, StandardCharsets.UTF_8)
                .replace("+", "%20")
                .replace("*", "%2A")
                .replace("%7E", "~");
    }

    public record Parameter(String name, String value) {
    }
}
