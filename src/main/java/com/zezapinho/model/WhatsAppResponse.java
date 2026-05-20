package com.zezapinho.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WhatsAppResponse {
    @JsonProperty("messaging_product")
    private String messagingProduct = "whatsapp";
    @JsonProperty("to")
    private String to;
    @JsonProperty("type")
    private String type = "text";
    @JsonProperty("text")
    private TextContent text;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TextContent {
        @JsonProperty("body")
        private String body;
    }
}