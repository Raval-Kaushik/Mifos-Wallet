package com.metagridrpt.savmoney.feature.savedcards.createOrUpdate

import com.metagridrpt.savmoney.core.common.Parcelable
import com.metagridrpt.savmoney.core.common.Parcelize

sealed class CardAddEditType : Parcelable {

    abstract val savedCardId: Long?

    @Parcelize
    data object AddItem : CardAddEditType() {
        override val savedCardId: Long?
            get() = null
    }

    @Parcelize
    data class EditItem(
        override val savedCardId: Long,
    ) : CardAddEditType()
}
