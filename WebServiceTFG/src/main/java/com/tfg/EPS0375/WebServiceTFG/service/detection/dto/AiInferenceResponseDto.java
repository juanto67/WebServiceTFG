package com.tfg.EPS0375.WebServiceTFG.service.detection.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiInferenceResponseDto {
    private String model;

    @JsonProperty("created_at")
    private String createdAt;

    private AiInferenceMessageResponseDto message;

    @JsonProperty("done")
    private Boolean done;

    @JsonProperty("done_reason")
    private String doneReason;

    @JsonProperty("total_duration")
    private Long totalDuration;

    @JsonProperty("load_duration")
    private Long loadDuration;

    @JsonProperty("prompt_eval_count")
    private Integer promptEvalCount;

    @JsonProperty("prompt_eval_cached_count")
    private Integer promptEvalCachedCount;

    @JsonProperty("prompt_eval_duration")
    private Long promptEvalDuration;

    @JsonProperty("eval_count")
    private Integer evalCount;

    @JsonProperty("eval_duration")
    private Long evalDuration;

    @Override
    public String toString() {
        return "{ Modelo: " + model +
                ", Creado: " + createdAt +
                ", Mensaje: " + (message == null ? null : message) +
                ", Terminado: " + done +
                ", Motivo de finalización: " + doneReason +
                ", Duración total: " + totalDuration +
                ", Duración de carga: " + loadDuration +
                ", Tokens de prompt: " + promptEvalCount +
                ", Tokens de prompt en caché: " + promptEvalCachedCount +
                ", Duración de evaluación del prompt: " + promptEvalDuration +
                ", Tokens generados: " + evalCount +
                ", Duración de generación: " + evalDuration + " }";
    }
}
