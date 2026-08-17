package com.trocki.marketpos.data

import android.content.Context
import androidx.room.*
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities=[ProductEntity::class,CustomerEntity::class,SupplierEntity::class,SaleEntity::class,SaleItemEntity::class,PurchaseEntity::class,PurchaseItemEntity::class,LedgerEntryEntity::class], version=2, exportSchema=false)
abstract class MarketDatabase:RoomDatabase(){
 abstract fun marketDao():MarketDao
 companion object {
  @Volatile private var INSTANCE:MarketDatabase?=null
  private val MIGRATION_1_2=object:Migration(1,2){ override fun migrate(db:SupportSQLiteDatabase){
   db.execSQL("CREATE TABLE IF NOT EXISTS purchases (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, createdAt INTEGER NOT NULL, supplierId INTEGER NOT NULL, total REAL NOT NULL, paymentType TEXT NOT NULL)")
   db.execSQL("CREATE TABLE IF NOT EXISTS purchase_items (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, purchaseId INTEGER NOT NULL, productId INTEGER NOT NULL, productName TEXT NOT NULL, quantity INTEGER NOT NULL, unitCost REAL NOT NULL)")
  }}
  fun getInstance(c:Context)=INSTANCE?:synchronized(this){ INSTANCE?:Room.databaseBuilder(c.applicationContext,MarketDatabase::class.java,"marketpos.db").addMigrations(MIGRATION_1_2).build().also{INSTANCE=it} }
 }
}
