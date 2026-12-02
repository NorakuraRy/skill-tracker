/*
 * Copyright (c) 2026. SkillTracker All rights reserved.
 */

package com.example.skilltracker.repository;

import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Repository;

import com.example.skilltracker.dto.ItemOutDto;
import com.example.skilltracker.entity.ItemEntity;
import com.example.skilltracker.mapper.ItemMapper;

/**
 * 項目情報Repositoryの実装クラス.
 */
@Repository
public class ItemRepositoryImpl implements ItemRepository {
	
	/**
	 * 項目情報Mapper.
	 */
	private final ItemMapper itemMapper;
	
	/**
	 * コンストラクタ定義.
	 */
	public ItemRepositoryImpl(ItemMapper itemMapper) {
		this.itemMapper = itemMapper;
	}

	/**
	 * { @inheritDoc }.
	 */
	@Override
	public List<ItemOutDto> select001(Long userId) {
		
		// 入力チェック
		if (Objects.isNull(userId)) {
			throw new IllegalArgumentException("ユーザIDがnullです。");
		}
		
		// ユーザIDに基づいて項目情報を取得する
		List<ItemEntity> itemEntityList = itemMapper.select001(userId);
		
		// 項目情報をDTOに変換する
		List<ItemOutDto> itemOutDtoList = itemEntityList.stream().map(itemEntity -> {
			ItemOutDto itemOutDto = new ItemOutDto();
			itemOutDto.setItemId(itemEntity.getItemId());
			itemOutDto.setItemName(itemEntity.getItemName());
			itemOutDto.setItemTypeId(itemEntity.getItemTypeId());
			itemOutDto.setParentItemId(itemEntity.getParentItemId());
			itemOutDto.setIsCompleted(itemEntity.getIsCompleted());
			return itemOutDto;
		}).toList();
		
		return itemOutDtoList;
	}

}
