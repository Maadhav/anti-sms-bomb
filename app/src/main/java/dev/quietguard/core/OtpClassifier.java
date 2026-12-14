package dev.quietguard.core;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Tells one-time-code messages from everything else, using only the message text.
 *
 * A message counts as an OTP when it carries a plausible code and says, in some language, that the
 * code is for verifying or signing in. Amounts, account numbers, dates, phone numbers, order
 * numbers and postal codes are not codes. Bank alerts and promotions that merely mention "OTP"
 * ("never share your OTP") are not OTP messages.
 *
 * The answer is a heuristic. It cannot know whether the person asked for the code.
 */
public final class OtpClassifier {
    private OtpClassifier() {}

    private static final int MAX_CHARS = 700;

    // A run of 4 to 8 digits, or the same digits written with gaps: "123 456", "123-456",
    // "64 02 91", "5 5 1 9 0 3", "7719 2204".
    private static final Pattern NUMERIC = Pattern.compile(
            "(?<![0-9])(?:[0-9]{4} [0-9]{4}|[0-9]{3}[ -][0-9]{3}|[0-9]{2}(?: [0-9]{2}){1,3}|[0-9](?: [0-9]){3,7}"
            + "|[0-9]{4,8})(?![0-9])");

    // Mixed letters and digits such as "a1b2c3". Only trusted right next to a keyword.
    // A masked account number such as "xx4471" is not one.
    private static final Pattern MIXED = Pattern.compile(
            "(?<![a-z0-9*])(?!x+[0-9]+(?![a-z0-9]))(?=[a-z0-9]*[0-9][a-z0-9]*[0-9])(?=[a-z0-9]*[a-z])[a-z0-9]{5,8}(?![a-z0-9])");

    // Words that, sitting just before a number, make it a reference and not a code.
    private static final Pattern REFERENCE_BEFORE = Pattern.compile(
            "(?:(?<![a-z])(?:rs|inr|usd|eur|gbp|aed|sar|idr|rp|brl|mxn|ngn|kes|ksh|myr|rm|sgd|php|try|tl|amt|amount"
            + "|a/c|ac|acct|account|card|ending|ending with|ending in|no|number|num|nr|id|ref|reference"
            + "|order|txn|transaction|utr|awb|pnr|tracking|track|consignment|shipment|worth"
            + "|calls?(?: us)?(?: on| at| to)?|dial|helpline(?: no| number)?|toll free|tollfree"
            + "|customer care(?: on| at)?|contact(?: us)?(?: on| at)?|(?:sms|send|text) [a-z]{2,12} to"
            + "|(?:transaction|txn|payment|purchase|order|bill|recharge|refund) (?:of|for|worth)"
            + "|pincode|pin code|postal code|zip|zip code|flat|plot|house|sector"
            + "|flight|train|seat|invoice|bill|policy|folio|loan|imei|version|year|since|copyright|block|booking"
            + "|ticket|roll|roll no|cuenta|pedido|tarjeta|llama al|pesanan|kartu|hubungi|conta|cart[aã]o|ligue"
            + "|commande|carte|appelez|bestellung|konto|karte|rekening|akaun|hesap|kart)"
            + "|[₹$€£₦₱©]|पिन कोड|पिनकोड|हेल्पलाइन|खाता|ಸಹಾಯವಾಣಿ|โทร|اتصل على|اتصل|اکاؤنٹ|尾号|卡号|致电|拨打|電話|전화"
            + "|下4桁|下四桁|末尾)"
            + "\\s?[:#.\\-]?\\s?$");

    // Units that, sitting just after a number, make it a quantity and not a code.
    private static final Pattern UNIT_AFTER = Pattern.compile(
            "^\\s?(?:(?:rs|inr|usd|eur|tl|rupees|hrs|hours?|hr|mins?|minutes?|minutos?|menit|secs?|seconds?"
            + "|days?|gb|mb|kb|kg|km|kms|pts|points|coins|credits|units|kwh|ml|pcs|items|am|pm)(?![a-z])"
            + "|/-|%|₹|€|元|円|원|पर कॉल|पर काल|पर संपर्क|par call|pe call|로 신고|に電話)");

