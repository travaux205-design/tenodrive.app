# TenoDrive (Android — Kotlin & Jetpack Compose)

A bilingual (English / Arabic with full RTL/LTR support) smart ride-hailing Android application for riders and partner drivers, evolved on **Kotlin** and **Jetpack Compose** (Material 3) with an Emerald & Midnight Navy design system.

## Core Features

### Rider Experience
- **Splash & Role Selection**: TenoDrive branded splash screen, custom launcher icon, persisted session bootstrap, hero mobility banner, and role chooser (Rider / Driver) with instant Morocco Demo Mode.
- **Authentication**: Email/password login, Rider & Driver registration, 6-digit OTP email verification, and account deletion confirmation.
- **Map, Search & Smart Multi-Tier Booking**: Interactive OpenStreetMap / MapTiler map with live GPS location, Nominatim place search, pick-on-map crosshair + reverse geocoding, saved Home/Work/custom places, OSRM route polylines, **TenoGo / TenoComfort / TenoXL** ride tiers, **Cash / TenoWallet / Card** payment selection, and promo codes (`TENO20`, `WELCOME10`, `VIP25`).
- **Live Trip Tracking**: Real-time ride status tracking (`REQUESTED` → `ACCEPTED` → `ARRIVED` → `IN_PROGRESS` → `COMPLETED`), selected tier & payment badge, 4-digit ride start PIN, in-trip chat (text, Photo Picker images, voice notes), driver calling, cancellation, and 1–5 star rating.
- **Safety & Emergency**: Hold-to-activate WhatsApp SOS alert with GPS link, quick `19` / `112` emergency dialers, live trip link sharing, trusted emergency contacts (system Contacts picker + manual entry), and ride audio recording.
- **TenoWallet, Notifications, History & Settings**: MAD wallet balance with automatic demo wallet ride settlement, quick recharge presets & Paymob WebView support, notification inbox, ride history & receipt details, dark mode toggle, English/Arabic switcher, and configurable backend API URL.

### Driver Experience
- **Dispatch & Online Mode**: Go Online/Offline toggle with localized stats, bonus progress bar, and available ride request cards.
- **Active Driver Trip**: External navigation handoff, arrival confirmation, 3-minute wait countdown, 4-digit PIN verification to start trip, trip completion, rider rating, and categorized cancellation reasons.
- **Earnings, History & Account**: Weekly Pulse interactive bar chart with daily breakdown, trip history, vehicle management, verification document upload (`PickVisualMedia`), E-Wallet / Bank Transfer payout preferences, and Rider/Driver role switching.

## Environment Configuration
Copy `.env.example` to `.env` or use the AI Studio Secrets panel to configure:
- `BASE_URL` (optional backend REST & WebSocket server URL; the app includes an automatic local fallback mode when the server is unreachable)
- `MAPTILER_API_KEY` (optional MapTiler vector/raster map tiles; defaults to OpenStreetMap tiles)
- `TOMTOM_API_KEY` (optional)
