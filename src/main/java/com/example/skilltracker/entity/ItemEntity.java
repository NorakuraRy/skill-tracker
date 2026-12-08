/*
 * Copyright (c) 2026 SkillTracker
 */

package com.example.skilltracker.entity;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 項目情報Entity.
 */
@Data
public class ItemEntity {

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
	
	/** ユーザID. */
	private Long userId;
	
	/** 登録日時. */
	private LocalDateTime createdAt;
	
	/** 最終更新日時. */
	private LocalDateTime updatedAt;
	
}
