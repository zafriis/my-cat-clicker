package com.example.mycat

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var textScore: TextView
    private lateinit var textClickValue: TextView
    private lateinit var textPassiveIncome: TextView
    private lateinit var imageCat: ImageView
    private lateinit var buttonShop: ImageButton
    private lateinit var buttonGacha: ImageButton
    private lateinit var buttonCollection: ImageButton // Изменено на ImageButton
    private lateinit var textCatName: TextView
    private lateinit var buttonChangeCat: ImageButton

    private var score = 0
    private var clickValue = 1
    private var passiveIncome = 0
    private lateinit var timer: Timer

    private var currentCat: Cat? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        try {
            DataManager.initialize(applicationContext)

            initViews()
            loadGameData()
            loadSelectedCat()
            setupClickListeners()
            startPassiveIncomeTimer()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Ошибка запуска: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun initViews() {
        textScore = findViewById(R.id.textScore)
        textClickValue = findViewById(R.id.textClickValue)
        textPassiveIncome = findViewById(R.id.textPassiveIncome)
        imageCat = findViewById(R.id.imageCat)
        buttonShop = findViewById(R.id.buttonShop)
        buttonGacha = findViewById(R.id.buttonGacha)
        buttonCollection = findViewById(R.id.buttonCollection)
        textCatName = findViewById(R.id.textCatName)
        buttonChangeCat = findViewById(R.id.buttonChangeCat)
    }

    private fun loadGameData() {
        score = DataManager.loadScore()
        clickValue = DataManager.loadClickValue()
        passiveIncome = DataManager.loadPassiveIncome()
        updateUI()
    }

    private fun loadSelectedCat() {
        val selectedCatId = DataManager.loadSelectedCat()
        currentCat = CatsDatabase.getCatById(selectedCatId) ?: CatsDatabase.allCats.firstOrNull()

        if (currentCat == null) {
            Toast.makeText(this, "Нет доступных котов", Toast.LENGTH_SHORT).show()
            return
        }

        updateCatDisplay()
    }

    private fun updateCatDisplay() {
        currentCat?.let { cat ->
            try {
                imageCat.setImageResource(cat.imageResId)
                textCatName.text = cat.name
                when (cat.rarity) {
                    "legendary" -> textCatName.setTextColor(Color.parseColor("#FFD700"))
                    "epic" -> textCatName.setTextColor(Color.parseColor("#9C27B0"))
                    "rare" -> textCatName.setTextColor(Color.parseColor("#2196F3"))
                    else -> textCatName.setTextColor(Color.parseColor("#4CAF50"))
                }
            } catch (e: Exception) {
                e.printStackTrace()
                textCatName.text = "Ошибка загрузки кота"
            }
        }
    }

    private fun setupClickListeners() {
        imageCat.setOnClickListener {
            score += clickValue
            updateUI()
            animateCatClick()
        }

        buttonChangeCat.setOnClickListener {
            val intent = Intent(this, CollectionActivity::class.java)
            startActivity(intent)
        }

        buttonShop.setOnClickListener {
            val intent = Intent(this, ShopActivity::class.java)
            startActivity(intent)
        }

        buttonGacha.setOnClickListener {
            val intent = Intent(this, GachaActivity::class.java)
            startActivity(intent)
        }

        buttonCollection.setOnClickListener {
            val intent = Intent(this, CollectionActivity::class.java)
            startActivity(intent)
        }

        imageCat.contentDescription = "Котик для кликов"
    }

    private fun updateUI() {
        runOnUiThread {
            textScore.text = "💰 Очки: $score"
            textClickValue.text = "За клик: +$clickValue"
            textPassiveIncome.text = "Пассивно: +$passiveIncome/сек"

            DataManager.saveScore(score)
        }
    }

    private fun showFloatingText(text: String) {
        try {
            val root = findViewById<RelativeLayout>(R.id.rootLayout)

            if (root != null) {
                val floatingText = TextView(this)
                floatingText.text = text
                floatingText.textSize = 24f  // Увеличим размер
                floatingText.setTextColor(Color.parseColor("#4CAF50"))  // Зеленый цвет
                floatingText.setTypeface(null, android.graphics.Typeface.BOLD)
                floatingText.setShadowLayer(3f, 1f, 1f, Color.BLACK)
                val location = IntArray(2)
                imageCat.getLocationOnScreen(location)

                val params = RelativeLayout.LayoutParams(
                    RelativeLayout.LayoutParams.WRAP_CONTENT,
                    RelativeLayout.LayoutParams.WRAP_CONTENT
                )
                params.leftMargin = location[0] + imageCat.width / 2 - 50
                params.topMargin = location[1] - 100
                root.addView(floatingText, params)
                floatingText.animate()
                    .translationY(-150f)
                    .alpha(0f)
                    .setDuration(1000)
                    .withEndAction {
                        root.removeView(floatingText)
                    }
                    .start()
            } else {
                val originalColor = textScore.currentTextColor
                textScore.setTextColor(Color.GREEN)
                textScore.animate()
                    .scaleX(1.2f)
                    .scaleY(1.2f)
                    .setDuration(200)
                    .withEndAction {
                        textScore.setTextColor(originalColor)
                        textScore.animate()
                            .scaleX(1.0f)
                            .scaleY(1.0f)
                            .setDuration(200)
                            .start()
                    }
                    .start()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun animateCatClick() {
        imageCat.animate()
            .scaleX(0.9f)
            .scaleY(0.9f)
            .setDuration(80)
            .withEndAction {
                imageCat.animate()
                    .scaleX(1.0f)
                    .scaleY(1.0f)
                    .setDuration(80)
                    .start()
            }
            .start()

        showFloatingText("+$clickValue")
    }

    private fun startPassiveIncomeTimer() {
        timer = Timer()
        timer.schedule(object : TimerTask() {
            override fun run() {
                runOnUiThread {
                    if (passiveIncome > 0) {
                        score += passiveIncome
                        updateUI()
                    }
                }
            }
        }, 1000, 1000)
    }

    override fun onResume() {
        super.onResume()
        loadGameData()
        loadSelectedCat()
    }

    override fun onPause() {
        super.onPause()
        DataManager.saveScore(score)
        DataManager.saveClickValue(clickValue)
        DataManager.savePassiveIncome(passiveIncome)
    }

    override fun onDestroy() {
        super.onDestroy()
        timer.cancel()
    }

}