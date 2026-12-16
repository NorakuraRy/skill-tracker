package com.example.skilltracker.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/** 項目情報取得（GET /api/v1/items/{id}）のレスポンス。 */
public record ItemDetailOutDto(
        Integer itemId,
        String itemName,
        Integer itemTypeId,
        Integer parentItemId,
        @JsonProperty("isCompleted") Boolean isCompleted) {
}
