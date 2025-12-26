package com.example.mycat

import android.content.Context
import android.content.SharedPreferences

object DataManager {
    private const val PREFS_NAME = "cat_clicker_data"

    private lateinit var sharedPref: SharedPreferences

    private const val KEY_SCORE = "score"
    private const val KEY_CLICK_VALUE = "click_value"
    private const val KEY_PASSIVE_INCOME = "passive_income"
    private const val KEY_UNLOCKED_CATS = "unlocked_cats"
    private const val KEY_SELECTED_CAT = "selected_cat"
    private const val KEY_UPGRADES = "purchased_upgrades"

    fun initialize(context: Context) {
        sharedPref = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun saveScore(score: Int) {
        sharedPref.edit().putInt(KEY_SCORE, score).apply()
    }

    fun loadScore(): Int {
        return sharedPref.getInt(KEY_SCORE, 0)
    }

    fun saveClickValue(value: Int) {
        sharedPref.edit().putInt(KEY_CLICK_VALUE, value).apply()
    }

    fun loadClickValue(): Int {
        return sharedPref.getInt(KEY_CLICK_VALUE, 1)
    }

    fun savePassiveIncome(income: Int) {
        sharedPref.edit().putInt(KEY_PASSIVE_INCOME, income).apply()
    }

    fun loadPassiveIncome(): Int {
        return sharedPref.getInt(KEY_PASSIVE_INCOME, 0)
    }

    fun addUnlockedCat(catId: String) {
        val unlockedCats = loadUnlockedCats().toMutableSet()
        unlockedCats.add(catId)
        saveUnlockedCats(unlockedCats)
    }

    fun saveUnlockedCats(cats: Set<String>) {
        val catsString = cats.joinToString(",")
        sharedPref.edit().putString(KEY_UNLOCKED_CATS, catsString).apply()
    }

    fun loadUnlockedCats(): Set<String> {
        val catsString = sharedPref.getString(KEY_UNLOCKED_CATS, "") ?: ""
        return catsString.split(",").filter { it.isNotBlank() }.toSet()
    }

    fun saveSelectedCat(catId: String) {
        sharedPref.edit().putString(KEY_SELECTED_CAT, catId).apply()
    }

    fun loadSelectedCat(): String {
        return sharedPref.getString(KEY_SELECTED_CAT, "cat1") ?: "cat1"
    }

    fun addUpgrade(upgradeName: String) {
        val upgrades = loadUpgrades().toMutableSet()
        upgrades.add(upgradeName)
        saveUpgrades(upgrades)
    }

    fun saveUpgrades(upgrades: Set<String>) {
        val upgradesString = upgrades.joinToString(",")
        sharedPref.edit().putString(KEY_UPGRADES, upgradesString).apply()
    }

    fun loadUpgrades(): Set<String> {
        val upgradesString = sharedPref.getString(KEY_UPGRADES, "") ?: ""
        return upgradesString.split(",").filter { it.isNotBlank() }.toSet()
    }

    fun clearAllData() {
        sharedPref.edit().clear().apply()
    }
}