/*
 * Copyright (c) 2026 SkillTracker Project
 */

package com.example.skilltracker.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.skilltracker.dto.UserRegisterInDto;
import com.example.skilltracker.repository.UserRepository;

/**
 * ユーザ登録サービスの単体テスト.
 */
@ExtendWith(MockitoExtension.class)
class UserRegisterServiceImplTest {

	/** ユーザリポジトリのモック. */
	@Mock
	private UserRepository userRepository;

	/** パスワードエンコーダのモック. */
	@Mock
	private PasswordEncoder passwordEncoder;

	/** テスト対象のサービス(テスト対象). */
	private UserRegisterServiceImpl service;

	/** テスト前処理. */
	@BeforeEach
	void beforeEach() {
		service = new UserRegisterServiceImpl(userRepository, passwordEncoder);
	}

	@Test
	@DisplayName("登録成功：重複がない場合、パスワードをハッシュ化して登録しtrueを返す")
	void registerUser_Test001() {
		
		// モック設定
		String inputUserName = "testuser";
		String inputPassword = "password123";
		String encodedPassword = "{bcrypt}$2a$10$encodedhash";

		when(userRepository.count001(inputUserName)).thenReturn(0);
		when(passwordEncoder.encode(inputPassword)).thenReturn(encodedPassword);
		when(userRepository.insert001(any(UserRegisterInDto.class))).thenReturn(true);

		// 実行
		boolean result = service.registerUser(inputUserName, inputPassword);

		// 検証
		assertTrue(result);
		verify(userRepository, times(1)).count001(inputUserName);
		verify(passwordEncoder, times(1)).encode(inputPassword);

	}

	@Test
	@DisplayName("登録失敗（ユーザ重複）：count001が1以上を返す場合、登録せずfalseを返す")
	void registerUser_Test002() {
		// given
		String duplicateUserName = "existinguser";
		when(userRepository.count001(duplicateUserName)).thenReturn(1);

		// when
		boolean result = service.registerUser(duplicateUserName, "password123");

		// then
		assertFalse(result);
		verify(userRepository, times(1)).count001(duplicateUserName);
		verify(passwordEncoder, never()).encode(anyString());
		verify(userRepository, never()).insert001(any());
	}

	@Test
	@DisplayName("登録失敗（INSERTがfalse）：登録せずfalseを返す")
	void registerUser_Test003() {
		
		// モック設定
		String inputUserName = "testuser";
		String inputPassword = "password123";
		String encodedPassword = "{bcrypt}$2a$10$encodedhash";
		
		when(userRepository.count001(inputUserName)).thenReturn(0);
		when(passwordEncoder.encode(inputPassword)).thenReturn(encodedPassword);
		when(userRepository.insert001(any(UserRegisterInDto.class))).thenReturn(false);

		// 実行
		boolean result = service.registerUser(inputUserName, inputPassword);

		// 検証
		assertFalse(result);
		verify(userRepository, times(1)).insert001(any(UserRegisterInDto.class));
	}
}