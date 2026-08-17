package com.trocki.marketpos.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(@PrimaryKey(autoGenerate = true) val id:Int=0, val name:String, val salePrice:Double, val costPrice:Double=0.0, val stock:Int, val criticalStock:Int=5, val barcode:String="")
@Entity(tableName = "customers")
data class CustomerEntity(@PrimaryKey(autoGenerate = true) val id:Int=0, val name:String, val phone:String="", val balance:Double=0.0)
@Entity(tableName = "suppliers")
data class SupplierEntity(@PrimaryKey(autoGenerate = true) val id:Int=0, val name:String, val phone:String="", val balance:Double=0.0)
@Entity(tableName = "sales")
data class SaleEntity(@PrimaryKey(autoGenerate = true) val id:Long=0, val createdAt:Long=System.currentTimeMillis(), val total:Double, val profit:Double, val paymentType:String="NAKIT", val customerId:Int?=null)
@Entity(tableName = "sale_items")
data class SaleItemEntity(@PrimaryKey(autoGenerate = true) val id:Long=0, val saleId:Long, val productId:Int, val productName:String, val quantity:Int, val unitPrice:Double, val unitCost:Double)
@Entity(tableName = "purchases")
data class PurchaseEntity(@PrimaryKey(autoGenerate = true) val id:Long=0, val createdAt:Long=System.currentTimeMillis(), val supplierId:Int, val total:Double, val paymentType:String="NAKIT")
@Entity(tableName = "purchase_items")
data class PurchaseItemEntity(@PrimaryKey(autoGenerate = true) val id:Long=0, val purchaseId:Long, val productId:Int, val productName:String, val quantity:Int, val unitCost:Double)
@Entity(tableName = "ledger_entries")
data class LedgerEntryEntity(@PrimaryKey(autoGenerate = true) val id:Long=0, val createdAt:Long=System.currentTimeMillis(), val partyType:String, val partyId:Int, val description:String, val amount:Double)
