package dev.quietguard.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import org.junit.Test;

public class OtpClassifierTest {
    private static void otp(String text) { assertTrue("should be an OTP: " + text, OtpClassifier.isOtp(text)); }
    private static void not(String text) { assertTrue("should not be an OTP: " + text, !OtpClassifier.isOtp(text)); }

    @Test public void plainEnglishCodes() {
        otp("Your OTP is 482913. Do not share it with anyone.");
        otp("482913 is your OTP for login to Swiggy. Valid for 10 minutes.");
        otp("Use 4829 as your one time password to sign in.");
        otp("G-482913 is your Google verification code.");
        otp("Your verification code: 48291");
        otp("<#> 482913 is your code. FA+9qCX9VSu");
        otp("Your Uber code is 4829. Never share this code.");
        otp("Dear customer, OTP for your transaction of INR 5,000.00 at AMAZON on card ending 1234 is 654321. Valid for 10 mins.");
        otp("Enter 48291375 to verify your number.  Security code expires in 5 min");
    }

    @Test public void codesWrittenWithGapsOrLetters() {
        otp("Your WhatsApp code: 482-913\nDon't share this code with others");
        otp("Telegram code 482 913");
        otp("Your verification code is A1B2C3");
        otp("Use security code k7m29q to finish signing in.");
    }

    @Test public void whatsAppAuthenticationTemplate() {
        otp("482913 is your verification code. For your security, do not share this code.");
        otp("482913 es tu código de verificación. Por tu seguridad, no lo compartas.");
        otp("482913 é seu código de verificação. Para sua segurança, não o compartilhe.");
        otp("482913 adalah kode verifikasi Anda. Demi keamanan, jangan bagikan kode ini.");
        otp("482913 आपका सत्यापन कोड है। अपनी सुरक्षा के लिए, इस कोड को शेयर न करें।");
    }

    @Test public void otherLanguagesAndScripts() {
        otp("आपका ओटीपी 482913 है। इसे किसी के साथ साझा न करें।");
        otp("Aapka OTP 482913 hai. Kisi ke saath share na karein.");
        otp("Tu código de verificación es 482913.");
        otp("Seu código de segurança é 482913. Não compartilhe.");
        otp("Kode OTP Anda: 482913. Jangan berikan kepada siapa pun.");
        otp("Votre code de vérification est 482913.");
        otp("Ihr Bestätigungscode lautet 482913.");
        otp("رمز التحقق الخاص بك هو 482913");
        otp("رمز التحقق: ٤٨٢٩١٣");
        otp("आपका OTP ४८२९१३ है");
        otp("Ваш код подтверждения: 482913");
        otp("您的验证码是482913，请勿泄露。");
        otp("তোমার ওটিপি 482913");
    }

    @Test public void bankAndWalletAlertsAreNotCodes() {
        not("Rs.500.00 debited from A/c XX1234 on 13-12-26. Avl Bal Rs.12,345.67. Never share your OTP or PIN. Not you? Call 18002586161");
        not("INR 2,500 credited to your a/c ending 9876 on 13-Dec-2026. UPI Ref 634512349876.");
        not("Your a/c no. XXXXXX4321 is debited for Rs.1299 on 13-12-2026 and credited to merchant@upi (UPI Ref no 123456789012)");
        not("Your SBI Card ending 4321 statement is ready. Total due Rs 8432.50, min due Rs 422. Due date 28-12-2026.");
        not("Alert: Card ending 4321 used for USD 12.99 at NETFLIX.COM. OTP is never asked by bank staff.");
    }

    @Test public void deliveriesBillsAndPromosAreNotCodes() {
        not("Your order #40718263 has been shipped and will arrive by 15 Dec 2026. Track: https://exm.pl/t/9a8b7c");
        not("Flat 50% off! Use code SAVE50 at checkout. Offer ends 31 Dec 2026. T&C apply.");
        not("Use code 2024 to get Rs 200 off your next order. Shop now!");
        not("Your electricity bill of Rs 1842 for Dec 2026 is due on 20-12-2026. Consumer no 100234567.");
        not("Recharge of Rs 299 successful. Validity 28 days. 1.5GB/day. Balance: Rs 12.50");
        not("Reminder: your appointment with Dr Mehta is on 14 Dec 2026 at 1030 hrs. Token no 4521.");
        not("We deliver to PIN code 560001 from tomorrow. Order now!");
    }