    private static final Pattern MONTH = Pattern.compile(
            "(?<![a-z])(?:jan|feb|mar|apr|may|jun|jul|aug|sep|sept|oct|nov|dec|january|february|march|april"
            + "|june|july|august|september|october|november|december)(?![a-z])");

    // Phrases that by themselves say "this is a verification code message".
    private static final Pattern STRONG = Pattern.compile(
            "(?<![a-z])(?:otp|o\\.t\\.p\\.?|otps|netcode|mtan|smstan"
            + "|one[- ]?time[- ]?(?:[a-z]{2,12} )?(?:password|passcode|pass code|pin|code|pwd|passkey)"
            + "|passcode|pass code"
            + "|(?:to |and )?verify (?:your |my |the |this )?(?:[a-z0-9]{2,14} )?(?:mobile |phone |contact )?(?:number|phone"
            + "|mobile|account|email|e-mail|identity|device|login|sign[- ]?in|registration|request|transaction)"
            + "|(?:code|key|pin|password) to (?:log ?in|sign ?in|sign ?up|reset|verify|confirm|complete|authenticate"
            + "|authori[sz]e|access|unlock|activate|register|link|add|change|update|view|open|download|proceed"
            + "|continue|finish|approve)"
            + "|(?:verification|verify|verifying|security|secure|login|log[- ]?in|sign[- ]?in|sign[- ]?up"
            + "|authentication|authorization|authorisation|auth|confirmation|activation|access"
            + "|registration|reset|recovery|validation|approval|unlock|2fa|two[- ]factor)"
            + "[- ](?:code|pin|password|number|key)"
            + "|authori[sz]e (?:it |this )?(?:with|using)|approve (?:it |this )?(?:with|using)"
            + "|c[oó]digo(?: unico| único)? (?:de |do |da |para )(?:verificaci[oó]n|verifica[cç][aã]o|seguridad"
            + "|seguran[cç]a|confirmaci[oó]n|confirma[cç][aã]o|acceso|acesso|autenticaci[oó]n|autentica[cç][aã]o"
            + "|activaci[oó]n|ativa[cç][aã]o|validaci[oó]n|valida[cç][aã]o|inicio de sesi[oó]n|login)"
            + "|clave (?:dinamica|dinámica|temporal|de un solo uso)|contrase[nñ]a (?:temporal|de un solo uso)"
            + "|senha (?:temporaria|temporária|de uso unico|de uso único)"
            + "|kode (?:verifikasi|otp|keamanan|konfirmasi|rahasia|akses|otentikasi|aktivasi|login|masuk)"
            + "|kod (?:weryfikacyjny|potwierdzenia|pengesahan|pengaktifan|keselamatan)"
            + "|code (?:de |d')(?:v[eé]rification|s[eé]curit[eé]|confirmation|validation|connexion|acc[eè]s"
            + "|authentification|activation)"
            + "|(?:best[aä]tigungs|sicherheits|verifizierungs|verifikations|aktivierungs|anmelde|einmal|zugangs"
            + "|freischalt)-?(?:code|passwort|kennwort|pin)"
            + "|(?:ihre|deine|die|eine) tan"
            + "|(?:do[gğ]rulama|onay|g[uü]venlik|teslimat|aktivasyon) (?:kodu|[sş]ifre)[a-zıüşöçğ]*"
            + "|tek kullan[ıi]ml[ıi]k (?:[sş]ifre|kod)[a-zıüşöçğ]*"
            + "|codice di (?:verifica|sicurezza|conferma|accesso)"
            + "|(?:verificatie|bevestigings|beveiligings)code"
            + "|m[aã] (?:x[aá]c (?:minh|nh[aậ]n|th[uự]c)|otp))(?![a-z])"
            // Scripts without spaces or with their own word shapes: plain substring matches.
            + "|ओटीपी|ओ\\.टी\\.पी|ओ टी पी|सत्यापन कोड|वेरिफिकेशन कोड|वन टाइम पासवर्ड|पासकोड"
            + "|رمز التحقق|كود التحقق|رمز التأكيد|كود التفعيل|رمز التفعيل|رمز الأمان|كلمة المرور لمرة واحدة|رمز الدخول"
            + "|код подтверждения|код верификации|код для входа|проверочный код|код безопасности|одноразовый пароль"
            + "|验证码|驗證碼|校验码|動態密碼|动态密码|取件码|取件碼|提货码|認証コード|確認コード|認証番号|確認番号|ワンタイムパスワード"
            + "|کد تایید|کد تأیید|رمز یکبار مصرف|एक बार प्रयोग होने वाला पासवर्ड|एकवेळ पासवर्ड|ଓଟିପି|অ'টিপি"
            + "|인증번호|인증 번호|인증코드|인증 코드|รหัสยืนยัน|รหัส otp"
            + "|ওটিপি|যাচাইকরণ কোড|ওয়ান টাইম পাসওয়ার্ড|ஓடிபி|சரிபார்ப்புக் குறியீடு|ஒருமுறை கடவுச்சொல்"
            + "|ఓటిపి|ధృవీకరణ కోడ్|వన్ టైమ్ పాస్వర్డ్|వన్ టైమ్ పాస్వర్డ్|ಒಟಿಪಿ|ಪರಿಶೀಲನಾ ಕೋಡ್|ಒನ್ ಟೈಮ್ ಪಾಸ್ವರ್ಡ್|ಒನ್ ಟೈಮ್ ಪಾಸ್ವರ್ಡ್"
            + "|ഒടിപി|സ്ഥിരീകരണ കോഡ്|വൺ ടൈം പാസ്വേഡ്|ઓટીપી|ચકાસણી કોડ|વન ટાઇમ પાસવર્ડ|ਓਟੀਪੀ|ਵਨ ਟਾਈਮ ਪਾਸਵਰਡ"
            + "|او ٹی پی|تصدیقی کوڈ|ون ٹائم پاس ورڈ");

