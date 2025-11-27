package com.ecommerce.whatsapp.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class WhatsAppWebhook {

    private String event;
    private String session;
    private PayloadData payload;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class PayloadData {
        private String id;
        private Long timestamp;
        private String from;
        private String body;
        private String type;
        
        @JsonProperty("fromMe")
        private Boolean fromMe;
    }
}
