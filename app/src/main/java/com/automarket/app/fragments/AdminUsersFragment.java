package com.automarket.app.fragments;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.automarket.app.R;
import com.automarket.app.adapters.AdminUserAdapter;
import com.automarket.app.database.AutoMarketDbHelper;
import com.automarket.app.models.User;
import com.automarket.app.utils.SessionManager;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.textfield.TextInputEditText;

import java.util.List;

public class AdminUsersFragment extends Fragment {

    private AutoMarketDbHelper db;
    private SessionManager session;
    private RecyclerView rv;
    private TextInputEditText etSearch;
    private String roleFilter = "ALL";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_admin_users, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        db = AutoMarketDbHelper.getInstance(requireContext());
        session = new SessionManager(requireContext());

        if (!session.isAdmin()) {
            Toast.makeText(requireContext(), R.string.err_unauthorized_admin, Toast.LENGTH_LONG).show();
            Navigation.findNavController(view).navigate(R.id.homeFragment);
            return;
        }

        rv = view.findViewById(R.id.rvAdminUsers);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        etSearch = view.findViewById(R.id.etSearchUsers);

        TabLayout roleTabs = view.findViewById(R.id.tabAdminUserRoles);
        roleTabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                int pos = tab.getPosition();
                roleFilter = pos == 1 ? User.ROLE_BUYER : (pos == 2 ? User.ROLE_SELLER : "ALL");
                loadUsers();
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) { loadUsers(); }
        });

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { loadUsers(); }
            @Override public void afterTextChanged(Editable s) {}
        });

        loadUsers();
    }

    public void loadUsers() {
        if (!isAdded() || db == null || !session.isAdmin()) return;
        String q = etSearch.getText() != null ? etSearch.getText().toString() : "";
        List<User> list = db.getUsersByRoleFilter(q, roleFilter);
        rv.setAdapter(new AdminUserAdapter(requireContext(), list, user -> {
            boolean next = !user.isActive();
            if (db.setUserActive(user.getId(), next)) {
                Toast.makeText(requireContext(),
                        user.getFullName() + (next ? " activated" : " deactivated"),
                        Toast.LENGTH_SHORT).show();
                loadUsers();
            }
        }));
    }

    @Override
    public void onResume() {
        super.onResume();
        loadUsers();
    }
}
