package com.example;

import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private Database db;
    private long loggedInUserId = 1; // Starts on preseeded user ID 1 (Maria Veronica S. Alberto)
    private String currentScreen = "onboarding";

    private FrameLayout screenContainer;
    private BottomNavigationView bottomNav;

    // Local data structure for promotional marketplace
    private List<PromoPlan> promoPlans = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize SQLite helper
        db = new Database(this);

        // Bind core navigation elements
        screenContainer = findViewById(R.id.screen_container);
        bottomNav = findViewById(R.id.bottom_navigation);

        // Fill available marketplace programs
        initMarketplacePromos();

        // Setup Navigation Actions
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                navigateTo("home");
                return true;
            } else if (id == R.id.nav_analytics) {
                navigateTo("analytics");
                return true;
            } else if (id == R.id.nav_history) {
                navigateTo("history");
                return true;
            } else if (id == R.id.nav_marketplace) {
                navigateTo("marketplace");
                return true;
            } else if (id == R.id.nav_account) {
                navigateTo("account_settings");
                return true;
            }
            return false;
        });

        // Load onboarding flow initially
        navigateTo("onboarding");
    }

    private void initMarketplacePromos() {
        promoPlans.clear();
        promoPlans.add(new PromoPlan("Unli Data 599", "Unlimited mobile data for all sites and apps. No speed capping.", "Unlimited", 30, "Data", 599.0, true));
        promoPlans.add(new PromoPlan("All-In Surf 50", "2GB Data + Unli All-Net Texts + 60 mins Calls to all networks.", "2GB", 3, "Call & Text", 50.0, false));
        promoPlans.add(new PromoPlan("Magic Data 399", "24GB No Expiry Data for all sites. Use it until it's gone.", "24GB", 365, "Data", 399.0, true));
        promoPlans.add(new PromoPlan("Flash Deal: 5G Only", "10GB Data exclusive for 5G areas only. Extra fast speeds.", "10GB", 7, "Data", 149.0, false));
        promoPlans.add(new PromoPlan("Study Pack 99", "Special access to Zoom, Meet, and Canvas + 5GB general data.", "12GB", 7, "Data", 99.0, false));
    }

    // Dynamic routing engine
    private void navigateTo(String screenName) {
        currentScreen = screenName;

        // Toggle bottom tab navigation visibility
        boolean shouldShowNav = "home".equals(screenName) || "analytics".equals(screenName) || 
                                "history".equals(screenName) || "marketplace".equals(screenName) || 
                                "account_settings".equals(screenName);
        bottomNav.setVisibility(shouldShowNav ? View.VISIBLE : View.GONE);

        // Map tabs in bottom nav
        if (shouldShowNav) {
            bottomNav.getMenu().findItem(getCurrentNavMenuId(screenName)).setChecked(true);
        }

        // Inflate dynamic layout
        int layoutId = getResources().getIdentifier("screen_" + screenName, "layout", getPackageName());
        if (layoutId == 0) {
            Toast.makeText(this, "Layout screen not found: " + screenName, Toast.LENGTH_SHORT).show();
            return;
        }

        View view = getLayoutInflater().inflate(layoutId, screenContainer, false);
        screenContainer.removeAllViews();
        screenContainer.addView(view);

        // Bind layout views and SQL operations respectively
        switch (screenName) {
            case "onboarding":
                bindOnboarding(view);
                break;
            case "login":
                bindLogin(view);
                break;
            case "register":
                bindRegister(view);
                break;
            case "home":
                bindHome(view);
                break;
            case "analytics":
                bindAnalytics(view);
                break;
            case "history":
                bindHistory(view);
                break;
            case "marketplace":
                bindMarketplace(view);
                break;
            case "record_load":
                bindRecordLoad(view);
                break;
            case "notification_settings":
                bindNotificationSettings(view);
                break;
            case "account_settings":
                bindAccountSettings(view);
                break;
            case "admin_dashboard":
                bindAdminDashboard(view);
                break;
        }
    }

    private int getCurrentNavMenuId(String screenName) {
        switch (screenName) {
            case "home": return R.id.nav_home;
            case "analytics": return R.id.nav_analytics;
            case "history": return R.id.nav_history;
            case "marketplace": return R.id.nav_marketplace;
            default: return R.id.nav_account;
        }
    }

    // Onboarding Panel Links
    private void bindOnboarding(View v) {
        TextView skipBtn = v.findViewById(R.id.btn_skip);
        MaterialButton nextBtn = v.findViewById(R.id.btn_next_step);

        skipBtn.setOnClickListener(view -> navigateTo("login"));
        nextBtn.setOnClickListener(view -> navigateTo("register"));
    }

    // Login logic
    private void bindLogin(View v) {
        EditText phoneInput = v.findViewById(R.id.login_phone);
        EditText passInput = v.findViewById(R.id.login_password);
        TextView errorLabel = v.findViewById(R.id.login_error);
        MaterialButton btnSubmit = v.findViewById(R.id.btn_login_submit);
        TextView gotoSignup = v.findViewById(R.id.link_goto_signup);

        btnSubmit.setOnClickListener(view -> {
            String phone = phoneInput.getText().toString().trim();
            String password = passInput.getText().toString().trim();

            if (phone.isEmpty() || password.isEmpty()) {
                errorLabel.setText("Please enter all login credentials.");
                errorLabel.setVisibility(View.VISIBLE);
                return;
            }

            long userId = db.checkLogin(phone, password);
            if (userId != -1) {
                loggedInUserId = userId;
                errorLabel.setVisibility(View.GONE);
                Toast.makeText(this, "Welcome to LoadSense!", Toast.LENGTH_SHORT).show();
                navigateTo("home");
            } else {
                errorLabel.setText("Invalid phone number or password.");
                errorLabel.setVisibility(View.VISIBLE);
            }
        });

        gotoSignup.setOnClickListener(view -> navigateTo("register"));
    }

    // Register logical flow (OTP verification is bypassed)
    private void bindRegister(View v) {
        EditText nameInput = v.findViewById(R.id.register_name);
        EditText phoneInput = v.findViewById(R.id.register_phone);
        Spinner networkSpinner = v.findViewById(R.id.register_network);
        EditText passInput = v.findViewById(R.id.register_password);
        EditText balanceInput = v.findViewById(R.id.register_balance);
        TextView errorLabel = v.findViewById(R.id.register_error);
        MaterialButton btnSubmit = v.findViewById(R.id.btn_register_submit);
        TextView gotoLogin = v.findViewById(R.id.link_goto_login);

        // Setup dropdown
        String[] networks = {"Globe", "Smart", "DITO"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, networks);
        networkSpinner.setAdapter(adapter);

        btnSubmit.setOnClickListener(view -> {
            String name = nameInput.getText().toString().trim();
            String phone = phoneInput.getText().toString().trim();
            String password = passInput.getText().toString().trim();
            String balanceStr = balanceInput.getText().toString().trim();
            String network = networkSpinner.getSelectedItem().toString();

            if (name.isEmpty() || phone.isEmpty() || password.isEmpty() || balanceStr.isEmpty()) {
                errorLabel.setText("All registration fields are required.");
                errorLabel.setVisibility(View.VISIBLE);
                return;
            }

            double balance;
            try {
                balance = Double.parseDouble(balanceStr);
            } catch (Exception e) {
                errorLabel.setText("Please enter a valid starting balance.");
                errorLabel.setVisibility(View.VISIBLE);
                return;
            }

            boolean success = db.registerUser(name, phone, password, balance, network);
            if (success) {
                loggedInUserId = db.checkLogin(phone, password);
                errorLabel.setVisibility(View.GONE);
                Toast.makeText(this, "Successfully registered!", Toast.LENGTH_SHORT).show();
                navigateTo("home");
            } else {
                errorLabel.setText("Registration error. Phone number may already exist.");
                errorLabel.setVisibility(View.VISIBLE);
            }
        });

        gotoLogin.setOnClickListener(view -> navigateTo("login"));
    }

    // Dashboard Home Control
    private void bindHome(View v) {
        TextView userNameText = v.findViewById(R.id.home_welcome_user);
        TextView balanceText = v.findViewById(R.id.home_balance_text);
        TextView dataText = v.findViewById(R.id.home_data_left_text);
        TextView smsText = v.findViewById(R.id.home_sms_text);
        LinearLayout subsList = v.findViewById(R.id.home_subscriptions_list);
        MaterialButton btnTopup = v.findViewById(R.id.btn_topup_now);
        TextView viewInsights = v.findViewById(R.id.btn_view_insights);
        MaterialCardView avatarBlock = v.findViewById(R.id.home_avatar_admin);
        TextView avatarLetterText = v.findViewById(R.id.home_avatar_text);
        MaterialButton btnUpsell = v.findViewById(R.id.btn_upsell_add);

        // Pull details from SQLite
        Map<String, Object> user = db.getUserDetails(loggedInUserId);
        if (user.isEmpty()) {
            Toast.makeText(this, "Error fetching account details.", Toast.LENGTH_SHORT).show();
            navigateTo("login");
            return;
        }

        String nameFull = (String) user.get("name");
        String shortName = nameFull.contains(" ") ? nameFull.substring(0, nameFull.indexOf(" ")) : nameFull;
        userNameText.setText("Hello, " + shortName);

        // Set avatar initials
        if (!nameFull.isEmpty()) {
            avatarLetterText.setText(String.valueOf(nameFull.charAt(0)).toUpperCase());
        }

        double balance = (double) user.get("balance");
        balanceText.setText("₱ " + String.format(Locale.US, "%.2f", balance));

        double dataLeft = (double) user.get("data_left");
        dataText.setText(String.format(Locale.US, "%.1f GB", dataLeft));

        int smsUnli = (int) user.get("sms_unli");
        smsText.setText(smsUnli == 1 ? "Unlimited" : "No active bundle");

        // Click on Avatar enters Admin Console
        avatarBlock.setOnClickListener(view -> {
            Toast.makeText(this, "Entering platform admin panel...", Toast.LENGTH_SHORT).show();
            navigateTo("admin_dashboard");
        });

        viewInsights.setOnClickListener(view -> navigateTo("analytics"));
        btnTopup.setOnClickListener(view -> navigateTo("record_load"));

        // Render Active Subscriptions dynamically from SQLite load records
        List<Map<String, Object>> subs = db.getActiveSubscriptions(loggedInUserId);
        subsList.removeAllViews();

        if (subs.isEmpty()) {
            TextView noPromoLabel = new TextView(this);
            noPromoLabel.setText("No active network subscriptions. Subscribe in Marketplace or record load above.");
            noPromoLabel.setTextSize(12.0f);
            noPromoLabel.setTextColor(getResources().getColor(R.color.text_secondary));
            noPromoLabel.setPadding(12, 12, 12, 12);
            subsList.addView(noPromoLabel);
        } else {
            for (Map<String, Object> sub : subs) {
                View subRow = getLayoutInflater().inflate(R.layout.active_sub_item_row, subsList, false);

                TextView sTitle = subRow.findViewById(R.id.sub_title);
                TextView sDesc = subRow.findViewById(R.id.sub_desc);
                TextView sLim = subRow.findViewById(R.id.sub_limit);
                TextView sExp = subRow.findViewById(R.id.sub_expiry);

                sTitle.setText((String) sub.get("promo_name"));
                sDesc.setText((String) sub.get("description"));
                sLim.setText((String) sub.get("limit"));
                sExp.setText((String) sub.get("expiry_info"));

                subsList.addView(subRow);
            }
        }

        // Fast Upsell Button clicked (Add ₱29 special GIGA video deal)
        btnUpsell.setOnClickListener(view -> {
            String result = db.subscribeToPromo(loggedInUserId, "GIGA Video 29", "1.5GB + 1GB/Day Video", "2GB", 1, "Data", 29.0);
            if ("SUCCESS".equals(result)) {
                Toast.makeText(this, "Subscribed for ₱29.00! 2GB allocated.", Toast.LENGTH_LONG).show();
                bindHome(v); // Reload home state
            } else {
                Toast.makeText(this, result, Toast.LENGTH_LONG).show();
            }
        });
    }

    // Analytics Screen Clicks
    private void bindAnalytics(View v) {
        TextView btnBack = v.findViewById(R.id.analytics_btn_back);
        btnBack.setOnClickListener(view -> navigateTo("home"));

        TextView dailyTab = v.findViewById(R.id.tab_daily);
        TextView weeklyTab = v.findViewById(R.id.tab_weekly);
        TextView monthlyTab = v.findViewById(R.id.tab_monthly);

        dailyTab.setOnClickListener(view -> Toast.makeText(this, "Daily stats loaded.", Toast.LENGTH_SHORT).show());
        weeklyTab.setOnClickListener(view -> Toast.makeText(this, "Weekly stats loaded.", Toast.LENGTH_SHORT).show());
        monthlyTab.setOnClickListener(view -> Toast.makeText(this, "Monthly stats loaded.", Toast.LENGTH_SHORT).show());
    }

    // History log list & filters
    private void bindHistory(View v) {
        TextView btnBack = v.findViewById(R.id.history_btn_back);
        TextView btnExport = v.findViewById(R.id.history_btn_export);
        EditText searchBar = v.findViewById(R.id.history_search_input);

        TextView chipAll = v.findViewById(R.id.chip_filter_all);
        TextView chipTopup = v.findViewById(R.id.chip_filter_topup);
        TextView chipPromos = v.findViewById(R.id.chip_filter_promos);
        TextView chipRefunds = v.findViewById(R.id.chip_filter_refunds);

        LinearLayout listContainer = v.findViewById(R.id.history_transactions_container);

        btnBack.setOnClickListener(view -> navigateTo("home"));

        btnExport.setOnClickListener(view -> {
            Toast.makeText(this, "Exporting load_history.csv to storage successfully!", Toast.LENGTH_SHORT).show();
        });

        // Pull full transaction profile list
        List<Map<String, Object>> transactionsBase = db.getTransactions(loggedInUserId);
        renderTransactions(transactionsBase, listContainer, "");

        // Setup real time Search functional filters
        searchBar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                renderTransactions(transactionsBase, listContainer, s.toString().trim());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Category selections click handlers
        final String[] activeFilter = {"All"};
        chipAll.setOnClickListener(view -> {
            toggleChipSelection(chipAll, chipTopup, chipPromos, chipRefunds);
            activeFilter[0] = "All";
            filterAndRenderTransactions(transactionsBase, listContainer, activeFilter[0], searchBar.getText().toString());
        });

        chipTopup.setOnClickListener(view -> {
            toggleChipSelection(chipTopup, chipAll, chipPromos, chipRefunds);
            activeFilter[0] = "Load Top-up";
            filterAndRenderTransactions(transactionsBase, listContainer, activeFilter[0], searchBar.getText().toString());
        });

        chipPromos.setOnClickListener(view -> {
            toggleChipSelection(chipPromos, chipAll, chipTopup, chipRefunds);
            activeFilter[0] = "Promo Purchase";
            filterAndRenderTransactions(transactionsBase, listContainer, activeFilter[0], searchBar.getText().toString());
        });

        chipRefunds.setOnClickListener(view -> {
            toggleChipSelection(chipRefunds, chipAll, chipTopup, chipPromos);
            Toast.makeText(this, "No refunded entries in history.", Toast.LENGTH_SHORT).show();
            // Just render empty refunds
            listContainer.removeAllViews();
        });
    }

    private void toggleChipSelection(TextView selected, TextView r1, TextView r2, TextView r3) {
        selected.setTextColor(getResources().getColor(R.color.white));
        selected.setBackgroundColor(getResources().getColor(R.color.black));

        r1.setTextColor(getResources().getColor(R.color.text_primary));
        r1.setBackgroundColor(getResources().getColor(R.color.gray_light));

        r2.setTextColor(getResources().getColor(R.color.text_primary));
        r2.setBackgroundColor(getResources().getColor(R.color.gray_light));

        r3.setTextColor(getResources().getColor(R.color.text_primary));
        r3.setBackgroundColor(getResources().getColor(R.color.gray_light));
    }

    private void filterAndRenderTransactions(List<Map<String, Object>> baseList, LinearLayout container, String filterType, String searchQuery) {
        List<Map<String, Object>> filtered = new ArrayList<>();
        for (Map<String, Object> map : baseList) {
            String type = (String) map.get("type");
            if ("All".equals(filterType) || type.equalsIgnoreCase(filterType)) {
                filtered.add(map);
            }
        }
        renderTransactions(filtered, container, searchQuery);
    }

    private void renderTransactions(List<Map<String, Object>> txs, LinearLayout container, String searchQuery) {
        container.removeAllViews();
        boolean hasFilteredItems = false;

        for (Map<String, Object> map : txs) {
            String type = (String) map.get("type");
            String promoName = (String) map.get("promo_name");
            String source = (String) map.get("source");
            String date = (String) map.get("date");
            double amount = (double) map.get("amount");

            // search check
            if (!searchQuery.isEmpty()) {
                String searchMatch = (type + " " + promoName + " " + source + " " + date).toLowerCase();
                if (!searchMatch.contains(searchQuery.toLowerCase())) {
                    continue;
                }
            }

            hasFilteredItems = true;

            View txRow = getLayoutInflater().inflate(R.layout.transaction_item_row, container, false);
            TextView title = txRow.findViewById(R.id.tx_title);
            TextView desc = txRow.findViewById(R.id.tx_info);
            TextView dateText = txRow.findViewById(R.id.tx_date);
            TextView priceText = txRow.findViewById(R.id.tx_amount);
            TextView icon = txRow.findViewById(R.id.tx_icon);

            if ("Load Top-up".equals(type)) {
                icon.setText("📥");
                title.setText("Load Top-up");
                desc.setText(source);
                priceText.setText("+₱" + String.format(Locale.US, "%.2f", amount));
                priceText.setTextColor(getResources().getColor(R.color.green_active));
            } else {
                icon.setText("👜");
                title.setText(promoName);
                desc.setText(source);
                priceText.setText("-₱" + String.format(Locale.US, "%.2f", amount));
                priceText.setTextColor(getResources().getColor(R.color.text_primary));
            }

            dateText.setText(date);
            container.addView(txRow);
        }

        if (!hasFilteredItems) {
            TextView emptyLabel = new TextView(this);
            emptyLabel.setText("No transaction logs match search filters.");
            emptyLabel.setTextSize(12.0f);
            emptyLabel.setPadding(12, 12, 12, 12);
            emptyLabel.setTextColor(getResources().getColor(R.color.text_secondary));
            container.addView(emptyLabel);
        }
    }

    // Promo Marketplace
    private void bindMarketplace(View v) {
        EditText promoSearch = v.findViewById(R.id.market_search_input);
        TextView chipAll = v.findViewById(R.id.market_chip_all);
        TextView chipData = v.findViewById(R.id.market_chip_data);
        TextView chipCalls = v.findViewById(R.id.market_chip_calls);
        TextView chipRoaming = v.findViewById(R.id.market_chip_roaming);
        LinearLayout listContainer = v.findViewById(R.id.market_bundles_container);
        MaterialButton btnCustomBundle = v.findViewById(R.id.btn_custom_bundle);

        // recommended cards buy triggers (Quick subscribe)
        MaterialCardView recCard1 = v.findViewById(R.id.card_rec_1);
        MaterialCardView recCard2 = v.findViewById(R.id.card_rec_2);

        recCard1.setOnClickListener(view -> buyAndLogPromo(
                "GIGA VIDEO 299", "15GB + 1GB/Day Video", "15GB", 30, "Data", 299.0));

        recCard2.setOnClickListener(view -> buyAndLogPromo(
                "POWER PLAY 99", "8GB Gaming Pack", "8GB", 7, "Data", 99.0));

        // Render marketplace promos
        final String[] marketCategoryFilter = {"All"};
        renderPromoPlans(promoPlans, listContainer, marketCategoryFilter[0], "");

        // search query binding
        promoSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                renderPromoPlans(promoPlans, listContainer, marketCategoryFilter[0], s.toString().trim());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Filter chips setup
        chipAll.setOnClickListener(view -> {
            toggleMarketChips(chipAll, chipData, chipCalls, chipRoaming);
            marketCategoryFilter[0] = "All";
            renderPromoPlans(promoPlans, listContainer, marketCategoryFilter[0], promoSearch.getText().toString());
        });

        chipData.setOnClickListener(view -> {
            toggleMarketChips(chipData, chipAll, chipCalls, chipRoaming);
            marketCategoryFilter[0] = "Data";
            renderPromoPlans(promoPlans, listContainer, marketCategoryFilter[0], promoSearch.getText().toString());
        });

        chipCalls.setOnClickListener(view -> {
            toggleMarketChips(chipCalls, chipAll, chipData, chipRoaming);
            marketCategoryFilter[0] = "Call & Text";
            renderPromoPlans(promoPlans, listContainer, marketCategoryFilter[0], promoSearch.getText().toString());
        });

        chipRoaming.setOnClickListener(view -> {
            toggleMarketChips(chipRoaming, chipAll, chipData, chipCalls);
            marketCategoryFilter[0] = "Roaming";
            renderPromoPlans(promoPlans, listContainer, marketCategoryFilter[0], promoSearch.getText().toString());
        });

        // Slidable dialog window to calculate custom prices (Page 5: Custom Bundle)
        btnCustomBundle.setOnClickListener(view -> openCustomBundleCalculatorDialog());
    }

    private void toggleMarketChips(TextView selected, TextView r1, TextView r2, TextView r3) {
        selected.setTextColor(getResources().getColor(R.color.white));
        selected.setBackgroundColor(getResources().getColor(R.color.black));

        r1.setTextColor(getResources().getColor(R.color.text_primary));
        r1.setBackgroundColor(getResources().getColor(R.color.gray_light));

        r2.setTextColor(getResources().getColor(R.color.text_primary));
        r2.setBackgroundColor(getResources().getColor(R.color.gray_light));

        r3.setTextColor(getResources().getColor(R.color.text_primary));
        r3.setBackgroundColor(getResources().getColor(R.color.gray_light));
    }

    private void renderPromoPlans(List<PromoPlan> plans, LinearLayout container, String category, String searchQuery) {
        container.removeAllViews();
        boolean matchesFound = false;

        for (PromoPlan plan : plans) {
            // Category check
            if (!"All".equals(category) && !plan.category.equalsIgnoreCase(category)) {
                continue;
            }

            // Search query matches check
            if (!searchQuery.isEmpty()) {
                String fullSearchText = (plan.name + " " + plan.description + " " + plan.category).toLowerCase();
                if (!fullSearchText.contains(searchQuery.toLowerCase())) {
                    continue;
                }
            }

            matchesFound = true;

            View row = getLayoutInflater().inflate(R.layout.market_promo_item_row, container, false);
            TextView title = row.findViewById(R.id.p_item_title);
            TextView desc = row.findViewById(R.id.p_item_desc);
            TextView info = row.findViewById(R.id.p_item_info);
            TextView cost = row.findViewById(R.id.p_item_cost);
            TextView badge = row.findViewById(R.id.p_item_badge);
            MaterialButton subBtn = row.findViewById(R.id.p_item_sub_btn);

            title.setText(plan.name);
            desc.setText(plan.description);
            info.setText("📅 " + plan.durationDays + " Days  |  🧭 " + plan.dataLimit);
            cost.setText("₱" + String.format(Locale.US, "%.0f", plan.price));

            if (plan.isHot) {
                badge.setVisibility(View.VISIBLE);
                badge.setText("HOT");
            } else {
                badge.setVisibility(View.GONE);
            }

            subBtn.setOnClickListener(view -> buyAndLogPromo(
                plan.name, plan.description, plan.dataLimit, plan.durationDays, plan.category, plan.price));

            container.addView(row);
        }

        if (!matchesFound) {
            TextView noneLabel = new TextView(this);
            noneLabel.setText("No programs available in this category.");
            noneLabel.setPadding(12, 12, 12, 12);
            noneLabel.setTextSize(12.0f);
            noneLabel.setTextColor(getResources().getColor(R.color.text_secondary));
            container.addView(noneLabel);
        }
    }

    private void buyAndLogPromo(String name, String desc, String limit, int duration, String cat, double price) {
        new AlertDialog.Builder(this)
                .setTitle("Subscribe to Promo")
                .setMessage("Are you sure you want to subscribe to " + name + " for ₱" + price + "?")
                .setPositiveButton("Subscribe", (dialog, which) -> {
                    String result = db.subscribeToPromo(loggedInUserId, name, desc, limit, duration, cat, price);
                    if ("SUCCESS".equals(result)) {
                        Toast.makeText(this, "Subscription to " + name + " is successful!", Toast.LENGTH_LONG).show();
                        navigateTo("home"); // Returns back home to display balance update and subs layout
                    } else {
                        Toast.makeText(this, result, Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // Dynamic Sliding Dialog to bundle custom promos (Data GB + Calls mins + SMS bundle)
    private void openCustomBundleCalculatorDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dView = getLayoutInflater().inflate(R.layout.dialog_custom_bundle, null);
        builder.setView(dView);

        EditText etData = dView.findViewById(R.id.custom_data_gb);
        EditText etCalls = dView.findViewById(R.id.custom_calls_min);
        EditText etSms = dView.findViewById(R.id.custom_sms_count);
        Spinner spDuration = dView.findViewById(R.id.custom_duration_spinner);
        TextView tvSubtotal = dView.findViewById(R.id.custom_subtotal);

        // Populate duration spinner
        String[] durs = {"3 Days", "7 Days", "15 Days", "30 Days"};
        ArrayAdapter<String> simpleAdapt = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, durs);
        spDuration.setAdapter(simpleAdapt);

        // Reactive live cost calculator
        TextWatcher priceWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                calculateAndSetCustomPrice(etData, etCalls, etSms, spDuration, tvSubtotal);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        };

        etData.addTextChangedListener(priceWatcher);
        etCalls.addTextChangedListener(priceWatcher);
        etSms.addTextChangedListener(priceWatcher);

        spDuration.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                calculateAndSetCustomPrice(etData, etCalls, etSms, spDuration, tvSubtotal);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // Initialize Price Calculation
        calculateAndSetCustomPrice(etData, etCalls, etSms, spDuration, tvSubtotal);

        builder.setTitle("Create Custom Bundle")
                .setPositiveButton("Subscribe Now", (dialog, which) -> {
                    // Purchase flow execution
                    String dataStr = etData.getText().toString();
                    String callsStr = etCalls.getText().toString();
                    String smsStr = etSms.getText().toString();
                    String durText = spDuration.getSelectedItem().toString();

                    double dGb = dataStr.isEmpty() ? 0 : Double.parseDouble(dataStr);
                    double cMin = callsStr.isEmpty() ? 0 : Double.parseDouble(callsStr);
                    double sMsg = smsStr.isEmpty() ? 0 : Double.parseDouble(smsStr);
                    int dDays = durText.contains("30") ? 30 : (durText.contains("15") ? 15 : (durText.contains("7") ? 7 : 3));

                    double finalVal = calculateCustomPriceValue(dGb, cMin, sMsg, dDays);

                    String descString = String.format(Locale.US, "Custom Built Promo Plan: %.1fGB + %.0f mins Call + %.0f SMS Texts", dGb, cMin, sMsg);
                    String limitAlloc = String.format(Locale.US, "%.1fGB", dGb);

                    String result = db.subscribeToPromo(loggedInUserId, "Custom Combo Plan", descString, limitAlloc, dDays, "Data", finalVal);
                    if ("SUCCESS".equals(result)) {
                        Toast.makeText(this, "Custom Promo registered successfully for ₱" + finalVal + "!", Toast.LENGTH_LONG).show();
                        navigateTo("home");
                    } else {
                        Toast.makeText(this, result, Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton("Close", null);

        builder.show();
    }

    private void calculateAndSetCustomPrice(EditText data, EditText calls, EditText sms, Spinner dur, TextView priceTv) {
        String dataStr = data.getText().toString();
        String callsStr = calls.getText().toString();
        String smsStr = sms.getText().toString();
        String durText = dur.getSelectedItem().toString();

        double dGb = dataStr.isEmpty() ? 0 : Double.parseDouble(dataStr);
        double cMin = callsStr.isEmpty() ? 0 : Double.parseDouble(callsStr);
        double sMsg = smsStr.isEmpty() ? 0 : Double.parseDouble(smsStr);
        int days = durText.contains("30") ? 30 : (durText.contains("15") ? 15 : (durText.contains("7") ? 7 : 3));

        double finalCost = calculateCustomPriceValue(dGb, cMin, sMsg, days);
        priceTv.setText("Calculated Price: ₱" + String.format(Locale.US, "%.2f", finalCost));
    }

    private double calculateCustomPriceValue(double gb, double mins, double sms, int days) {
        // Formulated: 1GB = 10 php, 1Min Call = 3 php, 1Text = 0.5 php
        double base = (gb * 10.0) + (mins * 3.0) + (sms * 0.5);
        double multiplier = days == 30 ? 1.5 : (days == 15 ? 1.2 : (days == 7 ? 1.0 : 0.8));
        return Math.max(15.0, base * multiplier); // Minimum 15.0 pesos
    }

    // Top Up Form Screen (Page 6)
    private void bindRecordLoad(View v) {
        TextView btnBack = v.findViewById(R.id.record_btn_back);
        TextView btnCancel = v.findViewById(R.id.record_btn_cancel);
        EditText amountInput = v.findViewById(R.id.record_amount_input);
        Spinner netSpinner = v.findViewById(R.id.record_network_spinner);
        EditText dateInput = v.findViewById(R.id.record_date_text);
        EditText expiryInput = v.findViewById(R.id.record_expiry_text);
        EditText sourceInput = v.findViewById(R.id.record_source_input);
        MaterialButton btnSave = v.findViewById(R.id.btn_record_save);

        // Pre-sets Amount fill triggers
        MaterialButton preset50 = v.findViewById(R.id.btn_preset_50);
        MaterialButton preset100 = v.findViewById(R.id.btn_preset_100);
        MaterialButton preset200 = v.findViewById(R.id.btn_preset_200);
        MaterialButton preset500 = v.findViewById(R.id.btn_preset_500);

        preset50.setOnClickListener(view -> amountInput.setText("50.00"));
        preset100.setOnClickListener(view -> amountInput.setText("100.00"));
        preset200.setOnClickListener(view -> amountInput.setText("200.00"));
        preset500.setOnClickListener(view -> amountInput.setText("500.00"));

        // Setup dropdown
        String[] nets = {"Globe", "Smart", "DITO"};
        ArrayAdapter<String> spinAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, nets);
        netSpinner.setAdapter(spinAdapter);

        // Mock dates values set
        SimpleDateFormat sdf = new SimpleDateFormat("MMMM dd, yyyy", Locale.US);
        dateInput.setText(sdf.format(new Date()));

        dateInput.setOnClickListener(view -> {
            Toast.makeText(this, "Pick date dialog triggered (Simulated: set to Today).", Toast.LENGTH_SHORT).show();
            dateInput.setText(sdf.format(new Date()));
        });

        expiryInput.setOnClickListener(view -> {
            // Set 12 days in parent expiry matching mockups
            long expTime = System.currentTimeMillis() + (12L * 24 * 60 * 60 * 1000);
            expiryInput.setText(sdf.format(new Date(expTime)));
            Toast.makeText(this, "Set load expiry calendar selection (12 Days auto-added).", Toast.LENGTH_SHORT).show();
        });

        btnBack.setOnClickListener(view -> navigateTo("home"));
        btnCancel.setOnClickListener(view -> navigateTo("home"));

        // Click on submit top-up
        btnSave.setOnClickListener(view -> {
            String amtStr = amountInput.getText().toString();
            String network = netSpinner.getSelectedItem().toString();
            String date = dateInput.getText().toString();
            String expDate = expiryInput.getText().toString();
            String source = sourceInput.getText().toString().trim();

            if (amtStr.isEmpty() || source.isEmpty()) {
                Toast.makeText(this, "Amount and Top-up sources are required.", Toast.LENGTH_LONG).show();
                return;
            }

            double amount;
            try {
                amount = Double.parseDouble(amtStr);
            } catch (Exception e) {
                Toast.makeText(this, "Invalid loading amount entered.", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean done = db.recordLoad(loggedInUserId, amount, network, date, expDate, source);
            if (done) {
                Toast.makeText(this, "₱" + String.format(Locale.US, "%.2f", amount) + " Load Top-up Saved successfully!", Toast.LENGTH_LONG).show();
                navigateTo("home"); // returns back home to visualize updating balance
            } else {
                Toast.makeText(this, "Error inserting load record.", Toast.LENGTH_LONG).show();
            }
        });
    }

    // Account Preferences (Page 8)
    private void bindAccountSettings(View v) {
        TextView backBtn = v.findViewById(R.id.acc_btn_back);
        TextView nameTv = v.findViewById(R.id.acc_user_name);
        TextView phoneTv = v.findViewById(R.id.acc_user_number);
        TextView letterTv = v.findViewById(R.id.acc_avatar_letter);

        TextView chipGlobe = v.findViewById(R.id.chip_net_globe);
        TextView chipSmart = v.findViewById(R.id.chip_net_smart);
        TextView chipDito = v.findViewById(R.id.chip_net_dito);
        Switch syncSwitch = v.findViewById(R.id.sw_auto_sync);

        RelativeLayout rowNotification = v.findViewById(R.id.row_notification_settings);
        RelativeLayout rowExport = v.findViewById(R.id.row_data_export);
        RelativeLayout rowSecurity = v.findViewById(R.id.row_security_privacy);
        RelativeLayout rowHelp = v.findViewById(R.id.row_help_support);
        TextView btnSignOut = v.findViewById(R.id.btn_sign_out);

        backBtn.setOnClickListener(view -> navigateTo("home"));

        // Load DB User profile values
        Map<String, Object> user = db.getUserDetails(loggedInUserId);
        if (!user.isEmpty()) {
            String name = (String) user.get("name");
            nameTv.setText(name);
            phoneTv.setText((String) user.get("phone"));
            if (!name.isEmpty()) {
                letterTv.setText(String.valueOf(name.charAt(0)).toUpperCase());
            }

            // Sync switches
            syncSwitch.setChecked((int) user.get("auto_sync") == 1);

            // Network selection highlights
            String activeNetwork = (String) user.get("network");
            highlightNetworkChip(activeNetwork, chipGlobe, chipSmart, chipDito);
        }

        // Setup auto network selectors click actions
        chipGlobe.setOnClickListener(view -> {
            db.updateNetworkDetails(loggedInUserId, "Globe", syncSwitch.isChecked() ? 1 : 0);
            highlightNetworkChip("Globe", chipGlobe, chipSmart, chipDito);
            Toast.makeText(this, "Network switched to Globe API.", Toast.LENGTH_SHORT).show();
        });

        chipSmart.setOnClickListener(view -> {
            db.updateNetworkDetails(loggedInUserId, "Smart", syncSwitch.isChecked() ? 1 : 0);
            highlightNetworkChip("Smart", chipGlobe, chipSmart, chipDito);
            Toast.makeText(this, "Network switched to Smart API.", Toast.LENGTH_SHORT).show();
        });

        chipDito.setOnClickListener(view -> {
            db.updateNetworkDetails(loggedInUserId, "DITO", syncSwitch.isChecked() ? 1 : 0);
            highlightNetworkChip("DITO", chipGlobe, chipSmart, chipDito);
            Toast.makeText(this, "Network switched to DITO API.", Toast.LENGTH_SHORT).show();
        });

        syncSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            Map<String, Object> userD = db.getUserDetails(loggedInUserId);
            String uNet = (String) userD.get("network");
            db.updateNetworkDetails(loggedInUserId, uNet, isChecked ? 1 : 0);
        });

        // Preference Rows clicks integrations
        rowNotification.setOnClickListener(view -> navigateTo("notification_settings"));

        rowExport.setOnClickListener(view -> {
            Toast.makeText(this, "Export complete! load_history_" + loggedInUserId + ".csv saved.", Toast.LENGTH_LONG).show();
        });

        rowSecurity.setOnClickListener(view -> {
            new AlertDialog.Builder(this)
                    .setTitle("Security & Privacy")
                    .setMessage("Biometric and PIN login security features are active on this device.")
                    .setPositiveButton("OK", null)
                    .show();
        });

        rowHelp.setOnClickListener(view -> {
            new AlertDialog.Builder(this)
                    .setTitle("Help & Support (FAQ)")
                    .setMessage("LoadSense is designed for Batangas State University course projects in pre-paid telecommunication. Ensure local SQLite DB is active to run functions.")
                    .setPositiveButton("OK", null)
                    .show();
        });

        btnSignOut.setOnClickListener(view -> {
            Toast.makeText(this, "Successfully Signed Out.", Toast.LENGTH_SHORT).show();
            loggedInUserId = -1;
            navigateTo("login");
        });
    }

    private void highlightNetworkChip(String activeNet, TextView globe, TextView smart, TextView dito) {
        globe.setTextColor(getResources().getColor(R.color.text_primary));
        globe.setBackgroundColor(getResources().getColor(R.color.gray_light));

        smart.setTextColor(getResources().getColor(R.color.text_primary));
        smart.setBackgroundColor(getResources().getColor(R.color.gray_light));

        dito.setTextColor(getResources().getColor(R.color.text_primary));
        dito.setBackgroundColor(getResources().getColor(R.color.gray_light));

        if ("Globe".equalsIgnoreCase(activeNet)) {
            globe.setTextColor(getResources().getColor(R.color.white));
            globe.setBackgroundColor(getResources().getColor(R.color.black));
        } else if ("Smart".equalsIgnoreCase(activeNet)) {
            smart.setTextColor(getResources().getColor(R.color.white));
            smart.setBackgroundColor(getResources().getColor(R.color.black));
        } else if ("DITO".equalsIgnoreCase(activeNet)) {
            dito.setTextColor(getResources().getColor(R.color.white));
            dito.setBackgroundColor(getResources().getColor(R.color.black));
        }
    }

    // Notification Control Settings (Page 7)
    private void bindNotificationSettings(View v) {
        TextView btnBack = v.findViewById(R.id.notif_btn_back);
        Switch swReminders = v.findViewById(R.id.sw_expiry_reminders);
        Switch swAnalytics = v.findViewById(R.id.sw_analytics);
        Switch swPromos = v.findViewById(R.id.sw_promos);
        Switch swLowBal = v.findViewById(R.id.sw_low_bal);
        Switch swPush = v.findViewById(R.id.sw_push);
        Switch swSms = v.findViewById(R.id.sw_sms);

        LinearLayout lead48h = v.findViewById(R.id.lead_48h_btn);
        LinearLayout lead24h = v.findViewById(R.id.lead_24h_btn);
        LinearLayout lead1h = v.findViewById(R.id.lead_1h_btn);

        RadioButton rb48 = v.findViewById(R.id.rb_48h);
        RadioButton rb24 = v.findViewById(R.id.rb_24h);
        RadioButton rb1 = v.findViewById(R.id.rb_1h);

        MaterialButton btnSave = v.findViewById(R.id.btn_notif_save);

        btnBack.setOnClickListener(view -> navigateTo("account_settings"));

        // Setup lead indicators
        final int[] leadTimeHours = {24};

        lead48h.setOnClickListener(view -> {
            leadTimeHours[0] = 48;
            updateLeadUI(lead48h, lead24h, lead1h, rb48, rb24, rb1);
        });

        lead24h.setOnClickListener(view -> {
            leadTimeHours[0] = 24;
            updateLeadUI(lead24h, lead48h, lead1h, rb24, rb48, rb1);
        });

        lead1h.setOnClickListener(view -> {
            leadTimeHours[0] = 1;
            updateLeadUI(lead1h, lead48h, lead24h, rb1, rb48, rb24);
        });

        // Pull notifications DB state
        Map<String, Object> user = db.getUserDetails(loggedInUserId);
        if (!user.isEmpty()) {
            swReminders.setChecked((int) user.get("notif_reply") == 1);
            swAnalytics.setChecked((int) user.get("notif_analytics") == 1);
            swPromos.setChecked((int) user.get("notif_promos") == 1);
            swLowBal.setChecked((int) user.get("notif_low_bal") == 1);
            swPush.setChecked((int) user.get("notif_push") == 1);
            swSms.setChecked((int) user.get("notif_sms") == 1);

            int hours = (int) user.get("notif_lead");
            leadTimeHours[0] = hours;
            if (hours == 48) {
                updateLeadUI(lead48h, lead24h, lead1h, rb48, rb24, rb1);
            } else if (hours == 24) {
                updateLeadUI(lead24h, lead48h, lead1h, rb24, rb48, rb1);
            } else if (hours == 1) {
                updateLeadUI(lead1h, lead48h, lead24h, rb1, rb48, rb24);
            }
        }

        btnSave.setOnClickListener(view -> {
            boolean done = db.updateNotificationSettings(
                    loggedInUserId,
                    swReminders.isChecked() ? 1 : 0,
                    leadTimeHours[0],
                    swAnalytics.isChecked() ? 1 : 0,
                    swPromos.isChecked() ? 1 : 0,
                    swLowBal.isChecked() ? 1 : 0,
                    swPush.isChecked() ? 1 : 0,
                    swSms.isChecked() ? 1 : 0
            );

            if (done) {
                Toast.makeText(this, "Notification preferences stored successfully!", Toast.LENGTH_SHORT).show();
                navigateTo("account_settings");
            } else {
                Toast.makeText(this, "Database error saving settings.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateLeadUI(LinearLayout selected, LinearLayout r1, LinearLayout r2, RadioButton sRb, RadioButton rRb1, RadioButton rRb2) {
        selected.setBackgroundColor(getResources().getColor(R.color.white));
        selected.setBackground(getResources().getDrawable(R.drawable.ic_launcher_background));
        selected.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xffeaeeff));

        r1.setBackgroundColor(getResources().getColor(R.color.gray_light));
        r1.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xfff5f0eb));

        r2.setBackgroundColor(getResources().getColor(R.color.gray_light));
        r2.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xfff5f0eb));

        sRb.setChecked(true);
        rRb1.setChecked(false);
        rRb2.setChecked(false);
    }

    // Admin Panel (Page 9)
    private void bindAdminDashboard(View v) {
        TextView backBtn = v.findViewById(R.id.admin_btn_back);
        TextView statUsers = v.findViewById(R.id.admin_stat_users);
        TextView statTopup = v.findViewById(R.id.admin_stat_topups);
        TextView statClicks = v.findViewById(R.id.admin_stat_clicks);
        TextView statAvgExp = v.findViewById(R.id.admin_stat_avg_expiry);
        LinearLayout campaignsContainer = v.findViewById(R.id.admin_campaigns_container);
        TextView addCampaignBtn = v.findViewById(R.id.admin_btn_add_campaign);
        MaterialButton btnExport = v.findViewById(R.id.btn_export_admin_report);
        MaterialButton btnViewAllActions = v.findViewById(R.id.btn_view_all_activity);

        backBtn.setOnClickListener(view -> navigateTo("home"));

        // Load SQL Admin analytics overview
        Map<String, Object> stats = db.getAdminStats();
        statUsers.setText(String.format(Locale.US, "%,d", (Integer) stats.get("active_users")));

        double baseTopups = (Double) stats.get("total_topup");
        statTopup.setText(String.format(Locale.US, "₱%.1fk", baseTopups / 1000.0));

        statClicks.setText(String.valueOf(stats.get("promo_clicks")));
        statAvgExp.setText(String.valueOf(stats.get("avg_expiry")) + "d");

        // Load active campaigns list
        renderAdminCampaigns(campaignsContainer);

        addCampaignBtn.setOnClickListener(view -> openAddCampaignDialog(campaignsContainer));

        btnExport.setOnClickListener(view -> {
            Toast.makeText(this, "Generated system network report. Sending to Veronica A. admin inbox.", Toast.LENGTH_LONG).show();
        });

        btnViewAllActions.setOnClickListener(view -> {
            Toast.makeText(this, "Showing all 128 transaction logs.", Toast.LENGTH_SHORT).show();
        });
    }

    private void renderAdminCampaigns(LinearLayout container) {
        container.removeAllViews();
        List<Map<String, Object>> camps = db.getCampaigns();

        for (Map<String, Object> c : camps) {
            View row = getLayoutInflater().inflate(R.layout.admin_campaign_item_row, container, false);

            TextView title = row.findViewById(R.id.camp_name);
            TextView details = row.findViewById(R.id.camp_reach_conv);
            TextView btnEdit = row.findViewById(R.id.camp_edit_btn);

            long id = (long) c.get("id");
            String name = (String) c.get("name");
            String reach = (String) c.get("reach");
            String conv = (String) c.get("conversion");

            title.setText(name);
            details.setText(reach + " Reach  •  " + conv + " Conv.");

            btnEdit.setOnClickListener(view -> openEditCampaignDialog(id, name, reach, conv, container));

            container.addView(row);
        }
    }

    private void openEditCampaignDialog(long campId, String name, String reach, String conversion, LinearLayout container) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_edit_campaign, null);
        builder.setView(dialogView);

        EditText etName = dialogView.findViewById(R.id.edit_camp_name);
        EditText etReach = dialogView.findViewById(R.id.edit_camp_reach);
        EditText etConv = dialogView.findViewById(R.id.edit_camp_conv);

        etName.setText(name);
        etReach.setText(reach);
        etConv.setText(conversion);

        builder.setTitle("Modify Operational Campaign")
                .setPositiveButton("Save Changes", (dialog, which) -> {
                    String nName = etName.getText().toString().trim();
                    String nReach = etReach.getText().toString().trim();
                    String nConv = etConv.getText().toString().trim();

                    if (!nName.isEmpty() && !nReach.isEmpty() && !nConv.isEmpty()) {
                        db.updateCampaign(campId, nName, nReach, nConv);
                        Toast.makeText(MainActivity.this, "Campaign details updated!", Toast.LENGTH_SHORT).show();
                        renderAdminCampaigns(container);
                    } else {
                        Toast.makeText(MainActivity.this, "Failed. Details cannot be empty.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Delete", (dialog, which) -> {
                    // Quick implementation delete option
                    db.getWritableDatabase().delete(Database.TABLE_CAMPAIGNS, Database.COL_CAMP_ID + "=?", new String[]{String.valueOf(campId)});
                    Toast.makeText(MainActivity.this, "Campaign deleted.", Toast.LENGTH_SHORT).show();
                    renderAdminCampaigns(container);
                })
                .setNeutralButton("Cancel", null);

        builder.show();
    }

    private void openAddCampaignDialog(LinearLayout container) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_edit_campaign, null);
        builder.setView(dialogView);

        EditText etName = dialogView.findViewById(R.id.edit_camp_name);
        EditText etReach = dialogView.findViewById(R.id.edit_camp_reach);
        EditText etConv = dialogView.findViewById(R.id.edit_camp_conv);

        // Pre-fill placeholder
        etReach.setText("1.0k");
        etConv.setText("10.0%");

        builder.setTitle("New Campaign Campaign")
                .setPositiveButton("Create", (dialog, id) -> {
                    String nName = etName.getText().toString().trim();
                    String nReach = etReach.getText().toString().trim();
                    String nConv = etConv.getText().toString().trim();

                    if (!nName.isEmpty() && !nReach.isEmpty() && !nConv.isEmpty()) {
                        db.addCampaign(nName, nReach, nConv);
                        Toast.makeText(MainActivity.this, "Successfully registered campaign!", Toast.LENGTH_SHORT).show();
                        renderAdminCampaigns(container);
                    } else {
                        Toast.makeText(MainActivity.this, "Inputs are empty. Cancelled.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null);

        builder.show();
    }

    // Data holder class for static marketplace profiles
    static class PromoPlan {
        String name;
        String description;
        String dataLimit;
        int durationDays;
        String category;
        double price;
        boolean isHot;

        PromoPlan(String name, String description, String dataLimit, int durationDays, String category, double price, boolean isHot) {
            this.name = name;
            this.description = description;
            this.dataLimit = dataLimit;
            this.durationDays = durationDays;
            this.category = category;
            this.price = price;
            this.isHot = isHot;
        }
    }
}
