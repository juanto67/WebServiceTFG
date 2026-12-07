package com.tfg.EPS0375.WebServiceTFG.service.detection.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class AiInferenceRequestDto {
    @JsonProperty("model")
    private String model;
    @JsonProperty("stream")
    private boolean stream;
    @JsonProperty("messages")
    private List<AiInferenceMessageRequestDto> messages;
}
