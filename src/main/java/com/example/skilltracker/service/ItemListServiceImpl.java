/*
 * Copyright (c) 2026 SkillTracker. All rights reserved.
 */

package com.example.skilltracker.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.skilltracker.dto.ItemOutDto;
import com.example.skilltracker.repository.ItemRepository;

/**
 * 項目情報サービス実装クラス.
 */
@Service
public class ItemListServiceImpl implements ItemListService {

	/** 項目リポジトリ. */
	private final ItemRepository itemRepository;

	/** コンストラクタ定義. */
	public ItemListServiceImpl(ItemRepository itemRepository) {
		this.itemRepository = itemRepository;
	}

	/**
	 * { @inheritDoc }.
	 */
	@Override
	public List<ItemOutDto> getItemList(Long userId) {

		// 入力チェック
		if (userId == null) {
			throw new IllegalArgumentException("ユーザIDがnullです。");
		}

		// ログインユーザの項目一覧を取得する
		return itemRepository.select001(userId);
	}

}
