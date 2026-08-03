package com.metagridrpt.savmoney.core.network.localAssets

fun interface LocalAssetManager {
    fun open(fileName: String): String
}
