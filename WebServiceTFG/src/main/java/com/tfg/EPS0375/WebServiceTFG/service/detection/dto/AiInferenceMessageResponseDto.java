package com.tfg.EPS0375.WebServiceTFG.service.detection.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class AiInferenceMessageResponseDto {
    @JsonProperty("role")
    private String role;
    @JsonProperty("content")
    private String content;

    @Override
    public String toString() {
        return "(" +
                "Role= " + role +
                ", Content= " + content +
                ')';
    }
}
