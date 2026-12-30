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

# Pixel packages & optional GMS (override with WITH_GMS=false for Vanilla)
WITH_GMS ?= true
ifeq ($(WITH_GMS),true)
ifneq ($(wildcard vendor/pixel/gms/products/gms.mk),)
$(call inherit-product, vendor/pixel/gms/products/gms.mk)
endif
ifneq ($(wildcard packages/apps/Metrolist),)
PRODUCT_PACKAGES += \
    Metrolist
endif
endif
ifneq ($(wildcard vendor/pixel/clocks/common/common-vendor.mk),)
$(call inherit-product, vendor/pixel/clocks/common/common-vendor.mk)
PRODUCT_PACKAGES += SystemUIResPixelClocks
endif
ifneq ($(wildcard vendor/pixel/sounds/common/common-vendor.mk),)
$(call inherit-product, vendor/pixel/sounds/common/common-vendor.mk)
PRODUCT_PACKAGES += \
    FrameworkPixelSounds \
    SettingsPixelSounds
endif
ifneq ($(wildcard vendor/pixel/themepicker/common/common-vendor.mk),)
$(call inherit-product, vendor/pixel/themepicker/common/common-vendor.mk)
PRODUCT_PACKAGES += \
    FrameworkOverlayThemePicker \
    PixelLauncherOverlayThemePicker \
    SettingsOverlayThemePicker \
    SystemUIOverlayThemePicker \
    libtensorflowlite_jni \
    MagicPortraitSymLink
PRODUCT_COPY_FILES += \
    vendor/pixel/themepicker/prebuilt/etc/hiddenapi-package-whitelist-themepicker.xml:$(TARGET_COPY_OUT_PRODUCT)/etc/sysconfig/google-hiddenapi-package-whitelist.xml \
    vendor/pixel/themepicker/prebuilt/etc/preinstalled-packages-product-themepicker.xml:$(TARGET_COPY_OUT_PRODUCT)/etc/sysconfig/google-preinstalled-packages-product-themepicker.xml \
    vendor/pixel/themepicker/prebuilt/etc/sysconfig-themepicker.xml:$(TARGET_COPY_OUT_PRODUCT)/etc/sysconfig/sysconfig-themepicker.xml \
    vendor/pixel/themepicker/prebuilt/etc/privapp-permissions-themepicker-se.xml:$(TARGET_COPY_OUT_SYSTEM_EXT)/etc/sysconfig/google-privapp-permissions-themepicker-se.xml \
    vendor/pixel/themepicker/common/proprietary/product/wallpaper/video/sterling.mp4:$(TARGET_COPY_OUT_PRODUCT)/wallpaper/video/sterling.mp4 \
    vendor/pixel/themepicker/common/proprietary/product/wallpaper/video/sterling_dark.mp4:$(TARGET_COPY_OUT_PRODUCT)/wallpaper/video/sterling_dark.mp4 \
    vendor/pixel/themepicker/common/proprietary/product/wallpaper/video/green.mp4:$(TARGET_COPY_OUT_PRODUCT)/wallpaper/video/green.mp4 \
    vendor/pixel/themepicker/common/proprietary/product/wallpaper/video/green_dark.mp4:$(TARGET_COPY_OUT_PRODUCT)/wallpaper/video/green_dark.mp4 \
    vendor/pixel/themepicker/common/proprietary/product/wallpaper/image/front_sterling.jpg:$(TARGET_COPY_OUT_PRODUCT)/wallpaper/image/front_sterling.jpg \
    vendor/pixel/themepicker/common/proprietary/product/wallpaper/image/front_sterling_dark.jpg:$(TARGET_COPY_OUT_PRODUCT)/wallpaper/image/front_sterling_dark.jpg \
    vendor/pixel/themepicker/common/proprietary/product/wallpaper/image/fallback_sterling.jpg:$(TARGET_COPY_OUT_PRODUCT)/wallpaper/image/fallback_sterling.jpg \
    vendor/pixel/themepicker/common/proprietary/product/wallpaper/image/fallback_sterling_dark.jpg:$(TARGET_COPY_OUT_PRODUCT)/wallpaper/image/fallback_sterling_dark.jpg \
    vendor/pixel/themepicker/common/proprietary/product/wallpaper/image/front_green.jpg:$(TARGET_COPY_OUT_PRODUCT)/wallpaper/image/front_green.jpg \
    vendor/pixel/themepicker/common/proprietary/product/wallpaper/image/front_green_dark.jpg:$(TARGET_COPY_OUT_PRODUCT)/wallpaper/image/front_green_dark.jpg \
    vendor/pixel/themepicker/common/proprietary/product/wallpaper/image/fallback_green.jpg:$(TARGET_COPY_OUT_PRODUCT)/wallpaper/image/fallback_green.jpg \
    vendor/pixel/themepicker/common/proprietary/product/wallpaper/image/fallback_green_dark.jpg:$(TARGET_COPY_OUT_PRODUCT)/wallpaper/image/fallback_green_dark.jpg
endif

# Align Bluetooth sepolicy mac_permissions with custom release keys when present
ifneq ($(wildcard vendor/lineage-priv/keys/bluetooth.x509.pem),)
PRODUCT_MAINLINE_BLUETOOTH_SEPOLICY_DEV_CERTIFICATES := vendor/lineage-priv/keys
endif
