package com.mkoulo.duo

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.*
import java.time.format.DateTimeFormatter

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = Base.get(app).dao()
    private val prefs = app.getSharedPreferences("prefs", 0)
    val tirages = dao.tous().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val sombre = MutableStateFlow(prefs.getBoolean("sombre", false))
    fun theme(v: Boolean) { sombre.value = v; prefs.edit().putBoolean("sombre", v).apply() }
    fun generer() = viewModelScope.launch {
        dao.ajouter(Tirage(LocalDate.now().toString(),
            LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")),
            Generateur.ligne(), Generateur.ligne()))
    }
}
