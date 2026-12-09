package ir.acupuncture.platform.util;

import android.text.TextUtils;
import com.google.firebase.crashlytics.FirebaseCrashlytics;
import java.security.InvalidKeyException;
import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.PublicKey;
import java.security.Signature;
import java.security.SignatureException;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.X509EncodedKeySpec;

/* JADX INFO: loaded from: classes2.dex */
public class Security {
    private static final String KEY_FACTORY_ALGORITHM = "RSA";
    private static final String SIGNATURE_ALGORITHM = "SHA1withRSA";
    private static final String TAG = "IABUtil/Security";

    public static boolean verifyPurchase(String str, String str2, String str3) {
        if (TextUtils.isEmpty(str2) || TextUtils.isEmpty(str) || TextUtils.isEmpty(str3)) {
            return false;
        }
        return verify(generatePublicKey(str), str2, str3);
    }

    public static PublicKey generatePublicKey(String str) {
        try {
            return KeyFactory.getInstance(KEY_FACTORY_ALGORITHM).generatePublic(new X509EncodedKeySpec(Base64.decode(str)));
        } catch (Base64DecoderException e) {
            FirebaseCrashlytics.getInstance().recordException(e);
            throw new IllegalArgumentException(e);
        } catch (NoSuchAlgorithmException e2) {
            FirebaseCrashlytics.getInstance().recordException(e2);
            throw new RuntimeException(e2);
        } catch (InvalidKeySpecException e3) {
            FirebaseCrashlytics.getInstance().recordException(e3);
            throw new IllegalArgumentException(e3);
        }
    }

    public static boolean verify(PublicKey publicKey, String str, String str2) {
        try {
            Signature signature = Signature.getInstance(SIGNATURE_ALGORITHM);
            signature.initVerify(publicKey);
            signature.update(str.getBytes());
            return signature.verify(Base64.decode(str2));
        } catch (Base64DecoderException e) {
            FirebaseCrashlytics.getInstance().recordException(e);
            return false;
        } catch (InvalidKeyException e2) {
            FirebaseCrashlytics.getInstance().recordException(e2);
            return false;
        } catch (NoSuchAlgorithmException e3) {
            FirebaseCrashlytics.getInstance().recordException(e3);
            return false;
        } catch (SignatureException e4) {
            FirebaseCrashlytics.getInstance().recordException(e4);
            return false;
        }
    }
}
