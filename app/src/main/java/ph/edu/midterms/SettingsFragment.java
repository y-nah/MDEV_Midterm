package ph.edu.midterms;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.google.android.material.switchmaterial.SwitchMaterial;

import edu.ph.midterm.R;

public class SettingsFragment extends Fragment {

    private static final String PREFS_NAME = "app_prefs";
    private static final String KEY_DARK_MODE = "dark_mode";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_settings, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        SharedPreferences prefs = requireContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        // --- Back button → task list ---
        view.findViewById(R.id.tv_back).setOnClickListener(v ->
                Navigation.findNavController(view)
                        .navigateUp()
        );

        // --- Dark mode toggle ---
        SwitchMaterial switchDarkMode = view.findViewById(R.id.switch_dark_mode);

        // Set switch state from saved preference
        boolean isDarkMode = prefs.getBoolean(KEY_DARK_MODE, false);
        switchDarkMode.setChecked(isDarkMode);

        switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            // Save preference
            prefs.edit().putBoolean(KEY_DARK_MODE, isChecked).apply();

            // Apply dark/light mode to entire app
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
        });

        // --- Reminders toggle ---
        SwitchMaterial switchReminders = view.findViewById(R.id.switch_reminders);
        boolean remindersOn = prefs.getBoolean("reminders", true);
        switchReminders.setChecked(remindersOn);

        switchReminders.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean("reminders", isChecked).apply();
            Toast.makeText(getContext(),
                    isChecked ? "Reminders enabled" : "Reminders disabled",
                    Toast.LENGTH_SHORT).show();
        });

        // --- Log out → sign in page ---
        view.findViewById(R.id.btn_logout).setOnClickListener(v ->
                new android.app.AlertDialog.Builder(requireContext())
                        .setTitle("Log out")
                        .setMessage("Are you sure you want to log out?")
                        .setPositiveButton("Log out", (dialog, which) ->
                                Navigation.findNavController(view)
                                        .navigate(R.id.action_settings_to_login)
                        )
                        .setNegativeButton("Cancel", null)
                        .show()
        );
    }
}