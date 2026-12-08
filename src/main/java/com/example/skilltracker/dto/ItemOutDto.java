/*
 * Copyright (c) 2026 SkillTracker
 */

package com.example.skilltracker.dto;

import lombok.Data;

/**
 * 項目情報OutDto.
 */
@Data
public class ItemOutDto {

	/** 項目ID. */
	private Long itemId;

	/** 項目名. */
	private String itemName;
	
	/** 項目種別ID. */
	private Long itemTypeId;

	/** 親項目ID. */
	private Long parentItemId;

	/** 完了フラグ(完了：true). */
	private Boolean isCompleted;
	
}
