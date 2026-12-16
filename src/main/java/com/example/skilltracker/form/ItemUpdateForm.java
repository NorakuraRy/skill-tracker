package com.example.skilltracker.form;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import com.fasterxml.jackson.annotation.JsonProperty;

/** 項目更新（PUT /api/v1/items/{id}）のリクエストボディ。 */
public record ItemUpdateForm(
		@NotBlank @Size(max = 50) String itemName,
		@NotNull @Min(1) @Max(2) Integer itemTypeId,
		Integer parentItemId,
		@NotNull @JsonProperty("isCompleted") Boolean isCompleted) {
}
