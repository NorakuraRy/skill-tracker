/*
 * Copyright (c) 2026 SkillTracker
 */

package com.example.skilltracker.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 認証関連のコントローラー.
 */
@Controller
public class AuthController {
	
	/** ログイン画面のURL. */
	private static final String LOGIN_URL = "/login";
	
	/** ログイン画面のテンプレート名. */
	private static final String LOGIN_TEMPLATE = "auth/login";

	/**
	 * ログイン画面を表示する.
	 * 
	 * @return ログイン画面のテンプレート名
	 */
	@GetMapping(LOGIN_URL)
	public String login() {
		return LOGIN_TEMPLATE;
	}
}
