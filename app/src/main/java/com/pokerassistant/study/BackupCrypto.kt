package com.pokerassistant.study
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec
import javax.crypto.spec.GCMParameterSpec
object BackupCrypto{
 private val magic=byteArrayOf(80,65,66,49)
 private fun key(password:CharArray,salt:ByteArray):SecretKeySpec{
  val spec=PBEKeySpec(password,salt,210000,256)
  return try{SecretKeySpec(SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded,"AES")}finally{spec.clearPassword()}
 }
 fun encrypt(data:ByteArray,password:CharArray):ByteArray{
  require(password.size>=12)
  val rng=SecureRandom();val salt=ByteArray(16).also{rng.nextBytes(it)};val iv=ByteArray(12).also{rng.nextBytes(it)}
  val cipher=Cipher.getInstance("AES/GCM/NoPadding");cipher.init(Cipher.ENCRYPT_MODE,key(password,salt),GCMParameterSpec(128,iv));cipher.updateAAD(magic)
  return magic+salt+iv+cipher.doFinal(data)
 }
 fun decrypt(data:ByteArray,password:CharArray):ByteArray{
  require(data.size>=48 && data.copyOfRange(0,4).contentEquals(magic))
  val cipher=Cipher.getInstance("AES/GCM/NoPadding");cipher.init(Cipher.DECRYPT_MODE,key(password,data.copyOfRange(4,20)),GCMParameterSpec(128,data.copyOfRange(20,32)));cipher.updateAAD(magic)
  return cipher.doFinal(data.copyOfRange(32,data.size))
 }
}
