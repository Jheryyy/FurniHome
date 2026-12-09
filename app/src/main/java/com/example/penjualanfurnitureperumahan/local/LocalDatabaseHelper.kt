package com.example.penjualanfurnitureperumahan.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.penjualanfurnitureperumahan.model.CartItem
import com.example.penjualanfurnitureperumahan.model.Furniture
import com.google.gson.Gson

class LocalDatabaseHelper private constructor(context: Context) :
    SQLiteOpenHelper(context.applicationContext, DATABASE_NAME, null, DATABASE_VERSION) {

    private val gson = Gson()

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $TABLE_CART (
                item_key TEXT PRIMARY KEY,
                furniture_id INTEGER NOT NULL,
                furniture_json TEXT NOT NULL,
                variant TEXT,
                quantity INTEGER NOT NULL,
                updated_at INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $TABLE_WISHLIST (
                furniture_id INTEGER PRIMARY KEY,
                furniture_json TEXT NOT NULL,
                created_at INTEGER NOT NULL
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_CART")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_WISHLIST")
        onCreate(db)
    }

    fun getCartItems(): List<CartItem> {
        val list = mutableListOf<CartItem>()
        val db = readableDatabase
        db.rawQuery(
            "SELECT furniture_id, furniture_json, variant, quantity FROM $TABLE_CART ORDER BY updated_at ASC",
            null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                val furnId = cursor.getInt(0)
                val furnJson = cursor.getString(1)
                val variant = cursor.getString(2)
                val qty = cursor.getInt(3)
                val furniture = gson.fromJson(furnJson, Furniture::class.java)
                if (furniture != null && qty > 0) {
                    list.add(
                        CartItem(
                            id = furnId,
                            furniture = furniture,
                            quantity = qty,
                            variant = variant
                        )
                    )
                }
            }
        }
        return list
    }

    fun upsertCartItem(item: CartItem) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("item_key", item.itemKey)
            put("furniture_id", item.furniture.id)
            put("furniture_json", gson.toJson(item.furniture))
            put("variant", item.variant)
            put("quantity", item.quantity)
            put("updated_at", System.currentTimeMillis())
        }
        db.insertWithOnConflict(TABLE_CART, null, values, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun deleteCartItem(itemKey: String) {
        writableDatabase.delete(TABLE_CART, "item_key = ?", arrayOf(itemKey))
    }

    fun clearCart() {
        writableDatabase.delete(TABLE_CART, null, null)
    }

    fun getWishlistItems(): List<Furniture> {
        val list = mutableListOf<Furniture>()
        readableDatabase.rawQuery(
            "SELECT furniture_json FROM $TABLE_WISHLIST ORDER BY created_at DESC",
            null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                val furniture = gson.fromJson(cursor.getString(0), Furniture::class.java)
                if (furniture != null) {
                    list.add(furniture)
                }
            }
        }
        return list
    }

    fun isWishlisted(furnitureId: Int): Boolean {
        readableDatabase.rawQuery(
            "SELECT 1 FROM $TABLE_WISHLIST WHERE furniture_id = ? LIMIT 1",
            arrayOf(furnitureId.toString())
        ).use { cursor ->
            return cursor.moveToFirst()
        }
    }

    fun upsertWishlistItem(furniture: Furniture) {
        val values = ContentValues().apply {
            put("furniture_id", furniture.id)
            put("furniture_json", gson.toJson(furniture))
            put("created_at", System.currentTimeMillis())
        }
        writableDatabase.insertWithOnConflict(TABLE_WISHLIST, null, values, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun removeWishlistItem(furnitureId: Int) {
        writableDatabase.delete(TABLE_WISHLIST, "furniture_id = ?", arrayOf(furnitureId.toString()))
    }

    fun replaceWishlist(items: List<Furniture>) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.delete(TABLE_WISHLIST, null, null)
            items.forEachIndexed { idx, f ->
                val values = ContentValues().apply {
                    put("furniture_id", f.id)
                    put("furniture_json", gson.toJson(f))
                    put("created_at", System.currentTimeMillis() - idx)
                }
                db.insert(TABLE_WISHLIST, null, values)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    companion object {
        private const val DATABASE_NAME = "furnihome_local.db"
        private const val DATABASE_VERSION = 1
        private const val TABLE_CART = "cart_items"
        private const val TABLE_WISHLIST = "wishlist_items"

        @Volatile
        private var instance: LocalDatabaseHelper? = null

        fun getInstance(context: Context): LocalDatabaseHelper {
            return instance ?: synchronized(this) {
                instance ?: LocalDatabaseHelper(context).also { instance = it }
            }
        }
    }
}
