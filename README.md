# JamHub — Нативное Android-приложение (Kotlin + Jetpack Compose)

Автор: **Левитан Дмитрий Анатольевич**

## Стек клиентской части
- **Язык:** Kotlin 2.0
- **UI:** Jetpack Compose + Material 3 (`ui/screens/*`, `ui/theme/Theme.kt`)
- **Сеть:** Retrofit 2 + OkHttp + Gson (`data/api/JamHubApi.kt`, `data/model/Models.kt`)
- **Изображения:** Coil Compose (`AsyncImage`)

## Как запустить
1. Запустите серверную часть (`backend/main.py` или `docker compose up -d` из архива `JamHub_project.zip`) на порту `8000`.
2. Откройте папку `jamhub_android_kotlin` в **Android Studio**.
3. Дождитесь синхронизации Gradle и запустите приложение на эмуляторе Android (адрес сервера `http://10.0.2.2:8000/` уже настроен для эмулятора в `JamHubApi.kt`).
4. Для сборки APK-файла (для GitHub Releases и RuStore) выберите в меню Android Studio: **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
