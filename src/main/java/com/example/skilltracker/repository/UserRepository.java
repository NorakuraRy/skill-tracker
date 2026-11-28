/*
 * Copyright (c) 2025 SkillTracker. All rights reserved.
 */

package com.example.skilltracker.repository;

import com.example.skilltracker.dto.UserOutDto;

/**
 * ユーザ情報Repository.
 */
public interface UserRepository {

	/**
	 * ユーザ名に基づいてユーザ情報を取得する.
	 *
	 * @param userName ユーザ名
	 * @return UserOutDto 該当するユーザ情報
	 */
	UserOutDto select001(String userName);
	
}
