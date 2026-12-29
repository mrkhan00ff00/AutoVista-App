package com.automarket.app.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.automarket.app.models.Inquiry;
import com.automarket.app.models.SellerApplication;
import com.automarket.app.models.TestDriveBooking;
import com.automarket.app.models.User;
import com.automarket.app.models.Vehicle;
import com.automarket.app.models.VehicleReport;
import com.automarket.app.utils.SecurityUtils;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AutoMarketDbHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "automarket_db.sqlite";
    private static final int DB_VERSION = 3;

    private static AutoMarketDbHelper instance;

    /**
     * Local university-project demonstration authentication uses salted SHA-256 hashes in SQLite.
     * Production apps must delegate authentication to a verified backend service (OAuth/JWT + Argon2/bcrypt)
     * rather than storing static admin credentials on-device.
     */
    private static final String ADMIN_EMAIL = "abc123@gmail.com";
    private static final String ADMIN_PASSWORD_HASH =
            "6b01e35e5cc6df48d9922833c4d911d2c221b4ea837a7aa45d9bff5d504b8145";

    public static synchronized AutoMarketDbHelper getInstance(Context context) {
        if (instance == null) {
            instance = new AutoMarketDbHelper(context.getApplicationContext());
        }
        return instance;
    }

    private AutoMarketDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "full_name TEXT NOT NULL," +
                "email TEXT NOT NULL UNIQUE," +
                "phone TEXT," +
                "city TEXT," +
                "password_hash TEXT NOT NULL," +
                "role TEXT NOT NULL," +
                "is_active INTEGER NOT NULL DEFAULT 1," +
                "avatar_uri TEXT DEFAULT ''," +
                "created_at TEXT NOT NULL)");

        db.execSQL("CREATE TABLE vehicles (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "seller_id INTEGER NOT NULL," +
                "brand TEXT NOT NULL," +
                "model TEXT NOT NULL," +
                "title TEXT NOT NULL," +
                "year INTEGER NOT NULL," +
                "price_pkr INTEGER NOT NULL," +
                "mileage_km INTEGER NOT NULL," +
                "fuel_type TEXT NOT NULL," +
                "transmission TEXT NOT NULL," +
                "engine_cc TEXT NOT NULL," +
                "category TEXT NOT NULL," +
                "condition_label TEXT NOT NULL DEFAULT 'Used'," +
                "city TEXT NOT NULL," +
                "location_detail TEXT DEFAULT ''," +
                "latitude REAL DEFAULT 0," +
                "longitude REAL DEFAULT 0," +
                "description TEXT," +
                "image_res_name TEXT NOT NULL," +
                "image_uri TEXT," +
                "rating REAL DEFAULT 4.8," +
                "views_count INTEGER DEFAULT 0," +
                "approval_status TEXT NOT NULL DEFAULT 'APPROVED'," +
                "listing_status TEXT NOT NULL DEFAULT 'ACTIVE'," +
                "featured INTEGER NOT NULL DEFAULT 0," +
                "created_at TEXT NOT NULL," +
                "FOREIGN KEY(seller_id) REFERENCES users(id) ON DELETE CASCADE)");

        db.execSQL("CREATE TABLE vehicle_images (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "vehicle_id INTEGER NOT NULL," +
                "image_res_name TEXT," +
                "image_uri TEXT," +
                "is_primary INTEGER DEFAULT 0," +
                "FOREIGN KEY(vehicle_id) REFERENCES vehicles(id) ON DELETE CASCADE)");

        db.execSQL("CREATE TABLE favorites (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "user_id INTEGER NOT NULL," +
                "vehicle_id INTEGER NOT NULL," +
                "created_at TEXT NOT NULL," +
                "UNIQUE(user_id, vehicle_id)," +
                "FOREIGN KEY(user_id) REFERENCES users(id) ON DELETE CASCADE," +
                "FOREIGN KEY(vehicle_id) REFERENCES vehicles(id) ON DELETE CASCADE)");

        db.execSQL("CREATE TABLE inquiries (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "vehicle_id INTEGER NOT NULL," +
                "buyer_id INTEGER NOT NULL," +
                "seller_id INTEGER NOT NULL," +
                "message TEXT NOT NULL," +
                "seller_reply TEXT," +
                "status TEXT NOT NULL DEFAULT 'Sent'," +
                "created_at TEXT NOT NULL," +
                "FOREIGN KEY(vehicle_id) REFERENCES vehicles(id) ON DELETE CASCADE," +
                "FOREIGN KEY(buyer_id) REFERENCES users(id) ON DELETE CASCADE," +
                "FOREIGN KEY(seller_id) REFERENCES users(id) ON DELETE CASCADE)");

        db.execSQL("CREATE TABLE bookings (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "vehicle_id INTEGER NOT NULL," +
                "buyer_id INTEGER NOT NULL," +
                "seller_id INTEGER NOT NULL," +
                "booking_date TEXT NOT NULL," +
                "booking_time TEXT NOT NULL," +
                "notes TEXT," +
                "status TEXT NOT NULL DEFAULT 'Pending'," +
                "created_at TEXT NOT NULL," +
                "FOREIGN KEY(vehicle_id) REFERENCES vehicles(id) ON DELETE CASCADE," +
                "FOREIGN KEY(buyer_id) REFERENCES users(id) ON DELETE CASCADE," +
                "FOREIGN KEY(seller_id) REFERENCES users(id) ON DELETE CASCADE)");

        db.execSQL("CREATE TABLE reports (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "vehicle_id INTEGER NOT NULL," +
                "reporter_id INTEGER NOT NULL," +
                "reason TEXT NOT NULL," +
                "details TEXT," +
                "status TEXT NOT NULL DEFAULT 'Open'," +
                "created_at TEXT NOT NULL," +
                "FOREIGN KEY(vehicle_id) REFERENCES vehicles(id) ON DELETE CASCADE," +
                "FOREIGN KEY(reporter_id) REFERENCES users(id) ON DELETE CASCADE)");

        db.execSQL("CREATE TABLE seller_applications (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "user_id INTEGER NOT NULL," +
                "full_name TEXT NOT NULL," +
                "email TEXT NOT NULL," +
                "phone TEXT NOT NULL," +
                "city TEXT NOT NULL," +
                "address TEXT NOT NULL," +
                "seller_type TEXT NOT NULL," +
                "business_name TEXT DEFAULT ''," +
                "contact_details TEXT DEFAULT ''," +
                "verification_info TEXT DEFAULT ''," +
                "application_status TEXT NOT NULL DEFAULT 'Pending'," +
                "admin_response TEXT DEFAULT ''," +
                "created_at TEXT NOT NULL," +
                "FOREIGN KEY(user_id) REFERENCES users(id) ON DELETE CASCADE)");

        seedInitialData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Non-destructive upgrade preserving existing listings, inquiries, bookings, and user accounts
        if (oldVersion < 2) {
            try {
                db.execSQL("ALTER TABLE users ADD COLUMN avatar_uri TEXT DEFAULT ''");
            } catch (Exception ignored) {}
            ContentValues adminCv = new ContentValues();
            adminCv.put("email", ADMIN_EMAIL);
            adminCv.put("password_hash", ADMIN_PASSWORD_HASH);
            adminCv.put("is_active", 1);
            int updated = db.update("users", adminCv, "role = ?", new String[]{User.ROLE_ADMIN});
            if (updated == 0) {
                insertSeedUser(db, "System Administrator", ADMIN_EMAIL, "0300-0000001",
                        "Islamabad", ADMIN_PASSWORD_HASH, User.ROLE_ADMIN, now());
            }
        }
        if (oldVersion < 3) {
            try {
                db.execSQL("ALTER TABLE vehicles ADD COLUMN condition_label TEXT NOT NULL DEFAULT 'Used'");
            } catch (Exception ignored) {}
            try {
                db.execSQL("ALTER TABLE vehicles ADD COLUMN location_detail TEXT DEFAULT ''");
            } catch (Exception ignored) {}
            db.execSQL("CREATE TABLE IF NOT EXISTS seller_applications (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "user_id INTEGER NOT NULL," +
                    "full_name TEXT NOT NULL," +
                    "email TEXT NOT NULL," +
                    "phone TEXT NOT NULL," +
                    "city TEXT NOT NULL," +
                    "address TEXT NOT NULL," +
                    "seller_type TEXT NOT NULL," +
                    "business_name TEXT DEFAULT ''," +
                    "contact_details TEXT DEFAULT ''," +
                    "verification_info TEXT DEFAULT ''," +
                    "application_status TEXT NOT NULL DEFAULT 'Pending'," +
                    "admin_response TEXT DEFAULT ''," +
                    "created_at TEXT NOT NULL," +
                    "FOREIGN KEY(user_id) REFERENCES users(id) ON DELETE CASCADE)");
        }
    }

    private String now() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(new Date());
    }

    private void seedInitialData(SQLiteDatabase db) {
        String ts = now();

        // 1. Seed Users (Buyers, Sellers, and Private Demo Admin)
        long buyerId = insertSeedUser(db, "Hamza Tariq", "buyer@automarket.pk", "0321-4567890",
                "Lahore", SecurityUtils.hashPassword("Buyer@2026"), User.ROLE_BUYER, ts);
        long buyer2Id = insertSeedUser(db, "Sana Ahmed", "sana.ahmed@autovista.pk", "0322-7788990",
                "Karachi", SecurityUtils.hashPassword("Buyer@2026"), User.ROLE_BUYER, ts);
        long seller1Id = insertSeedUser(db, "Ali Khan Motors", "ali.motors@automarket.pk", "0300-8451234",
                "Lahore", SecurityUtils.hashPassword("Seller@2026"), User.ROLE_SELLER, ts);
        long seller2Id = insertSeedUser(db, "Capital Executive Autos", "capital.autos@automarket.pk", "0333-5119900",
                "Islamabad", SecurityUtils.hashPassword("Seller@2026"), User.ROLE_SELLER, ts);
        insertSeedUser(db, "System Administrator", ADMIN_EMAIL, "0300-0000001",
                "Islamabad", ADMIN_PASSWORD_HASH, User.ROLE_ADMIN, ts);

        // 2. Seed all 20 unique vehicles matching the 20 AI-generated images 1-to-1
        long v1 = insertSeedVehicle(db, seller1Id, "Toyota", "Corolla", "Toyota Corolla Altis Grande 1.8",
                2022, 6450000L, 28500, "Petrol", "Automatic", "1800 cc", "Sedan", "Lahore",
                31.5204, 74.3587, "Well-maintained bumper-to-bumper genuine Grande with sunroof, cruise control, and authorized dealership service history.",
                "toyota_corolla", 4.9, 245, Vehicle.APPROVAL_APPROVED, Vehicle.STATUS_ACTIVE, 1, ts);

        long v2 = insertSeedVehicle(db, seller2Id, "Toyota", "Camry", "Toyota Camry Hybrid 2.5 SE",
                2021, 14800000L, 32000, "Hybrid", "Automatic", "2500 cc", "Sedan", "Islamabad",
                33.6844, 73.0479, "Executive dark charcoal Camry Hybrid with leather ventilated seats, JBL premium audio, and lane assist.",
                "toyota_camry", 4.9, 189, Vehicle.APPROVAL_APPROVED, Vehicle.STATUS_ACTIVE, 1, ts);

        long v3 = insertSeedVehicle(db, seller1Id, "Honda", "Civic", "Honda Civic RS Turbo 1.5",
                2023, 8950000L, 14200, "Petrol", "Automatic", "1500 cc", "Sedan", "Lahore",
                31.5204, 74.3587, "Pearl white Civic RS Turbo with Honda Sensing suite, wireless charging, and sport paddle shifters.",
                "honda_civic", 4.8, 312, Vehicle.APPROVAL_APPROVED, Vehicle.STATUS_ACTIVE, 1, ts);

        insertSeedVehicle(db, seller1Id, "Honda", "City", "Honda City Aspire 1.5 CVT",
                2022, 5150000L, 36000, "Petrol", "Automatic", "1500 cc", "Sedan", "Karachi",
                24.8607, 67.0011, "Metallic royal blue Honda City Aspire in pristine showroom condition with Android navigation.",
                "honda_city", 4.7, 164, Vehicle.APPROVAL_APPROVED, Vehicle.STATUS_ACTIVE, 0, ts);

        insertSeedVehicle(db, seller1Id, "Suzuki", "Alto", "Suzuki Alto VXL AGS",
                2024, 2980000L, 6500, "Petrol", "Automatic", "660 cc", "Hatchback", "Lahore",
                31.5204, 74.3587, "First-owner white Alto VXL AGS with dual airbags, ABS brakes, and 22 km/l urban fuel average.",
                "suzuki_alto", 4.6, 290, Vehicle.APPROVAL_APPROVED, Vehicle.STATUS_ACTIVE, 0, ts);

        insertSeedVehicle(db, seller2Id, "Suzuki", "Swift", "Suzuki Swift GLX CVT",
                2023, 4450000L, 19800, "Petrol", "Automatic", "1200 cc", "Hatchback", "Rawalpindi",
                33.5651, 73.0169, "Glossy red Swift GLX with 6 airbags, push start, LED projection headlamps, and alloy wheels.",
                "suzuki_swift", 4.7, 142, Vehicle.APPROVAL_APPROVED, Vehicle.STATUS_ACTIVE, 0, ts);

        insertSeedVehicle(db, seller1Id, "Suzuki", "Cultus", "Suzuki Cultus VXL Manual",
                2022, 3650000L, 41000, "Petrol", "Manual", "1000 cc", "Hatchback", "Faisalabad",
                31.4504, 73.1350, "Silver Suzuki Cultus VXL with original paint, chilled AC, and complete biometric transfer ready.",
                "suzuki_cultus", 4.5, 98, Vehicle.APPROVAL_APPROVED, Vehicle.STATUS_ACTIVE, 0, ts);

        long v8 = insertSeedVehicle(db, seller2Id, "Kia", "Sportage", "Kia Sportage AWD Panoramic",
                2022, 8250000L, 38000, "Petrol", "Automatic", "2000 cc", "SUV", "Islamabad",
                33.6844, 73.0479, "Deep navy Kia Sportage AWD featuring panoramic sunroof, smart tailgate, and dual-zone climate control.",
                "kia_sportage", 4.8, 224, Vehicle.APPROVAL_APPROVED, Vehicle.STATUS_ACTIVE, 1, ts);

        insertSeedVehicle(db, seller2Id, "Hyundai", "Tucson", "Hyundai Tucson AWD Ultimate",
                2023, 8850000L, 21000, "Petrol", "Automatic", "2000 cc", "SUV", "Karachi",
                24.8607, 67.0011, "Titanium grey Tucson AWD Ultimate with wireless charger, blind-spot warning, and panoramic roof.",
                "hyundai_tucson", 4.8, 178, Vehicle.APPROVAL_APPROVED, Vehicle.STATUS_ACTIVE, 1, ts);

        insertSeedVehicle(db, seller1Id, "Hyundai", "Elantra", "Hyundai Elantra GLS 2.0",
                2022, 6550000L, 29000, "Petrol", "Automatic", "2000 cc", "Sedan", "Lahore",
                31.5204, 74.3587, "Obsidian black Elantra GLS with memory leather seats, sunroof, and crisp digital instrument cluster.",
                "hyundai_elantra", 4.7, 133, Vehicle.APPROVAL_APPROVED, Vehicle.STATUS_ACTIVE, 0, ts);

        long v11 = insertSeedVehicle(db, seller2Id, "BMW", "3 Series", "BMW 320i M Sport",
                2021, 18500000L, 24000, "Petrol", "Automatic", "2000 cc", "Luxury", "Islamabad",
                33.6844, 73.0479, "Sapphire blue BMW 320i M Sport with iDrive 7, ambient lighting, Harman Kardon sound, and M steering.",
                "bmw_3_series", 4.9, 276, Vehicle.APPROVAL_APPROVED, Vehicle.STATUS_ACTIVE, 1, ts);

        insertSeedVehicle(db, seller2Id, "BMW", "5 Series", "BMW 530e M Sport Plug-in Hybrid",
                2021, 24500000L, 27500, "Hybrid", "Automatic", "2000 cc", "Luxury", "Karachi",
                24.8607, 67.0011, "Executive silver BMW 530e PHEV with soft-close doors, gesture control, and adaptive LED headlights.",
                "bmw_5_series", 4.9, 198, Vehicle.APPROVAL_APPROVED, Vehicle.STATUS_ACTIVE, 0, ts);

        insertSeedVehicle(db, seller2Id, "Mercedes-Benz", "C-Class", "Mercedes-Benz C180 AMG Line",
                2022, 21900000L, 18000, "Petrol", "Automatic", "1500 cc", "Luxury", "Lahore",
                31.5204, 74.3587, "Obsidian black C-Class AMG Line with Burmester surround sound, MBUX touchscreen, and diamond grille.",
                "mercedes_c_class", 5.0, 261, Vehicle.APPROVAL_APPROVED, Vehicle.STATUS_ACTIVE, 1, ts);

        insertSeedVehicle(db, seller2Id, "Mercedes-Benz", "E-Class", "Mercedes-Benz E200 Exclusive",
                2021, 27500000L, 29000, "Petrol", "Automatic", "2000 cc", "Luxury", "Islamabad",
                33.6844, 73.0479, "Diamond white E200 with dual widescreen cockpit, active brake assist, and executive rear lounge.",
                "mercedes_e_class", 4.9, 155, Vehicle.APPROVAL_APPROVED, Vehicle.STATUS_ACTIVE, 0, ts);

        insertSeedVehicle(db, seller2Id, "Audi", "A4", "Audi A4 35 TFSI S-Line",
                2021, 16900000L, 26000, "Petrol", "Automatic", "2000 cc", "Luxury", "Lahore",
                31.5204, 74.3587, "Quantum grey Audi A4 S-Line with virtual cockpit, Matrix LED headlights, and Bang & Olufsen audio.",
                "audi_a4", 4.8, 170, Vehicle.APPROVAL_APPROVED, Vehicle.STATUS_ACTIVE, 0, ts);

        insertSeedVehicle(db, seller2Id, "Audi", "A6", "Audi A6 45 TFSI Quattro",
                2022, 26200000L, 19500, "Petrol", "Automatic", "2000 cc", "Luxury", "Karachi",
                24.8607, 67.0011, "Midnight navy Audi A6 Quattro with dual MMI haptic touch displays and adaptive air suspension.",
                "audi_a6", 4.9, 144, Vehicle.APPROVAL_APPROVED, Vehicle.STATUS_ACTIVE, 0, ts);

        insertSeedVehicle(db, seller1Id, "Toyota", "Fortuner", "Toyota Fortuner Legender 2.8 Sigma 4",
                2023, 17900000L, 16000, "Diesel", "Automatic", "2800 cc", "SUV", "Islamabad",
                33.6844, 73.0479, "Pearl white Fortuner Sigma 4 Diesel 4x4 with 360 camera, two-tone leather interior, and diff lock.",
                "toyota_fortuner", 4.9, 305, Vehicle.APPROVAL_APPROVED, Vehicle.STATUS_ACTIVE, 1, ts);

        insertSeedVehicle(db, seller1Id, "Toyota", "Yaris", "Toyota Yaris ATIV X 1.5 CVT",
                2023, 4850000L, 21500, "Petrol", "Automatic", "1500 cc", "Sedan", "Lahore",
                31.5204, 74.3587, "Champagne gold Yaris ATIV X with climate control, traction control, and genuine Toyota warranty.",
                "toyota_yaris", 4.6, 129, Vehicle.APPROVAL_APPROVED, Vehicle.STATUS_ACTIVE, 0, ts);

        // Pending listing for Admin approval workflow demo
        insertSeedVehicle(db, seller1Id, "Kia", "Picanto", "Kia Picanto 1.0 AT",
                2023, 3580000L, 15000, "Petrol", "Automatic", "1000 cc", "Hatchback", "Lahore",
                31.5204, 74.3587, "Golden yellow Kia Picanto automatic, city-driven single owner with genuine paint and service book.",
                "kia_picanto", 4.7, 42, Vehicle.APPROVAL_PENDING, Vehicle.STATUS_ACTIVE, 0, ts);

        // Approved active MG HS
        insertSeedVehicle(db, seller1Id, "MG", "HS", "MG HS Essence 1.5T",
                2022, 7450000L, 29400, "Petrol", "Automatic", "1500 cc", "SUV", "Karachi",
                24.8607, 67.0011, "Crimson red MG HS Essence with MG Pilot ADAS, heated bucket seats, and panoramic sunroof.",
                "mg_hs", 4.7, 187, Vehicle.APPROVAL_APPROVED, Vehicle.STATUS_ACTIVE, 0, ts);

        // 3. Seed sample favorites, inquiries, bookings, and reports
        db.execSQL("INSERT INTO favorites (user_id, vehicle_id, created_at) VALUES (" + buyerId + ", " + v1 + ", '" + ts + "')");
        db.execSQL("INSERT INTO favorites (user_id, vehicle_id, created_at) VALUES (" + buyerId + ", " + v3 + ", '" + ts + "')");
        db.execSQL("INSERT INTO favorites (user_id, vehicle_id, created_at) VALUES (" + buyerId + ", " + v11 + ", '" + ts + "')");

        ContentValues inq = new ContentValues();
        inq.put("vehicle_id", v1);
        inq.put("buyer_id", buyerId);
        inq.put("seller_id", seller1Id);
        inq.put("message", "Is the Toyota Corolla Grande token tax up to date and available for inspection in Gulberg?");
        inq.put("seller_reply", "Yes, all token taxes are cleared through 2026. You can visit today after 3 PM.");
        inq.put("status", "Replied");
        inq.put("created_at", ts);
        db.insert("inquiries", null, inq);

        ContentValues bk = new ContentValues();
        bk.put("vehicle_id", v8);
        bk.put("buyer_id", buyerId);
        bk.put("seller_id", seller2Id);
        bk.put("booking_date", "2026-12-14");
        bk.put("booking_time", "11:30 AM");
        bk.put("notes", "Would like to test drive on Margalla Road.");
        bk.put("status", "Confirmed");
        bk.put("created_at", ts);
        db.insert("bookings", null, bk);

        ContentValues bk2 = new ContentValues();
        bk2.put("vehicle_id", v3);
        bk2.put("buyer_id", buyerId);
        bk2.put("seller_id", seller1Id);
        bk2.put("booking_date", "2026-12-16");
        bk2.put("booking_time", "04:00 PM");
        bk2.put("notes", "Interested in RS Turbo acceleration check.");
        bk2.put("status", "Pending");
        bk2.put("created_at", ts);
        db.insert("bookings", null, bk2);

        ContentValues rep = new ContentValues();
        rep.put("vehicle_id", v2);
        rep.put("reporter_id", buyerId);
        rep.put("reason", "Verify import auction sheet");
        rep.put("details", "Requesting verification of Japanese/Thai auction grade certificate.");
        rep.put("status", "Open");
        rep.put("created_at", ts);
        db.insert("reports", null, rep);

        // Sample Pending Seller Application for Admin Review Workflow
        ContentValues appCv = new ContentValues();
        appCv.put("user_id", buyer2Id);
        appCv.put("full_name", "Sana Ahmed");
        appCv.put("email", "sana.ahmed@autovista.pk");
        appCv.put("phone", "0322-7788990");
        appCv.put("city", "Karachi");
        appCv.put("address", "Showroom 14, Shahrah-e-Faisal, Karachi");
        appCv.put("seller_type", SellerApplication.TYPE_DEALERSHIP);
        appCv.put("business_name", "Crescent Premium Motors");
        appCv.put("contact_details", "021-34567890 • NTN Verified");
        appCv.put("verification_info", "Authorized pre-owned Japanese & European showroom.");
        appCv.put("application_status", SellerApplication.STATUS_PENDING);
        appCv.put("admin_response", "");
        appCv.put("created_at", ts);
        db.insert("seller_applications", null, appCv);
    }

    private long insertSeedUser(SQLiteDatabase db, String name, String email, String phone,
                                String city, String hash, String role, String ts) {
        ContentValues cv = new ContentValues();
        cv.put("full_name", name);
        cv.put("email", email.toLowerCase(Locale.US));
        cv.put("phone", phone);
        cv.put("city", city);
        cv.put("password_hash", hash);
        cv.put("role", role);
        cv.put("is_active", 1);
        cv.put("avatar_uri", "");
        cv.put("created_at", ts);
        return db.insert("users", null, cv);
    }

    private long insertSeedVehicle(SQLiteDatabase db, long sellerId, String brand, String model,
                                   String title, int year, long pricePkr, int mileageKm,
                                   String fuelType, String transmission, String engineCc,
                                   String category, String city, double lat, double lon,
                                   String desc, String imageResName, double rating, int views,
                                   String approvalStatus, String listingStatus, int featured, String ts) {
        ContentValues cv = new ContentValues();
        cv.put("seller_id", sellerId);
        cv.put("brand", brand);
        cv.put("model", model);
        cv.put("title", title);
        cv.put("year", year);
        cv.put("price_pkr", pricePkr);
        cv.put("mileage_km", mileageKm);
        cv.put("fuel_type", fuelType);
        cv.put("transmission", transmission);
        cv.put("engine_cc", engineCc);
        cv.put("category", category);
        cv.put("city", city);
        cv.put("latitude", lat);
        cv.put("longitude", lon);
        cv.put("description", desc);
        cv.put("image_res_name", imageResName);
        cv.put("image_uri", "");
        cv.put("rating", rating);
        cv.put("views_count", views);
        cv.put("approval_status", approvalStatus);
        cv.put("listing_status", listingStatus);
        cv.put("featured", featured);
        cv.put("created_at", ts);
        long vehicleId = db.insert("vehicles", null, cv);

        ContentValues img = new ContentValues();
        img.put("vehicle_id", vehicleId);
        img.put("image_res_name", imageResName);
        img.put("image_uri", "");
        img.put("is_primary", 1);
        db.insert("vehicle_images", null, img);
        return vehicleId;
    }

    // ===================== USER AUTH & MANAGEMENT =====================

    public long registerUser(String fullName, String email, String phone, String city,
                             String rawPassword, String role) {
        if (User.ROLE_ADMIN.equalsIgnoreCase(role)) {
            return -2; // Admin self-registration blocked
        }
        if (getUserByEmail(email) != null) {
            return -1; // Duplicate email
        }
        ContentValues cv = new ContentValues();
        cv.put("full_name", fullName.trim());
        cv.put("email", email.trim().toLowerCase(Locale.US));
        cv.put("phone", phone != null ? phone.trim() : "");
        cv.put("city", city != null ? city.trim() : "Lahore");
        cv.put("password_hash", SecurityUtils.hashPassword(rawPassword));
        cv.put("role", User.ROLE_SELLER.equalsIgnoreCase(role) ? User.ROLE_SELLER : User.ROLE_BUYER);
        cv.put("is_active", 1);
        cv.put("avatar_uri", "");
        cv.put("created_at", now());
        return getWritableDatabase().insert("users", null, cv);
    }

    public User authenticateUser(String email, String rawPassword, String expectedRole) {
        User user = getUserByEmail(email);
        if (user == null) return null;
        if (!user.getRole().equalsIgnoreCase(expectedRole)) return null;
        if (!SecurityUtils.verifyPassword(rawPassword, user.getPasswordHash())) return null;
        return user;
    }

    public User authenticateAnyUser(String email, String rawPassword) {
        User user = getUserByEmail(email);
        if (user == null) return null;
        if (!SecurityUtils.verifyPassword(rawPassword, user.getPasswordHash())) return null;
        return user;
    }

    public User getUserByEmail(String email) {
        if (email == null) return null;
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT * FROM users WHERE LOWER(email) = ?",
                new String[]{email.trim().toLowerCase(Locale.US)})) {
            if (c.moveToFirst()) return cursorToUser(c);
        }
        return null;
    }

    public User getUserById(long id) {
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT * FROM users WHERE id = ?", new String[]{String.valueOf(id)})) {
            if (c.moveToFirst()) return cursorToUser(c);
        }
        return null;
    }

    public boolean updatePasswordByEmail(String email, String newRawPassword) {
        ContentValues cv = new ContentValues();
        cv.put("password_hash", SecurityUtils.hashPassword(newRawPassword));
        int rows = getWritableDatabase().update("users", cv, "LOWER(email) = ?",
                new String[]{email.trim().toLowerCase(Locale.US)});
        return rows > 0;
    }

    public boolean updateUserProfile(long userId, String fullName, String phone, String city) {
        ContentValues cv = new ContentValues();
        cv.put("full_name", fullName.trim());
        cv.put("phone", phone.trim());
        cv.put("city", city.trim());
        return getWritableDatabase().update("users", cv, "id = ?",
                new String[]{String.valueOf(userId)}) > 0;
    }

    public boolean updateUserAvatar(long userId, String avatarUri) {
        ContentValues cv = new ContentValues();
        cv.put("avatar_uri", avatarUri == null ? "" : avatarUri.trim());
        return getWritableDatabase().update("users", cv, "id = ?",
                new String[]{String.valueOf(userId)}) > 0;
    }

    public List<User> getAllUsers(String query) {
        return getUsersByRoleFilter(query, "ALL");
    }

    public List<User> getUsersByRoleFilter(String query, String roleFilter) {
        List<User> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT * FROM users WHERE (full_name LIKE ? OR email LIKE ? OR city LIKE ?)");
        List<String> args = new ArrayList<>();
        String like = "%" + (query == null ? "" : query.trim()) + "%";
        args.add(like);
        args.add(like);
        args.add(like);
        if (roleFilter != null && !roleFilter.equalsIgnoreCase("ALL")) {
            sql.append(" AND UPPER(role) = ?");
            args.add(roleFilter.toUpperCase(Locale.US));
        }
        sql.append(" ORDER BY id DESC");
        try (Cursor c = getReadableDatabase().rawQuery(sql.toString(), args.toArray(new String[0]))) {
            while (c.moveToNext()) list.add(cursorToUser(c));
        }
        return list;
    }

    public boolean setUserActive(long userId, boolean active) {
        ContentValues cv = new ContentValues();
        cv.put("is_active", active ? 1 : 0);
        return getWritableDatabase().update("users", cv, "id = ? AND role != 'ADMIN'",
                new String[]{String.valueOf(userId)}) > 0;
    }

    private User cursorToUser(Cursor c) {
        int avatarIdx = c.getColumnIndex("avatar_uri");
        String avatarUri = avatarIdx >= 0 ? c.getString(avatarIdx) : "";
        return new User(
                c.getLong(c.getColumnIndexOrThrow("id")),
                c.getString(c.getColumnIndexOrThrow("full_name")),
                c.getString(c.getColumnIndexOrThrow("email")),
                c.getString(c.getColumnIndexOrThrow("phone")),
                c.getString(c.getColumnIndexOrThrow("city")),
                c.getString(c.getColumnIndexOrThrow("password_hash")),
                c.getString(c.getColumnIndexOrThrow("role")),
                c.getInt(c.getColumnIndexOrThrow("is_active")) == 1,
                avatarUri,
                c.getString(c.getColumnIndexOrThrow("created_at"))
        );
    }

    // ===================== VEHICLES CRUD & QUERIES =====================

    private static final String BASE_VEHICLE_SELECT =
            "SELECT v.*, u.full_name AS seller_name, u.phone AS seller_phone, u.avatar_uri AS seller_avatar " +
            "FROM vehicles v INNER JOIN users u ON v.seller_id = u.id ";

    public List<Vehicle> getApprovedActiveVehicles(String sortBy) {
        String order = resolveOrderClause(sortBy);
        List<Vehicle> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery(
                BASE_VEHICLE_SELECT + "WHERE v.approval_status='APPROVED' AND v.listing_status='ACTIVE' " + order,
                null)) {
            while (c.moveToNext()) list.add(cursorToVehicle(c));
        }
        return list;
    }

    public List<Vehicle> getFeaturedVehicles() {
        return getFeaturedVehicles("All", "All");
    }

    public List<Vehicle> getFeaturedVehicles(String brand, String category) {
        StringBuilder where = new StringBuilder(
                "WHERE v.approval_status='APPROVED' AND v.listing_status='ACTIVE' AND v.featured=1");
        List<String> args = new ArrayList<>();
        if (brand != null && !brand.equalsIgnoreCase("All")) {
            where.append(" AND LOWER(v.brand) = ?");
            args.add(brand.toLowerCase(Locale.US));
        }
        if (category != null && !category.equalsIgnoreCase("All")) {
            where.append(" AND LOWER(v.category) = ?");
            args.add(category.toLowerCase(Locale.US));
        }
        List<Vehicle> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery(
                BASE_VEHICLE_SELECT + where + " ORDER BY v.id DESC",
                args.isEmpty() ? null : args.toArray(new String[0]))) {
            while (c.moveToNext()) list.add(cursorToVehicle(c));
        }
        return list;
    }

    public List<Vehicle> getRecommendedVehicles(String brand, String category) {
        StringBuilder where = new StringBuilder(
                "WHERE v.approval_status='APPROVED' AND v.listing_status='ACTIVE'");
        List<String> args = new ArrayList<>();
        if (brand != null && !brand.equalsIgnoreCase("All")) {
            where.append(" AND LOWER(v.brand) = ?");
            args.add(brand.toLowerCase(Locale.US));
        }
        if (category != null && !category.equalsIgnoreCase("All")) {
            where.append(" AND LOWER(v.category) = ?");
            args.add(category.toLowerCase(Locale.US));
        }
        List<Vehicle> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery(
                BASE_VEHICLE_SELECT + where + " ORDER BY v.rating DESC, v.views_count DESC, v.id DESC LIMIT 6",
                args.isEmpty() ? null : args.toArray(new String[0]))) {
            while (c.moveToNext()) list.add(cursorToVehicle(c));
        }
        return list;
    }

    public List<Vehicle> searchVehicles(String query, String brand, String fuel, String transmission,
                                        String category, int minYear, long maxPrice, String sortBy) {
        return searchVehicles(query, brand, fuel, transmission, category, minYear, maxPrice, 0, "All", sortBy);
    }

    public List<Vehicle> searchVehicles(String query, String brand, String fuel, String transmission,
                                        String category, int minYear, long maxPrice, int maxMileage,
                                        String city, String sortBy) {
        StringBuilder where = new StringBuilder("WHERE v.approval_status='APPROVED' AND v.listing_status='ACTIVE'");
        List<String> args = new ArrayList<>();

        if (query != null && !query.trim().isEmpty()) {
            where.append(" AND (LOWER(v.title) LIKE ? OR LOWER(v.brand) LIKE ? OR LOWER(v.model) LIKE ? OR LOWER(v.city) LIKE ?)");
            String like = "%" + query.trim().toLowerCase(Locale.US) + "%";
            args.add(like);
            args.add(like);
            args.add(like);
            args.add(like);
        }
        if (brand != null && !brand.equalsIgnoreCase("All")) {
            where.append(" AND LOWER(v.brand) = ?");
            args.add(brand.toLowerCase(Locale.US));
        }
        if (fuel != null && !fuel.equalsIgnoreCase("All")) {
            where.append(" AND LOWER(v.fuel_type) = ?");
            args.add(fuel.toLowerCase(Locale.US));
        }
        if (transmission != null && !transmission.equalsIgnoreCase("All")) {
            where.append(" AND LOWER(v.transmission) = ?");
            args.add(transmission.toLowerCase(Locale.US));
        }
        if (category != null && !category.equalsIgnoreCase("All")) {
            where.append(" AND LOWER(v.category) = ?");
            args.add(category.toLowerCase(Locale.US));
        }
        if (city != null && !city.equalsIgnoreCase("All")) {
            where.append(" AND LOWER(v.city) = ?");
            args.add(city.toLowerCase(Locale.US));
        }
        if (minYear > 0) {
            where.append(" AND v.year >= ?");
            args.add(String.valueOf(minYear));
        }
        if (maxPrice > 0) {
            where.append(" AND v.price_pkr <= ?");
            args.add(String.valueOf(maxPrice));
        }
        if (maxMileage > 0) {
            where.append(" AND v.mileage_km <= ?");
            args.add(String.valueOf(maxMileage));
        }

        String sql = BASE_VEHICLE_SELECT + where + " " + resolveOrderClause(sortBy);
        List<Vehicle> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery(sql, args.toArray(new String[0]))) {
            while (c.moveToNext()) list.add(cursorToVehicle(c));
        }
        return list;
    }

    public List<Vehicle> getVehiclesBySeller(long sellerId, String filterTab) {
        String extra = "";
        if ("Active".equalsIgnoreCase(filterTab)) {
            extra = " AND v.approval_status='APPROVED' AND v.listing_status='ACTIVE'";
        } else if ("Pending".equalsIgnoreCase(filterTab)) {
            extra = " AND v.approval_status='PENDING'";
        } else if ("Sold".equalsIgnoreCase(filterTab)) {
            extra = " AND v.listing_status='SOLD'";
        } else if ("Inactive".equalsIgnoreCase(filterTab)) {
            extra = " AND v.listing_status='INACTIVE'";
        }
        List<Vehicle> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery(
                BASE_VEHICLE_SELECT + "WHERE v.seller_id=? " + extra + " ORDER BY v.id DESC",
                new String[]{String.valueOf(sellerId)})) {
            while (c.moveToNext()) list.add(cursorToVehicle(c));
        }
        return list;
    }

    public List<Vehicle> getVehiclesBySellerSearch(long sellerId, String filterTab, String query) {
        String extra = "";
        if ("Active".equalsIgnoreCase(filterTab)) {
            extra = " AND v.approval_status='APPROVED' AND v.listing_status='ACTIVE'";
        } else if ("Pending".equalsIgnoreCase(filterTab)) {
            extra = " AND v.approval_status='PENDING'";
        } else if ("Sold".equalsIgnoreCase(filterTab)) {
            extra = " AND v.listing_status='SOLD'";
        } else if ("Inactive".equalsIgnoreCase(filterTab)) {
            extra = " AND v.listing_status='INACTIVE'";
        }
        List<String> args = new ArrayList<>();
        args.add(String.valueOf(sellerId));
        if (query != null && !query.trim().isEmpty()) {
            extra += " AND (LOWER(v.title) LIKE ? OR LOWER(v.brand) LIKE ? OR LOWER(v.model) LIKE ?)";
            String like = "%" + query.trim().toLowerCase(Locale.US) + "%";
            args.add(like);
            args.add(like);
            args.add(like);
        }
        List<Vehicle> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery(
                BASE_VEHICLE_SELECT + "WHERE v.seller_id=? " + extra + " ORDER BY v.id DESC",
                args.toArray(new String[0]))) {
            while (c.moveToNext()) list.add(cursorToVehicle(c));
        }
        return list;
    }

    public List<Vehicle> getVehiclesForAdmin(String approvalFilter) {
        List<Vehicle> list = new ArrayList<>();
        String where = (approvalFilter == null || approvalFilter.equalsIgnoreCase("ALL"))
                ? "" : "WHERE v.approval_status = ?";
        String[] args = where.isEmpty() ? null : new String[]{approvalFilter};
        try (Cursor c = getReadableDatabase().rawQuery(
                BASE_VEHICLE_SELECT + where + " ORDER BY v.id DESC", args)) {
            while (c.moveToNext()) list.add(cursorToVehicle(c));
        }
        return list;
    }

    public Vehicle getVehicleById(long vehicleId) {
        try (Cursor c = getReadableDatabase().rawQuery(
                BASE_VEHICLE_SELECT + "WHERE v.id = ?", new String[]{String.valueOf(vehicleId)})) {
            if (c.moveToFirst()) return cursorToVehicle(c);
        }
        return null;
    }

    public void incrementVehicleViews(long vehicleId) {
        getWritableDatabase().execSQL("UPDATE vehicles SET views_count = views_count + 1 WHERE id = ?",
                new Object[]{vehicleId});
    }

    public long insertVehicle(Vehicle v) {
        ContentValues cv = vehicleToValues(v);
        cv.put("created_at", now());
        long id = getWritableDatabase().insert("vehicles", null, cv);
        if (id > 0) {
            ContentValues img = new ContentValues();
            img.put("vehicle_id", id);
            img.put("image_res_name", v.getImageResName());
            img.put("image_uri", v.getImageUri());
            img.put("is_primary", 1);
            getWritableDatabase().insert("vehicle_images", null, img);
        }
        return id;
    }

    public boolean updateVehicle(Vehicle v) {
        ContentValues cv = vehicleToValues(v);
        return getWritableDatabase().update("vehicles", cv, "id = ?",
                new String[]{String.valueOf(v.getId())}) > 0;
    }

    public boolean updateVehicleByOwner(Vehicle v, long requestingUserId, boolean isAdmin) {
        ContentValues cv = vehicleToValues(v);
        if (isAdmin) {
            return getWritableDatabase().update("vehicles", cv, "id = ?",
                    new String[]{String.valueOf(v.getId())}) > 0;
        }
        return getWritableDatabase().update("vehicles", cv, "id = ? AND seller_id = ?",
                new String[]{String.valueOf(v.getId()), String.valueOf(requestingUserId)}) > 0;
    }

    public boolean markVehicleSold(long vehicleId) {
        ContentValues cv = new ContentValues();
        cv.put("listing_status", Vehicle.STATUS_SOLD);
        return getWritableDatabase().update("vehicles", cv, "id = ?",
                new String[]{String.valueOf(vehicleId)}) > 0;
    }

    public boolean setVehicleListingStatus(long vehicleId, long sellerId, boolean isAdmin, String status) {
        ContentValues cv = new ContentValues();
        cv.put("listing_status", status);
        if (isAdmin) {
            return getWritableDatabase().update("vehicles", cv, "id = ?",
                    new String[]{String.valueOf(vehicleId)}) > 0;
        }
        return getWritableDatabase().update("vehicles", cv, "id = ? AND seller_id = ?",
                new String[]{String.valueOf(vehicleId), String.valueOf(sellerId)}) > 0;
    }

    public boolean updateVehicleApproval(long vehicleId, String approvalStatus) {
        ContentValues cv = new ContentValues();
        cv.put("approval_status", approvalStatus);
        return getWritableDatabase().update("vehicles", cv, "id = ?",
                new String[]{String.valueOf(vehicleId)}) > 0;
    }

    public boolean deleteVehicle(long vehicleId) {
        return getWritableDatabase().delete("vehicles", "id = ?",
                new String[]{String.valueOf(vehicleId)}) > 0;
    }

    public boolean deleteVehicleByOwner(long vehicleId, long requestingUserId, boolean isAdmin) {
        if (isAdmin) return deleteVehicle(vehicleId);
        return getWritableDatabase().delete("vehicles", "id = ? AND seller_id = ?",
                new String[]{String.valueOf(vehicleId), String.valueOf(requestingUserId)}) > 0;
    }

    public void replaceVehicleImages(long vehicleId, List<String> imageUris, String fallbackResName) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete("vehicle_images", "vehicle_id = ?", new String[]{String.valueOf(vehicleId)});
        if (imageUris != null && !imageUris.isEmpty()) {
            for (int i = 0; i < imageUris.size(); i++) {
                String uri = imageUris.get(i);
                if (uri == null || uri.trim().isEmpty()) continue;
                ContentValues img = new ContentValues();
                img.put("vehicle_id", vehicleId);
                img.put("image_res_name", fallbackResName == null ? "" : fallbackResName);
                img.put("image_uri", uri.trim());
                img.put("is_primary", i == 0 ? 1 : 0);
                db.insert("vehicle_images", null, img);
            }
        } else if (fallbackResName != null && !fallbackResName.isEmpty()) {
            ContentValues img = new ContentValues();
            img.put("vehicle_id", vehicleId);
            img.put("image_res_name", fallbackResName);
            img.put("image_uri", "");
            img.put("is_primary", 1);
            db.insert("vehicle_images", null, img);
        }
    }

    public List<String> getVehicleImageSources(long vehicleId, String primaryRes, String primaryUri) {
        List<String> sources = new ArrayList<>();
        if (primaryUri != null && !primaryUri.isEmpty()) {
            sources.add("URI:" + primaryUri);
        } else if (primaryRes != null && !primaryRes.isEmpty()) {
            sources.add("RES:" + primaryRes);
        }
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT image_res_name, image_uri FROM vehicle_images WHERE vehicle_id = ? ORDER BY is_primary DESC, id ASC",
                new String[]{String.valueOf(vehicleId)})) {
            while (c.moveToNext()) {
                String u = c.getString(1);
                String r = c.getString(0);
                String item = (u != null && !u.isEmpty()) ? "URI:" + u : "RES:" + r;
                if (!sources.contains(item)) sources.add(item);
            }
        }
        if (sources.isEmpty()) sources.add("RES:toyota_corolla");
        return sources;
    }

    private ContentValues vehicleToValues(Vehicle v) {
        ContentValues cv = new ContentValues();
        cv.put("seller_id", v.getSellerId());
        cv.put("brand", v.getBrand());
        cv.put("model", v.getModel());
        cv.put("title", v.getTitle());
        cv.put("year", v.getYear());
        cv.put("price_pkr", v.getPricePkr());
        cv.put("mileage_km", v.getMileageKm());
        cv.put("fuel_type", v.getFuelType());
        cv.put("transmission", v.getTransmission());
        cv.put("engine_cc", v.getEngineCc());
        cv.put("category", v.getCategory());
        cv.put("condition_label", v.getConditionLabel());
        cv.put("city", v.getCity());
        cv.put("location_detail", v.getLocationDetail());
        cv.put("latitude", v.getLatitude());
        cv.put("longitude", v.getLongitude());
        cv.put("description", v.getDescription());
        cv.put("image_res_name", v.getImageResName());
        cv.put("image_uri", v.getImageUri() == null ? "" : v.getImageUri());
        cv.put("rating", v.getRating() > 0 ? v.getRating() : 4.8);
        cv.put("approval_status", v.getApprovalStatus() == null ? Vehicle.APPROVAL_PENDING : v.getApprovalStatus());
        cv.put("listing_status", v.getListingStatus() == null ? Vehicle.STATUS_ACTIVE : v.getListingStatus());
        cv.put("featured", v.isFeatured() ? 1 : 0);
        return cv;
    }

    private String resolveOrderClause(String sortBy) {
        if ("PRICE_ASC".equals(sortBy)) return "ORDER BY v.price_pkr ASC";
        if ("PRICE_DESC".equals(sortBy)) return "ORDER BY v.price_pkr DESC";
        if ("YEAR_DESC".equals(sortBy)) return "ORDER BY v.year DESC";
        return "ORDER BY v.id DESC";
    }

    private Vehicle cursorToVehicle(Cursor c) {
        Vehicle v = new Vehicle();
        v.setId(c.getLong(c.getColumnIndexOrThrow("id")));
        v.setSellerId(c.getLong(c.getColumnIndexOrThrow("seller_id")));
        v.setSellerName(c.getString(c.getColumnIndexOrThrow("seller_name")));
        v.setSellerPhone(c.getString(c.getColumnIndexOrThrow("seller_phone")));
        int sellerAvatarIdx = c.getColumnIndex("seller_avatar");
        v.setSellerAvatar(sellerAvatarIdx >= 0 ? c.getString(sellerAvatarIdx) : "");
        v.setBrand(c.getString(c.getColumnIndexOrThrow("brand")));
        v.setModel(c.getString(c.getColumnIndexOrThrow("model")));
        v.setTitle(c.getString(c.getColumnIndexOrThrow("title")));
        v.setYear(c.getInt(c.getColumnIndexOrThrow("year")));
        v.setPricePkr(c.getLong(c.getColumnIndexOrThrow("price_pkr")));
        v.setMileageKm(c.getInt(c.getColumnIndexOrThrow("mileage_km")));
        v.setFuelType(c.getString(c.getColumnIndexOrThrow("fuel_type")));
        v.setTransmission(c.getString(c.getColumnIndexOrThrow("transmission")));
        v.setEngineCc(c.getString(c.getColumnIndexOrThrow("engine_cc")));
        v.setCategory(c.getString(c.getColumnIndexOrThrow("category")));
        int condIdx = c.getColumnIndex("condition_label");
        v.setConditionLabel(condIdx >= 0 ? c.getString(condIdx) : "Used");
        v.setCity(c.getString(c.getColumnIndexOrThrow("city")));
        int locIdx = c.getColumnIndex("location_detail");
        v.setLocationDetail(locIdx >= 0 ? c.getString(locIdx) : v.getCity());
        v.setLatitude(c.getDouble(c.getColumnIndexOrThrow("latitude")));
        v.setLongitude(c.getDouble(c.getColumnIndexOrThrow("longitude")));
        v.setDescription(c.getString(c.getColumnIndexOrThrow("description")));
        v.setImageResName(c.getString(c.getColumnIndexOrThrow("image_res_name")));
        v.setImageUri(c.getString(c.getColumnIndexOrThrow("image_uri")));
        v.setRating(c.getDouble(c.getColumnIndexOrThrow("rating")));
        v.setViewsCount(c.getInt(c.getColumnIndexOrThrow("views_count")));
        v.setApprovalStatus(c.getString(c.getColumnIndexOrThrow("approval_status")));
        v.setListingStatus(c.getString(c.getColumnIndexOrThrow("listing_status")));
        v.setFeatured(c.getInt(c.getColumnIndexOrThrow("featured")) == 1);
        v.setCreatedAt(c.getString(c.getColumnIndexOrThrow("created_at")));
        return v;
    }

    // ===================== FAVORITES =====================

    public boolean isFavorite(long userId, long vehicleId) {
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT 1 FROM favorites WHERE user_id = ? AND vehicle_id = ?",
                new String[]{String.valueOf(userId), String.valueOf(vehicleId)})) {
            return c.moveToFirst();
        }
    }

    public boolean toggleFavorite(long userId, long vehicleId) {
        if (isFavorite(userId, vehicleId)) {
            getWritableDatabase().delete("favorites", "user_id = ? AND vehicle_id = ?",
                    new String[]{String.valueOf(userId), String.valueOf(vehicleId)});
            return false;
        } else {
            ContentValues cv = new ContentValues();
            cv.put("user_id", userId);
            cv.put("vehicle_id", vehicleId);
            cv.put("created_at", now());
            getWritableDatabase().insert("favorites", null, cv);
            return true;
        }
    }

    public List<Vehicle> getFavoriteVehicles(long userId) {
        List<Vehicle> list = new ArrayList<>();
        String sql = BASE_VEHICLE_SELECT +
                "INNER JOIN favorites f ON f.vehicle_id = v.id WHERE f.user_id = ? ORDER BY f.id DESC";
        try (Cursor c = getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(userId)})) {
            while (c.moveToNext()) list.add(cursorToVehicle(c));
        }
        return list;
    }

    // ===================== INQUIRIES & BOOKINGS =====================

    public long createInquiry(long vehicleId, long buyerId, long sellerId, String message) {
        if (buyerId <= 0 || vehicleId <= 0 || sellerId <= 0) return -1L;
        ContentValues cv = new ContentValues();
        cv.put("vehicle_id", vehicleId);
        cv.put("buyer_id", buyerId);
        cv.put("seller_id", sellerId);
        cv.put("message", message.trim());
        cv.put("seller_reply", "");
        cv.put("status", "Sent");
        cv.put("created_at", now());
        return getWritableDatabase().insert("inquiries", null, cv);
    }

    public long createPurchaseRequest(long vehicleId, long buyerId, long sellerId,
                                      long askingPricePkr, String offerNote) {
        if (buyerId <= 0 || vehicleId <= 0 || sellerId <= 0) return -1L;
        String note = offerNote == null ? "" : offerNote.trim();
        String msg = "BUY NOW REQUEST (Asking: PKR " + askingPricePkr + ")" +
                (note.isEmpty() ? " — Buyer confirmed purchase interest and requests inspection/transfer steps." : " — Note: " + note);
        ContentValues cv = new ContentValues();
        cv.put("vehicle_id", vehicleId);
        cv.put("buyer_id", buyerId);
        cv.put("seller_id", sellerId);
        cv.put("message", msg);
        cv.put("seller_reply", "");
        cv.put("status", "Purchase Request");
        cv.put("created_at", now());
        return getWritableDatabase().insert("inquiries", null, cv);
    }

    public boolean replyToInquiry(long inquiryId, String reply, String status) {
        ContentValues cv = new ContentValues();
        cv.put("seller_reply", reply);
        cv.put("status", status);
        return getWritableDatabase().update("inquiries", cv, "id = ?",
                new String[]{String.valueOf(inquiryId)}) > 0;
    }

    public List<Inquiry> getInquiriesForBuyer(long buyerId) {
        return queryInquiries("WHERE i.buyer_id = ?", String.valueOf(buyerId));
    }

    public List<Inquiry> getInquiriesForSeller(long sellerId) {
        return queryInquiries("WHERE i.seller_id = ?", String.valueOf(sellerId));
    }

    public List<Inquiry> getAllInquiries() {
        return queryInquiries("WHERE 1=1", null);
    }

    private List<Inquiry> queryInquiries(String where, String arg) {
        List<Inquiry> list = new ArrayList<>();
        String sql = "SELECT i.*, v.title AS v_title, v.image_res_name AS v_res, v.image_uri AS v_uri, " +
                "b.full_name AS b_name, b.phone AS b_phone, s.full_name AS s_name " +
                "FROM inquiries i " +
                "INNER JOIN vehicles v ON i.vehicle_id = v.id " +
                "INNER JOIN users b ON i.buyer_id = b.id " +
                "INNER JOIN users s ON i.seller_id = s.id " +
                where + " ORDER BY i.id DESC";
        String[] args = arg == null ? null : new String[]{arg};
        try (Cursor c = getReadableDatabase().rawQuery(sql, args)) {
            while (c.moveToNext()) {
                Inquiry inq = new Inquiry();
                inq.setId(c.getLong(c.getColumnIndexOrThrow("id")));
                inq.setVehicleId(c.getLong(c.getColumnIndexOrThrow("vehicle_id")));
                inq.setVehicleTitle(c.getString(c.getColumnIndexOrThrow("v_title")));
                inq.setVehicleImageRes(c.getString(c.getColumnIndexOrThrow("v_res")));
                inq.setVehicleImageUri(c.getString(c.getColumnIndexOrThrow("v_uri")));
                inq.setBuyerId(c.getLong(c.getColumnIndexOrThrow("buyer_id")));
                inq.setBuyerName(c.getString(c.getColumnIndexOrThrow("b_name")));
                inq.setBuyerPhone(c.getString(c.getColumnIndexOrThrow("b_phone")));
                inq.setSellerId(c.getLong(c.getColumnIndexOrThrow("seller_id")));
                inq.setSellerName(c.getString(c.getColumnIndexOrThrow("s_name")));
                inq.setMessage(c.getString(c.getColumnIndexOrThrow("message")));
                inq.setSellerReply(c.getString(c.getColumnIndexOrThrow("seller_reply")));
                inq.setStatus(c.getString(c.getColumnIndexOrThrow("status")));
                inq.setCreatedAt(c.getString(c.getColumnIndexOrThrow("created_at")));
                list.add(inq);
            }
        }
        return list;
    }

    public long createBooking(long vehicleId, long buyerId, long sellerId,
                              String date, String time, String notes) {
        if (buyerId <= 0 || vehicleId <= 0 || sellerId <= 0) return -1L;
        ContentValues cv = new ContentValues();
        cv.put("vehicle_id", vehicleId);
        cv.put("buyer_id", buyerId);
        cv.put("seller_id", sellerId);
        cv.put("booking_date", date);
        cv.put("booking_time", time);
        cv.put("notes", notes);
        cv.put("status", "Pending");
        cv.put("created_at", now());
        return getWritableDatabase().insert("bookings", null, cv);
    }

    public boolean updateBookingStatus(long bookingId, String status) {
        ContentValues cv = new ContentValues();
        cv.put("status", status);
        return getWritableDatabase().update("bookings", cv, "id = ?",
                new String[]{String.valueOf(bookingId)}) > 0;
    }

    public boolean cancelBookingByBuyer(long bookingId, long buyerId) {
        ContentValues cv = new ContentValues();
        cv.put("status", "Cancelled");
        return getWritableDatabase().update("bookings", cv, "id = ? AND buyer_id = ?",
                new String[]{String.valueOf(bookingId), String.valueOf(buyerId)}) > 0;
    }

    public List<TestDriveBooking> getBookingsForBuyer(long buyerId) {
        return queryBookings("WHERE bk.buyer_id = ?", String.valueOf(buyerId));
    }

    public List<TestDriveBooking> getBookingsForSeller(long sellerId) {
        return queryBookings("WHERE bk.seller_id = ?", String.valueOf(sellerId));
    }

    public List<TestDriveBooking> getAllBookings() {
        return queryBookings("WHERE 1=1", null);
    }

    private List<TestDriveBooking> queryBookings(String where, String arg) {
        List<TestDriveBooking> list = new ArrayList<>();
        String sql = "SELECT bk.*, v.title AS v_title, v.image_res_name AS v_res, v.image_uri AS v_uri, " +
                "b.full_name AS b_name, b.phone AS b_phone, s.full_name AS s_name " +
                "FROM bookings bk " +
                "INNER JOIN vehicles v ON bk.vehicle_id = v.id " +
                "INNER JOIN users b ON bk.buyer_id = b.id " +
                "INNER JOIN users s ON bk.seller_id = s.id " +
                where + " ORDER BY bk.id DESC";
        String[] args = arg == null ? null : new String[]{arg};
        try (Cursor c = getReadableDatabase().rawQuery(sql, args)) {
            while (c.moveToNext()) {
                TestDriveBooking bk = new TestDriveBooking();
                bk.setId(c.getLong(c.getColumnIndexOrThrow("id")));
                bk.setVehicleId(c.getLong(c.getColumnIndexOrThrow("vehicle_id")));
                bk.setVehicleTitle(c.getString(c.getColumnIndexOrThrow("v_title")));
                bk.setVehicleImageRes(c.getString(c.getColumnIndexOrThrow("v_res")));
                bk.setVehicleImageUri(c.getString(c.getColumnIndexOrThrow("v_uri")));
                bk.setBuyerId(c.getLong(c.getColumnIndexOrThrow("buyer_id")));
                bk.setBuyerName(c.getString(c.getColumnIndexOrThrow("b_name")));
                bk.setBuyerPhone(c.getString(c.getColumnIndexOrThrow("b_phone")));
                bk.setSellerId(c.getLong(c.getColumnIndexOrThrow("seller_id")));
                bk.setSellerName(c.getString(c.getColumnIndexOrThrow("s_name")));
                bk.setBookingDate(c.getString(c.getColumnIndexOrThrow("booking_date")));
                bk.setBookingTime(c.getString(c.getColumnIndexOrThrow("booking_time")));
                bk.setNotes(c.getString(c.getColumnIndexOrThrow("notes")));
                bk.setStatus(c.getString(c.getColumnIndexOrThrow("status")));
                bk.setCreatedAt(c.getString(c.getColumnIndexOrThrow("created_at")));
                list.add(bk);
            }
        }
        return list;
    }

    // ===================== SELLER APPLICATIONS =====================

    public long submitSellerApplication(SellerApplication app) {
        if (app == null || app.getUserId() <= 0) return -1L;
        ContentValues cv = new ContentValues();
        cv.put("user_id", app.getUserId());
        cv.put("full_name", app.getFullName().trim());
        cv.put("email", app.getEmail().trim());
        cv.put("phone", app.getPhone().trim());
        cv.put("city", app.getCity().trim());
        cv.put("address", app.getAddress().trim());
        cv.put("seller_type", app.getSellerType());
        cv.put("business_name", app.getBusinessName() == null ? "" : app.getBusinessName().trim());
        cv.put("contact_details", app.getContactDetails() == null ? "" : app.getContactDetails().trim());
        cv.put("verification_info", app.getVerificationInfo() == null ? "" : app.getVerificationInfo().trim());
        cv.put("application_status", SellerApplication.STATUS_PENDING);
        cv.put("admin_response", "");
        cv.put("created_at", now());
        return getWritableDatabase().insert("seller_applications", null, cv);
    }

    public SellerApplication getLatestSellerApplicationForUser(long userId) {
        if (userId <= 0) return null;
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT * FROM seller_applications WHERE user_id = ? ORDER BY id DESC LIMIT 1",
                new String[]{String.valueOf(userId)})) {
            if (c.moveToFirst()) return cursorToSellerApplication(c);
        }
        return null;
    }

    public List<SellerApplication> getSellerApplications(String statusFilter) {
        List<SellerApplication> list = new ArrayList<>();
        String where = (statusFilter == null || statusFilter.equalsIgnoreCase("ALL"))
                ? "" : "WHERE LOWER(application_status) = ?";
        String[] args = where.isEmpty() ? null : new String[]{statusFilter.toLowerCase(Locale.US)};
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT * FROM seller_applications " + where + " ORDER BY id DESC", args)) {
            while (c.moveToNext()) list.add(cursorToSellerApplication(c));
        }
        return list;
    }

    public boolean reviewSellerApplication(long appId, long applicantUserId, boolean approve, String adminResponse) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            ContentValues appCv = new ContentValues();
            appCv.put("application_status", approve ? SellerApplication.STATUS_APPROVED : SellerApplication.STATUS_REJECTED);
            appCv.put("admin_response", adminResponse == null ? "" : adminResponse.trim());
            int rows = db.update("seller_applications", appCv, "id = ?", new String[]{String.valueOf(appId)});
            if (rows > 0 && approve) {
                ContentValues userCv = new ContentValues();
                userCv.put("role", User.ROLE_SELLER);
                db.update("users", userCv, "id = ? AND role != 'ADMIN'", new String[]{String.valueOf(applicantUserId)});
            }
            db.setTransactionSuccessful();
            return rows > 0;
        } finally {
            db.endTransaction();
        }
    }

    private SellerApplication cursorToSellerApplication(Cursor c) {
        SellerApplication app = new SellerApplication();
        app.setId(c.getLong(c.getColumnIndexOrThrow("id")));
        app.setUserId(c.getLong(c.getColumnIndexOrThrow("user_id")));
        app.setFullName(c.getString(c.getColumnIndexOrThrow("full_name")));
        app.setEmail(c.getString(c.getColumnIndexOrThrow("email")));
        app.setPhone(c.getString(c.getColumnIndexOrThrow("phone")));
        app.setCity(c.getString(c.getColumnIndexOrThrow("city")));
        app.setAddress(c.getString(c.getColumnIndexOrThrow("address")));
        app.setSellerType(c.getString(c.getColumnIndexOrThrow("seller_type")));
        app.setBusinessName(c.getString(c.getColumnIndexOrThrow("business_name")));
        app.setContactDetails(c.getString(c.getColumnIndexOrThrow("contact_details")));
        app.setVerificationInfo(c.getString(c.getColumnIndexOrThrow("verification_info")));
        app.setApplicationStatus(c.getString(c.getColumnIndexOrThrow("application_status")));
        app.setAdminResponse(c.getString(c.getColumnIndexOrThrow("admin_response")));
        app.setCreatedAt(c.getString(c.getColumnIndexOrThrow("created_at")));
        return app;
    }

    // ===================== REPORTS & STATS =====================

    public long createReport(long vehicleId, long reporterId, String reason, String details) {
        if (reporterId <= 0 || vehicleId <= 0) return -1L;
        ContentValues cv = new ContentValues();
        cv.put("vehicle_id", vehicleId);
        cv.put("reporter_id", reporterId);
        cv.put("reason", reason);
        cv.put("details", details);
        cv.put("status", "Open");
        cv.put("created_at", now());
        return getWritableDatabase().insert("reports", null, cv);
    }

    public List<VehicleReport> getAllReports() {
        List<VehicleReport> list = new ArrayList<>();
        String sql = "SELECT r.*, v.title AS v_title, u.full_name AS r_name " +
                "FROM reports r " +
                "INNER JOIN vehicles v ON r.vehicle_id = v.id " +
                "INNER JOIN users u ON r.reporter_id = u.id " +
                "ORDER BY r.id DESC";
        try (Cursor c = getReadableDatabase().rawQuery(sql, null)) {
            while (c.moveToNext()) {
                VehicleReport rep = new VehicleReport();
                rep.setId(c.getLong(c.getColumnIndexOrThrow("id")));
                rep.setVehicleId(c.getLong(c.getColumnIndexOrThrow("vehicle_id")));
                rep.setVehicleTitle(c.getString(c.getColumnIndexOrThrow("v_title")));
                rep.setReporterId(c.getLong(c.getColumnIndexOrThrow("reporter_id")));
                rep.setReporterName(c.getString(c.getColumnIndexOrThrow("r_name")));
                rep.setReason(c.getString(c.getColumnIndexOrThrow("reason")));
                rep.setDetails(c.getString(c.getColumnIndexOrThrow("details")));
                rep.setStatus(c.getString(c.getColumnIndexOrThrow("status")));
                rep.setCreatedAt(c.getString(c.getColumnIndexOrThrow("created_at")));
                list.add(rep);
            }
        }
        return list;
    }

    public boolean updateReportStatus(long reportId, String status) {
        ContentValues cv = new ContentValues();
        cv.put("status", status);
        return getWritableDatabase().update("reports", cv, "id = ?",
                new String[]{String.valueOf(reportId)}) > 0;
    }

    public int countScalar(String sql, String... args) {
        try (Cursor c = getReadableDatabase().rawQuery(sql, args)) {
            if (c.moveToFirst()) return c.getInt(0);
        }
        return 0;
    }
}
