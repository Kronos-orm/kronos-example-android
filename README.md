# Kronos ORM Android Example

This repository demonstrates **Kronos ORM 0.5.0 on Android** through a complete CRUD application. The example uses a Markdown notebook as its business scenario, with Android platform views, SQLite, and Markwon.

## Features

- A compiler-generated `KPojo` model and `syncTable(...)` schema synchronization
- Typed Kronos insert, select, update, and delete operations backed by Android SQLite
- Document library with search, favorites, timestamps, and character counts
- Markdown editor with heading, bold, italic, list, quote, code, and link actions
- Rendered preview with CommonMark, strikethrough, and table support
- Unsaved-change confirmation and delete confirmation
- Local SQLite storage with no network permission

## Kronos usage

`MarkdownDocument` is a `KPojo` model. The application keeps the SQLite schema synchronized through:

```kotlin
import com.kotlinorm.orm.ddl.schema

database.schema.syncTable(MarkdownDocument())
```

`DocumentRepository` demonstrates:

- `insert().withId().execute()` for generated SQLite identity IDs
- typed `select()` queries and explicit primary-key conditions
- `where { it.id == id }.update { it.title = title }.execute()`
- `where { it.id == id }.delete().execute()`

Android's `SQLiteDatabase` is connected to Kronos through the included `AndroidSQLiteDataSourceWrapper`. Database work runs on a single background executor. The [Android SQLite guide](https://kotlinorm.com/#/documentation/en/database/android-sqlite) covers the Android/JVM setup, wrapper responsibilities, transactions, and logging.

## Run

Open this directory in Android Studio, or build from the command line:

```bash
./gradlew :app:assembleDebug
```

Install the APK on an emulator or device:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

The sample uses Kotlin `2.5.0`, Android Gradle Plugin `8.13.2`, Kronos `0.5.0`, and Markwon `4.6.2`.

The SQLite adapter supports Android transaction blocks. The Android SQLite guide describes the available transaction behavior.

## Logging

The application initializes the Android logging adapter through `KronosLoggerApp`.
Console output is enabled by default. The shared logging switch preserves the selected
adapter and its configuration:

```kotlin
Kronos.logging.enabled = false
Kronos.logging.enabled = true
```

`Kronos.logging.path` configures bundled output destinations; Android Log output is
controlled by the shared switch and the Android logging adapter.
