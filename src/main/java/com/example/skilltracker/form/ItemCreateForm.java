package com.example.skilltracker.form;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** 項目新規登録（POST /api/v1/items）のリクエストボディ。 */
public record ItemCreateForm(
        @NotBlank @Size(max = 50) String itemName,
        @NotNull @Min(1) @Max(2) Integer itemTypeId,
        Integer parentItemId) {
}
