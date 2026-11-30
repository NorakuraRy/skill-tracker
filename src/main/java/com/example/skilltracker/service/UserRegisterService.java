/*
 * Copyright (c) 2026 SkillTracker. All rights reserved.
 */

package com.example.skilltracker.service;

/**
 * ユーザ登録サービス.
 */
public interface UserRegisterService {
	
	/**
	 * ユーザ登録を行う.
	 *
	 * @param userName ユーザ名
	 * @param password パスワード
	 * @return boolean 登録成功の場合はtrue、失敗の場合はfalse
	 */
	boolean registerUser(String userName, String password);

}