    // Generic "code" words. Only trusted when a code sits right beside them.
    private static final Pattern WEAK = Pattern.compile(
            "(?<![a-z])(?:code|c[oó]digo|kode|kod|kodu|kodun|kodunuz|codice|pin|password|passwort|kennwort"
            + "|contrase[nñ]a|clave|senha|mot de passe|vcode|token|[sş]ifre|[sş]ifreniz|verification"
            + "|verificaci[oó]n|verifica[cç][aã]o|v[eé]rification|verifikasi)(?![a-z])"
            + "|कोड|पिन|पासवर्ड|رمز|كود|کد|код|пароль|รหัส|কোড|ক'ড|পিন|পাসওয়ার্ড|குறியீடு|கடவுச்சொல்|కోడ్|పిన్|పాస్వర్డ్"
            + "|పాస్వర్డ్|ಕೋಡ್|ಪಿನ್|ಪಾಸ್ವರ್ಡ್|ಪಾಸ್ವರ್ಡ್|കോഡ്|പിൻ|പാസ്വേഡ്|പാസ്വേഡ്|કોડ|પિન|પાસવર્ડ|ਕੋਡ|ਪਿੰਨ|ਪਾਸਵਰਡ|କୋଡ୍|کوڈ|پن|پاس ورڈ"
            + "|コード|番号|코드");

    // "Enter 6031", "Use 482913": only trusted with the code immediately after.
    private static final Pattern ENTER = Pattern.compile(
            "(?<![a-z])(?:enter|use|type|ingresa|ingrese|usa|use o|digite|gunakan|masukkan|utilisez|saisissez"
            + "|entrez|geben sie|verwenden sie)(?: the| el| la| o| kode| code| le)? (?=[*]?[0-9])");

