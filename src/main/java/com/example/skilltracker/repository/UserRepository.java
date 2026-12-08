/*
 * Copyright (c) 2025 SkillTracker. All rights reserved.
 */

package com.example.skilltracker.repository;

import com.example.skilltracker.dto.UserOutDto;
import com.example.skilltracker.dto.UserRegisterInDto;

/**
 * ユーザ情報Repository.
 */
public interface UserRepository {
	
	/**
	 * 既存のユーザ名か調査する.
	 *
	 * @param userName ユーザ名
	 * @return int 該当するユーザ情報の件数
	 */
	int count001(String userName);

	/**
	 * ユーザ名に基づいてユーザ情報を取得する.
	 *
	 * @param userName ユーザ名
	 * @return UserOutDto 該当するユーザ情報
	 */
	UserOutDto select001(String userName);

	/**
	 * ユーザ情報を登録する.
	 *
	 * @param userRegisterInDto ユーザ登録情報
	 * @return boolean 登録成功の場合はtrue、失敗の場合はfalse
	 */
	boolean insert001(UserRegisterInDto userRegisterInDto);

}
