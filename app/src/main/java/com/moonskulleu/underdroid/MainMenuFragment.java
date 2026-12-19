package com.moonskulleu.underdroid;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.moonskulleu.underdroid.contentdialog.AboutDialog;

/**
 * Custom home menu of UnderDroid. Replaces the Winlator navigation menu:
 * only Undertale can be launched from here, plus Settings and the credits.
 */
public class MainMenuFragment extends Fragment {
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.main_menu_fragment, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        view.findViewById(R.id.BTPlay).setOnClickListener(v -> ((MainActivity)requireActivity()).playUndertale());
        view.findViewById(R.id.BTSettings).setOnClickListener(v -> ((MainActivity)requireActivity()).showFragment(new SettingsFragment()));
        view.findViewById(R.id.BTCredits).setOnClickListener(v -> new AboutDialog(requireActivity()).show());
    }
}
