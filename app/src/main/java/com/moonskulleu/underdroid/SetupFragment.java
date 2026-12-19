package com.moonskulleu.underdroid;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Environment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.preference.PreferenceManager;

import com.moonskulleu.underdroid.container.Container;
import com.moonskulleu.underdroid.container.ContainerManager;
import com.moonskulleu.underdroid.core.AppUtils;
import com.moonskulleu.underdroid.core.FileUtils;
import com.moonskulleu.underdroid.inputcontrols.ControlsProfile;
import com.moonskulleu.underdroid.inputcontrols.InputControlsManager;
import com.moonskulleu.underdroid.xenvironment.RootFS;
import com.moonskulleu.underdroid.xenvironment.RootFSInstaller;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;

/**
 * First-run setup screen: guides the user to copy the game files into a fixed
 * folder, then creates the container, the Undertale shortcut and the on-screen
 * controls profile automatically.
 */
public class SetupFragment extends Fragment {
    private static final String CONTAINER_NAME = "UnderDroid";
    private static final String SHORTCUT_FILENAME = "Undertale.desktop";
    private static final String EXEC_PATH = "D:/UnderDroid/UNDERTALE.exe";
    // D: points at the shared storage root, so the game lives at
    // /storage/emulated/0/UnderDroid (= D:/UnderDroid inside the container).
    private static final String DRIVES = "D:" + Environment.getExternalStorageDirectory().getPath() + "E:" + AppUtils.INTERNAL_STORAGE;
    private static final short CONTROLS_PROFILE_ID = 5;
    private static final short SHORTCUT_ICON_SIZE = 128;
    private static final String[] REQUIRED_FILES = {"UNDERTALE.exe", "data.win"};

    private TextView tvStatus;
    private Button btnCreateFolder;
    private Button btnStart;
    private boolean setupRunning = false;
    private boolean pendingPermissions = false;

    private final ActivityResultLauncher<String[]> permissionLauncher = registerForActivityResult(
        new ActivityResultContracts.RequestMultiplePermissions(), result -> {
            if (!isAdded()) return;
            if (hasPermissions()) {
                if (pendingPermissions) {
                    pendingPermissions = false;
                    startSetup();
                }
            }
            else {
                pendingPermissions = false;
                AppUtils.showToast(getActivity(), R.string.setup_permissions);
            }
        }
    );

    public static File getGameFolder() {
        return new File(Environment.getExternalStorageDirectory(), "UnderDroid");
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.setup_fragment, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        tvStatus = view.findViewById(R.id.TVStatus);
        btnCreateFolder = view.findViewById(R.id.BTCreateFolder);
        btnStart = view.findViewById(R.id.BTStart);

        ((TextView)view.findViewById(R.id.TVGameFolder)).setText(getGameFolder().getPath());

        btnCreateFolder.setOnClickListener(v -> createFolder());
        btnStart.setOnClickListener(v -> startSetup());
        refreshStatus();
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshStatus();
    }

