package ru.itis.overdrive.core.mvi

/** Состояние экрана: data class, который полностью описывает, что сейчас показано. */
interface UiState

/** Намерение пользователя: «нажал кнопку», «потянул обновить», «выбрал тему». */
interface UiIntent

/** Одноразовое событие: переход на другой экран, показ snackbar. */
interface UiEffect
