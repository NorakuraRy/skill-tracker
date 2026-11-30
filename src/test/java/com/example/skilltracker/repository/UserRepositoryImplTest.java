/*
 * Copyright (c) 2026 SkillTracker
 */

package com.example.skilltracker.repository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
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
import com.example.skilltracker.dto.UserRegisterInDto;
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

	@Test
	@DisplayName("正常系：ユーザ登録が成功した場合、trueを返却する")
	void insert001_Test001() {
		// モック設定
		UserRegisterInDto userRegisterInDto = new UserRegisterInDto();
		userRegisterInDto.setUserName("testuser");
		userRegisterInDto.setPassword("$2a$10$hashedpassword");

		UserEntity userEntity = new UserEntity();
		userEntity.setUserName(userRegisterInDto.getUserName());
		userEntity.setPassword(userRegisterInDto.getPassword());

		when(userMapper.insert001(userEntity)).thenReturn(1L);

		// 実行
		boolean result = userRepositoryImpl.insert001(userRegisterInDto);

		// 結果の検証
		assertTrue(result);

		// 処理を実施した回数の検証
		verify(userMapper, times(1)).insert001(userEntity);
	}

	@Test
	@DisplayName("異常系：ユーザ登録が失敗した場合、IllegalStateExceptionがスローされること")
	void insert001_Test002() {
		// モック設定
		UserRegisterInDto userRegisterInDto = new UserRegisterInDto();
		userRegisterInDto.setUserName("testuser");
		userRegisterInDto.setPassword("$2a$10$hashedpassword");

		UserEntity userEntity = new UserEntity();
		userEntity.setUserName(userRegisterInDto.getUserName());
		userEntity.setPassword(userRegisterInDto.getPassword());

		when(userMapper.insert001(userEntity)).thenReturn(0L);

		// 例外がスローされることを検証
		IllegalStateException ex = assertThrows(
				IllegalStateException.class,
				() -> userRepositoryImpl.insert001(userRegisterInDto));

		// 例外メッセージの検証
		assertEquals("ユーザ情報の登録に失敗しました。", ex.getMessage());

		// 処理を実施した回数の検証
		verify(userMapper, times(1)).insert001(userEntity);
	}

	@Test
	@DisplayName("異常系：ユーザ名が空の場合、IllegalArgumentExceptionがスローされること")
	void insert001_Test003() {
		// モック設定
		UserRegisterInDto userRegisterInDto = new UserRegisterInDto();
		userRegisterInDto.setUserName("");
		userRegisterInDto.setPassword("$2a$10$hashedpassword");

		// 例外がスローされることを検証
		IllegalArgumentException ex = assertThrows(
				IllegalArgumentException.class,
				() -> userRepositoryImpl.insert001(userRegisterInDto));

		// 例外メッセージの検証
		assertEquals("ユーザ名がnullまたは空です。", ex.getMessage());

		// 処理を実施した回数の検証
		verify(userMapper, never()).insert001(any(UserEntity.class));
	}

	@Test
	@DisplayName("異常系：ユーザ名がnullの場合、IllegalArgumentExceptionがスローされること")
	void insert001_Test004() {
		// モック設定
		UserRegisterInDto userRegisterInDto = new UserRegisterInDto();
		userRegisterInDto.setUserName(null);
		userRegisterInDto.setPassword("$2a$10$hashedpassword");

		// 例外がスローされることを検証
		IllegalArgumentException ex = assertThrows(
				IllegalArgumentException.class,
				() -> userRepositoryImpl.insert001(userRegisterInDto));

		// 例外メッセージの検証
		assertEquals("ユーザ名がnullまたは空です。", ex.getMessage());

		// 処理を実施した回数の検証
		verify(userMapper, never()).insert001(any(UserEntity.class));
	}

	@Test
	@DisplayName("異常系：パスワードが空の場合、IllegalArgumentExceptionがスローされること")
	void insert001_Test005() {
		// モック設定
		UserRegisterInDto userRegisterInDto = new UserRegisterInDto();
		userRegisterInDto.setUserName("testuser");
		userRegisterInDto.setPassword("");

		// 例外がスローされることを検証
		IllegalArgumentException ex = assertThrows(
				IllegalArgumentException.class,
				() -> userRepositoryImpl.insert001(userRegisterInDto));

		// 例外メッセージの検証
		assertEquals("パスワードがnullまたは空です。", ex.getMessage());

		// 処理を実施した回数の検証
		verify(userMapper, never()).insert001(any(UserEntity.class));

	}

	@Test
	@DisplayName("異常系：パスワードがnullの場合、IllegalArgumentExceptionがスローされること")
	void insert001_Test006() {
		// モック設定
		UserRegisterInDto userRegisterInDto = new UserRegisterInDto();
		userRegisterInDto.setUserName("testuser");
		userRegisterInDto.setPassword(null);

		// 例外がスローされることを検証
		IllegalArgumentException ex = assertThrows(
				IllegalArgumentException.class,
				() -> userRepositoryImpl.insert001(userRegisterInDto));

		// 例外メッセージの検証
		assertEquals("パスワードがnullまたは空です。", ex.getMessage());

		// 処理を実施した回数の検証
		verify(userMapper, never()).insert001(any(UserEntity.class));
	}

	@Test
	@DisplayName("異常系：ユーザ登録情報がnullの場合、IllegalArgumentExceptionがスローされること")
	void insert001_Test007() {
		// モック設定
		UserRegisterInDto userRegisterInDto = null;

		// 例外がスローされることを検証
		IllegalArgumentException ex = assertThrows(
				IllegalArgumentException.class,
				() -> userRepositoryImpl.insert001(userRegisterInDto));

		// 例外メッセージの検証
		assertEquals("ユーザ登録情報がnullです。", ex.getMessage());

		// 処理を実施した回数の検証
		verify(userMapper, never()).insert001(any(UserEntity.class));
	}

	@Test
	@DisplayName("正常系：該当するユーザ件数が取得できること")
	void count001_Test001() {

		// モック設定
		String userName = "testuser";
		when(userMapper.count001(userName)).thenReturn(1);

		// 実行
		int result = userRepositoryImpl.count001(userName);

		// 検証
		assertEquals(result, 1L);
		// 処理を実施した回数の検証
		verify(userMapper, times(1)).count001(userName);

	}

	@Test
	@DisplayName("異常系：ユーザ名が空の場合、IllegalArgumentExceptionがスローされること")
	void count001_Test002() {

		// モック設定
		String userName = "";

		// 例外がスローされることを検証
		IllegalArgumentException ex = assertThrows(
			IllegalArgumentException.class,
			() -> userRepositoryImpl.count001(userName));

		// 例外メッセージの検証
		assertEquals("ユーザ名がnullまたは空です。", ex.getMessage());

		// 処理を実施した回数の検証
		verify(userMapper, never()).count001(any());

	}

	@Test
	@DisplayName("異常系：ユーザ名がnullの場合、IllegalArgumentExceptionがスローされること")
	void count001_Test003() {

		// モック設定
		String userName = null;

		// 例外がスローされることを検証
		IllegalArgumentException ex = assertThrows(
			IllegalArgumentException.class,
			() -> userRepositoryImpl.count001(userName));

		// 例外メッセージの検証
		assertEquals("ユーザ名がnullまたは空です。", ex.getMessage());

		// 処理を実施した回数の検証
		verify(userMapper, never()).count001(any());

	}

}