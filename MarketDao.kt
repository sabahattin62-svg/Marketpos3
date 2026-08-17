package com.trocki.marketpos.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MarketDao {
 @Query("SELECT * FROM products ORDER BY name") fun observeProducts():Flow<List<ProductEntity>>
 @Query("SELECT * FROM customers ORDER BY name") fun observeCustomers():Flow<List<CustomerEntity>>
 @Query("SELECT * FROM suppliers ORDER BY name") fun observeSuppliers():Flow<List<SupplierEntity>>
 @Query("SELECT * FROM ledger_entries ORDER BY createdAt DESC LIMIT 200") fun observeLedger():Flow<List<LedgerEntryEntity>>
 @Query("SELECT * FROM purchases ORDER BY createdAt DESC LIMIT 100") fun observePurchases():Flow<List<PurchaseEntity>>
 @Query("SELECT COUNT(*) FROM products") suspend fun productCount():Int
 @Query("SELECT COUNT(*) FROM customers") suspend fun customerCount():Int
 @Query("SELECT COUNT(*) FROM suppliers") suspend fun supplierCount():Int
 @Insert suspend fun insertProduct(x:ProductEntity):Long
 @Insert suspend fun insertCustomer(x:CustomerEntity):Long
 @Insert suspend fun insertSupplier(x:SupplierEntity):Long
 @Update suspend fun updateProduct(x:ProductEntity)
 @Update suspend fun updateCustomer(x:CustomerEntity)
 @Update suspend fun updateSupplier(x:SupplierEntity)
 @Insert suspend fun insertSale(x:SaleEntity):Long
 @Insert suspend fun insertSaleItems(x:List<SaleItemEntity>)
 @Insert suspend fun insertPurchase(x:PurchaseEntity):Long
 @Insert suspend fun insertPurchaseItems(x:List<PurchaseItemEntity>)
 @Insert suspend fun insertLedgerEntry(x:LedgerEntryEntity):Long
 @Query("SELECT COALESCE(SUM(total),0) FROM sales WHERE createdAt>=:start AND createdAt<:end") fun observeSalesTotal(start:Long,end:Long):Flow<Double>
 @Query("SELECT COALESCE(SUM(profit),0) FROM sales WHERE createdAt>=:start AND createdAt<:end") fun observeProfitTotal(start:Long,end:Long):Flow<Double>
 @Query("SELECT COALESCE(SUM(total),0) FROM purchases WHERE createdAt>=:start AND createdAt<:end") fun observePurchaseTotal(start:Long,end:Long):Flow<Double>
 @Query("SELECT COUNT(*) FROM products WHERE stock<=criticalStock") fun observeCriticalStockCount():Flow<Int>
 @Query("SELECT * FROM sales ORDER BY createdAt DESC LIMIT 100") fun observeRecentSales():Flow<List<SaleEntity>>
}
