/*
 * Copyright (c) 2026 SkillTracker
 */

package com.example.skilltracker.service;

import java.util.List;

import com.example.skilltracker.dto.ItemOutDto;

/**
 * 項目情報サービスインターフェース.
 */
public interface ItemListService {
	
	/**
	 * ユーザIDに基づいて項目情報を取得する.
	 *
	 * @param userId ユーザID
	 * @return 項目情報のリスト
	 */
	List<ItemOutDto> getItemList(Long userId);

}
