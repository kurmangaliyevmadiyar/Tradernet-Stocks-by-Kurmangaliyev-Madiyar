# Tradernet Stocks

Test task for an Android developer position. It is a one-screen app that shows stock quotes from Tradernet and updates them in real
 time.

## What it does

- Shows a list of stocks: logo, ticker, exchange, name, last price, change and change in percent
- Gets quotes through WebSocket, so there is no need to refresh the list
- Highlights the percent in green or red for a second when the price goes up or down
- Rounds prices to the `min_step` of each stock
- Supports light and dark themes

## Stack

Kotlin, Jetpack Compose, MVVM (ViewModel + LiveData), Coroutines and Flow, Koin, OkHttp, Retrofit, Gson. Tests are on JUnit a
nd MockK.

## Modules

- `app` - application class, Koin setup, build config
- `features/stocks` - stocks screen, ViewModel and formatting
- `libraries/core-stocks` - WebSocket, API, repository and stock models
- `libraries/core-network` - OkHttp, Retrofit and error handling
- `libraries/core-ui` - theme, loading and error screens
- `libraries/core` - common classes such as `Response`, `ViewState` and `Mapper`

## How it works

The app connects to `wss://wss.tradernet.com/` and subscribes to the list of tickers. The first message for a stock has all the fie
lds, the next ones have only what changed. So I keep the last state of every stock and merge each update into it.

I calculate the change and percent from the last price and the previous close price, because the values from the server sometimes c
ome later than the price. If there is no close price, I use the server values.

When the app goes to background, the socket is closed after 5 seconds. Because of this delay, screen rotation doesn't cause a recon
nect.

## Tickers

By default the app uses the fixed list from the task. It can also load top securities from the API. To turn it on, change the flag
in `app/build.gradle.kts`:

```kotlin
buildConfigField("boolean", "USE_TOP_SECURITIES", "true")