    private boolean hasPermissions() {
        MainActivity activity = (MainActivity)getActivity();
        return activity != null &&
            ContextCompat.checkSelfPermission(activity, Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(activity, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
    }

    private void createFolder() {
        File folder = getGameFolder();
        if (folder.isDirectory() || folder.mkdirs()) AppUtils.showToast(getActivity(), R.string.setup_folder_created);
        else AppUtils.showToast(getActivity(), R.string.setup_error);
        refreshStatus();
    }

    public void refreshStatus() {
        if (tvStatus == null || setupRunning) return;

        String missing = findMissingFiles();
        if (missing.isEmpty()) {
            tvStatus.setTextColor(Color.parseColor("#8BC34A"));
            tvStatus.setText(R.string.setup_files_ok);
        }
        else {
            tvStatus.setTextColor(Color.parseColor("#FF5252"));
            tvStatus.setText(getString(R.string.setup_files_missing, missing));
        }
    }

    private String findMissingFiles() {
        File folder = getGameFolder();
        String[] names = folder.isDirectory() ? folder.list() : null;
        StringBuilder missing = new StringBuilder();

        for (String required : REQUIRED_FILES) {
            boolean found = false;
            if (names != null) {
                for (String name : names) {
                    if (name.equalsIgnoreCase(required)) {
                        found = true;
                        break;
                    }
                }
            }
            if (!found) {
                if (missing.length() > 0) missing.append(", ");
                missing.append(required);
            }
        }
        return missing.toString();
    }

    private void startSetup() {
        if (setupRunning) return;
        MainActivity activity = (MainActivity)getActivity();
        if (activity == null) return;

        if (!hasPermissions()) {
            pendingPermissions = true;
            permissionLauncher.launch(new String[]{
                Manifest.permission.WRITE_EXTERNAL_STORAGE,
                Manifest.permission.READ_EXTERNAL_STORAGE
            });
            return;
        }

        setupRunning = true;
        btnStart.setEnabled(false);
        btnCreateFolder.setEnabled(false);

        File folder = getGameFolder();
        if (!folder.isDirectory() && !folder.mkdirs()) {
            failSetup(getString(R.string.setup_error));
            return;
        }

        String missing = findMissingFiles();
        if (!missing.isEmpty()) {
            failSetup(getString(R.string.setup_files_missing, missing));
            return;
        }

        tvStatus.setTextColor(Color.parseColor("#9e9e9e"));
        tvStatus.setText(R.string.setup_installing);
        RootFSInstaller.installIfNeeded(activity, this::onSystemFilesReady);
    }

    private void onSystemFilesReady() {
        if (!isAdded()) return;
        MainActivity activity = (MainActivity)getActivity();
        if (activity == null) return;

        RootFS rootFS = RootFS.find(activity);
        if (!rootFS.isValid() || rootFS.getVersion() < RootFSInstaller.LATEST_VERSION) {
            failSetup(getString(R.string.setup_error));
            return;
        }

        tvStatus.setTextColor(Color.parseColor("#9e9e9e"));
        tvStatus.setText(R.string.setup_creating);

        ContainerManager manager = new ContainerManager(activity);
        for (Container container : manager.getContainers()) {
            if (CONTAINER_NAME.equals(container.getName())) {
                onContainerReady(container);
                return;
            }
        }

        try {
            JSONObject data = new JSONObject();
            data.put("name", CONTAINER_NAME);
            data.put("screenSize", "800x600");
            data.put("drives", DRIVES);
            data.put("wincomponents", Container.DEFAULT_WINCOMPONENTS);
            manager.createContainerAsync(data, this::onContainerReady);
        }
        catch (JSONException e) {
            failSetup(getString(R.string.setup_error));
        }
    }

    private void onContainerReady(@Nullable Container container) {
        if (!isAdded()) return;
        MainActivity activity = (MainActivity)getActivity();
        if (activity == null) return;

        if (container == null) {
            failSetup(getString(R.string.setup_error));
            return;
        }

        try {
            ensureGameConfig(activity, container);

            PreferenceManager.getDefaultSharedPreferences(activity).edit()
                .putBoolean("setup_completed", true)
                .apply();

            Intent intent = new Intent(activity, XServerDisplayActivity.class);
            intent.putExtra("container_id", container.id);
            intent.putExtra("shortcut_path", new File(container.getUserDir(), "Desktop/"+SHORTCUT_FILENAME).getPath());
            startActivity(intent);

            // Leave the custom menu behind the game screen.
            ((MainActivity)activity).showFragment(new MainMenuFragment());
        }
        catch (Exception e) {
            failSetup(getString(R.string.setup_error));
        }
    }

    /**
     * Keeps the container drives, the touch controls profile and the Undertale
     * shortcut aligned with the current layout. Idempotent, so it also migrates
     * containers/shortcuts created by older builds of this port.
     */
    public static void ensureGameConfig(MainActivity activity, Container container) throws JSONException {
        if (!DRIVES.equals(container.getDrives())) {
            container.setDrives(DRIVES);
            container.saveData();
        }
        ensureControlsProfile(activity);
        createShortcut(activity, container);
    }

    private static void ensureControlsProfile(MainActivity activity) {
        // Trigger the standard asset profiles copy (on first run) and make sure
        // the Undertale profile is present even when updating from an older install.
        new InputControlsManager(activity).getProfiles();
        File profileFile = ControlsProfile.getProfileFile(activity, CONTROLS_PROFILE_ID);
        if (!profileFile.isFile()) FileUtils.copy(activity, "inputcontrols/profiles/controls-"+CONTROLS_PROFILE_ID+".icp", profileFile);
    }

    private static File createShortcut(MainActivity activity, Container container) throws JSONException {
        File desktopDir = new File(container.getUserDir(), "Desktop");
        if (!desktopDir.isDirectory()) desktopDir.mkdirs();

        File iconDir = container.getIconsDir(SHORTCUT_ICON_SIZE);
        if (!iconDir.isDirectory()) iconDir.mkdirs();
        FileUtils.copy(activity, "shortcut_icons/undertale.png", new File(iconDir, "undertale.png"));

        File shortcutFile = new File(desktopDir, SHORTCUT_FILENAME);
        FileUtils.writeString(shortcutFile,
            "[Desktop Entry]\n" +
            "Type=Application\n" +
            "Name=Undertale\n" +
            "Exec=wine "+EXEC_PATH+"\n" +
            "Icon=undertale\n" +
            "StartupWMClass=UNDERTALE.exe\n" +
            "\n[Extra Data]\n" +
            "controlsProfile="+CONTROLS_PROFILE_ID+"\n" +
            "forceFullscreen=1\n"
        );
        return shortcutFile;
    }

    private void failSetup(String message) {
        setupRunning = false;
        if (btnStart != null) btnStart.setEnabled(true);
        if (btnCreateFolder != null) btnCreateFolder.setEnabled(true);
        if (tvStatus != null) {
            tvStatus.setTextColor(Color.parseColor("#FF5252"));
            tvStatus.setText(message);
        }
    }
}
