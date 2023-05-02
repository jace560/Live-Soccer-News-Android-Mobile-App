package com.upei.stockmarket

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.navigation.findNavController
import androidx.recyclerview.widget.RecyclerView
import java.text.Format

class WealthAdapter(private val wealthList: ArrayList<Wealth>): RecyclerView.Adapter<WealthAdapter.ViewHolder>() {

    lateinit var parent: ViewGroup

    class ViewHolder(itemView: View): RecyclerView.ViewHolder(itemView) {

        val stock: TextView = itemView.findViewById(R.id.stock_name_wealth_textView)
        val symbol: TextView = itemView.findViewById(R.id.symbol_name_wealth_textView)
        val price: TextView = itemView.findViewById(R.id.price_name_wealth_textView)
        val quantity: TextView = itemView.findViewById(R.id.quantity_name_wealth_textView)
        val amount: TextView = itemView.findViewById(R.id.amount_name_wealth_textView)
        val stockCardView: CardView = itemView.findViewById(R.id.wealth_cardView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        this.parent = parent
        val context = parent.context
        val view: View = LayoutInflater.from(context).inflate(R.layout.wealth_item, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.stock.text = wealthList[position].name
        holder.symbol.text = wealthList[position].symbol
        holder.price.text = wealthList[position].price
        holder.quantity.text = wealthList[position].quantity.toString()
        val amount = wealthList[position].price.toFloat() * wealthList[position].quantity
        val amountFormatted = "%.${2}f".format(amount)
        holder.amount.text = "$amountFormatted ${wealthList[position].currency}"

        holder.stockCardView.setOnClickListener {
            val action = WealthFragmentDirections.actionWealthFragmentToStockDetailsFragment(
                wealthList[position].symbol,
                wealthList[position].name,
                wealthList[position].currency
            )
            parent.findNavController().navigate(action)
        }
    }

    override fun getItemCount(): Int {
        return wealthList.size
    }
}