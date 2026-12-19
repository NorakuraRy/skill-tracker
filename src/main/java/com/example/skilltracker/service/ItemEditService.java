package com.example.skilltracker.service;

import com.example.skilltracker.dto.ItemCompleteOutDto;
import com.example.skilltracker.dto.ItemDetailOutDto;
import com.example.skilltracker.exception.ItemBusinessException;
import com.example.skilltracker.exception.ItemErrorCode;
import com.example.skilltracker.form.ItemCreateForm;
import com.example.skilltracker.form.ItemUpdateForm;
import com.example.skilltracker.repository.ItemEditRepository;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** FN-03-02 項目情報取得 / FN-03-03 項目新規登録 / FN-03-04 項目更新 / FN-03-05 タスク完了状態更新。 */
@Service
public class ItemEditService {

    private static final int TYPE_CATEGORY = 1;
    private static final int TYPE_TASK = 2;

    private final ItemEditRepository repository;

    public ItemEditService(ItemEditRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public ItemDetailOutDto getItem(Long userId, int itemId) {
        return repository.select001(userId, itemId)
                .orElseThrow(() -> new ItemBusinessException(ItemErrorCode.ERR_ITEM_004));
    }

    @Transactional
    public void createItem(Long userId, ItemCreateForm form) {
        validateParent(userId, null, form.parentItemId());
        try {
            repository.insert001(userId, form.itemName(), form.itemTypeId(), form.parentItemId());
        } catch (DuplicateKeyException e) {
            // 部分ユニークインデックス（uq_items_category_user_name）違反＝分類名の重複
            throw new ItemBusinessException(ItemErrorCode.ERR_ITEM_003);
        }
    }

    @Transactional
    public void updateItem(Long userId, int itemId, ItemUpdateForm form) {
        // 1. 存在・所有者チェック（他ユーザの項目も「存在しない」扱い）
        ItemDetailOutDto current = getItem(userId, itemId);

        // 2. 親の検証
        validateParent(userId, itemId, form.parentItemId());

        // 3. 整合性チェック：子を持つ分類はタスクへ変更できない
        boolean categoryToTask = current.itemTypeId() == TYPE_CATEGORY && form.itemTypeId() == TYPE_TASK;
        if (categoryToTask && repository.hasChildren(userId, itemId)) {
            throw new ItemBusinessException(ItemErrorCode.ERR_ITEM_001);
        }

        // 4. 更新
        try {
            int updated = repository.update001(userId, itemId, form.itemName(), form.itemTypeId(),
                    form.parentItemId(), form.isCompleted());
            if (updated == 0) {
                throw new ItemBusinessException(ItemErrorCode.ERR_ITEM_004);
            }
        } catch (DuplicateKeyException e) {
            throw new ItemBusinessException(ItemErrorCode.ERR_ITEM_003);
        }
    }

    /**
     * FN-03-05 タスク完了状態更新。
     * 存在チェック・所有者チェック・タスク種別チェックは UPDATE の WHERE 句でまとめて行い、
     * 更新件数0件（存在しない・他ユーザ・分類項目）は ERR_ITEM_004（対象なし）とする。
     */
    @Transactional
    public ItemCompleteOutDto updateCompleted(Long userId, int itemId, boolean isCompleted) {
        int updated = repository.updateCompleted(userId, itemId, isCompleted);
        if (updated == 0) {
            throw new ItemBusinessException(ItemErrorCode.ERR_ITEM_004);
        }
        return new ItemCompleteOutDto(itemId, isCompleted);
    }

    /**
     * 親項目の検証。ログインユーザの分類項目であること、かつ自身・配下を親にしないこと。
     * 違反時のエラーIDは未定義のため、暫定的に ERR_ITEM_004（対象なし）として扱う。
     */
    private void validateParent(Long userId, Integer itemId, Integer parentItemId) {
        if (parentItemId == null) {
            return;
        }
        if (!repository.isValidParent(userId, parentItemId)) {
            throw new ItemBusinessException(ItemErrorCode.ERR_ITEM_004);
        }
        if (itemId != null && repository.isInSubtree(userId, itemId, parentItemId)) {
            throw new ItemBusinessException(ItemErrorCode.ERR_ITEM_004);
        }
    }
}
