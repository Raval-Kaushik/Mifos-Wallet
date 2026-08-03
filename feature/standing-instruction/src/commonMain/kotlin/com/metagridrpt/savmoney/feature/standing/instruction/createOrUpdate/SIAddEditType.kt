package com.metagridrpt.savmoney.feature.standing.instruction.createOrUpdate

import com.metagridrpt.savmoney.core.common.Parcelable
import com.metagridrpt.savmoney.core.common.Parcelize

sealed class SIAddEditType : Parcelable {

    abstract val standingInsId: Long?

    @Parcelize
    data object AddItem : SIAddEditType() {
        override val standingInsId: Long?
            get() = null
    }

    @Parcelize
    data class EditItem(
        override val standingInsId: Long,
    ) : SIAddEditType()
}
