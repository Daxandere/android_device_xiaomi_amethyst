/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

#define LOG_TAG "vendor.lineage.touch-service.amethyst"

#include "HighTouchPollingRate.h"

#include <android-base/logging.h>
#include <android-base/unique_fd.h>
#include <fcntl.h>
#include <sys/ioctl.h>

#define CMD_DATA_BUF_SIZE 256
#define COMMON_DATA_CMD 0
#define SELECT_TOUCH_ID 3
#define SET_CUR_VALUE 0
#define GET_CUR_VALUE 1
#define TOUCH_GAME_MODE 0
#define TOUCH_SUPER_REPORT 202
#define TOUCH_MAGIC 0x54
#define TOUCH_DEV_PATH "/dev/xiaomi-touch"
#define TOUCH_ID 0

typedef struct {
    int8_t touch_id;
    uint8_t cmd;
    uint16_t mode;
    uint16_t data_len;
    int32_t data_buf[CMD_DATA_BUF_SIZE];
} touch_data;

#define TOUCH_IOC_COMMON_DATA _IOW(TOUCH_MAGIC, COMMON_DATA_CMD, touch_data)
#define TOUCH_IOC_SELECT_TOUCH_ID _IOW(TOUCH_MAGIC, SELECT_TOUCH_ID, int)

namespace aidl {
namespace vendor {
namespace lineage {
namespace touch {

namespace {

android::base::unique_fd openTouchDevice() {
    android::base::unique_fd fd(TEMP_FAILURE_RETRY(open(TOUCH_DEV_PATH, O_RDWR)));
    if (!fd.ok()) {
        PLOG(ERROR) << "Failed to open " << TOUCH_DEV_PATH;
        return {};
    }
    if (ioctl(fd.get(), TOUCH_IOC_SELECT_TOUCH_ID, TOUCH_ID) < 0) {
        PLOG(ERROR) << "Failed to select touch id " << TOUCH_ID;
        return {};
    }
    return fd;
}

bool sendTouchCommand(int fd, uint8_t cmd, uint16_t mode, int32_t value, int32_t* outValue) {
    touch_data data = {};
    data.touch_id = TOUCH_ID;
    data.cmd = cmd;
    data.mode = mode;
    data.data_len = 1;
    data.data_buf[0] = value;
    if (ioctl(fd, TOUCH_IOC_COMMON_DATA, &data) < 0) {
        PLOG(ERROR) << "Failed touch ioctl cmd=" << static_cast<int>(cmd) << " mode=" << mode
                    << " val=" << value;
        return false;
    }
    if (outValue != nullptr) {
        *outValue = data.data_buf[0];
    }
    return true;
}

}  // namespace

ndk::ScopedAStatus HighTouchPollingRate::getEnabled(bool* _aidl_return) {
    std::lock_guard<std::mutex> lock(mLock);
    if (!mInitialized) {
        auto fd = openTouchDevice();
        if (!fd.ok()) {
            return ndk::ScopedAStatus::fromExceptionCode(EX_UNSUPPORTED_OPERATION);
        }
        int32_t curValue = 0;
        if (!sendTouchCommand(fd.get(), GET_CUR_VALUE, TOUCH_GAME_MODE, 0, &curValue)) {
            return ndk::ScopedAStatus::fromExceptionCode(EX_UNSUPPORTED_OPERATION);
        }
        mEnabled = (curValue != 0);
        mInitialized = true;
    }
    *_aidl_return = mEnabled;
    return ndk::ScopedAStatus::ok();
}

ndk::ScopedAStatus HighTouchPollingRate::setEnabled(bool enabled) {
    std::lock_guard<std::mutex> lock(mLock);
    auto fd = openTouchDevice();
    if (!fd.ok()) {
        return ndk::ScopedAStatus::fromExceptionCode(EX_UNSUPPORTED_OPERATION);
    }

    const int32_t val = enabled ? 1 : 0;
    if (!sendTouchCommand(fd.get(), SET_CUR_VALUE, TOUCH_GAME_MODE, val, nullptr) ||
        !sendTouchCommand(fd.get(), SET_CUR_VALUE, TOUCH_SUPER_REPORT, val, nullptr)) {
        return ndk::ScopedAStatus::fromExceptionCode(EX_UNSUPPORTED_OPERATION);
    }

    mEnabled = enabled;
    mInitialized = true;
    return ndk::ScopedAStatus::ok();
}

}  // namespace touch
}  // namespace lineage
}  // namespace vendor
}  // namespace aidl
