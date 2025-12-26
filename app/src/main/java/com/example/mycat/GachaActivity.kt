package com.example.mycat

import android.graphics.Color
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import kotlin.random.Random

class GachaActivity : AppCompatActivity() {

    private lateinit var buttonBack: ImageButton
    private lateinit var textScore: TextView
    private lateinit var textSpinCost: TextView
    private lateinit var imageWheel: ImageView
    private lateinit var buttonSpin: Button
    private lateinit var textSpinsLeft: TextView
    private lateinit var textProbabilities: TextView

    private val spinCost = 100

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_gacha)

        initViews()
        setupListeners()
        updateUI()
    }

    private fun initViews() {
        buttonBack = findViewById(R.id.buttonBack)
        textScore = findViewById(R.id.textScore)
        textSpinCost = findViewById(R.id.textSpinCost)
        imageWheel = findViewById(R.id.imageWheel)
        buttonSpin = findViewById(R.id.buttonSpin)
        textSpinsLeft = findViewById(R.id.textSpinsLeft)
        textProbabilities = findViewById(R.id.textProbabilities)
    }

    private fun setupListeners() {
        buttonBack.setOnClickListener { finish() }
        buttonSpin.setOnClickListener { trySpin() }
    }

    private fun updateUI() {
        val score = DataManager.loadScore()
        textScore.text = "💰 Очки: $score"
        textSpinCost.text = "Стоимость: $spinCost"

        val spinsLeft = score / spinCost
        textSpinsLeft.text = "Можно крутить: $spinsLeft раз"

        textProbabilities.text = """
            🎲 Вероятности:
            🐱 Обычный: 50%
            😺 Редкий: 25%
            😻 Эпический: 15%
            🙀 Легендарный: 10%
        """.trimIndent()

        buttonSpin.isEnabled = spinsLeft > 0
        buttonSpin.setBackgroundColor(
            if (spinsLeft > 0) Color.parseColor("#9C27B0")
            else Color.GRAY
        )
    }

    private fun trySpin() {
        var score = DataManager.loadScore()

        if (score >= spinCost) {
            score -= spinCost
            DataManager.saveScore(score)
            spinWheel()
        } else {
            Toast.makeText(this, "Недостаточно очков!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun spinWheel() {

        buttonSpin.isEnabled = false

        imageWheel.animate()
            .rotationBy(360f * 5)
            .setDuration(2000)
            .withEndAction {
                val cat = getRandomCatFromGacha()
                DataManager.addUnlockedCat(cat.id)
                showResultDialog(cat)
                buttonSpin.isEnabled = true
            }
            .start()
    }

    private fun getRandomCatFromGacha(): Cat {
        val random = Random.nextInt(100)

        val rarity = when {
            random < 50 -> "common"
            random < 75 -> "rare"
            random < 90 -> "epic"
            else -> "legendary"
        }
        val catsOfRarity = CatsDatabase.getCatsByRarity(rarity)
        return catsOfRarity.random()
    }

    private fun showResultDialog(cat: Cat) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_gacha_result, null)

        val imageCat = dialogView.findViewById<ImageView>(R.id.dialogCatImage)
        val textName = dialogView.findViewById<TextView>(R.id.dialogCatName)
        val textRarity = dialogView.findViewById<TextView>(R.id.dialogCatRarity)
        val textDescription = dialogView.findViewById<TextView>(R.id.dialogCatDescription)

        imageCat.setImageResource(cat.imageResId)
        textName.text = cat.name
        when (cat.rarity) {
            "legendary" -> {
                textRarity.text = "✨ ЛЕГЕНДАРНЫЙ"
                textRarity.setTextColor(Color.parseColor("#FFD700"))
            }
            "epic" -> {
                textRarity.text = "💜 ЭПИЧЕСКИЙ"
                textRarity.setTextColor(Color.parseColor("#9C27B0"))
            }
            "rare" -> {
                textRarity.text = "💙 РЕДКИЙ"
                textRarity.setTextColor(Color.parseColor("#2196F3"))
            }
            else -> {
                textRarity.text = "💚 ОБЫЧНЫЙ"
                textRarity.setTextColor(Color.parseColor("#4CAF50"))
            }
        }

        textDescription.text = cat.description

        AlertDialog.Builder(this)
            .setTitle("🎉 ВЫ ВЫИГРАЛИ!")
            .setView(dialogView)
            .setPositiveButton("Круто!") { dialog, _ ->
                dialog.dismiss()
                updateUI()
            }
            .setCancelable(false)
            .show()
    }

    override fun onResume() {
        super.onResume()
        updateUI()
    }
}