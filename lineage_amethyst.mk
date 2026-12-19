#
# SPDX-FileCopyrightText: The LineageOS Project
# SPDX-License-Identifier: Apache-2.0
#

# Inherit from those products. Most specific first.
$(call inherit-product, $(SRC_TARGET_DIR)/product/core_64_bit_only.mk)
$(call inherit-product, $(SRC_TARGET_DIR)/product/full_base_telephony.mk)

# Inherit some common Lineage stuff.
$(call inherit-product, vendor/lineage/config/common_full_phone.mk)

# Inherit from amethyst device
$(call inherit-product, device/xiaomi/amethyst/device.mk)
$(call inherit-product, device/xiaomi/amethyst/native_spoof.mk)

PRODUCT_NAME := lineage_amethyst
PRODUCT_DEVICE := amethyst
PRODUCT_MANUFACTURER := Xiaomi
PRODUCT_BRAND := Redmi
PRODUCT_MODEL := 24115RA8EG

PRODUCT_SYSTEM_NAME := amethyst_global
PRODUCT_SYSTEM_DEVICE := amethyst

PRODUCT_BUILD_PROP_OVERRIDES += \
    BuildDesc="amethyst_global-user 16 BP2A.250605.031.A3 16OS3.1.260917.182821572.QCPEGL.S release-keys" \
    BuildFingerprint=Redmi/amethyst_global/amethyst:16/BP2A.250605.031.A3/16OS3.1.260917.182821572.QCPEGL.S:user/release-keys \
    DeviceName=$(PRODUCT_SYSTEM_DEVICE) \
    DeviceProduct=$(PRODUCT_SYSTEM_NAME)

PRODUCT_GMS_CLIENTID_BASE := android-xiaomi

# Pixel packages & GMS when present
ifneq ($(wildcard vendor/pixel/gms/products/gms.mk),)
WITH_GMS := true
$(call inherit-product, vendor/pixel/gms/products/gms.mk)
endif
ifneq ($(wildcard vendor/pixel/clocks/products/clocks.mk),)
$(call inherit-product, vendor/pixel/clocks/products/clocks.mk)
endif
ifneq ($(wildcard vendor/pixel/sounds/common/common-vendor.mk),)
$(call inherit-product, vendor/pixel/sounds/common/common-vendor.mk)
PRODUCT_PACKAGES += \
    FrameworkPixelSounds \
    SettingsPixelSounds
endif
ifneq ($(wildcard vendor/pixel/themepicker/products/themepicker.mk),)
$(call inherit-product, vendor/pixel/themepicker/products/themepicker.mk)
endif

# Align Bluetooth sepolicy mac_permissions with custom release keys when present
ifneq ($(wildcard vendor/lineage-priv/keys/bluetooth.x509.pem),)
PRODUCT_MAINLINE_BLUETOOTH_SEPOLICY_DEV_CERTIFICATES := vendor/lineage-priv/keys
endif
