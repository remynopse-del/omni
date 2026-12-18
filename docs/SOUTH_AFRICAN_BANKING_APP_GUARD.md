# South African banking app protection

## Audit finding
SensitiveAppGuard included a broad set of Brazilian, US and international banking packages but omitted several major South African banking apps. That meant package-based suspension could fail to recognize apps such as FNB, Capitec, Standard Bank, Nedbank, Absa, Discovery Bank and GoTyme.

## Change
Add verified Google Play package IDs for:
- FNB Banking App: `za.co.fnb.connect.itt`
- Capitec Bank: `capitec.acuity.mobile.prod`
- Standard Bank: `com.sbg.mobile.phone`
- Nedbank Money: `za.co.nedbank`
- Absa Banking App: `com.barclays.absa.banking`
- Discovery Bank: `bank.discovery.banking.production.release`
- GoTyme Bank: `za.co.gotyme`
- Legacy TymeBank app: `consumer.cbsa.smartapp`
- Absa Access: `za.co.absa.absaaccess`

Also add matching app labels and package-name keywords, plus regression tests. The legacy TymeBank package is retained for existing installations while users migrate to GoTyme.

## Package sources
- [FNB](https://play.google.com/store/apps/details?id=za.co.fnb.connect.itt)
- [Capitec](https://play.google.com/store/apps/details?id=capitec.acuity.mobile.prod)
- [Standard Bank](https://play.google.com/store/apps/details?id=com.sbg.mobile.phone)
- [Nedbank](https://play.google.com/store/apps/details?id=za.co.nedbank)
- [Absa](https://play.google.com/store/apps/details?id=com.barclays.absa.banking)
- [Discovery Bank](https://play.google.com/store/apps/details?id=bank.discovery.banking.production.release)
- [GoTyme](https://play.google.com/store/apps/details?id=za.co.gotyme)
- [Legacy TymeBank](https://play.google.com/store/apps/details?id=consumer.cbsa.smartapp)
- [Absa Access](https://play.google.com/store/apps/details?id=za.co.absa.absaaccess)

## Validation required
- Run Android unit tests and lint.
- Verify each installed package is detected on device.
- Verify ordinary apps and labels remain unaffected.
