/*
 * Copyright (c) 2026 SkillTracker
 */

package com.example.skilltracker.repository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.skilltracker.dto.UserOutDto;
import com.example.skilltracker.entity.UserEntity;
import com.example.skilltracker.mapper.UserMapper;

/**
 * UserRepositoryImplの単体テスト.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("UserRepositoryImplの単体テスト")
class UserRepositoryImplTest {

	/** ユーザ情報Mapper. */
	@Mock
	private UserMapper userMapper;

	/** ユーザ情報Repository. */
	@InjectMocks
	private UserRepositoryImpl userRepositoryImpl;

	@Test
	@DisplayName("正常系：ユーザ情報が1件取得できた場合、UserOutDtoに変換して返却すること")
	void select001_Test001() {
		// モック設定
		UserEntity entity = new UserEntity();
		entity.setUserId(1L);
		entity.setUserName("testuser");
		entity.setPassword("$2a$10$hashedpassword");
		when(userMapper.select001("testuser")).thenReturn(List.of(entity));

		// 実行
		UserOutDto result = userRepositoryImpl.select001("testuser");

		// 結果の検証
		assertNotNull(result);
		assertEquals(1L, result.getUserId());
		assertEquals("testuser", result.getUserName());
		assertEquals("$2a$10$hashedpassword", result.getPassword());
		
		// 処理を実施した回数の検証
		verify(userMapper, times(1)).select001("testuser");
	}

	@Test
	@DisplayName("異常系：ユーザ情報が0件（空リスト）の場合、IllegalArgumentExceptionがスローされること")
	void select001_Test002() {
		// モック設定
		when(userMapper.select001("testuser")).thenReturn(Collections.emptyList());

		// 例外がスローされることを検証
		IllegalArgumentException ex = assertThrows(
				IllegalArgumentException.class,
				() -> userRepositoryImpl.select001("testuser"));

		// 例外メッセージの検証
		assertEquals("ユーザ情報が取得できませんでした。", ex.getMessage());
		
		// 処理を実施した回数の検証
		verify(userMapper, times(1)).select001("testuser");
	}

	@Test
	@DisplayName("異常系：ユーザ情報がnullの場合、IllegalArgumentExceptionがスローされること")
	void select001_Test003() {
		// モック設定
		when(userMapper.select001("testuser")).thenReturn(null);

		// 例外がスローされることを検証
		IllegalArgumentException ex = assertThrows(
				IllegalArgumentException.class,
				() -> userRepositoryImpl.select001("testuser"));

		// 例外メッセージの検証
		assertEquals("ユーザ情報が取得できませんでした。", ex.getMessage());
		
		// 処理を実施した回数の検証
		verify(userMapper, times(1)).select001("testuser");
	}

	@Test
	@DisplayName("異常系：ユーザ情報が複数件取得された場合、IllegalStateExceptionがスローされること")
	void select001_Test004() {
		// モック設定
		UserEntity entity1 = new UserEntity();
		entity1.setUserId(1L);
		entity1.setUserName("testuser");

		UserEntity entity2 = new UserEntity();
		entity2.setUserId(2L);
		entity2.setUserName("testuser");

		when(userMapper.select001("testuser")).thenReturn(List.of(entity1, entity2));

		// 例外がスローされることを検証
		IllegalStateException ex = assertThrows(
				IllegalStateException.class,
				() -> userRepositoryImpl.select001("testuser"));

		// 例外メッセージの検証
		assertEquals("複数件のユーザ情報が取得されました。", ex.getMessage());
		
		// 処理を実施した回数の検証
		verify(userMapper, times(1)).select001("testuser");
	}
}