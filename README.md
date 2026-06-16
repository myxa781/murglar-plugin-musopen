# Murglar Plugin — Musopen

Плагин для [Murglar](https://github.com/badmannersteam/murglar-plugins), добавляющий поддержку классической музыки с [Musopen](https://musopen.org) — бесплатной библиотеки записей, находящихся в публичном достоянии.

Авторизация не требуется.

---

## Возможности

- 🔥 **Популярное** — топ записей по популярности
- 🎼 **По композитору** — список всех композиторов с постраничными записями
- 📅 **По эпохе** — 8 исторических периодов (Medieval → Contemporary)
- 🔍 **Поиск** — по названию записи или произведения
- Обложки — изображение композитора как обложка трека
- Воспроизведение MP3 напрямую (без авторизации)

---

## Структура проекта

```
musopen-android/
├── musopen-core/          # Платформо-независимая логика
│   └── src/main/kotlin/
│       └── com/badmanners/murglar/lib/musopen/
│           ├── MusopenMurglar.kt           # Точка входа
│           ├── api/MusopenApi.kt           # HTTP-клиент к musopen.org API v2
│           ├── localization/               # Строки (EN / RU)
│           ├── login/                      # LoginResolver (no-op, авторизация не нужна)
│           ├── model/                      # MusopenTrack, MusopenComposer, MusopenPeriod
│           └── node/MusopenNodeResolver.kt # Дерево узлов
├── musopen-android/       # Android-обёртка (APK)
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── local.template.properties
└── gradlew / gradlew.bat
```

---

## Сборка

### 1. Клонировать репозиторий

```bash
git clone https://github.com/<your-username>/murglar-plugin-musopen.git
cd murglar-plugin-musopen
```

### 2. Настроить `local.properties`

```bash
cp local.template.properties local.properties
```

Отредактируйте `local.properties`:

```properties
sdk.dir=/home/user/Android/Sdk

storeFile=keystore.jks
keyAlias=key
storePassword=changeme
keyPassword=changeme
```

### 3. Создать keystore (если нет)

```bash
keytool -genkey -v -keystore keystore.jks -alias key \
        -keyalg RSA -keysize 2048 -validity 10000
```

### 4. Собрать APK

```bash
./gradlew :musopen-android:assembleRelease
```

APK появится в `musopen-android/build/outputs/apk/release/`.

---

## Установка в Murglar

1. Скопируйте APK на устройство.
2. В Murglar: **Настройки → Плагины → Добавить плагин** → выберите APK.
3. Плагин появится как **Musopen**.

Авторизация не нужна — плагин работает сразу.

---

## Как работает

| Источник данных | Назначение |
|---|---|
| `api.musopen.org/v2/recordings/` | Записи (популярное, по композитору, по периоду, поиск) |
| `api.musopen.org/v2/composers/` | Список всех композиторов |

Пагинация через курсор (`next` в ответе API). JSON парсится вручную без сторонних библиотек.

---

## Требования

- Android Studio Iguana+ / JDK 17+
- Android SDK (compileSdk 35)
- Murglar 7.0+
- Gradle 8.6
- Kotlin 2.2.0
