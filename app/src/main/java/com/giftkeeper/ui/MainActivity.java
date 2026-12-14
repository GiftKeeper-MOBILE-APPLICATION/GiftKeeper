package com.giftkeeper.ui;

import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.constraintlayout.widget.ConstraintSet;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;
import com.giftkeeper.GiftKeeperApp;
import com.giftkeeper.R;
import java.util.List;

public final class MainActivity extends FragmentActivity {
    private static final String[] TABS = {"首页", "通讯录", "发现", "用户中心"};
    private static final int[] ROUTES = {Pages.HOME, Pages.CONTACTS, Pages.DISCOVER, Pages.CENTER};
    private final Button[] buttons = new Button[TABS.length];
    private LinearLayout navigation;
    private int selectedTab;
    private long pendingContact;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        ConstraintLayout root = new ConstraintLayout(this);
        root.setBackgroundColor(Ui.BACKGROUND);
        if (Build.VERSION.SDK_INT >= 29) root.setForceDarkAllowed(false);
        FrameLayout content = new FrameLayout(this);
        content.setId(R.id.page);
        navigation = new LinearLayout(this);
        navigation.setId(View.generateViewId());
        navigation.setGravity(Gravity.CENTER_VERTICAL);
        navigation.setPadding(Ui.dp(this, 7), Ui.dp(this, 5), Ui.dp(this, 7), Ui.dp(this, 5));
        navigation.setBackgroundColor(Ui.SURFACE);
        for (int i = 0; i < TABS.length; i++) {
            if (i == 2) addAssistantEntry();
            int route = ROUTES[i];
            buttons[i] = Ui.button(this, TABS[i], false, () -> tab(route));
            buttons[i].setSingleLine(true);
            buttons[i].setHorizontallyScrolling(false);
            buttons[i].setAutoSizeTextTypeUniformWithConfiguration(9, 14, 1, TypedValue.COMPLEX_UNIT_SP);
            navigation.addView(buttons[i], new LinearLayout.LayoutParams(0, Ui.dp(this, 50), 1));
        }
        root.addView(content, new ConstraintLayout.LayoutParams(0, 0));
        root.addView(navigation, new ConstraintLayout.LayoutParams(0, -2));
        ConstraintSet layout = new ConstraintSet();
        layout.clone(root);
        layout.connect(content.getId(), ConstraintSet.TOP, ConstraintSet.PARENT_ID, ConstraintSet.TOP);
        layout.connect(content.getId(), ConstraintSet.BOTTOM, navigation.getId(), ConstraintSet.TOP);
        layout.connect(navigation.getId(), ConstraintSet.BOTTOM, ConstraintSet.PARENT_ID, ConstraintSet.BOTTOM);
        for (View view : new View[]{content, navigation}) {
            layout.connect(view.getId(), ConstraintSet.START, ConstraintSet.PARENT_ID, ConstraintSet.START);
            layout.connect(view.getId(), ConstraintSet.END, ConstraintSet.PARENT_ID, ConstraintSet.END);
        }
        layout.applyTo(root);
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout());
            Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
            view.setPadding(bars.left, bars.top, bars.right, Math.max(bars.bottom, ime.bottom));
            return WindowInsetsCompat.CONSUMED;
        });
        setContentView(root);
        WindowCompat.getInsetsController(getWindow(), root).setAppearanceLightNavigationBars(true);
        FragmentManager manager = getSupportFragmentManager();
        manager.addOnBackStackChangedListener(() -> navigation.post(this::updateNavigation));
        if (state == null) {
            tab(Pages.HOME);
            pendingContact = contactFrom(getIntent());
        } else {
            selectedTab = state.getInt("tab");
            pendingContact = state.getLong("pendingContact");
            updateNavigation();
        }
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        state.putInt("tab", selectedTab);
        state.putLong("pendingContact", pendingContact);
        super.onSaveInstanceState(state);
    }

    @Override protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        pendingContact = contactFrom(intent);
        routeNotification();
    }

    @Override protected void onResumeFragments() {
        super.onResumeFragments();
        ((GiftKeeperApp) getApplication()).refreshClock();
        routeNotification();
    }

    private void routeNotification() {
        if (pendingContact == 0 || getSupportFragmentManager().isStateSaved()) return;
        long id = pendingContact;
        pendingContact = 0;
        tab(Pages.HOME);
        detail(id, false);
    }

    private static long contactFrom(Intent intent) {
        Uri uri = intent.getData();
        if (uri == null || !"giftkeeper".equals(uri.getScheme()) || !"reminder".equals(uri.getHost())) return 0;
        List<String> segments = uri.getPathSegments();
        if (segments.isEmpty()) return 0;
        try {
            return Math.max(0, Long.parseLong(segments.get(0)));
        } catch (NumberFormatException invalid) {
            return 0;
        }
    }

    void tab(int route) {
        FragmentManager manager = getSupportFragmentManager();
        manager.popBackStackImmediate(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
        for (int i = 0; i < ROUTES.length; i++) if (ROUTES[i] == route) selectedTab = i;
        manager.beginTransaction().setReorderingAllowed(true)
                .replace(R.id.page, Pages.page(route, 0, false)).commit();
        updateNavigation();
    }

    void detail(long contactId, boolean showWishes) { open(Pages.DETAIL, contactId, showWishes); }
    void edit(long contactId) { open(Pages.EDIT, contactId, false); }
    void feature(int route, long contactId) { open(route, contactId, false); }
    void post(String id) { push(Pages.forPost(Pages.POST, id)); }
    void chooseRecipient(String id) { push(Pages.forPost(Pages.RECIPIENTS, id)); }
    void back() { getOnBackPressedDispatcher().onBackPressed(); }

    private void open(int route, long contactId, boolean showWishes) {
        push(Pages.page(route, contactId, showWishes));
    }

    private void push(Pages destination) {
        getSupportFragmentManager().beginTransaction().setReorderingAllowed(true)
                .replace(R.id.page, destination)
                .addToBackStack(null).commit();
    }

    private void addAssistantEntry() {
        ImageButton quick = Ui.iconButton(this, R.drawable.ic_help, "礼物智能推荐助手", Ui.ACCENT,
                () -> feature(Pages.ASSISTANT, 0));
        LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) quick.getLayoutParams();
        params.setMarginStart(Ui.dp(this, 4));
        params.setMarginEnd(Ui.dp(this, 4));
        navigation.addView(quick, params);
    }

    private void updateNavigation() {
        navigation.setVisibility(getSupportFragmentManager().getBackStackEntryCount() == 0
                ? View.VISIBLE : View.GONE);
        for (int i = 0; i < buttons.length; i++) {
            boolean selected = i == selectedTab;
            buttons[i].setSelected(selected);
            Ui.font(buttons[i], selected);
            buttons[i].setTextColor(selected ? Ui.INK_ORANGE : Ui.SECONDARY);
            buttons[i].setBackground(Ui.ripple(this, selected ? Ui.LINEN : Color.TRANSPARENT, 18));
            buttons[i].setPadding(0, Ui.dp(this, 7), 0, Ui.dp(this, 7));
        }
    }
}
