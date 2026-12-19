# Copyright (C) 2026 The LineageOS Project
# SPDX-License-Identifier: Apache-2.0

WITH_NATIVE_SPOOF := true

ifeq ($(WITH_NATIVE_SPOOF),true)
PRODUCT_PACKAGES += SpoofControl \
    privapp-permissions-org.lineageos.amethyst.spoofcontrol.xml
PRODUCT_SYSTEM_PROPERTIES += \
    ro.amethyst.native_spoof=true \
    ro.amethyst.qs_media_90hz=true
endif