    // The same instruction in languages that put the verb after the code: "518203 दर्ज करें".
    private static final Pattern ENTER_AFTER = Pattern.compile(
            "^[*]?\\s?(?:दर्ज करें|डालें|एंटर करें|का उपयोग करें|use kare?i?n|daa?lei?n|enter kare?i?n|se (?:login|log in|verify|sign in) kar"
            + "|ಬಳಸಿ|ನಮೂದಿಸಿ"
            + "|ఉపయోగించండి|నమోదు చేయండి|பயன்படுத்தவும்|உள்ளிடவும்|ഉപയോഗിക്കുക|નો ઉપયોગ કરો|দিন|ব্যবহার করুন"
            + "|girin|giriniz|kullan[ıi]n|を入力|를 입력|을 입력)");

    // "Do not share this" in many languages: the surest sign that a number is a secret code.
    private static final Pattern DO_NOT_SHARE = Pattern.compile(
            "(?:do not|don't|dont|never|not) (?:share|disclose|give|tell|reveal)|keep it to yourself|share na kar"
            + "|kisi ko na bata|kisi ko mat bata|mat batana|никому не сообщ"
            + "|kisi ke saath share|no (?:lo |la )?compart|n[aã]o (?:o |a )?compartilh|jangan (?:bagikan|berikan"
            + "|beritahu|kongsi)|ne (?:le |la )?partage|niemals weiter|nicht weitergeben|mit niemandem|kimseyle payla"
            + "|non condivid|никому не сообщ|не сообщайте|किसी को न बताएं|किसी के साथ साझा न करें|शेयर न करें|साझा न करें"
            + "|কাউকে|யாரிடமும்|ఎవరితోనూ|ఎవరికీ|ಯಾರಿಗೂ|ಯಾರೊಂದಿಗೂ|ആരുമായും|કોઈની સાથે|ਕਿਸੇ ਨਾਲ|کسی کو نہ|لا تشارك"
            + "|请勿|切勿|絶対に教えない|教えないで|알려주지|공유하지|ห้ามบอก|อย่าบอก|không chia sẻ");

    // An all-capitals code right after a code word, such as "code is QPLKHTRM" or "passcode H8M3-TQ52".
    // Checked before lower-casing, because the capitals are the evidence.
    private static final Pattern CAPITALS = Pattern.compile(
            "(?i:code|otp|passcode|password|pin|use|enter)(?-i)(?:\\s+is|\\s*[:=])?\\s{0,2}[*]?"
            + "([A-Z0-9]{3,10}(?:-[A-Z0-9]{3,10})?)(?![A-Za-z0-9])");

    // A word near a weak "code" that turns it into some other kind of code: a coupon, a door, a postcode.
    private static final Pattern WEAK_QUALIFIER = Pattern.compile(
            "(?<![a-z])(?:promo|coupon|discount|voucher|offer|referral|refer|invite|gift|zip|postal|area"
            + "|country|ifsc|swift|branch|qr|bar|error|product|item|booking|order|tracking|pnr|customer"
            + "|employee|member|source|sort|status|hs|dress|gate|door|buzzer|lock|locker|entry|building|society"
            + "|alarm|garage|safe|lift|intercom|wifi|wi-fi|wlan|atm|upi|mpin|sim|puk|venue|exam|centre|center"
            + "|roll|class|course|subject|store|shop|school|college|hall|batch|team|project|model|serial|review"
            + "|phone|mobile|laptop|tablet|screen|card|debit|credit"
            + "|promocional|promocion|promoci[oó]n|cup[oó]n|descuento|desconto|cupom|diskon|promosi"
            + "|cancello|port[aã]o|port[oó]n|puerta|portal|porte|portail|tor|pintu|gerbang|kap[ıi])(?![a-z])"
            + "|tür|домофон|подъезд|घर का|दरवाज|गेट|玄関|ドア|门禁|門禁");

    // Words that mark a promotion. A numeric coupon reads just like "code is 2024".
    private static final Pattern PROMOTION = Pattern.compile(
            "(?<![a-z])(?:cashback|coupon|promo|sale|offer|offers|discount|voucher|flat rs|upto|up to|lakh|crore"
            + "|winner|you won|congratulations|pre-approved|preapproved|credit limit|click here|shop now"
            + "|buy now|order now|book now|apply now)(?![a-z])|% off|%off|[0-9] off(?![a-z])");

