package com.hfad.swipe_world

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.hfad.swipe_world.ui.theme.Swipe_WorldTheme
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.room.Room
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModelProvider
import com.google.accompanist.systemuicontroller.rememberSystemUiController

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. Включаем полноэкранный режим (Edge-to-Edge), чтобы фон затекал под часы и кнопки
        enableEdgeToEdge()

        // 2. Инициализируем базу данных Room
        val db = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java, "word_database"
        )
            .fallbackToDestructiveMigration() // Позволяет приложению не падать при изменении структуры БД
            .build()

        val wordDao = db.wordDao()

        // 3. УМНАЯ ЗАГРУЗКА БОЛЬШОГО СЛОВАРЯ
        CoroutineScope(Dispatchers.IO).launch {
            // Проверяем, пустая ли база данных
            val currentWordsInDb = wordDao.getAllWords().first()

            if (currentWordsInDb.isEmpty()) {
                // Если база пуста (самый первый запуск), загружаем все 850+ слов!
                wordDao.insertWords(Dictionary.defaultWords)
            }
        }

        // 4. Подготавливаем нашу логику (ViewModel)
        val factory = SwipeViewModelFactory(wordDao)
        val viewModel = ViewModelProvider(this, factory)[SwipeViewModel::class.java]

        // 5. Отрисовываем интерфейс
        setContent {
            // Контроллер для управления статус-баром (батарея, время, Wi-Fi)
            val systemUiController = rememberSystemUiController()

            SideEffect {
                systemUiController.setSystemBarsColor(
                    color = Color.Transparent, // Прозрачный фон панелей
                    darkIcons = false          // FALSE означает, что иконки будут СВЕТЛЫМИ (белыми)
                )
            }

            // Запускаем наш ультра-премиум дизайн
            AppRootScreen(viewModel = viewModel)
        }
    }
}