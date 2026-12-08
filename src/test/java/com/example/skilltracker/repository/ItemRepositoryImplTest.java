/*
 * Copyright (c) 2026 SkillTracker
 */

package com.example.skilltracker.repository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.skilltracker.dto.ItemOutDto;
import com.example.skilltracker.entity.ItemEntity;
import com.example.skilltracker.mapper.ItemMapper;

/**
 * ItemRepositoryImplの単体テスト.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ItemRepositoryImplの単体テスト")
public class ItemRepositoryImplTest {
	
	/** 項目情報Mapper. */
	@Mock
	private ItemMapper itemMapper;

	/** 項目情報Repository. */
	@InjectMocks
	private ItemRepositoryImpl itemRepositoryImpl;

	@Test
	@DisplayName("正常系：ユーザ情報に基づいて取得した1件のデータをItemOutDtoに変換して返却すること")
	void select001_Test001() {
		
		// モック設定
		ItemEntity entity = new ItemEntity();
		entity.setItemId(1L);
		entity.setItemName("testitem");
		
		when(itemMapper.select001(1L)).thenReturn(List.of(entity));
		
		// 実行
		List<ItemOutDto> result = itemRepositoryImpl.select001(1L);
		
		// 結果の検証
		assertNotNull(result);
		assertEquals(1, result.size());
		
	}

}
