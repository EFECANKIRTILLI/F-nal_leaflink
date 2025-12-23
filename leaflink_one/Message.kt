package msku.ceng.madlab.leaflink_one

// Bu bizim mesaj kalıbımız.
// Firebase'e veri gönderirken bu formatta gidecek.
data class Message(
    val senderId: String = "",
    val receiverId: String = "",
    val messageText: String = "",
    val timestamp: Long = 0L
)