/*
 * Copyright (c) 2026 SkillTracker. All rights reserved.
 */

package com.example.skilltracker.entity;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * ユーザ情報Entity.
 */
@Data
public class UserEntity {
	
	/** ユーザID. */
	private Long userId;
	
	/** ユーザ名. */
	private String userName;
	
	/** ユーザパスワード. */
	private String password;
	
	/** 登録日時. */
	private LocalDateTime createdAt;
	
	/** 最終更新日時. */
	private LocalDateTime updatedAt;
	
}
