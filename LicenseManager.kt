package com.trocki.marketpos

import android.content.Context
import android.provider.Settings
import android.util.Base64
import java.security.KeyFactory
import java.security.Signature
import java.security.spec.X509EncodedKeySpec
import java.util.Locale
import kotlin.math.ceil

data class LicenseStatus(val activated:Boolean,val expired:Boolean,val daysRemaining:Int,val deviceCode:String,val clockTampered:Boolean)
class LicenseManager(private val context:Context){
 companion object{private const val PREFS="marketpos_license_v13";private const val START="trial_start";private const val LAST="last_seen";private const val LICENSE="license";private const val DAYS=7L;private const val DAY=86400000L;private const val PUB="MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAsX8x0Al1qAnYwDBo8tvwwaRhNJ8nFtLIp6Fdc/xp4NGwGhOnwzWaDxszPKku4APtKalp5E7IiAkv3qC8c5s2oimklSGy6JO5ZtnPYZa3mmOZ1CDVh1O27myHSYo1f8Bxb7NjbIwv+x5mx5VK5gipQdI1iPxRC0gxEfFzUnysqbbG/6EOlBkcLQgIKRZFL7G+3ONyLhC8EYnqiv8gGV6H5mNwIR8W2MmmS1fvFEYVjE1eho4HwqgRus79rSASmiUTJ4Q9hG07Hf0wHsHarhQ0GDkMXtRDxKBM16xAUtfWlD3xFCdvOMJtcnP3TOMsxIKSDC8pleUGSMbn5Tx3HUDk5QIDAQAB"}
 private val p=context.getSharedPreferences(PREFS,Context.MODE_PRIVATE)
 fun status():LicenseStatus{val now=System.currentTimeMillis();var start=p.getLong(START,0);if(start==0L){start=now;p.edit().putLong(START,now).putLong(LAST,now).apply()};val activated=verifyStored();val last=p.getLong(LAST,start);val tampered=!activated&&now+300000L<last;if(now>last)p.edit().putLong(LAST,now).apply();val exp=start+DAYS*DAY;return LicenseStatus(activated,!activated&&(tampered||now>=exp),if(activated)Int.MAX_VALUE else ceil((exp-now).coerceAtLeast(0).toDouble()/DAY).toInt(),deviceCode(),tampered)}
 fun activate(input:String):Boolean{val token=input.trim();val ok=verifyToken(token);if(ok)p.edit().putString(LICENSE,token).apply();return ok}
 private fun verifyStored()=p.getString(LICENSE,null)?.let{verifyToken(it)}?:false
 private fun verifyToken(token:String):Boolean=try{val parts=token.split(".");if(parts.size!=2)return false;val payload=String(Base64.decode(parts[0],Base64.URL_SAFE or Base64.NO_WRAP));if(payload!="MARKETPOS|${deviceCode()}|FULL")return false;val key=KeyFactory.getInstance("RSA").generatePublic(X509EncodedKeySpec(Base64.decode(PUB,Base64.DEFAULT)));val sig=Signature.getInstance("SHA256withRSA");sig.initVerify(key);sig.update(payload.toByteArray());sig.verify(Base64.decode(parts[1],Base64.URL_SAFE or Base64.NO_WRAP))}catch(e:Exception){false}
 private fun deviceCode():String{val id=Settings.Secure.getString(context.contentResolver,Settings.Secure.ANDROID_ID)?:"UNKNOWN";return java.security.MessageDigest.getInstance("SHA-256").digest((context.packageName+"|"+id).toByteArray()).joinToString(""){"%02x".format(it)}.take(12).chunked(4).joinToString("-").uppercase(Locale.ROOT)}
}
