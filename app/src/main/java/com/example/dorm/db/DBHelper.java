package com.example.dorm.db;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class DBHelper extends SQLiteOpenHelper {

    private static final String TAG = "DBHelper";
    private static final String DB_NAME = "dorm.db";
    private static final int DB_VERSION = 1;

    private static DBHelper instance;
    private final Context context;

    private DBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
        this.context = context.getApplicationContext();
    }

    public static synchronized DBHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DBHelper(context);
        }
        return instance;
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        // 开启外键约束
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        try {
            executeInitSql(db);
            Log.d(TAG, "init.sql 执行成功");
        } catch (Exception e) {
            Log.e(TAG, "init.sql 执行失败", e);
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // 课程项目第一版暂时直接重建，正式升级再写迁移
        db.execSQL("DROP TABLE IF EXISTS t_inspection");
        db.execSQL("DROP TABLE IF EXISTS t_notice");
        db.execSQL("DROP TABLE IF EXISTS t_bill");
        db.execSQL("DROP TABLE IF EXISTS t_repair");
        db.execSQL("DROP TABLE IF EXISTS t_transfer");
        db.execSQL("DROP TABLE IF EXISTS t_checkin");
        db.execSQL("DROP TABLE IF EXISTS t_user");
        db.execSQL("DROP TABLE IF EXISTS t_room");
        db.execSQL("DROP TABLE IF EXISTS t_building");
        onCreate(db);
    }

    private void executeInitSql(SQLiteDatabase db) throws Exception {
        BufferedReader reader = new BufferedReader(
                new InputStreamReader(
                        context.getAssets().open("init.sql"),
                        StandardCharsets.UTF_8
                )
        );

        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty() || line.startsWith("--")) {
                continue;
            }
            // PRAGMA 已在 onConfigure 开启，跳过避免事务内无效
            if (line.toUpperCase().startsWith("PRAGMA")) {
                continue;
            }
            sb.append(line).append("\n");
        }
        reader.close();

        // 按分号拆成多条 SQL
        String[] statements = sb.toString().split(";");
        for (String sql : statements) {
            sql = sql.trim();
            if (!sql.isEmpty()) {
                db.execSQL(sql);
            }
        }
    }
}
