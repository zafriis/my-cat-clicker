package com.example.mycat

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class CollectionActivity : AppCompatActivity() {

    private lateinit var buttonBack: ImageButton
    private lateinit var textTotalCats: TextView
    private lateinit var textUnlockedCats: TextView
    private lateinit var layoutCollection: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_collection)

        // Находим элементы по ID (ИСПРАВЛЕНО: textUnlockedCats вместо textUniqueCats)
        buttonBack = findViewById(R.id.buttonBack)
        textTotalCats = findViewById(R.id.textTotalCats)
        textUnlockedCats = findViewById(R.id.textUnlockedCats)  // ИЗМЕНЕНО
        layoutCollection = findViewById(R.id.layoutCollection)

        buttonBack.setOnClickListener {
            finish()
        }

        loadCollection()
    }

    private fun loadCollection() {
        val unlockedCats = DataManager.loadUnlockedCats()
        val selectedCatId = DataManager.loadSelectedCat()
        textTotalCats.text = "Всего котов: ${CatsDatabase.allCats.size}"
        textUnlockedCats.text = "Открыто: ${unlockedCats.size}"
        layoutCollection.removeAllViews()

        if (unlockedCats.isEmpty()) {
            showEmptyCollection()
        } else {
            showUnlockedCats(unlockedCats, selectedCatId)
        }
        showLockedCats(unlockedCats)
    }

    private fun showEmptyCollection() {
        val textEmpty = TextView(this)
        textEmpty.text = "😿 Коллекция пуста\nПокрутите колесо фортуны!"
        textEmpty.textSize = 18f
        textEmpty.gravity = android.view.Gravity.CENTER
        textEmpty.setTextColor(Color.GRAY)
        textEmpty.setPadding(0, 100, 0, 0)

        layoutCollection.addView(textEmpty)
    }

    private fun showUnlockedCats(unlockedCats: Set<String>, selectedCatId: String) {
        val headerUnlocked = TextView(this)
        headerUnlocked.text = "📚 Ваши коты:"
        headerUnlocked.textSize = 20f
        headerUnlocked.setTextColor(Color.BLACK)
        headerUnlocked.setPadding(0, 0, 0, 16)
        layoutCollection.addView(headerUnlocked)

        for (catId in unlockedCats) {
            val cat = CatsDatabase.getCatById(catId)
            cat?.let {
                val isSelected = catId == selectedCatId
                addCatCard(it, true, isSelected)
            }
        }
    }

    private fun showLockedCats(unlockedCats: Set<String>) {
        val headerLocked = TextView(this)
        headerLocked.text = "🔒 Еще не открыты:"
        headerLocked.textSize = 20f
        headerLocked.setTextColor(Color.GRAY)
        headerLocked.setPadding(0, 32, 0, 16)
        layoutCollection.addView(headerLocked)

        val allCats = CatsDatabase.allCats
        for (cat in allCats) {
            if (!unlockedCats.contains(cat.id)) {
                addCatCard(cat, false, false)
            }
        }
    }

    private fun addCatCard(cat: Cat, isUnlocked: Boolean, isSelected: Boolean) {
        val card = LinearLayout(this)
        card.orientation = LinearLayout.VERTICAL
        card.setPadding(16, 16, 16, 16)
        card.gravity = android.view.Gravity.CENTER

        val bgColor = when (cat.rarity) {
            "legendary" -> Color.parseColor("#FFD700")
            "epic" -> Color.parseColor("#9C27B0")
            "rare" -> Color.parseColor("#2196F3")
            else -> Color.parseColor("#4CAF50")
        }

        if (isSelected) {
            card.setBackgroundColor(Color.parseColor("#E1BEE7"))
        } else if (!isUnlocked) {
            card.setBackgroundColor(Color.parseColor("#E0E0E0"))
        } else {
            card.setBackgroundColor(bgColor)
        }

        val layoutParams = LinearLayout.LayoutParams(
            300,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        layoutParams.setMargins(8, 8, 8, 8)
        card.layoutParams = layoutParams

        val imageCat = ImageView(this)
        if (isUnlocked) {
            imageCat.setImageResource(cat.imageResId)
            imageCat.alpha = 1.0f
            imageCat.contentDescription = cat.name  // ДЛЯ ДОСТУПНОСТИ
        } else {
            imageCat.setImageResource(cat.imageResId)
            imageCat.alpha = 0.3f // Затемнение
            imageCat.contentDescription = "Заблокированный кот: ${cat.name}"  // ДЛЯ ДОСТУПНОСТИ
        }
        imageCat.layoutParams = LinearLayout.LayoutParams(100, 100)
        card.addView(imageCat)

        val textName = TextView(this)
        textName.text = cat.name
        textName.textSize = 16f
        textName.setTextColor(if (isUnlocked) Color.WHITE else Color.GRAY)
        textName.gravity = android.view.Gravity.CENTER
        card.addView(textName)

        val textRarity = TextView(this)
        textRarity.text = when (cat.rarity) {
            "legendary" -> "✨ Легендарный"
            "epic" -> "💜 Эпический"
            "rare" -> "💙 Редкий"
            else -> "💚 Обычный"
        }
        textRarity.textSize = 14f
        textRarity.setTextColor(if (isUnlocked) Color.WHITE else Color.GRAY)
        textRarity.gravity = android.view.Gravity.CENTER
        card.addView(textRarity)

        if (isUnlocked) {
            val buttonSelect = Button(this)
            buttonSelect.text = if (isSelected) "✅ Выбран" else "Выбрать"
            buttonSelect.setBackgroundColor(
                if (isSelected) Color.GRAY else Color.parseColor("#FF9800")
            )
            buttonSelect.setTextColor(Color.WHITE)

            if (!isSelected) {
                buttonSelect.setOnClickListener {
                    DataManager.saveSelectedCat(cat.id)
                    Toast.makeText(this, "${cat.name} выбран!", Toast.LENGTH_SHORT).show()
                    loadCollection()


                    val intent = Intent(this, MainActivity::class.java)
                    startActivity(intent)
                    finish()
                }
            } else {
                buttonSelect.isEnabled = false
            }

            card.addView(buttonSelect)
        } else {

            val textLocked = TextView(this)
            textLocked.text = "🔒 Заблокирован"
            textLocked.textSize = 12f
            textLocked.setTextColor(Color.GRAY)
            textLocked.gravity = android.view.Gravity.CENTER
            card.addView(textLocked)
        }

        layoutCollection.addView(card)
    }

    override fun onResume() {
        super.onResume()
        loadCollection()
    }
}