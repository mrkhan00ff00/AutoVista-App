package com.automarket.app.fragments;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.automarket.app.R;
import com.automarket.app.activities.CompareVehiclesActivity;
import com.automarket.app.activities.LoginActivity;
import com.automarket.app.activities.MainActivity;
import com.automarket.app.activities.RegisterActivity;
import com.automarket.app.database.AutoMarketDbHelper;
import com.automarket.app.models.User;
import com.automarket.app.utils.AuthGate;
import com.automarket.app.utils.FormatUtils;
import com.automarket.app.utils.SessionManager;

public class ProfileFragment extends Fragment {

    private AutoMarketDbHelper db;
    private SessionManager session;
    private ImageView ivAvatar;
    private TextView tvName, tvEmail, tvRole, tvPhone, tvCity, tvChangePhoto;
    private View cardGuest, cardContact, btnEdit, btnActivity, btnCompare, btnLogout;

    private final ActivityResultLauncher<String[]> pickAvatarLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri != null && getContext() != null) {
                    try {
                        requireContext().getContentResolver().takePersistableUriPermission(
                                uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    } catch (Exception ignored) {
                    }
                    saveAvatarUri(uri.toString());
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        db = AutoMarketDbHelper.getInstance(requireContext());
        session = new SessionManager(requireContext());

        ivAvatar = view.findViewById(R.id.ivProfileAvatar);
        tvName = view.findViewById(R.id.tvProfileName);
        tvEmail = view.findViewById(R.id.tvProfileEmail);
        tvRole = view.findViewById(R.id.tvProfileRoleBadge);
        tvPhone = view.findViewById(R.id.tvProfilePhone);
        tvCity = view.findViewById(R.id.tvProfileCity);
        tvChangePhoto = view.findViewById(R.id.tvChangePhoto);

        cardGuest = view.findViewById(R.id.cardProfileGuest);
        cardContact = view.findViewById(R.id.cardProfileContactInfo);
        btnEdit = view.findViewById(R.id.btnEditProfile);
        btnActivity = view.findViewById(R.id.btnProfileActivity);
        btnCompare = view.findViewById(R.id.btnProfileCompare);
        btnLogout = view.findViewById(R.id.btnProfileLogout);

        View.OnClickListener avatarAction = v -> {
            if (!session.isLoggedIn()) {
                AuthGate.promptLogin(requireContext(), AuthGate.ACTION_OPEN_PROFILE, -1L);
                return;
            }
            showAvatarOptionsDialog();
        };
        ivAvatar.setOnClickListener(avatarAction);
        tvChangePhoto.setOnClickListener(avatarAction);

        view.findViewById(R.id.btnProfileGuestLogin).setOnClickListener(v -> {
            Intent i = new Intent(requireContext(), LoginActivity.class);
            i.putExtra(AuthGate.EXTRA_PENDING_ACTION, AuthGate.ACTION_OPEN_PROFILE);
            startActivity(i);
        });
        view.findViewById(R.id.btnProfileGuestRegister).setOnClickListener(v -> {
            Intent i = new Intent(requireContext(), RegisterActivity.class);
            i.putExtra(AuthGate.EXTRA_PENDING_ACTION, AuthGate.ACTION_OPEN_PROFILE);
            startActivity(i);
        });

        btnEdit.setOnClickListener(v -> showEditProfileDialog());
        btnActivity.setOnClickListener(v -> {
            if (session.isSeller()) {
                Navigation.findNavController(view).navigate(R.id.sellerRequestsFragment);
            } else if (session.isAdmin() && !session.isMarketplacePreviewMode()) {
                Navigation.findNavController(view).navigate(R.id.adminDashboardFragment);
            } else {
                Navigation.findNavController(view).navigate(R.id.activityFragment);
            }
        });
        btnCompare.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), CompareVehiclesActivity.class)));

        view.findViewById(R.id.btnProfileNightMode).setOnClickListener(v -> {
            boolean next = !session.isNightMode();
            session.setNightMode(next);
            AppCompatDelegate.setDefaultNightMode(next
                    ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
        });

        btnLogout.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).performLogout();
            } else {
                session.logout();
                Intent i = new Intent(requireContext(), MainActivity.class);
                i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(i);
            }
        });

        loadProfile();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadProfile();
    }

    private void loadProfile() {
        if (!isAdded() || db == null) return;
        if (!session.isLoggedIn()) {
            tvName.setText("Guest User");
            tvEmail.setText("Public Marketplace Mode");
            tvRole.setText(getString(R.string.role_guest));
            FormatUtils.loadUserAvatar(requireContext(), ivAvatar, "", User.ROLE_GUEST);

            tvChangePhoto.setVisibility(View.GONE);
            cardGuest.setVisibility(View.VISIBLE);
            cardContact.setVisibility(View.GONE);
            btnEdit.setVisibility(View.GONE);
            btnActivity.setVisibility(View.GONE);
            btnCompare.setVisibility(View.GONE);
            btnLogout.setVisibility(View.GONE);
            return;
        }

        tvChangePhoto.setVisibility(View.VISIBLE);
        cardGuest.setVisibility(View.GONE);
        cardContact.setVisibility(View.VISIBLE);
        btnEdit.setVisibility(View.VISIBLE);
        btnActivity.setVisibility(View.VISIBLE);
        btnCompare.setVisibility(View.VISIBLE);
        btnLogout.setVisibility(View.VISIBLE);

        User u = db.getUserById(session.getUserId());
        if (u != null) {
            tvName.setText(u.getFullName());
            tvEmail.setText(u.getEmail());
            tvRole.setText(u.getRole());
            tvPhone.setText("Phone: " + (u.getPhone() != null && !u.getPhone().isEmpty() ? u.getPhone() : "Not set"));
            tvCity.setText("City: " + (u.getCity() != null && !u.getCity().isEmpty() ? u.getCity() : "Lahore"));
            FormatUtils.loadUserAvatar(requireContext(), ivAvatar, u.getAvatarUri(), u.getRole());
        }
    }

    private void showAvatarOptionsDialog() {
        String[] options = new String[]{"Choose Photo from Gallery", "Use Default Role Avatar"};
        new AlertDialog.Builder(requireContext())
                .setTitle("Profile Picture")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        pickAvatarLauncher.launch(new String[]{"image/*"});
                    } else {
                        saveAvatarUri("");
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void saveAvatarUri(String uri) {
        long userId = session.getUserId();
        if (userId <= 0) return;
        if (db.updateUserAvatar(userId, uri)) {
            session.setAvatarUri(uri);
            FormatUtils.loadUserAvatar(requireContext(), ivAvatar, uri, session.getRole());
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).refreshDrawerHeader();
            }
            Toast.makeText(requireContext(),
                    uri.isEmpty() ? "Default role avatar restored" : "Profile photo updated",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void showEditProfileDialog() {
        User u = db.getUserById(session.getUserId());
        if (u == null) return;

        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 24, 48, 12);

        final EditText etName = new EditText(requireContext());
        etName.setHint("Full Name");
        etName.setText(u.getFullName());
        layout.addView(etName);

        final EditText etPhone = new EditText(requireContext());
        etPhone.setHint("Phone");
        etPhone.setText(u.getPhone());
        layout.addView(etPhone);

        final EditText etCity = new EditText(requireContext());
        etCity.setHint("City");
        etCity.setText(u.getCity());
        layout.addView(etCity);

        new AlertDialog.Builder(requireContext())
                .setTitle("Edit Profile")
                .setView(layout)
                .setPositiveButton("Save", (d, w) -> {
                    String name = etName.getText().toString().trim();
                    String phone = etPhone.getText().toString().trim();
                    String city = etCity.getText().toString().trim();
                    if (name.isEmpty()) {
                        Toast.makeText(requireContext(), "Name cannot be empty", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (db.updateUserProfile(u.getId(), name, phone, city)) {
                        session.updateUserProfile(name);
                        loadProfile();
                        if (getActivity() instanceof MainActivity) {
                            ((MainActivity) getActivity()).refreshDrawerHeader();
                        }
                        Toast.makeText(requireContext(), "Profile updated", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
