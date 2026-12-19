package com.example.skilltracker.repository;

import com.example.skilltracker.dto.ItemDetailOutDto;
import com.example.skilltracker.mapper.ItemEditMapper;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class ItemEditRepository {

    private final ItemEditMapper mapper;

    public ItemEditRepository(ItemEditMapper mapper) {
        this.mapper = mapper;
    }

    public Optional<ItemDetailOutDto> select001(Long userId, int itemId) {
        return Optional.ofNullable(mapper.select001(userId, itemId));
    }

    public void insert001(Long userId, String itemName, int itemTypeId, Integer parentItemId) {
        mapper.insert001(userId, itemName, itemTypeId, parentItemId);
    }

    /** @return 更新件数（0件は対象なし） */
    public int update001(Long userId, int itemId, String itemName, int itemTypeId,
                         Integer parentItemId, boolean isCompleted) {
        return mapper.update001(userId, itemId, itemName, itemTypeId, parentItemId, isCompleted);
    }

    /** @return 更新件数（0件は対象のタスクなし） */
    public int updateCompleted(Long userId, int itemId, boolean isCompleted) {
        return mapper.update002(userId, itemId, isCompleted);
    }

    public boolean hasChildren(Long userId, int itemId) {
        return mapper.count001(userId, itemId) > 0;
    }

    public boolean isValidParent(Long userId, int parentItemId) {
        return mapper.count002(userId, parentItemId) > 0;
    }

    public boolean isInSubtree(Long userId, int itemId, int parentItemId) {
        return mapper.count003(userId, itemId, parentItemId) > 0;
    }
}
