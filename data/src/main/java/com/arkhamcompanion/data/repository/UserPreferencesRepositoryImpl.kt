package com.arkhamcompanion.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.core.IOException
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.arkhamcompanion.domain.model.cards.CardSearchPreferences
import com.arkhamcompanion.domain.model.settings.ArkhamCollection
import com.arkhamcompanion.domain.repository.AnalyticsRepository
import com.arkhamcompanion.domain.repository.DEFAULT_DECK_SORT_ORDER
import com.arkhamcompanion.domain.repository.DEFAULT_INVESTIGATOR_SORT_ORDER
import com.arkhamcompanion.domain.repository.DEFAULT_MYTHOS_SORT_ORDER
import com.arkhamcompanion.domain.repository.DEFAULT_PLAYER_SORT_ORDER
import com.arkhamcompanion.domain.repository.UserPreferencesRepository
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableSet
import kotlinx.collections.immutable.persistentSetOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toImmutableSet
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import javax.inject.Inject

class UserPreferencesRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>,
    private val analyticsRepository: AnalyticsRepository
) : UserPreferencesRepository {
    override val isDarkTheme: Flow<Int> = dataStore.data
        .catch {
            if (it is IOException) {
                analyticsRepository.logMessage("Error reading theme preferences.")
                analyticsRepository.logError(it)

                emit(emptyPreferences())
            } else {
                throw it
            }
        }.map { preferences ->
            preferences[THEME] ?: 2
        }
    override val scaleFactor: Flow<Float> = dataStore.data
        .catch {
            if (it is IOException) {
                analyticsRepository.logMessage("Error reading scale factor preferences.")
                analyticsRepository.logError(it)

                emit(emptyPreferences())
            } else {
                throw it
            }
        }.map { preferences ->
            preferences[SCALE_FACTOR] ?: 1f
        }
    override val showFanmadeCards: Flow<Boolean> = dataStore.data
        .catch {
            if (it is IOException) {
                analyticsRepository.logMessage("Error reading fanmade cards preferences.")
                analyticsRepository.logError(it)

                emit(emptyPreferences())
            } else {
                throw it
            }
        }.map { preferences ->
            preferences[FANMADE_CARDS] ?: false
        }
    override val showPreviewCards: Flow<Boolean> = dataStore.data
        .catch {
            if (it is IOException) {
                analyticsRepository.logMessage("Error reading preview cards preferences.")
                analyticsRepository.logError(it)

                emit(emptyPreferences())
            } else {
                throw it
            }
        }.map { preferences ->
            preferences[PREVIEW_CARDS] ?: false
        }
    override val isIncludeEnglishSearchResults: Flow<Boolean> = dataStore.data
        .catch {
            if (it is IOException) {
                analyticsRepository.logMessage("Error reading english search preferences.")
                analyticsRepository.logError(it)

                emit(emptyPreferences())
            } else {
                throw it
            }
        }.map { preferences ->
            preferences[INCLUDE_ENGLISH_SEARCH_RESULTS] ?: false
        }
    override val tabooSetId: Flow<Int> = dataStore.data
        .catch {
            if (it is IOException) {
                analyticsRepository.logMessage("Error reading taboo preferences.")
                analyticsRepository.logError(it)

                emit(emptyPreferences())
            } else {
                throw it
            }
        }.map { preferences ->
            preferences[TABOO] ?: 0
        }
    override val collection: Flow<ArkhamCollection> = dataStore.data
        .catch {
            if (it is IOException) {
                analyticsRepository.logMessage("Error reading collection preferences.")
                analyticsRepository.logError(it)

                emit(emptyPreferences())
            } else {
                throw it
            }
        }.map { preferences ->
            preferences[COLLECTION]?.let {
                json.decodeFromString<ArkhamCollection>(it)
            } ?: ArkhamCollection()
        }
    override val ignoreCollection: Flow<Boolean> = dataStore.data
        .catch {
            if (it is IOException) {
                analyticsRepository.logMessage("Error reading ignore collection preferences.")
                analyticsRepository.logError(it)

                emit(emptyPreferences())
            } else {
                throw it
            }
        }.map { preferences ->
            preferences[IGNORE_COLLECTION] ?: true
        }
    override val rewards: Flow<ImmutableSet<String>> = dataStore.data
        .catch {
            if (it is IOException) {
                analyticsRepository.logMessage("Error reading unlocked rewards preferences.")
                analyticsRepository.logError(it)

                emit(emptyPreferences())
            } else {
                throw it
            }
        }.map { preferences ->
            preferences[REWARDS]?.split(",")?.filter { it.isNotBlank() }
                ?.toImmutableSet() ?: persistentSetOf()
        }
    override val unlockAllRewards: Flow<Boolean> = dataStore.data
        .catch {
            if (it is IOException) {
                analyticsRepository.logMessage("Error reading unlock all rewards preferences.")
                analyticsRepository.logError(it)

                emit(emptyPreferences())
            } else {
                throw it
            }
        }.map { preferences ->
            preferences[UNLOCK_ALL_REWARDS] ?: true
        }
    override val cardPool: Flow<ImmutableSet<String>> = dataStore.data
        .catch {
            if (it is IOException) {
                analyticsRepository.logMessage("Error reading card pool preferences.")
                analyticsRepository.logError(it)

                emit(emptyPreferences())
            } else {
                throw it
            }
        }.map { preferences ->
            preferences[CARD_POOL]?.split(",")?.filter { it.isNotBlank() }
                ?.toImmutableSet() ?: persistentSetOf()
        }
    override val cardsUpdatedAt: Flow<String> = dataStore.data
        .catch {
            if (it is IOException) {
                analyticsRepository.logMessage("Error reading cards updated timestamp preferences.")
                analyticsRepository.logError(it)

                emit(emptyPreferences())
            } else {
                throw it
            }
        }.map { preferences ->
            preferences[CARDS_UPDATED_AT] ?: ""
        }
    override val sortOrderPlayer: Flow<ImmutableList<String>> = dataStore.data
        .catch {
            if (it is IOException) {
                analyticsRepository.logMessage("Error reading player sort order preferences.")
                analyticsRepository.logError(it)

                emit(emptyPreferences())
            } else {
                throw it
            }
        }.map { preferences ->
            preferences[CARDS_SORT_ORDER_PLAYER]?.split(",")?.filter { it.isNotBlank() }
                ?.toImmutableList() ?: DEFAULT_PLAYER_SORT_ORDER
        }
    override val sortOrderMythos: Flow<ImmutableList<String>> = dataStore.data
        .catch {
            if (it is IOException) {
                analyticsRepository.logMessage("Error reading mythos sort order preferences.")
                analyticsRepository.logError(it)

                emit(emptyPreferences())
            } else {
                throw it
            }
        }.map { preferences ->
            preferences[CARDS_SORT_ORDER_MYTHOS]?.split(",")?.filter { it.isNotBlank() }
                ?.toImmutableList() ?: DEFAULT_MYTHOS_SORT_ORDER
        }
    override val sortOrderDecks: Flow<String> = dataStore.data
        .catch {
            if (it is IOException) {
                analyticsRepository.logMessage("Error reading decks sort order preferences.")
                analyticsRepository.logError(it)

                emit(emptyPreferences())
            } else {
                throw it
            }
        }.map { preferences ->
            preferences[DECKS_SORT_ORDER] ?: DEFAULT_DECK_SORT_ORDER
        }
    override val sortOrderInvestigators: Flow<String> = dataStore.data
        .catch {
            if (it is IOException) {
                analyticsRepository.logMessage("Error reading investigators sort order preferences.")
                analyticsRepository.logError(it)

                emit(emptyPreferences())
            } else {
                throw it
            }
        }.map { preferences ->
            preferences[INVESTIGATORS_SORT_ORDER] ?: DEFAULT_INVESTIGATOR_SORT_ORDER
        }
    override val sortOrderDeckCards: Flow<ImmutableList<String>> = dataStore.data
        .catch {
            if (it is IOException) {
                analyticsRepository.logMessage("Error reading deck cards sort order preferences.")
                analyticsRepository.logError(it)

                emit(emptyPreferences())
            } else {
                throw it
            }
        }.map { preferences ->
            preferences[DECK_CARDS_SORT_ORDER]?.split(",")?.filter { it.isNotBlank() }
                ?.toImmutableList() ?: DEFAULT_PLAYER_SORT_ORDER
        }
    override val cardSearchPreferences: Flow<CardSearchPreferences> = dataStore.data
        .catch {
            if (it is IOException) {
                analyticsRepository.logMessage("Error reading cards search preferences.")
                analyticsRepository.logError(it)

                emit(emptyPreferences())
            } else {
                throw it
            }
        }.map { preferences ->
            CardSearchPreferences(
                includeEnglish = preferences[INCLUDE_ENGLISH_SEARCH_RESULTS] ?: false,
                showFanMade = preferences[FANMADE_CARDS] ?: false,
                showPreview = preferences[PREVIEW_CARDS] ?: false,
                tabooSetId = preferences[TABOO] ?: 0,
                playerSortOrder = preferences[CARDS_SORT_ORDER_PLAYER]?.split(",")
                    ?.filter { it.isNotBlank() } ?: DEFAULT_PLAYER_SORT_ORDER,
                mythosSortOrder = preferences[CARDS_SORT_ORDER_MYTHOS]?.split(",")
                    ?.filter { it.isNotBlank() } ?: DEFAULT_MYTHOS_SORT_ORDER,
                investigatorSortOrder = preferences[INVESTIGATORS_SORT_ORDER]
                    ?: DEFAULT_INVESTIGATOR_SORT_ORDER,
                ignoreCollection = preferences[IGNORE_COLLECTION] ?: true,
                collection = preferences[COLLECTION]?.let { json.decodeFromString<ArkhamCollection>(it) }
                    ?: ArkhamCollection(),
                unlockAllRewards = preferences[UNLOCK_ALL_REWARDS] ?: true,
                unlockedRewards = preferences[REWARDS]?.split(",")?.filter { it.isNotBlank() }?.toSet()
                    ?: emptySet()
            )
        }

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private companion object {
        val THEME = intPreferencesKey("theme")
        val SCALE_FACTOR = floatPreferencesKey("scale_factor")
        val FANMADE_CARDS = booleanPreferencesKey("fanmade_cards")
        val PREVIEW_CARDS = booleanPreferencesKey("preview_cards")
        val INCLUDE_ENGLISH_SEARCH_RESULTS = booleanPreferencesKey("english_results")
        val TABOO = intPreferencesKey("taboo")
        val COLLECTION = stringPreferencesKey("collection")
        val IGNORE_COLLECTION = booleanPreferencesKey("ignore_collection")
        val REWARDS = stringPreferencesKey("rewards")
        val UNLOCK_ALL_REWARDS = booleanPreferencesKey("unlock_all_rewards")
        val CARD_POOL = stringPreferencesKey("card_pool")
        val CARDS_UPDATED_AT = stringPreferencesKey("cards_updated_at")
        val CARDS_SORT_ORDER_PLAYER = stringPreferencesKey("cards_sort_order_player")
        val CARDS_SORT_ORDER_MYTHOS = stringPreferencesKey("cards_sort_order_mythos")
        val DECKS_SORT_ORDER = stringPreferencesKey("decks_sort_order")
        val INVESTIGATORS_SORT_ORDER = stringPreferencesKey("investigators_sort_order")
        val DECK_CARDS_SORT_ORDER = stringPreferencesKey("deck_cards_sort_order")
    }

    override suspend fun saveThemePreference(theme: Int) {
        dataStore.edit { preferences ->
            preferences[THEME] = theme
        }
    }

    override suspend fun saveScaleFactorPreference(scaleFactor: Float) {
        dataStore.edit { preferences ->
            preferences[SCALE_FACTOR] = scaleFactor
        }
    }

    override suspend fun saveShowFanmadeCards(showFanmadeCards: Boolean) {
        dataStore.edit { preferences ->
            preferences[FANMADE_CARDS] = showFanmadeCards
        }
    }

    override suspend fun saveShowPreviewCards(showPreviewCards: Boolean) {
        dataStore.edit { preferences ->
            preferences[PREVIEW_CARDS] = showPreviewCards
        }
    }

    override suspend fun saveIncludeEnglishSearchResults(isIncludeEnglishSearchResults: Boolean) {
        dataStore.edit { preferences ->
            preferences[INCLUDE_ENGLISH_SEARCH_RESULTS] = isIncludeEnglishSearchResults
        }
    }

    override suspend fun saveTabooSetPreference(tabooSetId: Int) {
        dataStore.edit { preferences ->
            preferences[TABOO] = tabooSetId
        }
    }

    override suspend fun saveCollectionPreference(collection: ArkhamCollection) {
        dataStore.edit { preferences ->
            preferences[COLLECTION] = json.encodeToString(collection)
        }
    }

    override suspend fun saveIgnoreCollectionPreference(ignoreCollection: Boolean) {
        dataStore.edit { preferences ->
            preferences[IGNORE_COLLECTION] = ignoreCollection
        }
    }

    override suspend fun saveRewardsPreference(rewards: Set<String>) {
        dataStore.edit { preferences ->
            preferences[REWARDS] = rewards.joinToString(",")
        }
    }

    override suspend fun saveUnlockAllRewardsPreference(unlockAllRewards: Boolean) {
        dataStore.edit { preferences ->
            preferences[UNLOCK_ALL_REWARDS] = unlockAllRewards
        }
    }

    override suspend fun saveCardPoolPreference(cardPool: Iterable<String>) {
        dataStore.edit { preferences ->
            preferences[CARD_POOL] = cardPool.joinToString(",")
        }
    }

    override suspend fun saveCardsUpdatedTimestamp(timestamp: String) {
        dataStore.edit { preferences ->
            preferences[CARDS_UPDATED_AT] = timestamp
        }
    }

    override suspend fun saveSortOrderPlayerPreference(sortOrder: List<String>) {
        dataStore.edit { preferences ->
            preferences[CARDS_SORT_ORDER_PLAYER] = sortOrder.ifEmpty {
                DEFAULT_PLAYER_SORT_ORDER
            }.joinToString(",")
        }
    }

    override suspend fun saveSortOrderMythosPreference(sortOrder: List<String>) {
        dataStore.edit { preferences ->
            preferences[CARDS_SORT_ORDER_MYTHOS] = sortOrder.ifEmpty {
                DEFAULT_MYTHOS_SORT_ORDER
            }.joinToString(",")
        }
    }

    override suspend fun saveSortOrderDecksPreference(sortOrder: String) {
        dataStore.edit { preferences ->
            preferences[DECKS_SORT_ORDER] = sortOrder.ifEmpty { DEFAULT_DECK_SORT_ORDER }
        }
    }

    override suspend fun saveSortOrderInvestigatorsPreference(sortOrder: String) {
        dataStore.edit { preferences ->
            preferences[INVESTIGATORS_SORT_ORDER] = sortOrder.ifEmpty { DEFAULT_INVESTIGATOR_SORT_ORDER }
        }
    }

    override suspend fun saveSortOrderDeckCardsPreference(sortOrder: List<String>) {
        dataStore.edit { preferences ->
            preferences[DECK_CARDS_SORT_ORDER] = sortOrder.ifEmpty {
                DEFAULT_PLAYER_SORT_ORDER
            }.joinToString(",")
        }
    }
}