    @Test public void securityNoticesWithoutACodeAreNotCodes() {
        not("Your password was changed on 13 Dec 2026. If this wasn't you, contact support.");
        not("New login to your account from Chrome on Windows at 21:40. If this was not you, secure your account.");
        not("Never share your OTP, PIN or CVV with anyone. Bank staff will never ask for it.");
        not("Login successful on 13-12-2026 at 21:40:12 from IP 49.36.12.220.");
    }

    @Test public void ordinaryMessagesAreNotCodes() {
        not("Meet you at six");
        not("call me on 98765 43210 when you reach");
        not("I'll transfer 4500 tomorrow, is that ok?");
        not("Happy new year 2027!");
        not("flat 402, tower 3. gate code hasn't changed");
        not("");
        not("ok");
    }

    @Test public void messagesThatOnlyMentionCodesAreNotCodes() {
        not("Do not share OTP with anyone. Your request 784512 has been registered.");
        not("SBI: Never share OTP. Your complaint 45871236 is logged and will be resolved in 7 days.");
        not("Your refund status: PROCESSED. Never share OTP with anyone.");
        not("Payment of your bill is SUCCESSFUL. Do not share OTP/CVV with anyone.");
        not("RBI Kehta Hai: Never share your OTP, PIN, CVV or password with anyone. Report cyber fraud on 1930.");
        not("Your Aadhaar XXXX XXXX 7310 was used for e-KYC authentication via OTP on 13/12/2026 10:22. If not you, call 1947.");
        not("BCA: Transaksi debit Rp 350.000 di ALFAMART 12/12 19:22, kartu 6019****4471. BCA tidak pernah meminta OTP/PIN Anda.");
    }

    @Test public void postcodesAndPromoCodesAreNotCodes() {
        not("Your parcel will reach Bengaluru PIN 560034 tomorrow.");
        not("Deliver to: 14 Park Street, Kolkata, Pin - 700016");
        not("Flat 20% off with code PARTY20. Ends midnight.");
        not("Use my referral code PRIYA50 on the app, we both get 50 bucks off");
        not("UPSC: e-Admit Card for CSE (Main) 2026, Roll No 0841729, is available. Venue code 26041.");
    }

    @Test public void codesInLessCommonShapes() {
        otp("Snapdeal: OTP=903417 for mobile number verification. Valid for 30 minutes.");
        otp("MakeMyTrip: 1947 is the OTP to confirm your booking NF7721094455. It will expire in 10 mins.");
        otp("Enter passcode H8M3-TQ52 on the examination portal to unlock your admit card download.");
        otp("Captain is 3 min away! Start PIN: 4186. Tell it to your Rapido captain once you are on the bike.");
        otp("To confirm your SIM replacement, share verification PIN 835127 with the store executive.");
        otp("खाताबुक में लॉगिन करने के लिए 518203 दर्ज करें। यह कोड किसी को न बताएं।");
        otp("【支付宝】您的验证码是 3068，10分钟内有效。请勿向任何人泄露。");
        otp("LINEの認証番号は「7204」です。30分間有効です。");
        otp("Instagram kodun: 503 918. Bu kodu kimseyle paylaşma.");
    }

    @Test public void codesWrittenWithSpacesBetweenDigits() {
        otp("Your OTP for Vyom app device binding is 64 02 91, valid for 180 seconds.");
        otp("Use OTP 5 5 1 9 0 3 to authenticate your purchase of Rs 18,499 at CROMA. Valid for 15 mins.");
        otp("BBVA: Clave de un solo uso 7719 2204 para autorizar tu transferencia.");
        otp("Rapido login code: 5 5 0 3. Kisi ko mat batana!");
        not("call me on 98 76 54 32 10 after six");
    }

    @Test public void abbreviationsDoNotEndTheSentence() {
        otp("BESCOM: OTP for name change request on RR No. E4HT-22918 is 4471. Valid 10 min.");
        otp("OTP for online purchase of Rs.2,499.00 at AMAZON RETAIL thru State Bank Debit Card 6074*****21 is 482917. Do not share this with anyone. -SBI");
    }

