package com.trocki.marketpos

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.withTransaction
import com.trocki.marketpos.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar

class MarketViewModel(a:Application):AndroidViewModel(a){
 private val db=MarketDatabase.getInstance(a); private val dao=db.marketDao()
 val products=dao.observeProducts().stateIn(viewModelScope,SharingStarted.WhileSubscribed(5000),emptyList())
 val customers=dao.observeCustomers().stateIn(viewModelScope,SharingStarted.WhileSubscribed(5000),emptyList())
 val suppliers=dao.observeSuppliers().stateIn(viewModelScope,SharingStarted.WhileSubscribed(5000),emptyList())
 val ledger=dao.observeLedger().stateIn(viewModelScope,SharingStarted.WhileSubscribed(5000),emptyList())
 val purchases=dao.observePurchases().stateIn(viewModelScope,SharingStarted.WhileSubscribed(5000),emptyList())
 val recentSales=dao.observeRecentSales().stateIn(viewModelScope,SharingStarted.WhileSubscribed(5000),emptyList())
 val criticalStock=dao.observeCriticalStockCount().stateIn(viewModelScope,SharingStarted.WhileSubscribed(5000),0)
 private val r=todayRange(); val todaySales=dao.observeSalesTotal(r.first,r.second).stateIn(viewModelScope,SharingStarted.WhileSubscribed(5000),0.0)
 val todayProfit=dao.observeProfitTotal(r.first,r.second).stateIn(viewModelScope,SharingStarted.WhileSubscribed(5000),0.0)
 val todayPurchases=dao.observePurchaseTotal(r.first,r.second).stateIn(viewModelScope,SharingStarted.WhileSubscribed(5000),0.0)
 init{viewModelScope.launch{seed()}}
 fun addProduct(n:String,price:Double,stock:Int,cost:Double=0.0)=viewModelScope.launch{if(dao.productCount()<20&&n.isNotBlank())dao.insertProduct(ProductEntity(name=n.trim(),salePrice=price,costPrice=cost,stock=stock.coerceAtLeast(0)))}
 fun addCustomer(n:String)=viewModelScope.launch{if(dao.customerCount()<10&&n.isNotBlank())dao.insertCustomer(CustomerEntity(name=n.trim()))}
 fun addSupplier(n:String)=viewModelScope.launch{if(dao.supplierCount()<10&&n.isNotBlank())dao.insertSupplier(SupplierEntity(name=n.trim()))}
 fun changeStock(p:ProductEntity,d:Int)=viewModelScope.launch{dao.updateProduct(p.copy(stock=(p.stock+d).coerceAtLeast(0)))}
 fun completeSale(cart:List<CartLine>,payment:String,customer:CustomerEntity?){ if(cart.isEmpty())return; viewModelScope.launch{db.withTransaction{
   val total=cart.sumOf{it.product.salePrice*it.qty}; val profit=cart.sumOf{(it.product.salePrice-it.product.costPrice)*it.qty}
   if(payment=="VERESIYE"&&customer==null)return@withTransaction
   val id=dao.insertSale(SaleEntity(total=total,profit=profit,paymentType=payment,customerId=customer?.id))
   cart.forEach{ if(it.qty>it.product.stock) error("Yetersiz stok: ${it.product.name}"); dao.updateProduct(it.product.copy(stock=it.product.stock-it.qty)) }
   dao.insertSaleItems(cart.map{SaleItemEntity(saleId=id,productId=it.product.id,productName=it.product.name,quantity=it.qty,unitPrice=it.product.salePrice,unitCost=it.product.costPrice)})
   if(payment=="VERESIYE"&&customer!=null){dao.updateCustomer(customer.copy(balance=customer.balance+total));dao.insertLedgerEntry(LedgerEntryEntity(partyType="CUSTOMER",partyId=customer.id,description="Veresiye satış #$id",amount=total))}
  }}}
 fun completePurchase(s:SupplierEntity,p:ProductEntity,qty:Int,unitCost:Double,payment:String){if(qty<=0||unitCost<0)return;viewModelScope.launch{db.withTransaction{
   val total=qty*unitCost; val id=dao.insertPurchase(PurchaseEntity(supplierId=s.id,total=total,paymentType=payment)); dao.insertPurchaseItems(listOf(PurchaseItemEntity(purchaseId=id,productId=p.id,productName=p.name,quantity=qty,unitCost=unitCost)))
   dao.updateProduct(p.copy(stock=p.stock+qty,costPrice=unitCost))
   if(payment=="VADELI"){dao.updateSupplier(s.copy(balance=s.balance+total));dao.insertLedgerEntry(LedgerEntryEntity(partyType="SUPPLIER",partyId=s.id,description="Vadeli alış #$id",amount=total))}
  }}}
 fun collect(c:CustomerEntity,amount:Double){if(amount<=0)return;viewModelScope.launch{db.withTransaction{dao.updateCustomer(c.copy(balance=(c.balance-amount).coerceAtLeast(0.0)));dao.insertLedgerEntry(LedgerEntryEntity(partyType="CUSTOMER",partyId=c.id,description="Tahsilat",amount=-amount))}}}
 fun pay(s:SupplierEntity,amount:Double){if(amount<=0)return;viewModelScope.launch{db.withTransaction{dao.updateSupplier(s.copy(balance=(s.balance-amount).coerceAtLeast(0.0)));dao.insertLedgerEntry(LedgerEntryEntity(partyType="SUPPLIER",partyId=s.id,description="Ödeme",amount=-amount))}}}
 private suspend fun seed(){if(dao.productCount()==0){dao.insertProduct(ProductEntity(name="Ekmek",salePrice=15.0,costPrice=11.0,stock=25));dao.insertProduct(ProductEntity(name="Süt 1L",salePrice=35.0,costPrice=28.0,stock=12))};if(dao.customerCount()==0)dao.insertCustomer(CustomerEntity(name="Peşin Müşteri"));if(dao.supplierCount()==0)dao.insertSupplier(SupplierEntity(name="Örnek Gıda Ltd."))}
 private fun todayRange():Pair<Long,Long>{val s=Calendar.getInstance().apply{set(Calendar.HOUR_OF_DAY,0);set(Calendar.MINUTE,0);set(Calendar.SECOND,0);set(Calendar.MILLISECOND,0)};val e=s.clone() as Calendar;e.add(Calendar.DAY_OF_MONTH,1);return s.timeInMillis to e.timeInMillis}
}
