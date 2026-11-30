package org.hnau.remotestate.test.app.model

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.Serializable
import org.hnau.commons.app.model.messages.SharedMessagesHolder
import org.hnau.commons.gen.fold.annotations.Fold
import org.hnau.commons.kotlin.getOrInit
import org.hnau.commons.kotlin.toAccessor
import org.hnau.remotestate.test.common.AddNoteError
import org.hnau.remotestate.test.common.TestRootState
import org.hnau.remotestate.common.CallError

class ConnectedModel(
    scope: CoroutineScope,
    root: TestRootState,
    skeleton: Skeleton,
) {

    @Serializable
    data class Skeleton(
        var notes: NotesModel.Skeleton? = null,
    )

    @Fold
    sealed interface Message {

        data class CallFailed(
            val error: CallError,
        ) : Message

        data class AddNoteFailed(
            val error: AddNoteError,
        ) : Message
    }

    private val messagesHolder: SharedMessagesHolder<Message> = SharedMessagesHolder()

    val messages: Flow<Message>
        get() = messagesHolder.messages

    private val onCallFailed: (CallError) -> Unit = { error ->
        messagesHolder.sendMessage(Message.CallFailed(error))
    }

    val counter: CounterModel = CounterModel(
        scope = scope,
        state = root.counter,
        onCallFailed = onCallFailed,
    )

    val notes: NotesModel = NotesModel(
        scope = scope,
        state = root.notes,
        skeleton = skeleton::notes
            .toAccessor()
            .getOrInit { NotesModel.Skeleton() },
        onCallFailed = onCallFailed,
        onAddNoteFailed = { error -> messagesHolder.sendMessage(Message.AddNoteFailed(error)) },
    )

    val calls: CallsModel = CallsModel(
        scope = scope,
        state = root.calls,
        onCallFailed = onCallFailed,
    )
}
