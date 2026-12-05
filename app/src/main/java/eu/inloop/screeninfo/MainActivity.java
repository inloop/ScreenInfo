package eu.inloop.screeninfo;

import android.graphics.Point;
import android.graphics.Rect;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.view.Display;
import android.view.View;
import android.widget.CheckBox;
import android.widget.TextView;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import java.util.Locale;

public class MainActivity
        extends AppCompatActivity {

    private static final int UI_ANIMATION_DELAY = 300;
    static final float CM_PER_INCH = 2.54f;

    private View mContentView;
    private boolean mVisible;
    private WindowInsetsControllerCompat mInsetsController;
    private Toolbar mToolbar;
    private View mRootView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Edge-to-edge also below API 35 (enforced from API 35), so that the insets are handled the
        // same way on all API levels by the listener below. Below API 35 the theme still draws the
        // colored status bar background over the padded area.
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);

        setContentView(R.layout.activity_main);

        mVisible = true;

        mInsetsController = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        mInsetsController.setSystemBarsBehavior(WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
        mInsetsController.hide(WindowInsetsCompat.Type.statusBars());
        updateStatusBarIcons(false);

        mContentView = findViewById(R.id.fullscreen_content);

        // The window is always edge-to-edge (see above). The measured area (WidthBox) avoids only
        // the visible system bars, so its size changes when the bars are shown or hidden (the same as
        // before edge-to-edge) and it covers the display cutout area. The info overlay additionally
        // avoids the cutout, so the texts are never hidden under it.
        mToolbar = findViewById(R.id.toolbar);
        setSupportActionBar(mToolbar);
        int toolbarHeight = mToolbar.getLayoutParams().height;
        mRootView = findViewById(R.id.root);
        View infoOverlay = findViewById(R.id.info_overlay);
        TextView modeState = findViewById(R.id.mode_state);
        ViewCompat.setOnApplyWindowInsetsListener(mRootView, (view, windowInsets) -> {
            Insets bars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            Insets cutout = windowInsets.getInsets(WindowInsetsCompat.Type.displayCutout());
            boolean toolbarShown = mToolbar.getVisibility() == View.VISIBLE;
            if (toolbarShown) {
                // the toolbar background extends under the status bar (and the cutout), its content
                // (the title) stays below them, the same as the window action bar did
                int toolbarTop = Math.max(bars.top, cutout.top);
                mToolbar.setPadding(0, toolbarTop, 0, 0);
                mToolbar.getLayoutParams().height = toolbarHeight + toolbarTop;
                mToolbar.requestLayout();
                view.setPadding(bars.left, 0, bars.right, bars.bottom);
            } else {
                view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            }
            Insets overlay = Insets.max(Insets.subtract(cutout, bars), Insets.NONE);
            infoOverlay.setPadding(overlay.left, toolbarShown ? 0 : overlay.top, overlay.right, overlay.bottom);
            modeState.setText(getModeStateText(windowInsets));
            return windowInsets;
        });

        mContentView.setOnClickListener(view -> toggle());

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.hide();
        }

        CheckBox toggleToolbar = findViewById(R.id.toggleToolbar);
        toggleToolbar.setChecked(false);
        toggleToolbar.setOnCheckedChangeListener((buttonView, isChecked) -> {
            ActionBar toolbarActionBar = getSupportActionBar();
            if (toolbarActionBar != null) {
                if (isChecked) {
                    toolbarActionBar.show();
                } else {
                    toolbarActionBar.hide();
                }
            }
            // the root padding depends on the toolbar visibility
            ViewCompat.requestApplyInsets(mRootView);
            updateStatusBarIcons(isChecked);
        });

        float density = getResources().getDisplayMetrics().density;
        TextView densityNumber = findViewById(R.id.densityNumber);
        densityNumber.setText(getString(R.string.density_number, Float.toString(density)));

        setRealDeviceSize();
    }

    @Override
    protected void onPostCreate(Bundle savedInstanceState) {
        super.onPostCreate(savedInstanceState);

        delayedHide();
    }

    /**
     * On API 35+ the status bar is transparent (enforced edge-to-edge): use dark icons over the light
     * content, light icons only when the colored toolbar is drawn behind the status bar.
     * Below API 35 the status bar keeps the theme's colorPrimaryDark and its default light icons.
     */
    private void updateStatusBarIcons(boolean toolbarShown) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
            mInsetsController.setAppearanceLightStatusBars(!toolbarShown);
        }
    }

    private int getModeStateText(WindowInsetsCompat insets) {
        boolean statusBarVisible = insets.isVisible(WindowInsetsCompat.Type.statusBars());
        boolean navigationBarVisible = insets.isVisible(WindowInsetsCompat.Type.navigationBars());
        if (statusBarVisible && navigationBarVisible) {
            return R.string.mode_state_bars_visible;
        } else if (statusBarVisible) {
            return R.string.mode_state_navigation_bar_hidden;
        } else if (navigationBarVisible) {
            return R.string.mode_state_status_bar_hidden;
        } else {
            return R.string.mode_state_bars_hidden;
        }
    }

    private void toggle() {
        if (mVisible) {
            hide();
        } else {
            show();
        }
    }

    private void hide() {
        mVisible = false;
        mHideHandler.postDelayed(mHidePart2Runnable, UI_ANIMATION_DELAY);
    }

    private final Runnable mHidePart2Runnable = () -> mInsetsController.hide(WindowInsetsCompat.Type.systemBars());

    private void show() {
        mInsetsController.show(WindowInsetsCompat.Type.systemBars());

        mVisible = true;

        mHideHandler.removeCallbacks(mHidePart2Runnable);
    }

    private final Handler mHideHandler = new Handler(Looper.getMainLooper());
    private final Runnable mHideRunnable = this::hide;

    private void delayedHide() {
        mHideHandler.removeCallbacks(mHideRunnable);
        mHideHandler.postDelayed(mHideRunnable, 200);
    }

    /**
     * Shows the physical diagonal of the whole display, including the system bars and the cutout.
     */
    private void setRealDeviceSize() {
        int widthPixels;
        int heightPixels;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Rect bounds = getWindowManager().getMaximumWindowMetrics().getBounds();
            widthPixels = bounds.width();
            heightPixels = bounds.height();
        } else {
            Point realSize = new Point();
            getRealDisplaySizeLegacy(realSize);
            widthPixels = realSize.x;
            heightPixels = realSize.y;
        }

        DisplayMetrics displayMetrics = getResources().getDisplayMetrics();
        double diagonalInches = Math.sqrt(Math.pow(widthPixels / displayMetrics.xdpi, 2) + Math.pow(heightPixels / displayMetrics.ydpi, 2));
        TextView diameter = findViewById(R.id.diagonal);
        diameter.setText(String.format(Locale.getDefault(), "~ %.1f\"  (%.1fcm)", diagonalInches, diagonalInches * CM_PER_INCH));

        setPanelPpi(Math.hypot(widthPixels, heightPixels), displayMetrics);
    }

    /**
     * Shows the pixel density of the panel at its native resolution, comparable with the "ppi" value
     * in device specifications. The system may render at a lower resolution than the panel has (e.g.
     * 1080x2410 on a 1280x2856 panel), and xdpi/ydpi then refer to the lower one. The largest display
     * mode gives the native resolution, the ratio of the diagonals gives the scale. The geometric mean
     * of xdpi and ydpi does not depend on the orientation (some devices do not swap them on rotation).
     * The result is approximate, as it relies on the xdpi/ydpi values reported by the manufacturer.
     */
    private void setPanelPpi(double realDiagonalPixels, DisplayMetrics displayMetrics) {
        double nativeDiagonalPixels = realDiagonalPixels;
        for (Display.Mode mode : getDisplayCompat().getSupportedModes()) {
            nativeDiagonalPixels = Math.max(nativeDiagonalPixels,
                    Math.hypot(mode.getPhysicalWidth(), mode.getPhysicalHeight()));
        }
        double ppi = Math.sqrt(displayMetrics.xdpi * displayMetrics.ydpi) * nativeDiagonalPixels / realDiagonalPixels;
        TextView panelPpi = findViewById(R.id.panelPpi);
        panelPpi.setText(getString(R.string.panel_ppi, Math.round(ppi)));
    }

    @SuppressWarnings("deprecation")
    private Display getDisplayCompat() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            return getDisplay();
        }
        return getWindowManager().getDefaultDisplay();
    }

    @SuppressWarnings("deprecation")
    private void getRealDisplaySizeLegacy(Point outSize) {
        getDisplayCompat().getRealSize(outSize);
    }
}
