plugins {
    alias(libs.plugins.overdrive.jvm.library)
    alias(libs.plugins.kover)
}

dependencies {
    api(projects.core.common)
    implementation(libs.javax.inject)
    implementation(libs.kotlinx.coroutines.core)
}

// отчёт именно по бизнес-логике, которая должна быть покрыта юнит-тестами
kover {
    reports {
        filters {
            includes {
                classes("ru.itis.overdrive.core.domain.usecase.*")
            }
        }
    }
}
