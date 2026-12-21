package com.hmg.notification.infra.datasource.rdbms.privacy;

import java.nio.charset.StandardCharsets;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class CipherServiceTest {

  // TEST_ONLY: dummy key/IV — not used in any real environment
  private static final String TEST_KEY = "TEST_ONLY_AES256Key#UNIT@0000000";
  private static final String TEST_IV  = "IV_TEST_ONLY!000";
  private static final String TEST_PHONE = "01012345678";

  private final CipherProperties cipherProperties;
  private final CipherService cipherService;

  public CipherServiceTest() {
    this.cipherProperties = new CipherProperties(
        "AES",
        "CBC",
        "PKCS5Padding",
        TEST_KEY,
        TEST_IV
    );

    this.cipherService = new CipherService(cipherProperties);
  }

  @Test
  void test_decrypt_ciphertext_generated_by_fixed_IV()
      throws IllegalBlockSizeException, BadPaddingException,
             NoSuchPaddingException, NoSuchAlgorithmException,
             InvalidAlgorithmParameterException, InvalidKeyException {
    final String originRecipientNumber = TEST_PHONE;
    final byte[] ciphertextByFixIV = getOriginCipherTextByFixIV();

    byte[] decryptByte = cipherService.decrypt(ciphertextByFixIV);
    String decryptString = new String(decryptByte, StandardCharsets.UTF_8);

    Assertions.assertEquals(originRecipientNumber, decryptString);
  }

  @Test
  void test_encrypt_decrypt_by_dynamic_IV() throws IllegalBlockSizeException, BadPaddingException {
    final String originRecipientNumber = TEST_PHONE;
    final byte[] cipherTextByFixIV = cipherService.encrypt(originRecipientNumber.getBytes());
    // M6: SecureRandom IV — same plaintext produces different ciphertexts each time
    byte[] ciphertextByDynamicIV  = cipherService.encrypt(originRecipientNumber.getBytes());
    byte[] ciphertextByDynamicIV2 = cipherService.encrypt(originRecipientNumber.getBytes());

    Assertions.assertFalse(Arrays.equals(ciphertextByDynamicIV, cipherTextByFixIV));
    Assertions.assertFalse(Arrays.equals(ciphertextByDynamicIV, ciphertextByDynamicIV2));

    byte[] plainTextByteByDynamicIv = cipherService.decrypt(ciphertextByDynamicIV);
    String plainTextDynamicIv = new String(plainTextByteByDynamicIv, StandardCharsets.UTF_8);

    byte[] plainTextByteByDynamicIv2 = cipherService.decrypt(ciphertextByDynamicIV2);
    String plainTextDynamicIv2 = new String(plainTextByteByDynamicIv2, StandardCharsets.UTF_8);

    Assertions.assertEquals(originRecipientNumber, plainTextDynamicIv);
    Assertions.assertEquals(originRecipientNumber, plainTextDynamicIv2);
  }

  /**
   * Generates legacy-format ciphertext (no DYNAMIC_IV_FLAG_HEADER prefix) using the
   * configured test key and fixed IV — simulates data encrypted before the dynamic-IV
   * format was introduced.
   */
  private byte[] getOriginCipherTextByFixIV()
      throws NoSuchPaddingException, NoSuchAlgorithmException,
             InvalidAlgorithmParameterException, InvalidKeyException,
             IllegalBlockSizeException, BadPaddingException {
    byte[] keyBytes = TEST_KEY.getBytes(StandardCharsets.UTF_8);
    byte[] ivBytes  = TEST_IV.getBytes(StandardCharsets.UTF_8);
    Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
    cipher.init(Cipher.ENCRYPT_MODE,
        new SecretKeySpec(keyBytes, "AES"),
        new IvParameterSpec(ivBytes));
    return cipher.doFinal(TEST_PHONE.getBytes(StandardCharsets.UTF_8));
  }
}