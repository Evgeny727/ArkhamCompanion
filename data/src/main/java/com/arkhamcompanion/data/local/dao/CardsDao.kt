package com.arkhamcompanion.data.local.dao

import androidx.paging.PagingSource
import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.RawQuery
import androidx.room3.RewriteQueriesToDropUnusedColumns
import androidx.room3.RoomRawQuery
import androidx.room3.Upsert
import com.arkhamcompanion.data.local.cards.CardDetailsEntity
import com.arkhamcompanion.data.local.cards.CardEntity
import com.arkhamcompanion.data.local.cards.CardListItemEntity
import com.arkhamcompanion.data.local.cards.CardSearchResultEntity
import com.arkhamcompanion.data.local.cards.CardSubtypeEntity
import com.arkhamcompanion.data.local.cards.CardTabooInfoEntity
import com.arkhamcompanion.data.local.cards.CardTypeEntity
import com.arkhamcompanion.data.local.cards.FavoriteCardEntity
import com.arkhamcompanion.data.local.cards.FullFanMadeCardEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CardsDao {
    @Upsert
    suspend fun upsertAllCards(cards: List<CardEntity>)

    @Upsert
    suspend fun upsertCardTypes(types: List<CardTypeEntity>)

    @Upsert
    suspend fun upsertCardSubtypes(subtypes: List<CardSubtypeEntity>)

    @Query("SELECT EXISTS(SELECT 1 FROM card)")
    suspend fun isExists(): Boolean

    @Query("DELETE FROM card")
    suspend fun deleteAllCards()

    @RawQuery(observedEntities = [CardEntity::class])
    fun getPagedCardsByIds(query: RoomRawQuery): PagingSource<Int, CardListItemEntity>

    @RawQuery(observedEntities = [CardEntity::class, FavoriteCardEntity::class])
    fun getSearchedCardCodesRaw(query: RoomRawQuery): Flow<List<CardSearchResultEntity>>

    @Query("SELECT code FROM favorite_card")
    fun observeFavoriteCodes(): Flow<List<String>>

    @RewriteQueriesToDropUnusedColumns
    @Query("""
        WITH selected_taboo AS (
            SELECT CASE
                WHEN :tabooSetId = 100 THEN (SELECT MAX(id) FROM taboo_set)
                WHEN :tabooSetId = 0 THEN NULL
                ELSE :tabooSetId
            END AS id
        )
        
        SELECT c.*, p.name AS packName, p.icon_url AS packIconUrl, rp.name AS reprintPackName, 
            e.name AS encounterName, e.icon_url AS encounterIconUrl,
            CASE WHEN fc.code IS NULL THEN 0 ELSE 1 END AS isFavorite 
            FROM card c 
        JOIN pack p ON c.pack_code = p.code
        LEFT JOIN pack rp ON c.reprint_pack_code = rp.code
        LEFT JOIN encounter_set e ON c.encounter_code = e.code
        LEFT JOIN favorite_card fc ON c.code = fc.code
        CROSS JOIN selected_taboo taboo
        WHERE (c.code IN (:codes) OR c.uuid IN (:codes)) AND $TABOO_CLAUSE
    """)
    fun getCardsByCodeFlow(codes: Collection<String>, tabooSetId: Int?): Flow<List<CardDetailsEntity>>

    @Query("SELECT * FROM card")
    suspend fun getAllCards(): List<CardEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(favorite: FavoriteCardEntity)

    @Delete
    suspend fun removeFavorite(favorite: FavoriteCardEntity)

    @Query("DELETE FROM favorite_card")
    suspend fun clearFavoriteCards()

    @RewriteQueriesToDropUnusedColumns
    @Query("""
        SELECT c.*, ts.name as tabooName, ts.date as tabooDate FROM card c 
        LEFT JOIN taboo_set ts ON c.taboo_set_id = ts.id
        WHERE c.code = :code AND c.taboo_set_id IS NOT NULL ORDER BY ts.date DESC
    """)
    fun getTabooHistoryByCodeFlow(code: String): Flow<List<CardTabooInfoEntity>>

    @RewriteQueriesToDropUnusedColumns
    @Query("""
        SELECT * FROM (
            WITH filtered_cards AS (
                $BASE_CARD_LIST_QUERY 
                WHERE c.type_code = 'investigator' 
                AND c.encounter_code IS NULL 
                AND (c.pack_code IN (:packs) OR c.reprint_pack_code IN (:reprintPacks)) 
                AND c.taboo_set_id IS NULL 
                AND c.hidden = 0 
                AND c.search_name LIKE '%' || :name || '%'
            )
            
            $RANKED_CARDS_QUERY
        ) 
        WHERE duplicate_rank = 1 
        ORDER BY sort_by_faction, official DESC
    """)
    fun getAllInvestigatorsByNamePaged(
        name: String,
        packs: Collection<String>,
        reprintPacks: Collection<String>
    ): PagingSource<Int, CardListItemEntity>

    @RewriteQueriesToDropUnusedColumns
    @Query("""
        SELECT * FROM (
            WITH filtered_cards AS (
                $BASE_CARD_LIST_QUERY 
                WHERE c.type_code != 'investigator' 
                AND (c.pack_code IN (:packs) OR c.reprint_pack_code IN (:reprintPacks)) 
                AND c.taboo_set_id IS NULL 
                AND c.hidden = 0 
                AND c.deck_limit > 0 
                AND c.search_name LIKE '%' || :name || '%'
            )
            
            $RANKED_CARDS_QUERY
        ) 
        WHERE duplicate_rank = 1 
        ORDER BY sort_by_faction, official DESC
    """)
    fun getAllPlayableCardsByNamePaged(
        name: String,
        packs: Collection<String>,
        reprintPacks: Collection<String>
    ): PagingSource<Int, CardListItemEntity>

    @RewriteQueriesToDropUnusedColumns
    @Query("""
        $BASE_CARD_LIST_QUERY 
        WHERE c.type_code != 'investigator' 
            AND c.taboo_set_id IS NULL 
            AND c.hidden = 0 
            AND c.deck_limit > 0 
            AND c.search_name LIKE '%' || :name || '%'
        ORDER BY sort_by_faction, official DESC
    """)
    fun getAllPlayableCardsByNamePaged(name: String): PagingSource<Int, CardListItemEntity>

    @RewriteQueriesToDropUnusedColumns
    @Query("""
        $BASE_CARD_LIST_QUERY 
        WHERE id = :id
    """)
    suspend fun getInitialCardFieldsById(id: String): CardListItemEntity

    @RewriteQueriesToDropUnusedColumns
    @Query("""
        WITH selected_taboo AS (
            SELECT CASE
                WHEN :tabooSetId = 100 THEN (SELECT MAX(id) FROM taboo_set)
                WHEN :tabooSetId = 0 THEN NULL
                ELSE :tabooSetId
            END AS id
        )
        
        $BASE_CARD_LIST_QUERY 
        CROSS JOIN selected_taboo taboo
        WHERE c.encounter_code IS NOT NULL
            AND c.xp IS NOT NULL
            AND (
                :ignoreCollection = 1
                OR c.pack_code IN (:collection)
            )
            AND $TABOO_CLAUSE
    """)
    fun getRewardCardsFlow(
        ignoreCollection: Boolean,
        collection: Set<String>,
        tabooSetId: Int
    ): Flow<List<CardListItemEntity>>

    @RewriteQueriesToDropUnusedColumns
    @Query("""
        SELECT c.*,
            e.code AS encounter_set_entity_code,
            e.uuid AS encounter_set_entity_uuid,
            e.name AS encounter_set_entity_name,
            e.real_name AS encounter_set_entity_real_name,
            e.icon_url AS encounter_set_entity_icon_url,
            
            p.code AS pack_entity_code,
            p.uuid AS pack_entity_uuid,
            p.cycle_code AS pack_entity_cycle_code,
            p.real_name AS pack_entity_real_name,
            p.name AS pack_entity_name,
            p.position AS pack_entity_position,
            p.official AS pack_entity_official,
            p.reprint AS pack_entity_reprint,
            p.chapter AS pack_entity_chapter,
            p.icon_url AS pack_entity_icon_url,

            cy.code AS cycle_entity_code,
            cy.real_name AS cycle_entity_real_name,
            cy.name AS cycle_entity_name,
            cy.position AS cycle_entity_position,
            cy.official AS cycle_entity_official,
            cy.chapter AS cycle_entity_chapter
        FROM card c
        LEFT JOIN encounter_set e ON c.encounter_code = e.code
        JOIN pack p ON c.pack_code = p.code
        JOIN cycle cy ON c.cycle_code = cy.code
        WHERE c.code IN (:fanMadeCodes) OR c.uuid in (:fanMadeCodes)
    """)
    suspend fun getFanMadeCardsByCodes(fanMadeCodes: List<String>): List<FullFanMadeCardEntity>

    @RewriteQueriesToDropUnusedColumns
    @Query("""
        $BASE_CARD_LIST_QUERY 
        WHERE c.code IN (:codes) AND (
            -- No taboo selected -> originals only
            (:tabooSetId IS NULL AND c.taboo_set_id IS NULL)
    
            OR
            
            (:tabooSetId IS NOT NULL AND 
                (
                    -- Selected taboo version
                    c.taboo_set_id = :tabooSetId
                    
                    OR
                    
                    -- Additional taboo version
                    (:tabooSetId > 10 AND c.taboo_set_id = 10)
    
                    OR
    
                    -- Original version if no taboo override exists
                    (c.taboo_set_id IS NULL
                        AND NOT EXISTS (
                            SELECT 1 FROM card t WHERE t.taboo_set_id = :tabooSetId AND t.code = c.code
                        )
                    )
                )
            )
        )
    """)
    suspend fun getDeckCardsByCodes(codes: Collection<String>, tabooSetId: Int?): List<CardListItemEntity>

    @RewriteQueriesToDropUnusedColumns
    @Query("""
        $BASE_CARD_LIST_QUERY 
        WHERE c.code IN (:codes) AND (
            -- No taboo selected -> originals only
            (:tabooSetId IS NULL AND c.taboo_set_id IS NULL)
    
            OR
            
            (:tabooSetId IS NOT NULL AND 
                (
                    -- Selected taboo version
                    c.taboo_set_id = :tabooSetId
                    
                    OR
                    
                    -- Additional taboo version
                    (:tabooSetId > 10 AND c.taboo_set_id = 10)
    
                    OR
    
                    -- Original version if no taboo override exists
                    (c.taboo_set_id IS NULL
                        AND NOT EXISTS (
                            SELECT 1 FROM card t WHERE t.taboo_set_id = :tabooSetId AND t.code = c.code
                        )
                    )
                )
            )
        )
    """)
    fun getBondedCardsByCodes(codes: Collection<String>, tabooSetId: Int?): Flow<List<CardListItemEntity>>

    companion object {
        const val BASE_CARD_LIST_QUERY = """
            SELECT c.*,
                f.name AS factionName,
                p.name AS packName,
                p.icon_url AS packIconUrl,
                e.name AS encounterName,
                cy.name AS cycleName,
                cy.position as cyclePosition
            FROM card c 
            JOIN faction f ON c.faction_code = f.code
            JOIN pack p ON c.pack_code = p.code
            JOIN cycle cy ON c.cycle_code = cy.code
            LEFT JOIN encounter_set e ON c.encounter_code = e.code 
        """

        const val RANKED_CARDS_QUERY = """
            SELECT *, ROW_NUMBER() OVER (
                PARTITION BY
                    COALESCE(duplicate_of_code, code)
                ORDER BY
                    CASE
                        WHEN duplicate_of_code IS NULL THEN 0
                        ELSE 1
                    END,
                    code
            ) AS duplicate_rank FROM filtered_cards
        """

        const val TABOO_CLAUSE = """
        (
            -- No taboo selected -> originals only
            (taboo.id IS NULL AND c.taboo_set_id IS NULL)
    
            OR
            
            (taboo.id IS NOT NULL AND 
                (
                    -- Selected taboo version
                    c.taboo_set_id = taboo.id
                    
                    OR

                    -- Additional taboo version
                    (taboo.id > 10 AND c.taboo_set_id = 10)
    
                    OR
    
                    -- Original version if no taboo override exists
                    (c.taboo_set_id IS NULL
                        AND NOT EXISTS (
                            SELECT 1 FROM card t WHERE t.taboo_set_id = taboo.id AND t.code = c.code
                        )
                    )
                )
            )
        )
        """
    }
}