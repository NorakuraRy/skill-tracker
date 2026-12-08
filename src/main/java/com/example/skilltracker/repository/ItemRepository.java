/*
 * Copyright (c) 2026 SkillTracker. All rights reserved.
 */

package com.example.skilltracker.repository;

import java.util.List;

import com.example.skilltracker.dto.ItemOutDto;

/**
 * 項目情報Repository.
 */
public interface ItemRepository {

	/**
	 * ユーザIDに基づいて項目情報を取得する.
	 *
	 * @param userId ユーザID
	 * @return List<ItemOutDto> 項目情報のリスト
	 */
	List<ItemOutDto> select001(Long userId);

}