    // What may stand between a code word and its code in the tightest wording: "code is 4821", "PIN: 4821".
    private static final Pattern TIGHT = Pattern.compile("\\s?(?:is|:|=|-)?\\s?[*]?");

    // "... is 482913": the words just before a code that is being stated.
    private static final Pattern STATED = Pattern.compile("(?<![a-z])is\\s?[:\\-]?\\s?$");

    // Passcodes for meetings are lasting room codes, not one-time codes.
    private static final Pattern MEETING = Pattern.compile(
            "(?<![a-z])(?:meeting id|meeting passcode|webinar id|scheduled meeting|join the meeting|join zoom meeting"
            + "|meeting link)(?![a-z])");

    // The last line of a message meant to be read automatically by a website: "@example.com #482913".
    private static final Pattern WEB_OTP = Pattern.compile("@[a-z0-9.\\-]+\\.[a-z]{2,} #[0-9a-z]{4,10}\\s*$");

    // Abbreviations whose full stop does not end a sentence: "RR No. 22918 is 4471".
    private static final Pattern ABBREVIATION = Pattern.compile(
            "(?<![a-z])(?:no|nos|rs|mr|mrs|ms|dr|st|ref|txn|ac|a/c|inr|amt|ltd|pvt|approx|min|max|tel|ph|mob|dt)$");

    // Signs that a message is an alert, bill, delivery update or promotion.
    private static final Pattern OTHER_PURPOSE = Pattern.compile(
            "(?<![a-z])(?:debited|credited|withdrawn|deposited|spent|refunded|reversed|avl bal|avbl bal"
            + "|avail bal|available balance|a/c bal|closing bal|balance is|bal rs|bal inr|txn id|utr|upi ref"
            + "|ref no|neft|imps|rtgs|statement|due on|due date|overdue|bill of|emi of|recharge of|recharged"
            + "|data pack|validity|delivered|out for delivery|shipped|dispatched|will be delivered"
            + "|cashback|coupon|promo|sale|offer|offers|discount|voucher|flat rs|upto|up to|lakh|crore"
            + "|winner|you won|congratulations|pre-approved|preapproved|credit limit|click here|shop now"
            + "|buy now|order now|book now|apply now|was successful|is successful"
            + "|successfully|password changed|password was changed|new login|logged in|signed in)(?![a-z])"
            + "|% off|%off|[0-9] off(?![a-z])");

    private static final Pattern SENTENCE_BREAK = Pattern.compile("[.!?।؟]\\s|[。۔\\n]");

