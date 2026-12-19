package com.example.skilltracker.mapper;

import com.example.skilltracker.dto.ItemDetailOutDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 項目の取得（1件）・登録・更新用マッパー。SQLは resources/mapper/ItemEditMapper.xml。 */
@Mapper
public interface ItemEditMapper {

    /** 指定ID・ログインユーザの項目を1件取得する。 */
    ItemDetailOutDto select001(@Param("userId") Long userId, @Param("itemId") int itemId);

    int insert001(@Param("userId") Long userId,
                  @Param("itemName") String itemName,
                  @Param("itemTypeId") int itemTypeId,
                  @Param("parentItemId") Integer parentItemId);

    int update001(@Param("userId") Long userId,
                  @Param("itemId") int itemId,
                  @Param("itemName") String itemName,
                  @Param("itemTypeId") int itemTypeId,
                  @Param("parentItemId") Integer parentItemId,
                  @Param("isCompleted") boolean isCompleted);

    /** タスク項目の完了状態のみを更新する。分類・他ユーザ・存在しないIDの場合は0件。 */
    int update002(@Param("userId") Long userId,
                  @Param("itemId") int itemId,
                  @Param("isCompleted") boolean isCompleted);

    /** 指定項目を親に持つ項目の件数。 */
    int count001(@Param("userId") Long userId, @Param("itemId") int itemId);

    /** 親として有効（ログインユーザの分類項目）かの件数。 */
    int count002(@Param("userId") Long userId, @Param("parentItemId") int parentItemId);

    /** 親候補が、更新対象項目自身またはその配下に含まれるかの件数（循環参照チェック）。 */
    int count003(@Param("userId") Long userId,
                 @Param("itemId") int itemId,
                 @Param("parentItemId") int parentItemId);
}
