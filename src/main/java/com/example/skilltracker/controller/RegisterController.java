/*
 * Copyright (c) 2026 SkillTracker
 */

package com.example.skilltracker.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.skilltracker.service.UserRegisterService;

/**
 * ユーザ登録のコントローラー.
 */
@Controller
public class RegisterController {
	
	/** ユーザ登録サービス. */
	private final UserRegisterService userRegisterService;
	
	/** コンストラクタ定義. */
	public RegisterController(UserRegisterService userRegisterService) {
		this.userRegisterService = userRegisterService;
	}
	
	/** ユーザ新規登録画面のURL. */
	private static final String REGISTER_URL = "/register";
	
	/** ユーザ新規登録画面のテンプレート名. */
	private static final String REGISTER_TEMPLATE = "user/register";
	
	/** ユーザ新規登録画面のエラーリダイレクトURL. */
	private static final String REGISTER_ERROR_REDIRECT_URL = "redirect:/register?error=";
	
	/** ユーザ新規登録完了画面のテンプレート名. */
	private static final String REGISTER_COMPLETE_TEMPLATE = "user/register_complete";

	/**
	 * ユーザ新規登録画面を表示する.
	 * 
	 * @return ユーザ新規登録画面のテンプレート名
	 */
	@GetMapping(REGISTER_URL)
	public String register() {
		return REGISTER_TEMPLATE;
	}
	
	@PostMapping(REGISTER_URL)
	public String registerComplete(
			@RequestParam("userName") String userName,
			@RequestParam("password") String password) {
		
		// ユーザ名の前後の空白を削除
		userName = userName.trim();
		
		// ユーザ名とパスワードの入力チェック
		String errorType = inputCheck(userName, password);
		if (errorType != null) {
			// 入力チェックNG
			return REGISTER_ERROR_REDIRECT_URL+ errorType;
		}
		
		// ユーザ登録処理
		boolean isRegistered = userRegisterService.registerUser(userName, password);
		
		// ユーザ登録NG
		if (!isRegistered) {
			return REGISTER_ERROR_REDIRECT_URL + "user_duplicate";
		}
		
		// ユーザ登録完了画面を表示
		return REGISTER_COMPLETE_TEMPLATE;
	}
	
	/**
	 * ユーザ名とパスワードの入力チェック.
	 * 
	 * @param userName ユーザ名
	 * @param password パスワード
	 * @return errorType エラー種別（入力チェックOKの場合はnullを返す）
	 */
	private String inputCheck(String userName, String password) {
		
		// ユーザ名とパスワードが空でないこと
		if (userName == null || userName.isEmpty()) {
			return "user_empty";
		}
		
		if (password == null || password.isEmpty()) {
			return "password_empty";
		}
		
		// ユーザ名は50文字以内であること
		if (userName.length() > 50) {
			return "user_size";
		}
		
		// パスワードは8文字以上32文字以内であること
		if (password.length() < 8 || password.length() > 32) {
			return "password_size";
		}
		
		return null;
	}
}
