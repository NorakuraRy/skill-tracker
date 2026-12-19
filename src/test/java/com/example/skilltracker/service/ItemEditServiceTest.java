/*
 * Copyright (c) 2026 SkillTracker Project
 */

package com.example.skilltracker.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.skilltracker.dto.ItemCompleteOutDto;
import com.example.skilltracker.exception.ItemBusinessException;
import com.example.skilltracker.exception.ItemErrorCode;
import com.example.skilltracker.repository.ItemEditRepository;

/**
 * 項目編集サービスの単体テスト.
 */
@ExtendWith(MockitoExtension.class)
class ItemEditServiceTest {

	/** ログインユーザID. */
	private static final Long USER_ID = 1L;

	/** 項目ID. */
	private static final int ITEM_ID = 10;

	/** 項目リポジトリのモック. */
	@Mock
	private ItemEditRepository repository;

	/** テスト対象のサービス. */
	private ItemEditService service;

	/** テスト前処理. */
	@BeforeEach
	void beforeEach() {
		service = new ItemEditService(repository);
	}

	@Test
	@DisplayName("完了状態更新成功：完了(true)に更新し、項目IDと更新後の完了状態を返す")
	void updateCompleted_Test001() {

		// モック設定
		when(repository.updateCompleted(USER_ID, ITEM_ID, true)).thenReturn(1);

		// 実行
		ItemCompleteOutDto result = service.updateCompleted(USER_ID, ITEM_ID, true);

		// 検証
		assertEquals(ITEM_ID, result.itemId());
		assertTrue(result.isCompleted());
		verify(repository).updateCompleted(USER_ID, ITEM_ID, true);
	}

	@Test
	@DisplayName("完了状態更新成功：未完了(false)に戻す場合も更新後の完了状態を返す")
	void updateCompleted_Test002() {

		// モック設定
		when(repository.updateCompleted(USER_ID, ITEM_ID, false)).thenReturn(1);

		// 実行
		ItemCompleteOutDto result = service.updateCompleted(USER_ID, ITEM_ID, false);

		// 検証
		assertEquals(ITEM_ID, result.itemId());
		assertFalse(result.isCompleted());
	}

	@Test
	@DisplayName("完了状態更新失敗：更新件数0件（存在しない・他ユーザ・分類項目）の場合はERR_ITEM_004")
	void updateCompleted_Test003() {

		// モック設定
		when(repository.updateCompleted(USER_ID, ITEM_ID, true)).thenReturn(0);

		// 実行・検証
		ItemBusinessException e = assertThrows(ItemBusinessException.class,
				() -> service.updateCompleted(USER_ID, ITEM_ID, true));
		assertEquals(ItemErrorCode.ERR_ITEM_004, e.getErrorCode());
	}
}
