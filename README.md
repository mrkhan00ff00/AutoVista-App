# AutoVista – Buy, Sell & Drive

**AutoVista** is a complete, native Android vehicle marketplace application built with **Java**, **XML**, **Material Design 3**, **Android Navigation Component**, **SQLite** (v3 non-destructive relational schema), and **Live External REST APIs**.

Designed as a unified university Software Engineering / Mobile Application Development project satisfying **Assignments 1, 2, and 3**, AutoVista delivers an interactive public marketplace alongside Buyer, Seller, and protected Administrator moderation workflows.

---

## Core Architecture & Features

- **Guest Mode Entry & Action Preservation**: Launches directly into public vehicle browsing (`MainActivity` → `HomeFragment`) without forcing upfront login. Protected actions (Buy Now, Contact Seller, Book Test Drive, Favorites, Compare Save, Report Listing, Activity/Bookings, Profile, and Become a Seller) prompt `"Please log in to continue."` with **Login** / **Create Account** options and automatically resume the user's exact pending action after authentication.
- **Role-Based Access & Seller Onboarding**:
  - **Guest**: Public browsing, search, multi-filter discovery, vehicle detail inspection, live API checks, and side-by-side comparison.
  - **Buyer**: Registration, saved favorites, inquiries, Buy Now purchase requests, test drive bookings, cancellation, listing reports, Photo Picker avatar updates, and **Become a Seller** application workflow.
  - **Seller**: Approved dealers/sellers unlock Seller Dashboard KPIs (including Sold Vehicles), searchable/tabbed Listings (`All`, `Active`, `Pending`, `Sold`, `Inactive`), Multi-Image Add/Edit Vehicle (`Condition`, `Location Detail`, multiple gallery images), Inquiry replies, and Booking workflow (`Pending` → `Accepted` → `Confirmed` → `Completed` / `Rejected`).
  - **Administrator**: Protected moderation portal covering Platform KPIs, User Management (`All` / `Buyers` / `Sellers` filters + activation toggles), Seller Application Approval/Rejection (`users.role` promotion), Vehicle Listing Approval/Rejection, Report Resolution, and Booking/Inquiry oversight.
- **UI & Navigation System**:
  - Custom BMW-inspired adaptive launcher icon (`#030B1A` night-navy + gold accent) & AutoVista splash screen.
  - White & Light Slate surface system paired with Deep Navy (`#101D35`) and Gold (`#F5C928`) interactive components plus full Night Mode support.
  - Role-scoped **Navigation Drawer** with live avatar header and prominent **Become a Seller** CTA card for Guest and Buyer accounts.
  - **Floating Capsule Bottom Navigation** with circular gold selection highlights.
  - Responsive tablet/landscape `sw600dp` 2-column vehicle grids and Urdu (`values-ur`) localized string resources.
- **Relational SQLite Persistence (`automarket_db.sqlite`, v3)**:
  - Normalized tables: `users`, `seller_applications`, `vehicles`, `vehicle_images`, `favorites`, `inquiries`, `bookings`, `reports`.
  - Pre-seeded with 20 Pakistani vehicle listings across Lahore, Karachi, Islamabad, Rawalpindi, and Faisalabad with unique bundled imagery.
- **3 Live External REST APIs** (`HttpURLConnection` + background executors):
  1. **NHTSA vPIC API** (`https://vpic.nhtsa.dot.gov/api/`) — Official make/model catalog verification.
  2. **Frankfurter ECB API** (`https://api.frankfurter.dev/v1/latest`) — Live USD, EUR, GBP, JPY, and AUD reference conversions.
  3. **OpenStreetMap Nominatim API** (`https://nominatim.openstreetmap.org/search`) — Live city geocoding & coordinates verification.

---

## Standard Demo Accounts (Buyer & Seller)

Use the **Demo Buyer** and **Demo Seller** quick-fill buttons on the standard Login screen:

- **Demo Buyer**: `buyer@automarket.pk` / `buyer123`
- **Demo Seller**: `ali.motors@automarket.pk` / `seller123`

*(New accounts created via **Create Account** start as **Buyer** and can apply for **Seller** status anytime via **Become a Seller** inside the Navigation Drawer.)*

---

## Opening & Running in Android Studio

1. Extract `AutoMarket-Android-Project.zip` to a local folder.
2. Open **Android Studio** (Koala / Ladybug or newer recommended).
3. Select **File → Open...** and choose the extracted `AutoMarket` project root directory (containing `settings.gradle` and `build.gradle`).
4. Wait for **Gradle Sync** to complete (internet required on first sync to fetch AndroidX/Material dependencies).
5. Choose an Android Emulator or device (**API 24+ / Android 7.0+**) and click **Run**.

---

## Security Disclaimer

This project uses local SQLite with salted SHA-256 password hashing for self-contained academic demonstration. Production marketplace deployments must move authentication, authorization, and moderation logic behind TLS-secured backend APIs and server-issued session tokens.
