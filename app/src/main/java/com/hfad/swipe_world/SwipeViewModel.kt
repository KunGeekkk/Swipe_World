package com.hfad.swipe_world

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class SwipeViewModel(private val wordDao: WordDao) : ViewModel() {

    private var wordsList: List<Word> = emptyList()
    private var currentIndex = 0

    private val _currentWord = MutableStateFlow<Word?>(null)
    val currentWord: StateFlow<Word?> = _currentWord.asStateFlow()

    // Хранит текущий выбранный язык ("en" или "pl")
    private val _selectedLanguage = MutableStateFlow<String?>(null)
    val selectedLanguage: StateFlow<String?> = _selectedLanguage.asStateFlow()

    // ГЕНИАЛЬНЫЙ ТРЮК: Мы берем ВСЕ слова из БД, и на лету фильтруем их по выбранному языку
    val allWords: StateFlow<List<Word>> = combine(
        wordDao.getAllWords(),
        _selectedLanguage
    ) { words, lang ->
        if (lang == null) emptyList() else words.filter { it.language == lang }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Категории теперь автоматически отфильтрованы по языку, так как зависят от allWords!
    val unlearnedWords = allWords.map { list -> list.filter { it.level == 0 } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val learnedWords = allWords.map { list -> list.filter { it.level > 0 } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteWords = allWords.map { list -> list.filter { it.isFavorite } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Функция выбора языка
    fun selectLanguage(lang: String) {
        _selectedLanguage.value = lang
        loadWords(lang)
    }

    // Выход в главное меню
    fun exitToMenu() {
        _selectedLanguage.value = null
        _currentWord.value = null
        wordsList = emptyList()
    }

    private fun loadWords(lang: String) {
        viewModelScope.launch {
            // Загружаем из базы только слова нужного языка
            wordsList = wordDao.getAllWords().first().filter { it.language == lang }.shuffled()
            currentIndex = 0
            if (wordsList.isNotEmpty()) {
                _currentWord.value = wordsList[currentIndex]
            } else {
                _currentWord.value = null
            }
        }
    }

    fun swipeWord(isKnown: Boolean) {
        val word = _currentWord.value ?: return
        viewModelScope.launch {
            val newLevel = if (isKnown) word.level + 1 else maxOf(0, word.level - 1)
            wordDao.updateWordLevel(word.id, newLevel)
            currentIndex++
            if (currentIndex < wordsList.size) {
                _currentWord.value = wordsList[currentIndex]
            } else {
                _currentWord.value = null
            }
        }
    }

    fun toggleFavorite(wordId: Int) {
        viewModelScope.launch {
            val current = _currentWord.value
            if (current?.id == wordId) {
                val newStatus = !current.isFavorite
                wordDao.updateFavorite(wordId, newStatus)
                _currentWord.value = current.copy(isFavorite = newStatus)
            }
        }
    }
}

class SwipeViewModelFactory(private val wordDao: WordDao) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SwipeViewModel::class.java)) return SwipeViewModel(wordDao) as T
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}