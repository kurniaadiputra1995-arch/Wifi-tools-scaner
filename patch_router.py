import re
with open('app/src/main/java/com/example/ui/MainControlCenterScreen.kt', 'r') as f:
    content = f.read()

new_routers = '''                FeatureType.SECURITY_AUDIT -> SecurityAuditDialog(viewModel, onDismiss = { viewModel.closeDialog() })
                FeatureType.THEME_TOGGLE -> { /* handled inline in viewModel */ }
                FeatureType.NETWORK_INTERFACES -> NetworkInterfacesDialog(viewModel, onDismiss = { viewModel.closeDialog() })
                FeatureType.SSL_CHECKER -> SslCheckerDialog(viewModel, onDismiss = { viewModel.closeDialog() })
                FeatureType.HTTP_HEADERS -> HttpHeadersDialog(viewModel, onDismiss = { viewModel.closeDialog() })
                FeatureType.IP_GEOLOCATION -> IpGeoDialog(viewModel, onDismiss = { viewModel.closeDialog() })
                FeatureType.HASH_CALCULATOR -> HashCalcDialog(viewModel, onDismiss = { viewModel.closeDialog() })
                FeatureType.PASSWORD_GEN -> PasswordGenDialog(viewModel, onDismiss = { viewModel.closeDialog() })
                FeatureType.BASE64_ENC_DEC -> Base64Dialog(viewModel, onDismiss = { viewModel.closeDialog() })
                FeatureType.URL_ENCODER -> UrlEncoderDialog(viewModel, onDismiss = { viewModel.closeDialog() })
                FeatureType.BANNER_GRABBER -> BannerGrabberDialog(viewModel, onDismiss = { viewModel.closeDialog() })
                FeatureType.DEVICE_INFO -> DeviceInfoDialog(viewModel, onDismiss = { viewModel.closeDialog() })'''

content = re.sub(r'                FeatureType\.SECURITY_AUDIT -> SecurityAuditDialog\(viewModel, onDismiss = \{ viewModel\.closeDialog\(\) \}\)\s*FeatureType\.THEME_TOGGLE -> \{ /\* handled inline in viewModel \*/ \}', new_routers, content)

with open('app/src/main/java/com/example/ui/MainControlCenterScreen.kt', 'w') as f:
    f.write(content)
