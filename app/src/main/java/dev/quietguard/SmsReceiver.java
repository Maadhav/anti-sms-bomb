package dev.quietguard;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.provider.Telephony;
import android.telephony.SmsMessage;

/**
 * Reads each incoming text as Android announces it, to learn who sent an OTP. The phone's own SMS
 * app still receives and stores the message; this app cannot block, change or delete it.
 * Only runs if the person granted the SMS permission.
 */
public final class SmsReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) {
        if (intent == null || !Telephony.Sms.Intents.SMS_RECEIVED_ACTION.equals(intent.getAction())) return;
        try {
            SmsMessage[] parts = Telephony.Sms.Intents.getMessagesFromIntent(intent);
            if (parts == null || parts.length == 0 || parts[0] == null) return;
            StringBuilder body = new StringBuilder();
            for (SmsMessage part : parts)
                if (part != null && part.getDisplayMessageBody() != null) body.append(part.getDisplayMessageBody());
            String sender = parts[0].getDisplayOriginatingAddress();
            Guard.of(context).onSms(sender == null ? "" : sender, body.toString(), System.currentTimeMillis());
        } catch (RuntimeException e) {
            // A text we cannot parse is simply not counted.
            Guard.warn("could not read an incoming text", e);
        }
    }
}
