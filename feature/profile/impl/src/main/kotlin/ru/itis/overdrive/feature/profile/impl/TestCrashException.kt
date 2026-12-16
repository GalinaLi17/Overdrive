package ru.itis.overdrive.feature.profile.impl

// для проверки crashlytics, кнопка есть только в debug-сборке
class TestCrashException : RuntimeException("Тестовый краш Overdrive для проверки Crashlytics")
