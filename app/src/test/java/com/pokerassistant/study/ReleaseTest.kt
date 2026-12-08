package com.pokerassistant.study
import org.junit.Test
import org.junit.Assert.*
class ReleaseTest{
 @Test fun tokens(){assertEquals(listOf("As","Th","Kd"),OcrTokens.cards("As 10♥ K♦ As stack"))}
 @Test fun encryptedRoundtrip(){val p="sample password 123".toCharArray();val raw="synthetic archive".toByteArray();val enc=BackupCrypto.encrypt(raw,p);assertArrayEquals(raw,BackupCrypto.decrypt(enc,p));assertFalse(enc.contentEquals(BackupCrypto.encrypt(raw,p)))}
 @Test(expected=javax.crypto.AEADBadTagException::class) fun wrongPassword(){BackupCrypto.decrypt(BackupCrypto.encrypt(byteArrayOf(1),"sample password 123".toCharArray()),"different password 456".toCharArray())}
}
