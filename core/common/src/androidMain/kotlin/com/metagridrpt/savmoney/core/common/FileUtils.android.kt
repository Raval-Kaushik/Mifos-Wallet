package com.metagridrpt.savmoney.core.common

import com.metagridrpt.savmoney.core.common.CommonFileUtils
import com.metagridrpt.savmoney.core.common.FileUtils

// JVM and Android implementation
actual fun createPlatformFileUtils(): FileUtils = CommonFileUtils()
