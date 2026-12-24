# AETHER Android — native Android project

A new Android application project, separate from the previous web/PWA projects.

## Included in this foundation
- Native Kotlin + Jetpack Compose Android shell.
- Embedded Lightweight Charts view.
- Binance Spot historical candles via REST and live kline updates via public WebSocket.
- Main chart plus a separate chart instance for each employee workspace; drawings are namespaced by employee, symbol and interval in WebView local storage.
- Trendline and horizontal-level drawing, EMA20, SMA50 and basic Doji/engulfing markers.
- OpenAI-compatible chat-completions provider integration with configurable base URL and model.
- API key encrypted at rest using AES/GCM with an Android Keystore key.
- Local employee report workspaces and 18 initial specialist roles.
- GitHub Actions workflow to build a debug APK.

## Build
Open this directory in Android Studio (Hedgehog or newer), allow Gradle sync, then Build > Build Bundle(s) / APK(s) > Build APK(s). Or run `gradle assembleDebug` with Android SDK installed.

## Important boundaries
- This is an early native foundation, not a completed autonomous trading system.
- No order placement, account access, withdrawals or exchange API secrets are implemented.
- Binance market data is public Spot data. Futures support and other asset-class connectors are not included in this Android foundation yet.
- Chart library is Lightweight Charts, not the proprietary full TradingView terminal. Indicators/drawing tools are an initial subset.
- Agent run sends a real request to the configured OpenAI-compatible endpoint. It is not yet a multi-agent orchestration engine; the role selector supplies the role context to the chosen model.
- Chart assets load Lightweight Charts from a CDN and require internet access. Market data also requires internet.
- The app's API key is encrypted locally using Android Keystore. Network traffic uses HTTPS when a valid HTTPS base URL is configured.
- Build environment in the authoring container has Java but no Android SDK/Gradle installation; the APK must be built in Android Studio or the included GitHub Actions workflow. Do not treat source ZIP as an APK.
