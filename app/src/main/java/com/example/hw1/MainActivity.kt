package com.example.hw1

import android.content.Context
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.View
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlin.random.Random

class MainActivity : AppCompatActivity() {

    private lateinit var hearts: Array<ImageView>
    private lateinit var cars: Array<ImageView>
    private lateinit var rocks: Array<Array<ImageView>>
    private lateinit var btnLeft: FloatingActionButton
    private lateinit var btnRight: FloatingActionButton

    private var currentLane = 1
    private var lives = 0
    private var initialLives = 0
    private var gameSpeed: Long = 0

    private val handler = Handler(Looper.getMainLooper())
    private var isGameRunning = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        loadResources()
        initViews()
        setupListeners()
        startGameLoop()
    }

    private fun loadResources() {
        initialLives = resources.getInteger(R.integer.initial_lives)
        gameSpeed = resources.getInteger(R.integer.game_speed_ms).toLong()
        lives = initialLives
    }

    private fun initViews() {
        hearts = arrayOf(
            findViewById(R.id.main_IMG_heart1),
            findViewById(R.id.main_IMG_heart2),
            findViewById(R.id.main_IMG_heart3)
        )

        cars = arrayOf(
            findViewById(R.id.main_IMG_car0),
            findViewById(R.id.main_IMG_car1),
            findViewById(R.id.main_IMG_car2)
        )

        val laneCount = resources.getInteger(R.integer.lane_count)
        val rowCount = resources.getInteger(R.integer.row_count)

        rocks = Array(laneCount) { lane ->
            Array(rowCount) { row ->
                val id = resources.getIdentifier("rock_${lane}_${row}", "id", packageName)
                findViewById(id)
            }
        }

        btnLeft = findViewById(R.id.main_FAB_left)
        btnRight = findViewById(R.id.main_FAB_right)
    }

    private fun setupListeners() {
        btnLeft.setOnClickListener { moveCar(-1) }
        btnRight.setOnClickListener { moveCar(1) }
    }

    private fun moveCar(direction: Int) {
        val newLane = currentLane + direction
        if (newLane in 0 until rocks.size) {
            cars[currentLane].visibility = View.INVISIBLE
            currentLane = newLane
            cars[currentLane].visibility = View.VISIBLE
        }
    }

    private fun startGameLoop() {
        handler.postDelayed(object : Runnable {
            override fun run() {
                if (isGameRunning) {
                    // בדיקת התנגשות לפני ההזזה נותנת "שלב נוסף" של תגובה
                    checkCollision()
                    moveRocksDown()
                    spawnRock()
                    handler.postDelayed(this, gameSpeed)
                }
            }
        }, gameSpeed)
    }

    private fun moveRocksDown() {
        for (lane in rocks.indices) {
            for (row in rocks[lane].size - 1 downTo 1) {
                rocks[lane][row].visibility = rocks[lane][row - 1].visibility
            }
            rocks[lane][0].visibility = View.INVISIBLE
        }
    }

    private fun spawnRock() {
        val lane = Random.nextInt(rocks.size)
        rocks[lane][0].visibility = View.VISIBLE
    }

    private fun checkCollision() {
        val lastRowIndex = rocks[currentLane].size - 1
        // אם יש סלע בשורה האחרונה (מול המכונית) בנתיב הנוכחי
        if (rocks[currentLane][lastRowIndex].visibility == View.VISIBLE) {
            handleCrash()
        }
    }

    private fun handleCrash() {
        lives--
        toast(getString(R.string.crash))
        vibrate()

        if (lives >= 0 && lives < hearts.size) {
            hearts[lives].visibility = View.INVISIBLE
        }

        if (lives <= 0) {
            toast(getString(R.string.game_over))
            resetGame()
        }
    }

    private fun resetGame() {
        lives = initialLives
        for (heart in hearts) heart.visibility = View.VISIBLE
        for (lane in rocks) {
            for (rock in lane) rock.visibility = View.INVISIBLE
        }
    }

    private fun vibrate() {
        val v = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            v.vibrate(VibrationEffect.createOneShot(500, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            v.vibrate(500)
        }
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}