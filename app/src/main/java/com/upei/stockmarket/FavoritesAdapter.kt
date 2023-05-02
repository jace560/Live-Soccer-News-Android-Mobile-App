package com.upei.stockmarket

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.navigation.findNavController
import androidx.recyclerview.widget.RecyclerView

class FavoritesAdapter(private val stocksQuoteList: ArrayList<StockQuote>): RecyclerView.Adapter<FavoritesAdapter.ViewHolder>() {

    lateinit var parent: ViewGroup

    class ViewHolder(itemView: View): RecyclerView.ViewHolder(itemView) {

        val stock: TextView = itemView.findViewById(R.id.stock_name_favorite_textView)
        val symbol: TextView = itemView.findViewById(R.id.symbol_name_favorite_textView)
        val open: TextView = itemView.findViewById(R.id.open_name_favorite_textView)
        val price: TextView = itemView.findViewById(R.id.price_name_favorite_textView)
        val volume: TextView = itemView.findViewById(R.id.volume_name_favorite_textView)
        val stockCardView: CardView = itemView.findViewById(R.id.favorite_cardView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        this.parent = parent
        val context = parent.context
        val view: View = LayoutInflater.from(context).inflate(R.layout.favorite_item, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.stock.text = stocksQuoteList[position].name
        holder.symbol.text = stocksQuoteList[position].symbol
        holder.open.text = stocksQuoteList[position].open
        holder.price.text = stocksQuoteList[position].price
        holder.volume.text = stocksQuoteList[position].volume

        holder.stockCardView.setOnClickListener {
            val action = FavoritesFragmentDirections.actionFavoritesFragmentToStockDetailsFragment(
                stocksQuoteList[position].symbol,
                stocksQuoteList[position].name,
                stocksQuoteList[position].currency
            )
            parent.findNavController().navigate(action)
        }
    }

    override fun getItemCount(): Int {
        return stocksQuoteList.size
    }
}