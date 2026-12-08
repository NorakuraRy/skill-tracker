/*
 * Copyright (c) 2026 SkillTracker. All rights reserved.
 */

package com.example.skilltracker.dto;

import lombok.Data;

/**
 * ユーザ登録入力DTO.
 */
@Data
public class UserRegisterInDto {

	/** ユーザ名. */
	private String userName;
	
	/** パスワード. */
	private String password;
	
}
