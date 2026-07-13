# app firewall

`app firewall` is a no-root Android firewall built on Android's local VPN API. It lets users block internet access per app, either completely or by matching DNS queries against configurable domain blocklists.

## Preview

| Page | Light Mode | Dark Mode |
|------|------------|-----------|
| Home | <img src="image/homepage.png" alt="app firewall home screen in light mode" width="240"> | <img src="image/homepage-dark.png" alt="app firewall home screen in dark mode" width="240"> |
| Blocking | <img src="image/blocking-page.png" alt="app firewall blocking page in light mode" width="240"> | <img src="image/blocking-page-dark.png" alt="app firewall blocking page in dark mode" width="240"> |
| Settings | <img src="image/settings.png" alt="app firewall settings screen in light mode" width="240"> | <img src="image/settings-dark.png" alt="app firewall settings screen in dark mode" width="240"> |

## Features

- Per-app traffic control from the installed apps list
- Block all traffic or block matching domains only
- Optional background blocking when selected apps are not in the foreground
- Custom blocklist URLs with plain-domain and hosts-file support
- DNS query log with blocked and allowed results
- Blocking profiles for switching between configurations
- Quick Settings tile and launcher shortcuts
- Auto-start on boot and persistent foreground service
- Light, dark, and system theme support

## How It Works

`app firewall` creates a local VPN tunnel for selected apps and intercepts DNS traffic. DNS queries are parsed locally, compared against the active blocking mode and blocklists, then either blocked or forwarded to the selected upstream DNS provider.

Non-DNS traffic is not routed through the tunnel for domain-only blocking, so allowed sites continue to work normally. Known encrypted DNS providers are blocked to reduce DNS bypass.

## Requirements

- Android 8.0 (API 26) or higher
- VPN permission
- Usage Stats permission for foreground app detection
- Battery optimization exemption for more reliable background operation

## Build

```bash
./gradlew assembleDebug
```

Release builds use the existing Android signing configuration in `app/build.gradle.kts`.

## Tech Stack

- Kotlin
- Jetpack Compose and Material 3
- Room
- Navigation Compose
- StateFlow / MVVM
- Min SDK 26
- Target SDK 35

## Package

```text
com.vinz.appfirewall
```

## License

MIT License. See [LICENSE](LICENSE) for details.

## Credits

This project is based on the original Traffic Blocker work by [Akash Mishra](https://github.com/akash705). Thanks for the foundation.
