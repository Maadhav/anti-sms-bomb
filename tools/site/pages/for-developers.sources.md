# for-developers/: where each claim comes from

Both reports were fetched again on 25 December 2026 and every quotation below was matched word for
word against the page text by script (21 of 21 found).

- **Cyble**: https://cyble.com/blog/sms-otp-bombing-campaign-targeting-multiple-regions/
  Heading on the page: "SMS & OTP Bombing Campaigns: Evolving API Abuse Targeting Multiple Regions".
  Page metadata: `datePublished` 2026-02-11, `dateModified` 2026-08-25.
- **CloudSEK**: https://www.cloudsek.com/threatintelligence/rogue-scripts-are-exploiting-otp-verification-apis-to-send-heaps-of-otp-smses-hold-the-potential-of-triggering-service-disruptions
  Page text: "Updated on November 6, 2023 Published on August 28, 2023".

| Claim on the page | Exact text in the source | Source |
|---|---|---|
| The list is sign-up forms and login pages | "Manual Testing: Identifying login pages and registration forms that trigger SMS verification" | Cyble |
| About 20 repositories analysed | "Our investigation analyzed around 20 of the most active and recently maintained repositories to characterize current attack capabilities." | Cyble |
| About 843 endpoints | "Across these repositories, there are ~843 vulnerable, cataloged API endpoints from legitimate organizations: e-commerce platforms, financial institutions, government services, and telecommunications providers." | Cyble |
| Regional split | "Iran-focused endpoints dominate the observed sample at 61.68% (~520 endpoints), followed by India at 16.96% (~143 endpoints)." | Cyble |
| Sectors | "CRIL's investigation identified coordinated abuse of authentication endpoints across the telecommunications, financial services, e-commerce, ride-hailing, and government sectors" | Cyble |
| Why endpoints are listed (Cyble) | "Each endpoint lacks adequate rate limiting or CAPTCHA protection, enabling automated exploitation." | Cyble |
| Repositories naming Indian companies | "XVigil discovered multiple github repositories with mentions of Indian companies and their APIs." | CloudSEK |
| 44 APIs for India | "Number of Exposed APIs according to the country India 44 Indonesia 1 Russia 81" | CloudSEK |
| Not re-tested; some tools archived | "Note - These graphs are based on APIs found and collated from the source code of multiple sms bombing tools, some of which are archived now. Cloudsek researchers refrained from testing these APIs for their current vulnerability status." | CloudSEK |
| Why endpoints are listed (CloudSEK) | "These APIs allow anyone to send unlimited OTP SMSes to any number without any rate limiting or CAPTCHA protection, which leads to abuse of these APIs by automated tools." | CloudSEK |
| The brand pays | "Additionally all these tools are free because the major chunk of cost is taken up by the sms sending APIs which are owned by the brands. One such OTP sms could cost up to 20 paisa for a brand." | CloudSEK |
| Cost per message (Cyble) | "Cost per OTP SMS $0.05 to $0.20 per message" | Cyble |
| Brand sentiment | "Potential clients could develop a negative sentiment against the company." | CloudSEK |
| Real users cannot get codes | "User access issues Legitimate users are unable to receive verification codes" | Cyble |
| Cover for login attempts | "This attack could also be used as a veil to hide illegitimate login attempts made by the threat actors to gain access to the users device." | CloudSEK |
| Approval prompt tapped by accident (paraphrased, not quoted, because the source misspells a word) | "if the user tries to clear the notifications manually they might accidently click on a MFA prompt thus granting access to the attacker." | CloudSEK |
| Rate limiting is first for API owners; 67% lack it | "For Service Providers (API Owners) CRITICAL Priority 1. Implement Comprehensive Rate Limiting Rationale 67% of targeted endpoints lack basic rate controls" | Cyble |
| Suggested limits | "Per-IP Limiting: Maximum 5 OTP requests per hour. Per-Phone Limiting: Maximum 3 OTP requests per 15 minutes. Per-Session Limiting: Maximum 10 total verification attempts" | Cyble |
| 81% | "Evidence Would have blocked 81% of observed attack patterns" | Cyble |
| Dynamic CAPTCHA; 33% | "2. Deploy Dynamic CAPTCHA Rationale 33% of tools exploit hardcoded reCAPTCHA tokens" | Cyble |
| Request pattern analysis and phone number validation | "5. Request Pattern Analysis" ; "6. Phone Number Validation" | Cyble |
| CloudSEK's list for brands | "Rate Limiting and Throttling" ; "CAPTCHA and Human Verification" ; "Abuse Detection and Blocking" ; "Monitoring and Analytics" | CloudSEK |
| Search code hosts for your endpoint | "Monitor github repositories for mentions of your API in source code of such tools." | CloudSEK |
| Tools rotate addresses | "Proxy Support: Rotation of IP addresses to evade rate limiting" | Cyble |

## Not from the reports

- The six-point list under "What I would do" and the ten-requests check are general engineering
  practice, and the page says so in its first sentence of that section.
- About the author, the page says only: he was SMS bombed himself, found no fix, and built a small
  open-source Android app (as told by the owner on 25 December 2026).
- About the app: it notices the flood, switches notification sound off while it lasts, clears the
  alerts, cannot stop the messages, is free, open source and has no internet permission
  (`README.md` lines 3-9, 42, 78).

## Changed from the draft in `marketing/launch/5-article.md`

- "a few hundred genuine services text that person a login code within minutes": no source for the
  figure, so it now says "a long line of genuine companies".
- "looked at about 20 of the most active bombing repositories in February 2026": the report was
  published on 11 February 2026 and describes activity "through late 2025 and continuing into 2026";
  it does not say the analysis was done in February. The page now gives the publication date.
- "CloudSEK reported the same pattern in August 2023": kept, with the day (28 August 2023).
- "If ten messages arrive, so will the next person's three hundred": the figure was rhetorical and
  is gone.
- "A few codes per number per hour": replaced by Cyble's own suggested limits, quoted.
- CloudSEK's report also quotes a lawyer on which laws apply and lists the tools by name. Neither
  is repeated: the site makes no legal claims and names no bombing tool.
- Not used although confirmed: Russia 81 and Indonesia 1 in CloudSEK's chart; Cyble's "75% of
  analyzed tools implementing SSL bypass and 58% using User-Agent randomization"; Cyble's attack
  cost of "$500 to $2,000 per attack" for 10,000 messages.
