package com.example.mycat

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class ShopActivity : AppCompatActivity() {

    private lateinit var buttonBack: ImageButton
    private lateinit var textScore: TextView
    private lateinit var layoutUpgrades: LinearLayout

    private val allUpgrades = listOf(
        Upgrade("🐭 Простая мышка", 10, 1, 0, "Увеличивает клики"),
        Upgrade("🧀 Сыр", 50, 2, 0, "Вкусное угощение"),
        Upgrade("💎 Кошачья мята", 200, 3, 0, "Магическое растение"),
        Upgrade("🎣 Автокликер", 100, 0, 1, "Автоматически кликает"),
        Upgrade("🏰 Кошачий замок", 500, 0, 5, "Пассивный доход"),
        Upgrade("👑 Коронованный кот", 1000, 10, 10, "Королевская особа")
    )
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_shop)

        buttonBack = findViewById(R.id.buttonBack)
        textScore = findViewById(R.id.textScore)
        layoutUpgrades = findViewById(R.id.layoutUpgrades)

        buttonBack.setOnClickListener {
            finish()
        }

        updateScore()
        showUpgrades()
    }
    private fun updateScore() {
        val score = DataManager.loadScore()
        textScore.text = "💰 Очки: $score"
    }
    private fun showUpgrades() {
        layoutUpgrades.removeAllViews()

        val purchasedUpgrades = DataManager.loadUpgrades()
        val sortedUpgrades = allUpgrades.sortedBy { it.price }

        for (upgrade in sortedUpgrades) {
            val isPurchased = purchasedUpgrades.contains(upgrade.name)
            createUpgradeCard(upgrade, isPurchased)
        }
    }

    private fun createUpgradeCard(upgrade: Upgrade, isPurchased: Boolean) {
        val card = LinearLayout(this)
        card.orientation = LinearLayout.VERTICAL
        card.setPadding(16, 16, 16, 16)
        card.setBackgroundResource(R.drawable.bg_card)

        val layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        layoutParams.setMargins(0, 0, 0, 16)
        card.layoutParams = layoutParams

        val textName = TextView(this)
        textName.text = upgrade.name
        textName.textSize = 18f
        textName.setTextColor(Color.BLACK)
        card.addView(textName)

        val textDescription = TextView(this)
        textDescription.text = upgrade.description
        textDescription.textSize = 12f
        textDescription.setTextColor(Color.parseColor("#666666"))
        card.addView(textDescription)

        val textBonus = TextView(this)
        textBonus.text = when {
            upgrade.clickBonus > 0 && upgrade.passiveBonus > 0 ->
                "+${upgrade.clickBonus} к клику, +${upgrade.passiveBonus} пассивно"
            upgrade.clickBonus > 0 -> "+${upgrade.clickBonus} к клику"
            upgrade.passiveBonus > 0 -> "+${upgrade.passiveBonus} пассивного дохода"
            else -> "Без бонуса"
        }
        textBonus.textSize = 14f
        textBonus.setTextColor(Color.parseColor("#2196F3"))
        card.addView(textBonus)

        val textPrice = TextView(this)
        textPrice.text = "Цена: ${upgrade.price} 💰"
        textPrice.textSize = 16f
        textPrice.setTextColor(Color.parseColor("#FFD700"))
        card.addView(textPrice)

        val buttonBuy = Button(this)
        buttonBuy.text = if (isPurchased) "✅ КУПЛЕНО" else "🛒 КУПИТЬ"
        buttonBuy.setBackgroundColor(
            if (isPurchased) Color.GRAY else Color.parseColor("#4CAF50")
        )
        buttonBuy.setTextColor(Color.WHITE)

        if (!isPurchased) {
            buttonBuy.setOnClickListener {
                buyUpgrade(upgrade)
            }
        } else {
            buttonBuy.isEnabled = false
        }

        card.addView(buttonBuy)
        layoutUpgrades.addView(card)
    }

    private fun buyUpgrade(upgrade: Upgrade) {
        val score = DataManager.loadScore()

        if (score >= upgrade.price) {
            DataManager.saveScore(score - upgrade.price)
            DataManager.addUpgrade(upgrade.name)
            updateBonuses()

            Toast.makeText(this, "${upgrade.name} куплено!", Toast.LENGTH_SHORT).show()
            updateScore()
            showUpgrades()

        } else {
            Toast.makeText(this, "Недостаточно очков!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateBonuses() {
        val purchasedUpgrades = DataManager.loadUpgrades()
        var totalClickBonus = 1
        var totalPassiveBonus = 0

        for (upgradeName in purchasedUpgrades) {
            val upgrade = allUpgrades.find { it.name == upgradeName }
            upgrade?.let {
                totalClickBonus += it.clickBonus
                totalPassiveBonus += it.passiveBonus
            }
        }

        DataManager.saveClickValue(totalClickBonus)
        DataManager.savePassiveIncome(totalPassiveBonus)

        setResult(RESULT_OK)
    }

    override fun onResume() {
        super.onResume()
        updateScore()
    }
}

data class Upgrade(
    val name: String,
    val price: Int,
    val clickBonus: Int,
    val passiveBonus: Int,
    val description: String = ""
)