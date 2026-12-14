# Security

Anti SMS Bomb can read notifications, and in the full build incoming texts. A flaw here matters.

## Reporting

Please report privately, not in a public issue: on this repository open **Security**, then
**Report a vulnerability**. You will get an answer there.

Worth reporting, among other things:

- any way message content, senders or codes could leave the phone or be read by another app;
- any way another app could switch the guard off, or make it silence or clear alerts it should not;
- anything kept on the phone beyond what the privacy policy says (sender, time, 30 days);
- a crafted message or notification that crashes the listener or defeats detection in a way that
  hides an alert the person needed to see.

## What is supported

The latest release. The app has no internet permission, so fixes reach people only through an
update from Google Play or a new release here.
