package msku.ceng.madlab.leaflink_one

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class MarketAdapter(
    private val itemList: List<Post>,
    private val onMessageClick: (Post) -> Unit
) : RecyclerView.Adapter<MarketAdapter.MarketViewHolder>() {

    // Tasarımdaki (item_market.xml) bileşenleri tanımlıyoruz
    class MarketViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val plantName: TextView = view.findViewById(R.id.tv_market_plant_name)
        val sellerName: TextView = view.findViewById(R.id.tv_market_seller_name)
        val msgButton: ImageView = view.findViewById(R.id.btn_msg_send)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MarketViewHolder {
        // Her bir satır için item_market.xml tasarımını kullanıyoruz
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_market, parent, false)
        return MarketViewHolder(view)
    }

    override fun onBindViewHolder(holder: MarketViewHolder, position: Int) {
        val item = itemList[position]

        // Post modelindeki 'plantName' verisini TextView'a yazıyoruz
        holder.plantName.text = item.plantName ?: "No Name"

        // HATA BURADAYDI: Post modelinde 'userName' olduğu için burayı güncelledik
        // Mail adresinin sadece @ işaretine kadar olan kısmını alıp isim olarak gösterir
        holder.sellerName.text = item.userName?.split("@")?.get(0) ?: "Unknown"

        // Mesaj butonuna tıklandığında dışarıya (MarketFragment'a) haber veriyoruz
        holder.msgButton.setOnClickListener {
            onMessageClick(item)
        }
    }

    override fun getItemCount() = itemList.size
}