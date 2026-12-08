/*
 * Copyright (c) 2026 SkillTracker Project
 */

package com.example.skilltracker.controller;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.skilltracker.config.SecurityConfig;
import com.example.skilltracker.service.UserRegisterService;

/**
 * ユーザ登録画面のコントローラテスト.
 */
@Import(SecurityConfig.class)
@WebMvcTest(RegisterController.class)
class RegisterControllerTest {

	/** MockMvc. */
	@Autowired
	private MockMvc mockMvc;

	/** ユーザ登録サービス. */
	@MockitoBean
	private UserRegisterService userRegisterService;
	
	/** ユーザ登録画面のURL. */
	private static final String REGISTER_URL = "/register";
	
	/** ユーザ登録画面のエラーリダイレクトURL. */
	private static final String REGISTER_ERROR_URL = "/register?error=";
	
	/** ユーザ名のリクエストパラメータ名. */
	private static final String KEY_USER_NAME = "userName";
	
	/** パスワードのリクエストパラメータ名. */
	private static final String KEY_PASSWORD = "password";
	
	/** テスト用のユーザ名. */
	private static final String TEST_USER_NAME = "testuser";
	
	/** テスト用のパスワード. */
	private static final String TEST_PASSWORD = "password123";

	@Test
	@DisplayName("GET /register：ユーザ登録画面が表示される")
	void register_Test001() throws Exception {
		mockMvc.perform(get(REGISTER_URL))
				.andExpect(status().isOk())
				.andExpect(view().name("user/register"));
	}

	@Test
	@DisplayName("POST /register：入力OKかつ登録成功で完了画面へ遷移する")
	void register_Test002() throws Exception {
		when(userRegisterService.registerUser(TEST_USER_NAME, TEST_PASSWORD)).thenReturn(true);

		mockMvc.perform(post(REGISTER_URL)
				.with(csrf())
				.param(KEY_USER_NAME, TEST_USER_NAME)
				.param(KEY_PASSWORD, TEST_PASSWORD))
				.andExpect(status().isOk())
				.andExpect(view().name("user/register_complete"));

		verify(userRegisterService, times(1)).registerUser(TEST_USER_NAME, TEST_PASSWORD);
	}

	@Test
	@DisplayName("POST /register：ユーザ名未入力でredirect:/register?error=user_emptyになる")
	void register_Test003() throws Exception {
		mockMvc.perform(post(REGISTER_URL)
				.with(csrf())
				.param(KEY_USER_NAME, "")
				.param(KEY_PASSWORD, TEST_PASSWORD))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl(REGISTER_ERROR_URL + "user_empty"));

		verify(userRegisterService, never()).registerUser(anyString(), anyString());
	}

	@Test
	@DisplayName("POST /register：ユーザ名重複でredirect:/register?error=user_duplicateになる")
	void register_Test004() throws Exception {
		when(userRegisterService.registerUser(TEST_USER_NAME, TEST_PASSWORD)).thenReturn(false);

		mockMvc.perform(post(REGISTER_URL)
				.with(csrf())
				.param(KEY_USER_NAME, TEST_USER_NAME)
				.param(KEY_PASSWORD, TEST_PASSWORD))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl(REGISTER_ERROR_URL + "user_duplicate"));
	}
}
