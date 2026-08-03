package com.metagridrpt.savmoney.core.common

import co.touchlab.kermit.Logger

object DebugUtil {

    private val logger = Logger.withTag("QXZ")

    fun log(vararg objects: Any): Array<out Any> {
        val stringToPrint = objects.joinToString(", ")
        logger.d { stringToPrint }
        return objects
    }
}
