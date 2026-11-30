package org.hnau.remotestate.test.app.model

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.StateFlow
import org.hnau.commons.kotlin.coroutines.ActionOrElse
import org.hnau.commons.kotlin.coroutines.CancelOrInProgress
import org.hnau.commons.kotlin.coroutines.actionOrInProgressIfExecuting
import org.hnau.remotestate.client.invokeCatching
import org.hnau.remotestate.common.CallError
import org.hnau.remotestate.test.common.CallsState

class CallsModel(
    scope: CoroutineScope,
    state: CallsState,
    onCallFailed: (CallError) -> Unit,
) {

    val slow: StateFlow<ActionOrElse<Unit, CancelOrInProgress.InProgress>> =
        actionOrInProgressIfExecuting(scope) {
            state.slow.invokeCatching().onLeft(onCallFailed)
        }

    val fail: StateFlow<ActionOrElse<Unit, CancelOrInProgress.InProgress>> =
        actionOrInProgressIfExecuting(scope) {
            state.fail.invokeCatching().onLeft(onCallFailed)
        }
}
