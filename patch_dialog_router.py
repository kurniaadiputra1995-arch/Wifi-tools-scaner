import re
with open('app/src/main/java/com/example/ui/MainControlCenterScreen.kt', 'r') as f:
    content = f.read()

new_router = '''                FeatureType.BANNER_GRABBER -> BannerGrabberDialog(viewModel, onDismiss = { viewModel.closeDialog() })
                FeatureType.DEVICE_INFO -> DeviceInfoDialog(viewModel, onDismiss = { viewModel.closeDialog() })
                FeatureType.INVENTORY_DB -> InventoryDbDialog(viewModel, onDismiss = { viewModel.closeDialog() })
                FeatureType.NMAP_ENGINE -> NmapEngineDialog(viewModel, onDismiss = { viewModel.closeDialog() })
                FeatureType.AI_ADVISOR -> AiAdvisorDialog(viewModel, onDismiss = { viewModel.closeDialog() })'''

content = re.sub(r'                FeatureType\.BANNER_GRABBER -> BannerGrabberDialog\(viewModel, onDismiss = \{ viewModel\.closeDialog\(\) \}\)\s*FeatureType\.DEVICE_INFO -> DeviceInfoDialog\(viewModel, onDismiss = \{ viewModel\.closeDialog\(\) \}\)', new_router, content)

with open('app/src/main/java/com/example/ui/MainControlCenterScreen.kt', 'w') as f:
    f.write(content)
