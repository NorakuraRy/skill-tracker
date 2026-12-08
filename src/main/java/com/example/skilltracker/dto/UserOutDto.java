/*
 * Copyright (c) 2026 SkillTracker. All rights reserved.
 */

package com.example.skilltracker.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * ユーザ情報出力DTO.
 */
@Data
@NoArgsConstructor
public class UserOutDto {
	
	/** ユーザID. */
	private Long userId;

	/** ユーザ名. */
	private String userName;

	/** ユーザパスワード. */
	private String password;

}
