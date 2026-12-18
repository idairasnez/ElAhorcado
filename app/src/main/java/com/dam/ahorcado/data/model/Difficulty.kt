package com.dam.ahorcado.data.model

import androidx.annotation.StringRes
import com.dam.ahorcado.R


enum class Difficulty(val attempts: Int, @StringRes val title: Int) {
    FACIL(8, R.string.difficulty_easy),
    NORMAL(6, R.string.difficulty_normal),
    DIFICIL(4, R.string.difficulty_hard)
}
