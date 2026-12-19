package com.example.skilltracker.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/** タスク完了状態更新（PATCH /api/v1/items/{id}/complete）のレスポンス。 */
public record ItemCompleteOutDto(
        Integer itemId,
        @JsonProperty("isCompleted") Boolean isCompleted) {
}
