package com.savmoney.core.common

import com.metagridrpt.savmoney.core.common.CommonFileUtils
import com.metagridrpt.savmoney.core.common.FileUtils

actual fun createPlatformFileUtils(): FileUtils = CommonFileUtils()
