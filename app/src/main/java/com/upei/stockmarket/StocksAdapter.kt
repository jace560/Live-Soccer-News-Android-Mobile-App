package com.upei.stockmarket

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.navigation.findNavController
import androidx.recyclerview.widget.RecyclerView

class StocksAdapter(private val stocksList: ArrayList<Stocks>): RecyclerView.Adapter<StocksAdapter.ViewHolder>() {

    lateinit var parent: ViewGroup

    class ViewHolder(itemView: View): RecyclerView.ViewHolder(itemView) {

        val stock: TextView = itemView.findViewById(R.id.stock_name_textView)
        val symbol: TextView = itemView.findViewById(R.id.symbol_name_textView)
        val type: TextView = itemView.findViewById(R.id.type_name_textView)
        val region: TextView = itemView.findViewById(R.id.region_name_textView)
        val currency: TextView = itemView.findViewById(R.id.currency_name_textView)
        val stockCardView: CardView = itemView.findViewById(R.id.stock_cardView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        this.parent = parent
        val context = parent.context
        val view: View = LayoutInflater.from(context).inflate(R.layout.stock_item, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.stock.text = stocksList[position].name
        holder.symbol.text = stocksList[position].symbol
        holder.type.text = stocksList[position].type
        holder.region.text = stocksList[position].region
        holder.currency.text = stocksList[position].currency

        holder.stockCardView.setOnClickListener {
            val action = SearchFragmentDirections.actionSearchFragmentToStockDetailsFragment(
                stocksList[position].symbol,
                stocksList[position].name,
                stocksList[position].currency
            )
            parent.findNavController().navigate(action)
        }
    }

    override fun getItemCount(): Int {
        return stocksList.size
    }
}