package com.upei.stockmarket

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Paint.Style
import android.graphics.Typeface
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.upei.stockmarket.databinding.FragmentWealthBinding

class WealthFragment : Fragment() {

    lateinit var binding: FragmentWealthBinding
    private val wealthList = ArrayList<Wealth>()
    private val netWealthList = mutableListOf<String>()
    private lateinit var sharedPreferences: SharedPreferences
    private var usersList = ArrayList<User>()
    private var currentUser = ""
    lateinit var stockQuote: StockQuote

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View {

        binding = FragmentWealthBinding.inflate(inflater)

        sharedPreferences = requireActivity().getSharedPreferences("com.upei.stockmarket", Context.MODE_PRIVATE)
        var json = sharedPreferences.getString("users", null)
        var type = object : TypeToken<ArrayList<User>>() {}.type
        usersList = Gson().fromJson<Any>(json, type) as ArrayList<User>
        currentUser = sharedPreferences.getString("currentUser", "").toString()

        wealthList.clear()
        netWealthList.clear()

        for (user in usersList) {
            if (user.username == currentUser) {
                type = object : TypeToken<StockQuote>() {}.type
                for (symbol in user.wealth.keys) {
                    json = sharedPreferences.getString(symbol, null)
                    stockQuote = Gson().fromJson<Any>(json, type) as StockQuote

                    wealthList.add(
                        Wealth(
                        stockQuote.name,
                        stockQuote.symbol,
                        stockQuote.price,
                        user.wealth[symbol]?.quantity!!,
                        user.wealth[symbol]?.currency!!))

                    updateNetWealth(stockQuote.price, user.wealth[symbol]?.quantity!!, user.wealth[symbol]?.currency!!)
                }
            }
        }

        if (wealthList.size == 0) {
            binding.noWealthTextView.visibility = View.VISIBLE
        }
        else {
            binding.noWealthTextView.visibility = View.GONE

            val netWealthHeader = TextView(requireContext())
            netWealthHeader.text = resources.getString(R.string.net_wealth_header)
            netWealthHeader.textSize = 16F
            netWealthHeader.setTypeface(null, Typeface.BOLD)
            netWealthHeader.setTextColor(resources.getColor(R.color.black))
            val netWealthAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, netWealthList)
            binding.netWealthListView.addHeaderView(netWealthHeader)
            binding.netWealthListView.adapter = netWealthAdapter
        }

        val wealthAdapter = WealthAdapter(wealthList)
        binding.wealthRecyclerView.adapter = wealthAdapter

        binding.netWealthListView

        return binding.root
    }

    private fun updateNetWealth(price: String, quantity: Int, currency: String) {

        val currentAmount: Float
        val newAmount: Float
        val newAmountFormatted: String
        val newItem: String

        for (item in netWealthList) {
            if (item.contains(currency)) {
                currentAmount = item.subSequence(0, item.length - 5).toString().toFloat()
                newAmount = currentAmount + (price.toFloat() * quantity)
                newAmountFormatted = "%.${2}f".format(newAmount)
                newItem = "$newAmountFormatted $currency"
                netWealthList[netWealthList.indexOf(item)] = newItem
                return
            }
        }

        newAmount =  price.toFloat() * quantity
        newAmountFormatted = "%.${2}f".format(newAmount)
        newItem = "$newAmountFormatted $currency"
        netWealthList.add(newItem)

    }
}