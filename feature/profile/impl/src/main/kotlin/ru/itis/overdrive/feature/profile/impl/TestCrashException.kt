package ru.itis.overdrive.feature.profile.impl

/** Специальное исключение для проверки Crashlytics (кнопка только в debug-сборке). */
class TestCrashException : RuntimeException("Тестовый краш Overdrive для проверки Crashlytics")