    /** True when the text reads as a one-time code or verification code message. */
    public static boolean isOtp(CharSequence message) {
        if (message == null) return false;
        String text = normalize(message);
        if (text.length() < 4) return false;

        if (MEETING.matcher(text).find()) return false;
        if (WEB_OTP.matcher(text).find()) return true;
        List<int[]> codes = numericCodes(text);
        List<int[]> strong = spans(STRONG, text);

        // A code word and a code in the same sentence. This is the main road; alerts that only
        // mention OTPs ("never share your OTP. Call 1930") keep the two in different sentences.
        boolean otherPurpose = OTHER_PURPOSE.matcher(text).find();
        if (!strong.isEmpty()) {
            List<int[]> bindable = new ArrayList<>(codes);
            bindable.addAll(mixedCodes(text));
            for (int[] keyword : strong)
                for (int[] code : bindable) {
                    if (bound(text, keyword, code, 140, 60)) return true;
                    // Banks put the amount, merchant, card and date between the two: "OTP for your
                    // transaction of ... on card ending 4471 dated 12-12-2026 is 482913".
                    if (!otherPurpose && keyword[1] <= code[0] && code[0] - keyword[1] <= 320
                            && STATED.matcher(text.substring(Math.max(0, code[0] - 5), code[0])).find()
                            && !sentenceEnds(text, keyword[1], code[0])) return true;
                }
        }
        if (!strong.isEmpty() && !otherPurpose && capitalsCode(message)) return true;
        if (codes.isEmpty()) return false;
        // "<#>" opens the messages apps read automatically to verify a phone number.
        if (text.startsWith("<#>")) return true;
        if (otherPurpose) {
            // A bank message can carry a reference number and still deliver a code. Only the
            // tightest wording counts here ("code is 28461973"), and never in a promotion.
            if (PROMOTION.matcher(text).find()) return false;
            for (int[] keyword : spans(WEAK, text)) {
                if (qualified(text, keyword)) continue;
                for (int[] code : codes)
                    if (keyword[1] <= code[0] && !postalPin(text, keyword, code)
                            && TIGHT.matcher(text.substring(keyword[1], code[0])).matches()) return true;
            }
            return false;
        }

        List<int[]> weak = new ArrayList<>();
        for (int[] keyword : spans(WEAK, text)) if (!qualified(text, keyword)) weak.add(keyword);
        for (int[] keyword : weak)
            for (int[] code : codes) {
                // In India "PIN 560034" is a postal code far more often than a six-digit secret.
                if (postalPin(text, keyword, code)) continue;
                if (keyword[1] <= code[0] && bound(text, keyword, code, 30, 0)) return true;
                // "482913 is your Uber code": only plain words may sit between the two.
                if (code[1] <= keyword[0] && keyword[0] - code[1] <= 48
                        && plainWords(text, code[1], keyword[0])) return true;
            }
        // A code, then "do not share it": a code word anywhere is enough. The order matters:
        // awareness messages warn first and give a helpline number afterwards.
        if (!weak.isEmpty() || !strong.isEmpty()) {
            Matcher warning = DO_NOT_SHARE.matcher(text);
            if (warning.find()) for (int[] code : codes) if (code[1] <= warning.start()) return true;
        }

        Matcher enter = ENTER.matcher(text);
        while (enter.find())
            for (int[] code : codes)
                if (code[0] - enter.end() >= 0 && code[0] - enter.end() <= 1) return true;
        for (int[] code : codes)
            if (ENTER_AFTER.matcher(text.substring(code[1], Math.min(text.length(), code[1] + 28))).find()) return true;
        return false;
    }

    /** True when a weak code word is really about a coupon, a door, a postcode and so on. */
    private static boolean qualified(String text, int[] keyword) {
        String before = text.substring(Math.max(0, keyword[0] - 18), keyword[0]);
        String after = text.substring(keyword[1], Math.min(text.length(), keyword[1] + 20));
        // "promo code", "door ka code": the qualifier comes just before, give or take a small word.
        Matcher lead = WEAK_QUALIFIER.matcher(before);
        while (lead.find()) if (fewPlainWords(before.substring(lead.end()), 1)) return true;
        // "codice del cancello", "the code for the gym locker": or just after.
        Matcher trail = WEAK_QUALIFIER.matcher(after);
        while (trail.find()) if (fewPlainWords(after.substring(0, trail.start()), 3)) return true;
        // "pin code" and "पिन कोड" are postal codes.
        String word = text.substring(keyword[0], keyword[1]);
        return (word.equals("pin") && after.startsWith(" code")) || (word.equals("code") && before.endsWith("pin "))
                || (word.equals("पिन") && after.startsWith(" कोड")) || (word.equals("कोड") && before.endsWith("पिन "));
    }

    private static boolean postalPin(String text, int[] keyword, int[] code) {
        String word = text.substring(keyword[0], keyword[1]);
        if (!(word.equals("pin") || word.equals("पिन")) || keyword[1] > code[0] || code[1] - code[0] != 6) return false;
        return !STATED.matcher(text.substring(keyword[1], code[0])).find();
    }

    /** True when the stretch is at most {@code words} plain words: no punctuation and no digits. */
    private static boolean fewPlainWords(String gap, int words) {
        if (!plainWords(gap, 0, gap.length())) return false;
        String trimmed = gap.trim();
        return trimmed.isEmpty() || trimmed.split(" +").length <= words;
    }

