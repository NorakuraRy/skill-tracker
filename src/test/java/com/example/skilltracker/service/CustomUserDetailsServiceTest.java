/*
 * Copyright (c) 2026 SkillTracker
 */

package com.example.skilltracker.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;

import com.example.skilltracker.dto.UserOutDto;
import com.example.skilltracker.repository.UserRepository;

/**
 * CustomUserDetailsServiceの単体テスト.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("CustomUserDetailsServiceの単体テスト")
class CustomUserDetailsServiceTest {

	/** ユーザ情報Repository. */
	@Mock
	private UserRepository userRepository;

	/** テスト対象Service. */
	@InjectMocks
	private CustomUserDetailsService customUserDetailsService;

	@Test
	@DisplayName("正常系：ユーザ情報が取得できた場合、UserDetailsが返却されること")
	void loadUserByUsername_Test001() {
		// モック設定
		UserOutDto dto = new UserOutDto();
		dto.setUserId(1L);
		dto.setUserName("testuser");
		dto.setPassword("$2a$10$hashedpassword");

		when(userRepository.select001("testuser")).thenReturn(dto);

		// 実行
		UserDetails result = customUserDetailsService.loadUserByUsername("testuser");

		// 結果の検証
		assertNotNull(result);
		assertEquals("testuser", result.getUsername());
		assertEquals("$2a$10$hashedpassword", result.getPassword());
		assertTrue(result.getAuthorities().stream()
				.anyMatch(auth -> auth.getAuthority().equals("ROLE_USER")));
		
		// 処理を実施した回数の検証
		verify(userRepository, times(1)).select001("testuser");
	}

	@Test
	@DisplayName("異常系：ユーザ情報取得時にIllegalArgumentExceptionが発生した場合、そのままスローされること")
	void loadUserByUsername_Test002() {
		// モック設定
		when(userRepository.select001("testuser"))
				.thenThrow(new IllegalArgumentException("ユーザ情報が取得できませんでした。"));

		// 実行 & 結果の検証(IllegalArgumentExceptionがスローされること)	
		assertThrows(
				IllegalArgumentException.class,
				() -> customUserDetailsService.loadUserByUsername("testuser"));

		// 処理を実施した回数の検証
		verify(userRepository, times(1)).select001("testuser");
	}
}