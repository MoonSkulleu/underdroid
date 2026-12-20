package com.moonskulleu.underdroid;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Bundle;
import android.view.MenuItem;

import androidx.annotation.IntRange;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.preference.PreferenceManager;

import com.google.android.material.navigation.NavigationView;
import com.moonskulleu.underdroid.container.Container;
import com.moonskulleu.underdroid.container.ContainerManager;
import com.moonskulleu.underdroid.contentdialog.AboutDialog;
import com.moonskulleu.underdroid.core.AppUtils;
import com.moonskulleu.underdroid.core.Callback;
import com.moonskulleu.underdroid.core.LocaleHelper;
import com.moonskulleu.underdroid.core.PreloaderDialog;
import com.moonskulleu.underdroid.xenvironment.RootFSInstaller;

import java.io.File;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {
    public static final boolean DEBUG_MODE = false; // FIXME change to false
    public static final @IntRange(from = 1, to = 19) byte CONTAINER_PATTERN_COMPRESSION_LEVEL = 9;
    public static final byte PERMISSION_WRITE_EXTERNAL_STORAGE_REQUEST_CODE = 1;
    public static final byte OPEN_FILE_REQUEST_CODE = 2;
    public static final byte EDIT_INPUT_CONTROLS_REQUEST_CODE = 3;
    public static final byte OPEN_DIRECTORY_REQUEST_CODE = 4;
    private DrawerLayout drawerLayout;
    public final PreloaderDialog preloaderDialog = new PreloaderDialog(this);
    private boolean editInputControls = false;
    private int selectedProfileId;
    private Callback<Uri> openFileCallback;
    private SharedPreferences preferences;
    private Fragment currentFragment;
    private boolean openedFromGame = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        AppUtils.setActivityTheme(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.main_activity);

        drawerLayout = findViewById(R.id.DrawerLayout);
        // The Winlator navigation menu is disabled in this port: only the
        // custom menu (MainMenuFragment) and Settings are reachable.
        drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED);
        NavigationView navigationView = findViewById(R.id.NavigationView);
        navigationView.setNavigationItemSelectedListener(this);

        setSupportActionBar(findViewById(R.id.Toolbar));
        ActionBar actionBar = getSupportActionBar();
        actionBar.setDisplayHomeAsUpEnabled(false);

        preferences = PreferenceManager.getDefaultSharedPreferences(this);

        Intent intent = getIntent();
        editInputControls = intent.getBooleanExtra("edit_input_controls", false);
        openedFromGame = intent.getBooleanExtra("open_settings", false);

        // Ask for every permission as soon as the app opens - but never when
        // Settings was opened over the running game: the async callback would
        // either finish() this activity (closing Settings right away) or
        // re-launch the game on top of it (singleTask brings it to front),
        // which made the screen flash and return to the game.
        boolean waitingForPermissions = !openedFromGame && requestAppPermissions();

        if (editInputControls) {
            selectedProfileId = intent.getIntExtra("selected_profile_id", 0);
            showFragment(new InputControlsFragment(selectedProfileId));
        }
        else if (!preferences.getBoolean("setup_completed", false)) {
            // First-run setup screen: it owns the system files installation.
            showFragment(new SetupFragment());
        }
        else if (openedFromGame) {
            // Settings opened from the in-game side menu: no auto-launch here.
            showFragment(new SettingsFragment());
        }
        else {
            // Custom menu behind the game; Undertale starts right away.
            showFragment(new MainMenuFragment());
            if (!waitingForPermissions) launchGameWhenReady();
        }
    }

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LocaleHelper.setSystemLocale(newBase));
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_WRITE_EXTERNAL_STORAGE_REQUEST_CODE) {
            // Settings opened from the game: never finish() here nor start the
            // game again - just keep the Settings screen open.
            if (openedFromGame) return;
            boolean storageGranted = ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
            if (storageGranted) {
                if (preferences.getBoolean("setup_completed", false)) launchGameWhenReady();
                else if (currentFragment instanceof SetupFragment) ((SetupFragment)currentFragment).refreshStatus();
            }
            else finish();
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == MainActivity.OPEN_FILE_REQUEST_CODE && resultCode == Activity.RESULT_OK) {
            if (openFileCallback != null) {
                openFileCallback.call(data.getData());
                openFileCallback = null;
            }
        }
    }

    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        if ((newConfig.orientation == Configuration.ORIENTATION_LANDSCAPE ||
            newConfig.orientation == Configuration.ORIENTATION_PORTRAIT) && currentFragment instanceof BaseFileManagerFragment) {
            ((BaseFileManagerFragment)currentFragment).onOrientationChanged();
        }
    }

    @Override
    public void onBackPressed() {
        if (editInputControls) {
            setResult(RESULT_OK);
            finish();
            return;
        }

        if (currentFragment != null && currentFragment.isVisible() && currentFragment instanceof BaseFileManagerFragment) {
            BaseFileManagerFragment fileManagerFragment = (BaseFileManagerFragment)currentFragment;
            if (fileManagerFragment.onBackPressed()) return;
        }

        if (currentFragment instanceof SettingsFragment) {
            // Settings opened from the game go straight back to the game.
            if (openedFromGame) finish();
            else showFragment(new MainMenuFragment());
            return;
        }

        // Custom menu / setup screen: close the whole app.
        finish();
    }

    public void setOpenFileCallback(Callback<Uri> openFileCallback) {
        this.openFileCallback = openFileCallback;
    }

    private boolean requestAppPermissions() {
        ArrayList<String> permissions = new ArrayList<>();
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            permissions.add(Manifest.permission.WRITE_EXTERNAL_STORAGE);
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            permissions.add(Manifest.permission.READ_EXTERNAL_STORAGE);
        }
        if (android.os.Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            permissions.add(Manifest.permission.POST_NOTIFICATIONS);
        }

        if (permissions.isEmpty()) return false;
        ActivityCompat.requestPermissions(this, permissions.toArray(new String[0]), PERMISSION_WRITE_EXTERNAL_STORAGE_REQUEST_CODE);
        return true;
    }

    /** Waits for the system files (if an update is pending) and starts Undertale. */
    private void launchGameWhenReady() {
        RootFSInstaller.installIfNeeded(this, () -> {
            if (!launchUndertale()) showFragment(new SetupFragment());
        });
    }

    /** Called by the custom menu's Play button. */
    public void playUndertale() {
        launchGameWhenReady();
    }

    /** Ensures the container/shortcut are up to date and starts the only game of this port. */
    private boolean launchUndertale() {
        ContainerManager manager = new ContainerManager(this);
        Container container = null;
        for (Container c : manager.getContainers()) {
            if ("UnderDroid".equals(c.getName())) {
                container = c;
                break;
            }
        }
        if (container == null) return false;

        try {
            SetupFragment.ensureGameConfig(this, container);
        }
        catch (Exception e) {}

        File shortcutFile = new File(container.getUserDir(), "Desktop/Undertale.desktop");
        if (!shortcutFile.isFile()) return false;

        Intent intent = new Intent(this, XServerDisplayActivity.class);
        intent.putExtra("container_id", container.id);
        intent.putExtra("shortcut_path", shortcutFile.getPath());
        startActivity(intent);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem menuItem) {
        int itemId = menuItem.getItemId();
        if (itemId == R.id.menu_item_add ||
            itemId == R.id.menu_item_home ||
            itemId == R.id.menu_item_view_style ||
            itemId == R.id.menu_item_new_folder) {
            return super.onOptionsItemSelected(menuItem);
        }
        else {
            if (editInputControls) {
                setResult(RESULT_OK);
                finish();
            }
            // The Winlator drawer menu is locked: nothing else to open here.
            return true;
        }
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        if (fragmentManager.getBackStackEntryCount() > 0) {
            fragmentManager.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
        }

        switch (item.getItemId()) {
            case R.id.menu_item_shortcuts:
                preferences.edit().putBoolean("show_shortcuts_first", true).apply();
                showFragment(new ShortcutsFragment());
                break;
            case R.id.menu_item_containers:
                preferences.edit().putBoolean("show_shortcuts_first", false).apply();
                showFragment(new ContainersFragment());
                break;
            case R.id.menu_item_input_controls:
                showFragment(new InputControlsFragment(selectedProfileId));
                break;
            case R.id.menu_item_settings:
                showFragment(new SettingsFragment());
                break;
            case R.id.menu_item_about:
                (new AboutDialog(this)).show();
                break;
        }
        return true;
    }

    public void showFragment(Fragment fragment) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        fragmentManager.beginTransaction()
            .replace(R.id.FLFragmentContainer, fragment)
            .commit();

        drawerLayout.closeDrawer(GravityCompat.START);
        currentFragment = fragment;
    }
}