    /** True when the stretch holds only letters, spaces and apostrophes: no punctuation, no digits. */
    private static boolean plainWords(String text, int from, int to) {
        for (int i = from; i < to; i++) {
            char c = text.charAt(i);
            if (!(Character.isLetter(c) || c == ' ' || c == '\'' || c == '’' || c == '*'
                    || Character.getType(c) == Character.NON_SPACING_MARK
                    || Character.getType(c) == Character.COMBINING_SPACING_MARK)) return false;
        }
        return true;
    }

    private static boolean capitalsCode(CharSequence raw) {
        CharSequence clipped = raw.length() > MAX_CHARS ? raw.subSequence(0, MAX_CHARS) : raw;
        Matcher m = CAPITALS.matcher(Normalizer.normalize(clipped, Normalizer.Form.NFKC));
        while (m.find()) {
            String token = m.group(1);
            int letters = 0, vowels = 0, digits = 0;
            for (int i = 0; i < token.length(); i++) {
                char c = token.charAt(i);
                if (Character.isLetter(c)) { letters++; if ("AEIOU".indexOf(c) >= 0) vowels++; }
                else if (Character.isDigit(c)) digits++;
            }
            if (letters == 0 || token.length() < 6) continue; // pure digits are judged with the numeric codes
            // Letters and digits mixed is a code. All letters is a code only if it does not read
            // like a word: "QPLKHTRM" yes, "EXPIRED" or "SUCCESSFUL" no.
            if (digits > 0 || vowels * 4 <= letters) return true;
        }
        return false;
    }

    /**
     * True when keyword and code sit in the same sentence close together: the keyword at most
     * {@code after} characters before the code, or the code at most {@code before} characters
     * before the keyword.
     */
    private static boolean bound(String text, int[] keyword, int[] code, int after, int before) {
        int from, to, limit;
        if (keyword[1] <= code[0]) { from = keyword[1]; to = code[0]; limit = after; }
        else if (code[1] <= keyword[0]) { from = code[1]; to = keyword[0]; limit = before; }
        else return true; // overlapping, such as "otp123456" forms split by punctuation
        if (to - from > limit) return false;
        return !sentenceEnds(text, from, to);
    }

    /** True when a sentence ends between the two positions. "No." and "Rs." do not end one. */
    private static boolean sentenceEnds(String text, int from, int to) {
        Matcher m = SENTENCE_BREAK.matcher(text).region(from, to);
        while (m.find()) {
            if (text.charAt(m.start()) != '.') return true;
            if (!ABBREVIATION.matcher(text.substring(Math.max(0, m.start() - 8), m.start())).find()) return true;
        }
        return false;
    }

    private static List<int[]> spans(Pattern pattern, String text) {
        List<int[]> found = new ArrayList<>();
        Matcher m = pattern.matcher(text);
        while (m.find()) found.add(new int[] {m.start(), m.end()});
        return found;
    }

    private static List<int[]> numericCodes(String text) {
        List<int[]> found = new ArrayList<>();
        Matcher m = NUMERIC.matcher(text);
        while (m.find()) if (plausibleCode(text, m.start(), m.end())) found.add(new int[] {m.start(), m.end()});
        return found;
    }

    private static List<int[]> mixedCodes(String text) {
        List<int[]> found = new ArrayList<>();
        Matcher m = MIXED.matcher(text);
        while (m.find()) found.add(new int[] {m.start(), m.end()});
        return found;
    }

