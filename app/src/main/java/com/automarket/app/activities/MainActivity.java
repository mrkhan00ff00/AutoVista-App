package com.automarket.app.activities;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.NavOptions;
import androidx.navigation.fragment.NavHostFragment;

import com.automarket.app.R;
import com.automarket.app.api.FrankfurterApiService;
import com.automarket.app.database.AutoMarketDbHelper;
import com.automarket.app.fragments.ActivityFragment;
import com.automarket.app.fragments.AdminApplicationsFragment;
import com.automarket.app.fragments.AdminBookingsFragment;
import com.automarket.app.fragments.AdminDashboardFragment;
import com.automarket.app.fragments.AdminListingsFragment;
import com.automarket.app.fragments.AdminReportsFragment;
import com.automarket.app.fragments.AdminUsersFragment;
import com.automarket.app.fragments.FavoritesFragment;
import com.automarket.app.fragments.HomeFragment;
import com.automarket.app.fragments.SearchFragment;
import com.automarket.app.fragments.SellerDashboardFragment;
import com.automarket.app.fragments.SellerListingsFragment;
import com.automarket.app.fragments.SellerRequestsFragment;
import com.automarket.app.models.CurrencyRates;
import com.automarket.app.models.User;
import com.automarket.app.utils.AuthGate;
import com.automarket.app.utils.FormatUtils;
import com.automarket.app.utils.SessionManager;
import com.google.android.material.appbar.MaterialToolbar;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final long ADMIN_GESTURE_WINDOW_MS = 5000L;
    private static final int ADMIN_GESTURE_TAPS = 6;

    private DrawerLayout drawerLayout;
    private MaterialToolbar toolbar;
    private TextView tvHeaderTitle;
    private TextView tvHeaderSubtitle;
    private NavController navController;
    private SessionManager session;
    private AutoMarketDbHelper db;
    private String currentSortMode = "NEWEST";

    private FrameLayout[] navCircles;
    private ImageView[] navIcons;
    private TextView[] navLabels;
    private View[] navSlots;
    private int[] slotDestinations;

    private int profileTapCount = 0;
    private long profileTapWindowStartMs = 0L;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        session = new SessionManager(this);
        db = AutoMarketDbHelper.getInstance(this);

        setContentView(R.layout.activity_main);

        drawerLayout = findViewById(R.id.drawerLayout);
        toolbar = findViewById(R.id.toolbarMain);
        tvHeaderTitle = findViewById(R.id.tvHeaderTitle);
        tvHeaderSubtitle = findViewById(R.id.tvHeaderSubtitle);
        ImageButton btnHeaderMenu = findViewById(R.id.btnHeaderMenu);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }

        btnHeaderMenu.setOnClickListener(v -> {
            if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                drawerLayout.closeDrawer(GravityCompat.START);
            } else {
                refreshDrawerUi();
                drawerLayout.openDrawer(GravityCompat.START);
            }
        });

        NavHostFragment navHost = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.navHostFragment);
        if (navHost == null) return;
        navController = navHost.getNavController();

        setupCapsuleNavigation();
        applyCapsuleWindowInsets();
        setupNavigationDrawer();
        refreshDrawerUi();

        if (savedInstanceState == null) {
            if (session.isAdmin() && !session.isMarketplacePreviewMode()) {
                navController.navigate(R.id.adminDashboardFragment);
            } else if (session.isSeller()) {
                navController.navigate(R.id.sellerDashboardFragment);
            }
            handlePendingAction(getIntent());
        }

        navController.addOnDestinationChangedListener((controller, destination, args) -> {
            updateHeaderCopy(destination.getId(), destination.getLabel());
            updateCapsuleHighlight(destination.getId());
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else if (!navController.popBackStack()) {
                    finish();
                }
            }
        });
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handlePendingAction(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (session.isLoggedIn() && session.isBuyer()) {
            User fresh = db.getUserById(session.getUserId());
            if (fresh != null && User.ROLE_SELLER.equalsIgnoreCase(fresh.getRole())) {
                session.updateRole(User.ROLE_SELLER);
                setupCapsuleNavigation();
                refreshDrawerUi();
                Toast.makeText(this, "Your Seller application is approved! Seller tools unlocked.", Toast.LENGTH_LONG).show();
                navController.navigate(R.id.sellerDashboardFragment);
                return;
            }
        }
        refreshDrawerUi();
    }

    private void handlePendingAction(Intent intent) {
        if (intent == null || !session.isLoggedIn()) return;
        String action = intent.getStringExtra(AuthGate.EXTRA_PENDING_ACTION);
        if (action == null) return;
        intent.removeExtra(AuthGate.EXTRA_PENDING_ACTION);

        if (AuthGate.ACTION_OPEN_FAVORITES.equals(action)) {
            navigateTopLevel(R.id.favoritesFragment);
        } else if (AuthGate.ACTION_OPEN_ACTIVITY.equals(action)) {
            Bundle b = new Bundle();
            b.putInt(ActivityFragment.ARG_INITIAL_TAB, 0);
            navController.navigate(R.id.activityFragment, b);
        } else if (AuthGate.ACTION_OPEN_BOOKINGS.equals(action)) {
            Bundle b = new Bundle();
            b.putInt(ActivityFragment.ARG_INITIAL_TAB, 1);
            navController.navigate(R.id.activityFragment, b);
        } else if (AuthGate.ACTION_OPEN_PROFILE.equals(action)) {
            navigateTopLevel(R.id.profileFragment);
        }
    }

    private void updateHeaderCopy(int destId, CharSequence label) {
        if (destId == R.id.homeFragment) {
            tvHeaderTitle.setText(R.string.app_name);
            tvHeaderSubtitle.setText(session.isGuest() ? "Public Marketplace • Buy & Sell" : getString(R.string.app_tagline));
        } else {
            tvHeaderTitle.setText(label != null ? label : getString(R.string.app_name));
            tvHeaderSubtitle.setText("AutoVista • " + session.getRole());
        }
    }

    public String getCurrentSortMode() {
        return currentSortMode;
    }

    private void setupCapsuleNavigation() {
        navSlots = new View[]{
                findViewById(R.id.navSlot1),
                findViewById(R.id.navSlot2),
                findViewById(R.id.navSlot3),
                findViewById(R.id.navSlot4),
                findViewById(R.id.navSlot5)
        };
        navCircles = new FrameLayout[]{
                findViewById(R.id.navCircle1),
                findViewById(R.id.navCircle2),
                findViewById(R.id.navCircle3),
                findViewById(R.id.navCircle4),
                findViewById(R.id.navCircle5)
        };
        navIcons = new ImageView[]{
                findViewById(R.id.navIcon1),
                findViewById(R.id.navIcon2),
                findViewById(R.id.navIcon3),
                findViewById(R.id.navIcon4),
                findViewById(R.id.navIcon5)
        };
        navLabels = new TextView[]{
                findViewById(R.id.navLabel1),
                findViewById(R.id.navLabel2),
                findViewById(R.id.navLabel3),
                findViewById(R.id.navLabel4),
                findViewById(R.id.navLabel5)
        };

        if (session.isAdmin() && !session.isMarketplacePreviewMode()) {
            slotDestinations = new int[]{
                    R.id.adminDashboardFragment,
                    R.id.adminApplicationsFragment,
                    R.id.adminListingsFragment,
                    R.id.adminReportsFragment,
                    R.id.profileFragment
            };
            configureSlot(0, R.drawable.ic_dashboard, getString(R.string.nav_dashboard));
            configureSlot(1, R.drawable.ic_store, getString(R.string.nav_apps));
            configureSlot(2, R.drawable.ic_check, getString(R.string.nav_approvals));
            configureSlot(3, R.drawable.ic_warning, getString(R.string.nav_reports));
            configureSlot(4, R.drawable.ic_profile, getString(R.string.nav_profile));
        } else if (session.isSeller()) {
            slotDestinations = new int[]{
                    R.id.sellerDashboardFragment,
                    R.id.sellerListingsFragment,
                    -1,
                    R.id.sellerRequestsFragment,
                    R.id.profileFragment
            };
            configureSlot(0, R.drawable.ic_dashboard, getString(R.string.nav_dashboard));
            configureSlot(1, R.drawable.ic_car, getString(R.string.nav_listings));
            configureSlot(2, R.drawable.ic_add_car, getString(R.string.nav_add_car));
            configureSlot(3, R.drawable.ic_notifications, getString(R.string.nav_requests));
            configureSlot(4, R.drawable.ic_profile, getString(R.string.nav_profile));
        } else {
            slotDestinations = new int[]{
                    R.id.homeFragment,
                    R.id.searchFragment,
                    R.id.favoritesFragment,
                    R.id.activityFragment,
                    R.id.profileFragment
            };
            configureSlot(0, R.drawable.ic_home, getString(R.string.nav_home));
            configureSlot(1, R.drawable.ic_search, getString(R.string.nav_search));
            configureSlot(2, R.drawable.ic_heart_filled, getString(R.string.nav_favorites));
            configureSlot(3, R.drawable.ic_notifications, getString(R.string.nav_activity));
            configureSlot(4, R.drawable.ic_profile, getString(R.string.nav_profile));
        }

        for (int i = 0; i < navSlots.length; i++) {
            final int index = i;
            navSlots[i].setOnClickListener(v -> {
                if (index != 4) {
                    resetProfileTapCounter();
                } else {
                    if (!session.isAdmin() && handleSecretAdminGesture()) {
                        return;
                    }
                }

                int destId = slotDestinations[index];
                if (destId == -1) {
                    startActivity(new Intent(MainActivity.this, AddEditVehicleActivity.class));
                } else if (destId == R.id.favoritesFragment && !session.isLoggedIn()) {
                    AuthGate.promptLogin(MainActivity.this, AuthGate.ACTION_OPEN_FAVORITES, -1L);
                } else if (destId == R.id.activityFragment && !session.isLoggedIn()) {
                    AuthGate.promptLogin(MainActivity.this, AuthGate.ACTION_OPEN_ACTIVITY, -1L);
                } else {
                    navigateTopLevel(destId);
                }
            });
        }

        int currentDest = navController.getCurrentDestination() != null
                ? navController.getCurrentDestination().getId()
                : slotDestinations[0];
        updateCapsuleHighlight(currentDest);
    }

    private boolean handleSecretAdminGesture() {
        long nowMs = SystemClock.elapsedRealtime();
        if (profileTapCount == 0 || (nowMs - profileTapWindowStartMs) > ADMIN_GESTURE_WINDOW_MS) {
            profileTapCount = 1;
            profileTapWindowStartMs = nowMs;
        } else {
            profileTapCount++;
        }

        if (profileTapCount >= ADMIN_GESTURE_TAPS) {
            resetProfileTapCounter();
            startActivity(new Intent(MainActivity.this, AdminLoginActivity.class));
            return true;
        }
        return false;
    }

    private void resetProfileTapCounter() {
        profileTapCount = 0;
        profileTapWindowStartMs = 0L;
    }

    private void configureSlot(int index, int iconRes, String label) {
        navIcons[index].setImageResource(iconRes);
        navLabels[index].setText(label);
    }

    private void applyCapsuleWindowInsets() {
        View capsuleView = findViewById(R.id.capsuleBottomNav);
        if (capsuleView == null) return;
        final int baseBottomMargin = Math.round(14 * getResources().getDisplayMetrics().density);
        ViewCompat.setOnApplyWindowInsetsListener(capsuleView, (v, windowInsets) -> {
            Insets navInsets = windowInsets.getInsets(
                    WindowInsetsCompat.Type.navigationBars() | WindowInsetsCompat.Type.displayCutout());
            if (v.getLayoutParams() instanceof android.view.ViewGroup.MarginLayoutParams) {
                android.view.ViewGroup.MarginLayoutParams lp =
                        (android.view.ViewGroup.MarginLayoutParams) v.getLayoutParams();
                lp.bottomMargin = baseBottomMargin + navInsets.bottom;
                v.setLayoutParams(lp);
            }
            return windowInsets;
        });
        ViewCompat.requestApplyInsets(capsuleView);
    }

    private void updateCapsuleHighlight(int activeDestId) {
        int activeIconTint = ContextCompat.getColor(this, R.color.capsule_icon_active);
        int inactiveTint = ContextCompat.getColor(this, R.color.capsule_icon_inactive);
        int goldColor = ContextCompat.getColor(this, R.color.gold_accent);

        for (int i = 0; i < slotDestinations.length; i++) {
            boolean active = slotDestinations[i] == activeDestId;
            navCircles[i].setBackgroundResource(
                    active ? R.drawable.bg_gold_circle : R.drawable.bg_capsule_circle_inactive);
            navIcons[i].setColorFilter(active ? activeIconTint : inactiveTint);
            navLabels[i].setTextColor(active ? goldColor : inactiveTint);
            navLabels[i].setTypeface(null, active ? Typeface.BOLD : Typeface.NORMAL);
            navCircles[i].animate()
                    .scaleX(active ? 1.07f : 1.0f)
                    .scaleY(active ? 1.07f : 1.0f)
                    .setDuration(180)
                    .start();
        }
    }

    private void navigateTopLevel(int destId) {
        if (navController.getCurrentDestination() != null
                && navController.getCurrentDestination().getId() == destId) {
            return;
        }
        if ((destId == R.id.adminDashboardFragment || destId == R.id.adminListingsFragment
                || destId == R.id.adminUsersFragment || destId == R.id.adminReportsFragment
                || destId == R.id.adminApplicationsFragment || destId == R.id.adminBookingsFragment)
                && !session.isAdmin()) {
            Toast.makeText(this, R.string.err_unauthorized_admin, Toast.LENGTH_SHORT).show();
            return;
        }
        NavOptions navOptions = new NavOptions.Builder()
                .setEnterAnim(R.anim.fade_in)
                .setExitAnim(R.anim.fade_out)
                .setPopEnterAnim(R.anim.slide_in_left)
                .setPopExitAnim(R.anim.slide_out_right)
                .build();
        navController.navigate(destId, null, navOptions);
    }

    private void setupNavigationDrawer() {
        // Buyer & Guest marketplace items
        findViewById(R.id.rowDrawerHome).setOnClickListener(v -> closeAndRun(() -> navigateTopLevel(R.id.homeFragment)));
        findViewById(R.id.rowDrawerBrowse).setOnClickListener(v -> closeAndRun(() -> navigateTopLevel(R.id.searchFragment)));
        findViewById(R.id.rowDrawerFavorites).setOnClickListener(v -> closeAndRun(() -> {
            if (!session.isLoggedIn()) {
                AuthGate.promptLogin(this, AuthGate.ACTION_OPEN_FAVORITES, -1L);
            } else {
                navigateTopLevel(R.id.favoritesFragment);
            }
        }));
        findViewById(R.id.rowDrawerActivity).setOnClickListener(v -> closeAndRun(() -> {
            if (!session.isLoggedIn()) {
                AuthGate.promptLogin(this, AuthGate.ACTION_OPEN_ACTIVITY, -1L);
            } else {
                Bundle b = new Bundle();
                b.putInt(ActivityFragment.ARG_INITIAL_TAB, 0);
                navController.navigate(R.id.activityFragment, b);
            }
        }));
        findViewById(R.id.rowDrawerBookings).setOnClickListener(v -> closeAndRun(() -> {
            if (!session.isLoggedIn()) {
                AuthGate.promptLogin(this, AuthGate.ACTION_OPEN_BOOKINGS, -1L);
            } else {
                Bundle b = new Bundle();
                b.putInt(ActivityFragment.ARG_INITIAL_TAB, 1);
                navController.navigate(R.id.activityFragment, b);
            }
        }));
        findViewById(R.id.rowDrawerCompare).setOnClickListener(v ->
                closeAndRun(() -> startActivity(new Intent(MainActivity.this, CompareVehiclesActivity.class))));

        // Seller items
        findViewById(R.id.rowDrawerSellerDashboard).setOnClickListener(v ->
                closeAndRun(() -> navigateTopLevel(R.id.sellerDashboardFragment)));
        findViewById(R.id.rowDrawerSellerListings).setOnClickListener(v ->
                closeAndRun(() -> navigateTopLevel(R.id.sellerListingsFragment)));
        findViewById(R.id.rowDrawerSellerAdd).setOnClickListener(v ->
                closeAndRun(() -> startActivity(new Intent(MainActivity.this, AddEditVehicleActivity.class))));
        findViewById(R.id.rowDrawerSellerInquiries).setOnClickListener(v -> closeAndRun(() -> {
            Bundle b = new Bundle();
            b.putInt(SellerRequestsFragment.ARG_INITIAL_TAB, 1);
            navController.navigate(R.id.sellerRequestsFragment, b);
        }));
        findViewById(R.id.rowDrawerSellerBookings).setOnClickListener(v -> closeAndRun(() -> {
            Bundle b = new Bundle();
            b.putInt(SellerRequestsFragment.ARG_INITIAL_TAB, 0);
            navController.navigate(R.id.sellerRequestsFragment, b);
        }));
        findViewById(R.id.rowDrawerSellerBrowse).setOnClickListener(v ->
                closeAndRun(() -> navigateTopLevel(R.id.searchFragment)));

        // Admin items
        findViewById(R.id.rowDrawerAdminDashboard).setOnClickListener(v ->
                closeAndRun(() -> navigateTopLevel(R.id.adminDashboardFragment)));
        findViewById(R.id.rowDrawerAdminUsers).setOnClickListener(v ->
                closeAndRun(() -> navigateTopLevel(R.id.adminUsersFragment)));
        findViewById(R.id.rowDrawerAdminApplications).setOnClickListener(v ->
                closeAndRun(() -> navigateTopLevel(R.id.adminApplicationsFragment)));
        findViewById(R.id.rowDrawerAdminApprovals).setOnClickListener(v ->
                closeAndRun(() -> navigateTopLevel(R.id.adminListingsFragment)));
        findViewById(R.id.rowDrawerAdminReports).setOnClickListener(v ->
                closeAndRun(() -> navigateTopLevel(R.id.adminReportsFragment)));
        findViewById(R.id.rowDrawerAdminBookings).setOnClickListener(v ->
                closeAndRun(() -> navigateTopLevel(R.id.adminBookingsFragment)));

        // Prominent Navy + Gold Become a Seller CTA (Guest & Buyer only)
        findViewById(R.id.cardDrawerBecomeSeller).setOnClickListener(v -> closeAndRun(() -> {
            if (!session.isLoggedIn()) {
                AuthGate.promptLogin(this, AuthGate.ACTION_BECOME_SELLER, -1L);
            } else {
                startActivity(new Intent(MainActivity.this, BecomeSellerActivity.class));
            }
        }));

        // Account section
        findViewById(R.id.rowDrawerProfile).setOnClickListener(v -> closeAndRun(() -> {
            if (!session.isLoggedIn()) {
                AuthGate.promptLogin(this, AuthGate.ACTION_OPEN_PROFILE, -1L);
            } else {
                navigateTopLevel(R.id.profileFragment);
            }
        }));
        findViewById(R.id.rowDrawerSettings).setOnClickListener(v -> closeAndRun(this::showSettingsDialog));
        findViewById(R.id.rowDrawerLogin).setOnClickListener(v ->
                closeAndRun(() -> startActivity(new Intent(MainActivity.this, LoginActivity.class))));
        findViewById(R.id.rowDrawerSignUp).setOnClickListener(v ->
                closeAndRun(() -> startActivity(new Intent(MainActivity.this, RegisterActivity.class))));
        findViewById(R.id.rowDrawerLogout).setOnClickListener(v -> closeAndRun(this::performLogout));
    }

    private void closeAndRun(Runnable action) {
        drawerLayout.closeDrawer(GravityCompat.START);
        action.run();
    }

    public void refreshDrawerUi() {
        boolean isGuest = session.isGuest();
        boolean isSeller = session.isSeller();
        boolean isAdmin = session.isAdmin();

        LinearLayout groupBuyer = findViewById(R.id.llDrawerGroupBuyer);
        LinearLayout groupSeller = findViewById(R.id.llDrawerGroupSeller);
        LinearLayout groupAdmin = findViewById(R.id.llDrawerGroupAdmin);
        View cardBecomeSeller = findViewById(R.id.cardDrawerBecomeSeller);
        View rowLogin = findViewById(R.id.rowDrawerLogin);
        View rowSignUp = findViewById(R.id.rowDrawerSignUp);
        View rowLogout = findViewById(R.id.rowDrawerLogout);

        groupBuyer.setVisibility(!isSeller ? View.VISIBLE : View.GONE);
        groupSeller.setVisibility(isSeller ? View.VISIBLE : View.GONE);
        groupAdmin.setVisibility(isAdmin ? View.VISIBLE : View.GONE);

        // Become a Seller button visible ONLY in Guest Mode & Buyer Mode
        cardBecomeSeller.setVisibility(!isSeller && !isAdmin ? View.VISIBLE : View.GONE);

        rowLogin.setVisibility(isGuest ? View.VISIBLE : View.GONE);
        rowSignUp.setVisibility(isGuest ? View.VISIBLE : View.GONE);
        rowLogout.setVisibility(!isGuest ? View.VISIBLE : View.GONE);

        refreshDrawerHeader();
        invalidateOptionsMenu();
    }

    public void refreshDrawerHeader() {
        View header = findViewById(R.id.drawerHeaderInclude);
        if (header != null) {
            ImageView ivAvatar = header.findViewById(R.id.ivDrawerAvatar);
            TextView tvRoleBadge = header.findViewById(R.id.tvDrawerRoleBadge);
            TextView tvEditProfile = header.findViewById(R.id.tvDrawerEditProfile);
            TextView tvName = header.findViewById(R.id.tvDrawerUserName);
            TextView tvEmail = header.findViewById(R.id.tvDrawerUserEmail);

            FormatUtils.loadUserAvatar(this, ivAvatar, session.getAvatarUri(), session.getRole());
            tvRoleBadge.setText(session.getRole());
            tvName.setText(session.getFullName());
            tvEmail.setText(session.getEmail());
            tvEditProfile.setText(session.isGuest() ? getString(R.string.btn_login) : getString(R.string.edit_profile));

            View.OnClickListener openProfile = v -> closeAndRun(() -> {
                if (session.isGuest()) {
                    startActivity(new Intent(MainActivity.this, LoginActivity.class));
                } else {
                    navigateTopLevel(R.id.profileFragment);
                }
            });
            tvEditProfile.setOnClickListener(openProfile);
            ivAvatar.setOnClickListener(openProfile);
        }
    }

    private void showSettingsDialog() {
        String[] options = new String[]{
                session.isNightMode() ? "Switch to Light Theme" : "Switch to Dark Theme",
                "View Live Exchange Rates (Frankfurter API)",
                session.isGuest() ? "Login or Create Account" : "Edit Account Profile & Photo"
        };
        new AlertDialog.Builder(this)
                .setTitle("AutoVista Settings")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        boolean next = !session.isNightMode();
                        session.setNightMode(next);
                        AppCompatDelegate.setDefaultNightMode(next
                                ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
                    } else if (which == 1) {
                        showLiveCurrencyDialog();
                    } else if (which == 2) {
                        if (session.isGuest()) {
                            startActivity(new Intent(MainActivity.this, LoginActivity.class));
                        } else {
                            navigateTopLevel(R.id.profileFragment);
                        }
                    }
                })
                .setNegativeButton("Close", null)
                .show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_options, menu);
        MenuItem searchItem = menu.findItem(R.id.action_search_quick);
        if (searchItem != null) {
            searchItem.setVisible(!session.isAdmin() || session.isMarketplacePreviewMode());
        }
        MenuItem logoutItem = menu.findItem(R.id.action_logout);
        if (logoutItem != null) {
            logoutItem.setVisible(session.isLoggedIn());
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_search_quick) {
            navigateTopLevel(R.id.searchFragment);
            return true;
        } else if (id == R.id.action_refresh) {
            refreshCurrentFragment();
            Toast.makeText(this, "Data refreshed", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_sort_price_asc) {
            currentSortMode = "PRICE_ASC";
            refreshCurrentFragment();
            Toast.makeText(this, "Sorted: Lowest Price First", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_sort_price_desc) {
            currentSortMode = "PRICE_DESC";
            refreshCurrentFragment();
            Toast.makeText(this, "Sorted: Highest Price First", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_sort_year_desc) {
            currentSortMode = "YEAR_DESC";
            refreshCurrentFragment();
            Toast.makeText(this, "Sorted: Newest Model Year", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_currency_rates) {
            showLiveCurrencyDialog();
            return true;
        } else if (id == R.id.action_toggle_theme) {
            boolean next = !session.isNightMode();
            session.setNightMode(next);
            AppCompatDelegate.setDefaultNightMode(next
                    ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
            return true;
        } else if (id == R.id.action_logout) {
            performLogout();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void refreshCurrentFragment() {
        NavHostFragment navHost = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.navHostFragment);
        if (navHost == null) return;
        Fragment f = navHost.getChildFragmentManager().getPrimaryNavigationFragment();
        if (f instanceof HomeFragment) ((HomeFragment) f).loadData();
        else if (f instanceof SearchFragment) ((SearchFragment) f).applyFilters();
        else if (f instanceof FavoritesFragment) ((FavoritesFragment) f).loadFavorites();
        else if (f instanceof ActivityFragment) ((ActivityFragment) f).loadTab();
        else if (f instanceof SellerDashboardFragment) ((SellerDashboardFragment) f).loadDashboard();
        else if (f instanceof SellerListingsFragment) ((SellerListingsFragment) f).loadListings();
        else if (f instanceof SellerRequestsFragment) ((SellerRequestsFragment) f).loadRequests();
        else if (f instanceof AdminDashboardFragment) ((AdminDashboardFragment) f).loadStats();
        else if (f instanceof AdminApplicationsFragment) ((AdminApplicationsFragment) f).loadApplications();
        else if (f instanceof AdminListingsFragment) ((AdminListingsFragment) f).loadListings();
        else if (f instanceof AdminUsersFragment) ((AdminUsersFragment) f).loadUsers();
        else if (f instanceof AdminReportsFragment) ((AdminReportsFragment) f).loadReports();
        else if (f instanceof AdminBookingsFragment) ((AdminBookingsFragment) f).loadRecords();
    }

    private void showLiveCurrencyDialog() {
        Toast.makeText(this, "Fetching live ECB rates from Frankfurter API...", Toast.LENGTH_SHORT).show();
        FrankfurterApiService.fetchLatestRates(new FrankfurterApiService.RatesCallback() {
            @Override
            public void onResult(CurrencyRates rates) {
                double usdPer1M = 1_000_000.0 / FormatUtils.PKR_PER_USD_REFERENCE;
                String msg = String.format(Locale.US,
                        "Frankfurter ECB Date: %s\n\n" +
                        "Live USD Cross Rates:\n" +
                        "• 1 USD = %.4f EUR\n" +
                        "• 1 USD = %.4f GBP\n" +
                        "• 1 USD = %.2f JPY\n" +
                        "• 1 USD = %.4f AUD\n\n" +
                        "Approx. PKR 10.0 Lacs (1M PKR) ≈ $%,.0f USD | €%,.0f EUR | £%,.0f GBP",
                        rates.getDate(),
                        rates.getEurPerUsd(),
                        rates.getGbpPerUsd(),
                        rates.getJpyPerUsd(),
                        rates.getAudPerUsd(),
                        usdPer1M,
                        usdPer1M * rates.getEurPerUsd(),
                        usdPer1M * rates.getGbpPerUsd());
                new AlertDialog.Builder(MainActivity.this)
                        .setTitle("Live Exchange Rates (Frankfurter API)")
                        .setMessage(msg)
                        .setPositiveButton("OK", null)
                        .show();
            }

            @Override
            public void onError(String error) {
                new AlertDialog.Builder(MainActivity.this)
                        .setTitle("Currency API Offline")
                        .setMessage("Could not reach Frankfurter API: " + error)
                        .setPositiveButton("OK", null)
                        .show();
            }
        });
    }

    public void performLogout() {
        session.logout();
        resetProfileTapCounter();
        Toast.makeText(this, "Signed out — browsing in Guest Mode", Toast.LENGTH_SHORT).show();
        Intent i = new Intent(this, MainActivity.class);
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }
}
