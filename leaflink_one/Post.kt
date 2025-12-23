package msku.ceng.madlab.leaflink_one

// Firebase'in anlayacağı veri kalıbı
data class Post(
    val id: String? = "",
    val plantName: String? = "",
    val userName: String? = "",
    val description: String? = "",
    val imageUrl: String? = "" // BU SATIRI EKLE
)