    @Test public void lookalikesFromTheThirdSet() {
        not("You have exceeded the maximum number of OTP attempts. OTP generation is blocked for your card XX4471 for the next 24 hours. HDFC Bank");
        not("Txn declined: Incorrect OTP entered for your Kotak Debit Card XX8102 at FLIPKART for Rs 1,899. 2 attempts left.");
        not("Zoom: Rohan is inviting you to a scheduled meeting. Meeting ID: 845 2231 7790 Passcode: 331822");
        otp("Confirm your LazyPay payment of Rs 349 to Swiggy with 660138. Don't share this with anyone. @lazypay.in #660138");
        otp("Your ride is confirmed! Driver: Ravi K. Auto: KA 03 AC 7781. *OTP: 3360* Fare estimate Rs 142.");
        otp("Ekart: Open-box delivery for your order. After checking the product, give code 771924 to the Wishmaster.");
        otp("Your Slack confirmation code is XJ4-K9P. It expires in 10 minutes.");
    }

    @Test public void numbersToCallOrTextAreNotCodes() {
        not("Never share your OTP/PIN/CVV with anyone & report suspicious calls to 1930");
        not("Dear Customer, never share OTP or CVV with anyone, for any help contact us on 18001234");
        not("To generate OTP on call, give a missed call on 5676766");
        not("For OTP related issues contact us at 1909");
        not("To get your OTP again, SMS RESEND to 567676");
        not("Share the OTP with our delivery partner only after you receive your parcel worth 1499");
        not("Your transaction of 4500 at DMart was successful without OTP as it is below the contactless limit");
        not("Use code 482913 to get Rs 100 off on your next ride");
        not("Your code review for PR 48291 is pending");
        not("Mummy ka phone pin 2580 hai");
    }

    @Test public void longBankMessagesAndPlainStatements() {
        otp("OTP for your transaction of INR 1,25,000.00 towards purchase at RELIANCE DIGITAL RETAIL LIMITED BANGALORE on your HDFC Bank Credit Card ending 4471 dated 12-12-2026 is 482913");
        otp("Your PIN is 482913");
        not("Deliver to: 14 Park Street, Kolkata, Pin - 700016");
    }

    @Test public void nullIsNotACode() {
        assertEquals(false, OtpClassifier.isOtp(null));
    }

    /**
     * A labelled corpus of realistic messages. Every miss is printed; the test fails if accuracy
     * drops below the floor, so a regex change that trades one case for five is caught.
     */
    @Test public void corpusAccuracy() throws Exception { score("/corpus.tsv", 99, 99); }

    /** A third set, weighted toward what an Indian phone receives. Also written blind. */
    @Test public void thirdCorpusAccuracy() throws Exception { score("/corpus3.tsv", 93, 98); }

    /** A second, larger set covering 27 languages. Written without sight of the classifier. */
    @Test public void secondCorpusAccuracy() throws Exception { score("/corpus2.tsv", 97, 99); }

    private static void score(String resource, int minRecall, int minSpecificity) throws Exception {
        InputStream in = OtpClassifierTest.class.getResourceAsStream(resource);
        if (in == null) fail(resource + " is missing from the test resources");
        int otpTotal = 0, otpHit = 0, otherTotal = 0, otherHit = 0;
        List<String> misses = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] f = line.split("\t", -1);
                if (f.length != 4) fail("corpus line does not have 4 fields: " + line);
                if (f[0].equals("label")) continue;
                boolean expected = f[0].equals("OTP");
                boolean actual = OtpClassifier.isOtp(f[3]);
                if (expected) { otpTotal++; if (actual) otpHit++; } else { otherTotal++; if (!actual) otherHit++; }
                if (expected != actual) misses.add((expected ? "MISSED OTP  " : "FALSE ALARM ") + f[2] + " | " + f[3]);
            }
        }
        for (String miss : misses) System.out.println(miss);
        System.out.println(resource + ": OTP " + otpHit + "/" + otpTotal + ", not OTP " + otherHit + "/" + otherTotal);
        assertTrue("corpus too small", otpTotal >= 80 && otherTotal >= 50);
        assertTrue("OTP recall below " + minRecall + "%: " + otpHit + "/" + otpTotal, otpHit * 100 >= otpTotal * minRecall);
        assertTrue("too many false alarms: " + (otherTotal - otherHit) + "/" + otherTotal,
                otherHit * 100 >= otherTotal * minSpecificity);
    }
}
