package com.example.skilltracker.form;

import jakarta.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonProperty;

/** タスク完了状態更新（PATCH /api/v1/items/{id}/complete）のリクエストボディ。 */
public record ItemCompleteForm(
        @NotNull @JsonProperty("isCompleted") Boolean isCompleted) {
}
