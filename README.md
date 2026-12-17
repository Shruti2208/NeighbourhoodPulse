# Neighbourhood Pulse

Neighbourhood Pulse is a native Android app for exploring recorded crime around a UK postcode. It shows monthly incident totals, a category breakdown, and a six-month trend for the same area.

[Visit the Neighbourhood Pulse website](https://shruti2208.github.io/NeighbourhoodPulse/)

## Features

- **Postcode search** — Enter a UK postcode and tap **Explore area**, or use the keyboard’s Search action. The clear button empties the search field.
- **Monthly crime results** — Start with the latest published report. Choose another reporting month to update the incident total and category breakdown within approximately one mile of the postcode.
- **Category details** — Tap a category to see its incident count and share of the total for the selected area and month.
- **Saved places** — Save or remove a postcode from the results screen. Saved postcodes stay on the device and appear on the home screen. Tap one to fetch its latest available report.
- **Six-month trend** — Compare totals from the latest six published reporting months. Months that fail to load are marked **Unavailable** and can be retried separately.
- **Lookup recovery** — The postcode form explains why a lookup failed and offers **Retry** for temporary errors. The crime lookup error screen offers **Try again** and **Back to search**.
- **Light and dark themes** — The app follows your Android system theme.

## Screenshots

| Postcode search | Monthly results |
| --- | --- |
| <img src="docs/screenshots/postcode-search.png" alt="Home screen with the postcode field and Explore area button" width="250"> | <img src="docs/screenshots/monthly-results.png" alt="Monthly results with Save place, the reporting month picker, incident total, and category breakdown" width="250"> |

| Six-month trend | Category details |
| --- | --- |
| <img src="docs/screenshots/six-month-trend.png" alt="Crime trend chart showing six reporting months with incident counts and bars" width="250"> | <img src="docs/screenshots/category-details.png" alt="Category details showing the count, percentage, postcode, reporting month, and approximate radius" width="250"> |

## Tech stack

- **Kotlin, Jetpack Compose, and Material 3** for the Android UI.
- **MVVM, coroutines, and StateFlow** for screen state and background work.
- **Dagger Hilt** for dependency injection.
- **Retrofit and Kotlin serialization** for API requests and response parsing.
- **SharedPreferences** for on-device saved postcodes.

## Run locally

1. Open the repository in Android Studio and sync Gradle. The project uses Android SDK 37 to compile and JDK 21 for Gradle.
2. Run the `app` configuration on an emulator or device running Android 7.0 (API 24) or newer. An internet connection is needed to fetch reports.

Run the JVM unit tests with `./gradlew :app:testDebugUnitTest`.

## Data sources and coverage

- Postcode coordinates and area information come from [Postcodes.io](https://postcodes.io/).
- Street-level incident records and reporting months come from the [Police API](https://data.police.uk/docs/).

The figures reflect incidents recorded and published by the police. For Scottish postcodes, the app shows a coverage message because the Police API’s Scottish records are limited to the British Transport Police. [Police API coverage notes](https://data.police.uk/docs/method/crime-street/)