    private static boolean plausibleCode(String text, int start, int end) {
        char before1 = start > 0 ? text.charAt(start - 1) : ' ';
        char before2 = start > 1 ? text.charAt(start - 2) : ' ';
        char after1 = end < text.length() ? text.charAt(end) : ' ';
        char after2 = end + 1 < text.length() ? text.charAt(end + 1) : ' ';
        // Part of a longer spaced or punctuated number: a phone number, date, amount or time.
        if (joiner(before1) && digit(before2)) return false;
        if (joiner(after1) && digit(after2)) return false;
        // A comma joins digits only as a thousands separator: "4,218" yes, "3068,10 minutes" no.
        if (before1 == ',' && digit(before2)) return false;
        if (after1 == ',' && digitsAt(text, end + 1) == 3) return false;
        // Masked account numbers, hashtags, handles and glued letters ("xx1234", "#1234", "ab1234").
        if (before1 == 'x' || before1 == '#' || before1 == '+' || before1 == '@'
                || before1 == '/' || before1 == '_') return false;
        // "*482913*" is a code in bold; "**1234" and "6019****" are masked numbers.
        if (before1 == '*' && after1 != '*') return false;
        if (after1 == '*' && after2 == '*') return false;
        if (start >= 3 && masked(text.charAt(start - 2)) && masked(text.charAt(start - 3)) && before1 == ' ') return false;
        // Only Latin letters glue: scripts written without spaces put a code right against a word.
        if (latin(before1) || latin(after1) || after1 == '_' || after1 == '@') return false;
        if (before1 == '=' && insideLink(text, start)) return false;
        if (REFERENCE_BEFORE.matcher(text.substring(Math.max(0, start - 28), start)).find()) return false;
        if (UNIT_AFTER.matcher(text.substring(end, Math.min(text.length(), end + 10))).find()) return false;
        if (end - start == 4) {
            int value = Integer.parseInt(text.substring(start, end));
            if (value >= 1990 && value <= 2039) {
                String around = text.substring(Math.max(0, start - 14), Math.min(text.length(), end + 14));
                if (MONTH.matcher(around).find()) return false;
            }
        }
        return true;
    }

    private static boolean masked(char c) { return c == 'x' || c == '*'; }

    private static int digitsAt(String text, int from) {
        int n = 0;
        while (from + n < text.length() && digit(text.charAt(from + n))) n++;
        return n;
    }

    /** True when the number is a parameter in a web address, such as "?id=482913". */
    private static boolean insideLink(String text, int at) {
        int from = at;
        while (from > 0 && text.charAt(from - 1) != ' ' && text.charAt(from - 1) != '\n') from--;
        String token = text.substring(from, at);
        return token.contains("://") || token.contains("www.") || token.contains("?") || token.contains("&");
    }

    private static boolean digit(char c) { return c >= '0' && c <= '9'; }

    private static boolean latin(char c) { return (c >= 'a' && c <= 'z') || (c >= '\u00e0' && c <= '\u00ff'); }

    /** Characters that join groups of digits into one longer number. */
    private static boolean joiner(char c) {
        return c == ' ' || c == '-' || c == '/' || c == '.' || c == ':';
    }

    /** Lower-cases, folds every script's digits to 0-9 and tidies invisible characters. */
    static String normalize(CharSequence raw) {
        CharSequence clipped = raw.length() > MAX_CHARS ? raw.subSequence(0, MAX_CHARS) : raw;
        String folded = Normalizer.normalize(clipped, Normalizer.Form.NFKC);
        if (folded.length() > MAX_CHARS * 2) folded = folded.substring(0, MAX_CHARS * 2);
        StringBuilder out = new StringBuilder(folded.length());
        boolean lastSpace = true;
        for (int i = 0; i < folded.length(); i++) {
            char c = folded.charAt(i);
            if (c == '\n') { out.append('\n'); lastSpace = true; continue; }
            // Joiners and direction marks live inside words in several scripts: drop, do not split.
            if (c == '\u200b' || c == '\u200c' || c == '\u200d' || c == '\ufeff' || c == '\u200e'
                    || c == '\u200f' || c == '\u2060') continue;
            if (Character.isWhitespace(c) || Character.isSpaceChar(c)) {
                if (!lastSpace) out.append(' ');
                lastSpace = true; continue;
            }
            lastSpace = false;
            if (Character.isDigit(c)) {
                int value = Character.digit(c, 10);
                out.append(value >= 0 ? (char) ('0' + value) : c);
            } else {
                out.append(Character.toLowerCase(c));
            }
        }
        return out.toString().trim();
    }
}
