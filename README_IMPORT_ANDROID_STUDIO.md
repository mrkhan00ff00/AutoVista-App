# AutoVista – Buy, Sell & Drive (Android Studio Project)

## How to Open & Run in Android Studio
1. Extract `AutoMarket-Android-Project.zip` to a local folder.
2. Launch **Android Studio** (Koala / Ladybug or newer recommended).
3. Click **Open** (or **File > Open...**) and select the extracted `AutoMarket` root folder (containing `settings.gradle` and `build.gradle`).
4. Wait for **Gradle Sync** to download dependencies and index the project (requires internet on first sync).
5. Select an Android Emulator or physical Android device (API 24+ / Android 7.0+) and click **Run**.

## Project Architecture
- **Language & UI**: Native Java + XML (`ConstraintLayout`, `LinearLayout`, `GridLayout`, Material 3, adaptive Day/Night navy/slate theme, responsive `sw600dp` 2-column vehicle grid, adaptive BMW-inspired launcher icon)
- **Database**: SQLite (`AutoMarketDbHelper`, v3 non-destructive upgrade) with 8 normalized tables (`users`, `seller_applications`, `vehicles`, `vehicle_images`, `favorites`, `inquiries`, `bookings`, `reports`) and 20 pre-seeded Pakistani vehicle listings
- **Navigation & Menus**: Android Navigation Component (`nav_graph.xml`), Guest-first entry with pending-action preservation (`AuthGate`), role-scoped Navigation Drawer with **Become a Seller** CTA and live avatar header, Options Menu, Context Menu, Popup Menu, TabLayout, and Floating Capsule Bottom Navigation
- **Marketplace Workflows**: Live Brand + Body Type filtering on Home, full-attribute Search (city, mileage, year, price, fuel, transmission), Multi-Image Vehicle Upload + Condition & Location Detail, Seller Dashboard & Booking approval pipeline (`Pending` → `Accepted` → `Confirmed` → `Completed`), Become a Seller + Admin approval workflow, Photo Picker avatar upload, Side-by-Side Compare, and Buy Now purchase requests
- **External APIs**:
  - NHTSA vPIC Vehicle API (`https://vpic.nhtsa.dot.gov/api/`)
  - Frankfurter Currency API (`https://api.frankfurter.dev/v1/latest`)
  - OpenStreetMap Nominatim Geocoding API (`https://nominatim.openstreetmap.org/search`)
- **Security Note**: Local SQLite authentication uses salted SHA-256 hashing for university demonstration purposes. Production deployments require server-side authentication, token issuance, and authorization enforcement.
