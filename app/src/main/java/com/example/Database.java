package com.example;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Database extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "loadsense_db";
    private static final int DATABASE_VERSION = 2;
    private static final String TAG = "DatabaseHelper";

    // Table names
    public static final String TABLE_USERS = "users";
    public static final String TABLE_TRANSACTIONS = "transactions";
    public static final String TABLE_SUBSCRIPTIONS = "active_subscriptions";
    public static final String TABLE_CAMPAIGNS = "admin_campaigns";

    // Users Columns
    public static final String COL_USER_ID = "id";
    public static final String COL_USER_NAME = "name";
    public static final String COL_USER_PHONE = "phone";
    public static final String COL_USER_PASSWORD = "password";
    public static final String COL_USER_BALANCE = "balance";
    public static final String COL_USER_DATA_LEFT = "data_left_gb";
    public static final String COL_USER_SMS_UNLI = "sms_unli"; // 0 = False, 1 = True
    public static final String COL_USER_NETWORK = "network_provider"; // Globe, Smart, DITO
    public static final String COL_USER_AUTO_SYNC = "auto_sync_status"; // 0 or 1
    // Notification Settings
    public static final String COL_USER_NOTIF_REPLY = "notif_expiry_reminders"; // 0 or 1
    public static final String COL_USER_NOTIF_LEAD = "notif_lead_time_hours"; // 1, 24, 48
    public static final String COL_USER_NOTIF_ANALYTICS = "notif_usage_analytics"; // 0 or 1
    public static final String COL_USER_NOTIF_PROMOS = "notif_promo_suggestions"; // 0 or 1
    public static final String COL_USER_NOTIF_LOW_BAL = "notif_low_balance"; // 0 or 1
    public static final String COL_USER_NOTIF_PUSH = "notif_push_channels"; // 0 or 1
    public static final String COL_USER_NOTIF_SMS = "notif_sms_channels"; // 0 or 1

    // Transactions Columns
    public static final String COL_TX_ID = "id";
    public static final String COL_TX_USER_ID = "user_id";
    public static final String COL_TX_TYPE = "type"; // "Load Top-up" or "Promo Purchase"
    public static final String COL_TX_AMOUNT = "amount";
    public static final String COL_TX_PROVIDER = "provider";
    public static final String COL_TX_DATE = "date"; // "October 24, 2023" / "Nov 24, 10:30 AM"
    public static final String COL_TX_EXPIRY_DATE = "expiry_date"; // e.g. Oct 28
    public static final String COL_TX_SOURCE = "source"; // "GCash", "Retailer", "7-Eleven" etc.
    public static final String COL_TX_PROMO_NAME = "promo_name";

    // Subscriptions Columns
    public static final String COL_SUB_ID = "id";
    public static final String COL_SUB_USER_ID = "user_id";
    public static final String COL_SUB_PROMO_NAME = "promo_name";
    public static final String COL_SUB_DESCRIPTION = "description";
    public static final String COL_SUB_LIMIT = "data_limit"; // e.g. "2.1GB / 5GB", "Unlimited"
    public static final String COL_SUB_EXPIRY_INFO = "expiry_info"; // "Expiring in 4h", "Expires Oct 28"
    public static final String COL_SUB_CATEGORY = "category"; // "Data", "Unli Call & Text", etc.
    public static final String COL_SUB_PRICE = "price";
    public static final String COL_SUB_ACTIVE = "active"; // 0 or 1

    // Admin Campaigns Columns
    public static final String COL_CAMP_ID = "id";
    public static final String COL_CAMP_NAME = "name";
    public static final String COL_CAMP_REACH = "reach";
    public static final String COL_CAMP_CONV = "conversion_rate";

    // Constructor
    public Database(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        Log.i(TAG, "Creating LoadSense database tables.");

        // 1. Create Users Table
        String createUsersTable = "CREATE TABLE " + TABLE_USERS + " (" +
                COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_USER_NAME + " TEXT, " +
                COL_USER_PHONE + " TEXT UNIQUE, " +
                COL_USER_PASSWORD + " TEXT, " +
                COL_USER_BALANCE + " REAL, " +
                COL_USER_DATA_LEFT + " REAL, " +
                COL_USER_SMS_UNLI + " INTEGER, " +
                COL_USER_NETWORK + " TEXT, " +
                COL_USER_AUTO_SYNC + " INTEGER DEFAULT 0, " +
                COL_USER_NOTIF_REPLY + " INTEGER DEFAULT 1, " +
                COL_USER_NOTIF_LEAD + " INTEGER DEFAULT 24, " +
                COL_USER_NOTIF_ANALYTICS + " INTEGER DEFAULT 1, " +
                COL_USER_NOTIF_PROMOS + " INTEGER DEFAULT 1, " +
                COL_USER_NOTIF_LOW_BAL + " INTEGER DEFAULT 1, " +
                COL_USER_NOTIF_PUSH + " INTEGER DEFAULT 1, " +
                COL_USER_NOTIF_SMS + " INTEGER DEFAULT 0)";
        db.execSQL(createUsersTable);

        // 2. Create Transactions Table
        String createTxTable = "CREATE TABLE " + TABLE_TRANSACTIONS + " (" +
                COL_TX_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_TX_USER_ID + " INTEGER, " +
                COL_TX_TYPE + " TEXT, " +
                COL_TX_AMOUNT + " REAL, " +
                COL_TX_PROVIDER + " TEXT, " +
                COL_TX_DATE + " TEXT, " +
                COL_TX_EXPIRY_DATE + " TEXT, " +
                COL_TX_SOURCE + " TEXT, " +
                COL_TX_PROMO_NAME + " TEXT)";
        db.execSQL(createTxTable);

        // 3. Create Subscriptions Table
        String createSubTable = "CREATE TABLE " + TABLE_SUBSCRIPTIONS + " (" +
                COL_SUB_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_SUB_USER_ID + " INTEGER, " +
                COL_SUB_PROMO_NAME + " TEXT, " +
                COL_SUB_DESCRIPTION + " TEXT, " +
                COL_SUB_LIMIT + " TEXT, " +
                COL_SUB_EXPIRY_INFO + " TEXT, " +
                COL_SUB_CATEGORY + " TEXT, " +
                COL_SUB_PRICE + " REAL, " +
                COL_SUB_ACTIVE + " INTEGER DEFAULT 1)";
        db.execSQL(createSubTable);

        // 4. Create Admin Campaigns Table
        String createCampTable = "CREATE TABLE " + TABLE_CAMPAIGNS + " (" +
                COL_CAMP_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_CAMP_NAME + " TEXT, " +
                COL_CAMP_REACH + " TEXT, " +
                COL_CAMP_CONV + " TEXT)";
        db.execSQL(createCampTable);

        // Preseed Seed Data
        preseedData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TRANSACTIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SUBSCRIPTIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CAMPAIGNS);
        onCreate(db);
    }

    private void preseedData(SQLiteDatabase db) {
        // 1. Seed Maria Veronica Alberto as default user
        ContentValues userValues = new ContentValues();
        userValues.put(COL_USER_NAME, "Maria Veronica Alberto");
        userValues.put(COL_USER_PHONE, "+63 917 123 4567");
        userValues.put(COL_USER_PASSWORD, "password");
        userValues.put(COL_USER_BALANCE, 248.50);
        userValues.put(COL_USER_DATA_LEFT, 12.4);
        userValues.put(COL_USER_SMS_UNLI, 1);
        userValues.put(COL_USER_NETWORK, "Globe");
        userValues.put(COL_USER_AUTO_SYNC, 0);
        userValues.put(COL_USER_NOTIF_REPLY, 1);
        userValues.put(COL_USER_NOTIF_LEAD, 24);
        userValues.put(COL_USER_NOTIF_ANALYTICS, 1);
        userValues.put(COL_USER_NOTIF_PROMOS, 0);
        userValues.put(COL_USER_NOTIF_LOW_BAL, 1);
        userValues.put(COL_USER_NOTIF_PUSH, 0);
        userValues.put(COL_USER_NOTIF_SMS, 0);

        long defaultUserId = db.insert(TABLE_USERS, null, userValues);

        // 2. Seed Default Transactions to make pages look beautiful and realistic
        // Type: "Load Top-up" or "Promo Purchase"
        insertTxDirectly(db, defaultUserId, "Load Top-up", 100.00, "Globe", "Nov 24, 10:30 AM", "", "GCash", "");
        insertTxDirectly(db, defaultUserId, "Promo Purchase", 99.00, "Globe", "Nov 22, 08:15 PM", "", "Balance", "Go+99 (8GB Data)");
        insertTxDirectly(db, defaultUserId, "Promo Purchase", 30.00, "Globe", "Nov 20, 09:00 AM", "", "Balance", "Unli-Call & Text 30");
        insertTxDirectly(db, defaultUserId, "Load Top-up", 500.00, "Globe", "Oct 29, 04:45 PM", "", "Retailer", "");
        insertTxDirectly(db, defaultUserId, "Promo Purchase", 250.00, "Globe", "Oct 29, 05:00 PM", "", "Balance", "SuperSurf 250");
        insertTxDirectly(db, defaultUserId, "Load Top-up", 50.00, "Globe", "Oct 15, 11:20 AM", "", "7-Eleven", "");
        insertTxDirectly(db, defaultUserId, "Promo Purchase", 35.00, "Globe", "Oct 12, 02:10 PM", "", "Balance", "Data Add-on 2GB");

        // Seed some analytics spending transactions for Usage Categories
        // Categories: Mobile Data, Voice Calls, SMS/Text
        insertTxDirectly(db, defaultUserId, "Promo Purchase", 50.00, "Globe", "Today, 2:45 PM", "", "Balance", "Video Streaming");
        insertTxDirectly(db, defaultUserId, "Promo Purchase", 35.00, "Globe", "Yesterday, 3:15 PM", "", "Balance", "International Call");
        insertTxDirectly(db, defaultUserId, "Promo Purchase", 99.00, "Globe", "Oct 20, 06:00 PM", "", "Balance", "Gaming Bundle");

        // 3. Seed Default Active Subscriptions
        insertSubDirectly(db, defaultUserId, "GIGA Video Pro", "1.5GB + 1GB/Day Video", "2.1GB / 5GB", "Expired in 4h", "Data", 99.00);
        insertSubDirectly(db, defaultUserId, "Unli Data 30 Days", "Unlimited mobile data for 30 Days", "Unlimited", "Expires Oct 28", "Data", 599.00);

        // 4. Seed Default Admin Campaigns
        insertCampaignDirectly(db, "Unlimited Data Weekend", "4.2k Reach", "18.5% Conv.");
        insertCampaignDirectly(db, "Student Talk-Time Bundle", "1.8k Reach", "12.2% Conv.");
        insertCampaignDirectly(db, "Flash Load Discount 5%", "920 Reach", "24.1% Conv.");
    }

    private void insertTxDirectly(SQLiteDatabase db, long userId, String type, double amount, String provider, String date, String expiry, String source, String promo) {
        ContentValues values = new ContentValues();
        values.put(COL_TX_USER_ID, userId);
        values.put(COL_TX_TYPE, type);
        values.put(COL_TX_AMOUNT, amount);
        values.put(COL_TX_PROVIDER, provider);
        values.put(COL_TX_DATE, date);
        values.put(COL_TX_EXPIRY_DATE, expiry);
        values.put(COL_TX_SOURCE, source);
        values.put(COL_TX_PROMO_NAME, promo);
        db.insert(TABLE_TRANSACTIONS, null, values);
    }

    private void insertSubDirectly(SQLiteDatabase db, long userId, String name, String desc, String limit, String expiryInfo, String cat, double price) {
        ContentValues values = new ContentValues();
        values.put(COL_SUB_USER_ID, userId);
        values.put(COL_SUB_PROMO_NAME, name);
        values.put(COL_SUB_DESCRIPTION, desc);
        values.put(COL_SUB_LIMIT, limit);
        values.put(COL_SUB_EXPIRY_INFO, expiryInfo);
        values.put(COL_SUB_CATEGORY, cat);
        values.put(COL_SUB_PRICE, price);
        values.put(COL_SUB_ACTIVE, 1);
        db.insert(TABLE_SUBSCRIPTIONS, null, values);
    }

    private void insertCampaignDirectly(SQLiteDatabase db, String name, String reach, String conv) {
        ContentValues values = new ContentValues();
        values.put(COL_CAMP_NAME, name);
        values.put(COL_CAMP_REACH, reach);
        values.put(COL_CAMP_CONV, conv);
        db.insert(TABLE_CAMPAIGNS, null, values);
    }

    // --- Dynamic DB APIs ---

    // Register User
    public boolean registerUser(String name, String phone, String password, double initialBalance, String network) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_USER_NAME, name);
        values.put(COL_USER_PHONE, phone);
        values.put(COL_USER_PASSWORD, password);
        values.put(COL_USER_BALANCE, initialBalance);
        values.put(COL_USER_DATA_LEFT, 5.0); // Simple starter data limit
        values.put(COL_USER_SMS_UNLI, 0);
        values.put(COL_USER_NETWORK, network);

        long id = db.insert(TABLE_USERS, null, values);
        if (id != -1) {
            // Seed a starter top-up transaction
            insertTxDirectly(db, id, "Load Top-up", initialBalance, network, "Today, Account Setup", "", "Initial Sign Up", "");
            return true;
        }
        return false;
    }

    // Check Login
    public long checkLogin(String phone, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COL_USER_ID + " FROM " + TABLE_USERS + 
                " WHERE " + COL_USER_PHONE + "=? AND " + COL_USER_PASSWORD + "=?", new String[]{phone, password});
        long userId = -1;
        if (cursor.moveToFirst()) {
            userId = cursor.getLong(0);
        }
        cursor.close();
        return userId;
    }

    // Get User Details
    public Map<String, Object> getUserDetails(long userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_USERS + " WHERE " + COL_USER_ID + "=?", new String[]{String.valueOf(userId)});
        Map<String, Object> user = new HashMap<>();
        if (cursor.moveToFirst()) {
            user.put("id", cursor.getLong(cursor.getColumnIndexOrThrow(COL_USER_ID)));
            user.put("name", cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_NAME)));
            user.put("phone", cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_PHONE)));
            user.put("balance", cursor.getDouble(cursor.getColumnIndexOrThrow(COL_USER_BALANCE)));
            user.put("data_left", cursor.getDouble(cursor.getColumnIndexOrThrow(COL_USER_DATA_LEFT)));
            user.put("sms_unli", cursor.getInt(cursor.getColumnIndexOrThrow(COL_USER_SMS_UNLI)));
            user.put("network", cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_NETWORK)));
            user.put("auto_sync", cursor.getInt(cursor.getColumnIndexOrThrow(COL_USER_AUTO_SYNC)));
            user.put("notif_reply", cursor.getInt(cursor.getColumnIndexOrThrow(COL_USER_NOTIF_REPLY)));
            user.put("notif_lead", cursor.getInt(cursor.getColumnIndexOrThrow(COL_USER_NOTIF_LEAD)));
            user.put("notif_analytics", cursor.getInt(cursor.getColumnIndexOrThrow(COL_USER_NOTIF_ANALYTICS)));
            user.put("notif_promos", cursor.getInt(cursor.getColumnIndexOrThrow(COL_USER_NOTIF_PROMOS)));
            user.put("notif_low_bal", cursor.getInt(cursor.getColumnIndexOrThrow(COL_USER_NOTIF_LOW_BAL)));
            user.put("notif_push", cursor.getInt(cursor.getColumnIndexOrThrow(COL_USER_NOTIF_PUSH)));
            user.put("notif_sms", cursor.getInt(cursor.getColumnIndexOrThrow(COL_USER_NOTIF_SMS)));
        }
        cursor.close();
        return user;
    }

    // Record Load (Top Up)
    public boolean recordLoad(long userId, double amount, String provider, String purchaseDate, String expiryDate, String source) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        try {
            // Update User Balance
            Cursor cursor = db.rawQuery("SELECT " + COL_USER_BALANCE + " FROM " + TABLE_USERS + " WHERE " + COL_USER_ID + "=?", new String[]{String.valueOf(userId)});
            double currentBalance = 0;
            if (cursor.moveToFirst()) {
                currentBalance = cursor.getDouble(0);
            }
            cursor.close();

            double newBalance = currentBalance + amount;
            ContentValues userValue = new ContentValues();
            userValue.put(COL_USER_BALANCE, newBalance);
            db.update(TABLE_USERS, userValue, COL_USER_ID + " = ?", new String[]{String.valueOf(userId)});

            // Insert Transaction Record
            ContentValues txValues = new ContentValues();
            txValues.put(COL_TX_USER_ID, userId);
            txValues.put(COL_TX_TYPE, "Load Top-up");
            txValues.put(COL_TX_AMOUNT, amount);
            txValues.put(COL_TX_PROVIDER, provider);
            txValues.put(COL_TX_DATE, purchaseDate);
            txValues.put(COL_TX_EXPIRY_DATE, expiryDate);
            txValues.put(COL_TX_SOURCE, source);
            txValues.put(COL_TX_PROMO_NAME, "");

            db.insert(TABLE_TRANSACTIONS, null, txValues);
            db.setTransactionSuccessful();
            return true;
        } catch (Exception e) {
            Log.e(TAG, "Error recording load Top Up: " + e.getMessage());
            return false;
        } finally {
            db.endTransaction();
        }
    }

    // Subscribe to Promo Bundle
    public String subscribeToPromo(long userId, String promoName, String desc, String limit, int durationDays, String cat, double price) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        try {
            // Check current User Balance
            Cursor cursor = db.rawQuery("SELECT " + COL_USER_BALANCE + ", " + COL_USER_DATA_LEFT + ", " + COL_USER_SMS_UNLI + " FROM " + TABLE_USERS + " WHERE " + COL_USER_ID + "=?", new String[]{String.valueOf(userId)});
            double currentBalance = 0;
            double currentData = 0;
            int currentSMSUnli = 0;
            if (cursor.moveToFirst()) {
                currentBalance = cursor.getDouble(0);
                currentData = cursor.getDouble(1);
                currentSMSUnli = cursor.getInt(2);
            }
            cursor.close();

            if (currentBalance < price) {
                return "Insufficient Balance! Your balance is ₱" + String.format("%.2f", currentBalance) + ". This promo costs ₱" + price + ".";
            }

            // Deduct balance and update user resource tracking
            double newBalance = currentBalance - price;
            double newData = currentData;
            int newSMSUnli = currentSMSUnli;

            // Simple allocation logic
            if (limit.toLowerCase().contains("gb")) {
                try {
                    String gbClean = limit.replaceAll("[^0-9.]", "");
                    if (!gbClean.isEmpty()) {
                        newData += Double.parseDouble(gbClean);
                    } else {
                        newData += 2.0; // Default addition
                    }
                } catch (Exception ignored) {}
            } else if (limit.toLowerCase().contains("unli")) {
                if (cat.equalsIgnoreCase("Data")) {
                    newData += 100.0; // represent Unlimited data as high balance in prototyping
                } else if (cat.toLowerCase().contains("call") || cat.toLowerCase().contains("text") || cat.toLowerCase().contains("sms")) {
                    newSMSUnli = 1;
                }
            }

            ContentValues userValue = new ContentValues();
            userValue.put(COL_USER_BALANCE, newBalance);
            userValue.put(COL_USER_DATA_LEFT, newData);
            userValue.put(COL_USER_SMS_UNLI, newSMSUnli);
            db.update(TABLE_USERS, userValue, COL_USER_ID + " = ?", new String[]{String.valueOf(userId)});

            // Insert Purchase Transaction
            ContentValues txValues = new ContentValues();
            txValues.put(COL_TX_USER_ID, userId);
            txValues.put(COL_TX_TYPE, "Promo Purchase");
            txValues.put(COL_TX_AMOUNT, price);
            txValues.put(COL_TX_PROVIDER, "Globe");
            txValues.put(COL_TX_DATE, "Today, " + String.valueOf(java.text.DateFormat.getTimeInstance(java.text.DateFormat.SHORT).format(new java.util.Date())));
            txValues.put(COL_TX_EXPIRY_DATE, "Expires in " + durationDays + "d");
            txValues.put(COL_TX_SOURCE, "Balance");
            txValues.put(COL_TX_PROMO_NAME, promoName);
            db.insert(TABLE_TRANSACTIONS, null, txValues);

            // Create Active Subscription entry
            ContentValues subValues = new ContentValues();
            subValues.put(COL_SUB_USER_ID, userId);
            subValues.put(COL_SUB_PROMO_NAME, promoName);
            subValues.put(COL_SUB_DESCRIPTION, desc);
            subValues.put(COL_SUB_LIMIT, limit);
            subValues.put(COL_SUB_EXPIRY_INFO, "Expires in " + durationDays + "d");
            subValues.put(COL_SUB_CATEGORY, cat);
            subValues.put(COL_SUB_PRICE, price);
            subValues.put(COL_SUB_ACTIVE, 1);
            db.insert(TABLE_SUBSCRIPTIONS, null, subValues);

            db.setTransactionSuccessful();
            return "SUCCESS";
        } catch (Exception e) {
            Log.e(TAG, "Error during promo subscription: " + e.getMessage());
            return "DATABASE_ERROR: " + e.getMessage();
        } finally {
            db.endTransaction();
        }
    }

    // Get Transactions List
    public List<Map<String, Object>> getTransactions(long userId) {
        List<Map<String, Object>> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_TRANSACTIONS + 
                " WHERE " + COL_TX_USER_ID + "=? ORDER BY " + COL_TX_ID + " DESC", new String[]{String.valueOf(userId)});

        if (cursor.moveToFirst()) {
            do {
                Map<String, Object> map = new HashMap<>();
                map.put("id", cursor.getLong(cursor.getColumnIndexOrThrow(COL_TX_ID)));
                map.put("type", cursor.getString(cursor.getColumnIndexOrThrow(COL_TX_TYPE)));
                map.put("amount", cursor.getDouble(cursor.getColumnIndexOrThrow(COL_TX_AMOUNT)));
                map.put("provider", cursor.getString(cursor.getColumnIndexOrThrow(COL_TX_PROVIDER)));
                map.put("date", cursor.getString(cursor.getColumnIndexOrThrow(COL_TX_DATE)));
                map.put("expiry_date", cursor.getString(cursor.getColumnIndexOrThrow(COL_TX_EXPIRY_DATE)));
                map.put("source", cursor.getString(cursor.getColumnIndexOrThrow(COL_TX_SOURCE)));
                map.put("promo_name", cursor.getString(cursor.getColumnIndexOrThrow(COL_TX_PROMO_NAME)));
                list.add(map);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    // Get Active Subscriptions
    public List<Map<String, Object>> getActiveSubscriptions(long userId) {
        List<Map<String, Object>> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_SUBSCRIPTIONS + 
                " WHERE " + COL_SUB_USER_ID + "=? AND " + COL_SUB_ACTIVE + "=1 ORDER BY " + COL_SUB_ID + " DESC", new String[]{String.valueOf(userId)});

        if (cursor.moveToFirst()) {
            do {
                Map<String, Object> map = new HashMap<>();
                map.put("id", cursor.getLong(cursor.getColumnIndexOrThrow(COL_SUB_ID)));
                map.put("promo_name", cursor.getString(cursor.getColumnIndexOrThrow(COL_SUB_PROMO_NAME)));
                map.put("description", cursor.getString(cursor.getColumnIndexOrThrow(COL_SUB_DESCRIPTION)));
                map.put("limit", cursor.getString(cursor.getColumnIndexOrThrow(COL_SUB_LIMIT)));
                map.put("expiry_info", cursor.getString(cursor.getColumnIndexOrThrow(COL_SUB_EXPIRY_INFO)));
                map.put("category", cursor.getString(cursor.getColumnIndexOrThrow(COL_SUB_CATEGORY)));
                map.put("price", cursor.getDouble(cursor.getColumnIndexOrThrow(COL_SUB_PRICE)));
                list.add(map);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    // Update Notification Settings
    public boolean updateNotificationSettings(long userId, int reminders, int leadHours, int analytics, int promos, int lowBal, int push, int sms) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_USER_NOTIF_REPLY, reminders);
        values.put(COL_USER_NOTIF_LEAD, leadHours);
        values.put(COL_USER_NOTIF_ANALYTICS, analytics);
        values.put(COL_USER_NOTIF_PROMOS, promos);
        values.put(COL_USER_NOTIF_LOW_BAL, lowBal);
        values.put(COL_USER_NOTIF_PUSH, push);
        values.put(COL_USER_NOTIF_SMS, sms);

        int rows = db.update(TABLE_USERS, values, COL_USER_ID + "=?", new String[]{String.valueOf(userId)});
        return rows > 0;
    }

    // Update Network Provider and Auto-Sync Status
    public boolean updateNetworkDetails(long userId, String network, int autoSync) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_USER_NETWORK, network);
        values.put(COL_USER_AUTO_SYNC, autoSync);

        int rows = db.update(TABLE_USERS, values, COL_USER_ID + "=?", new String[]{String.valueOf(userId)});
        return rows > 0;
    }

    // --- Admin Dashboard APIs ---

    // Get Admin Dashboard Overview stats
    public Map<String, Object> getAdminStats() {
        SQLiteDatabase db = this.getReadableDatabase();
        Map<String, Object> stats = new HashMap<>();

        // 1. Count Active Users
        Cursor cUser = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_USERS, null);
        int userCount = 1284; // Mock start base or add actual
        if (cUser.moveToFirst()) {
            userCount += cUser.getInt(0) - 1; // offset seeded default
        }
        cUser.close();
        stats.put("active_users", userCount);

        // 2. Sum Total Top-ups (sum from load transactions)
        Cursor cTx = db.rawQuery("SELECT SUM(" + COL_TX_AMOUNT + ") FROM " + TABLE_TRANSACTIONS + 
                " WHERE " + COL_TX_TYPE + "='Load Top-up'", null);
        double topupTotal = 42500.0; // Mock start base
        if (cTx.moveToFirst()) {
            topupTotal += cTx.getDouble(0) - 650.0; // offset preseeds
        }
        cTx.close();
        stats.put("total_topup", topupTotal);

        // 3. Static values or mock based on active users
        stats.put("promo_clicks", 892 + (userCount - 1284) * 2);
        stats.put("avg_expiry", 4.2);

        return stats;
    }

    // Fetch Admin campaigns
    public List<Map<String, Object>> getCampaigns() {
        List<Map<String, Object>> campaigns = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_CAMPAIGNS + " ORDER BY " + COL_CAMP_ID + " ASC", null);
        if (cursor.moveToFirst()) {
            do {
                Map<String, Object> camp = new HashMap<>();
                camp.put("id", cursor.getLong(cursor.getColumnIndexOrThrow(COL_CAMP_ID)));
                camp.put("name", cursor.getString(cursor.getColumnIndexOrThrow(COL_CAMP_NAME)));
                camp.put("reach", cursor.getString(cursor.getColumnIndexOrThrow(COL_CAMP_REACH)));
                camp.put("conversion", cursor.getString(cursor.getColumnIndexOrThrow(COL_CAMP_CONV)));
                campaigns.add(camp);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return campaigns;
    }

    // Edit/Update Campaign
    public boolean updateCampaign(long id, String name, String reach, String conversion) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_CAMP_NAME, name);
        values.put(COL_CAMP_REACH, reach);
        values.put(COL_CAMP_CONV, conversion);

        int rows = db.update(TABLE_CAMPAIGNS, values, COL_CAMP_ID + "=?", new String[]{String.valueOf(id)});
        return rows > 0;
    }

    // Insert Campaign
    public boolean addCampaign(String name, String reach, String conversion) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_CAMP_NAME, name);
        values.put(COL_CAMP_REACH, reach);
        values.put(COL_CAMP_CONV, conversion);

        long id = db.insert(TABLE_CAMPAIGNS, null, values);
        return id != -1;
    }
}
