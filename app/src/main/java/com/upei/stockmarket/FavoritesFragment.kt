package com.upei.stockmarket

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.upei.stockmarket.databinding.FragmentFavoritesBinding

class FavoritesFragment : Fragment() {

    lateinit var binding: FragmentFavoritesBinding
    private lateinit var sharedPreferences: SharedPreferences
    private var usersList = ArrayList<User>()
    lateinit var stockQuote: StockQuote
    private var stockQuoteList = ArrayList<StockQuote>()
    private var currentUser = ""

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View {

        binding = FragmentFavoritesBinding.inflate(inflater)

        sharedPreferences = requireActivity().getSharedPreferences("com.upei.stockmarket", Context.MODE_PRIVATE)
        var json = sharedPreferences.getString("users", null)
        var type = object : TypeToken<ArrayList<User>>() {}.type
        usersList = Gson().fromJson<Any>(json, type) as ArrayList<User>
        currentUser = sharedPreferences.getString("currentUser", "").toString()

        stockQuoteList.clear()
        for (user in usersList) {
            if (user.username == currentUser) {
                for (favorite in user.favorites) {
                    json = sharedPreferences.getString(favorite, null)
                    type = object : TypeToken<StockQuote>() {}.type
                    stockQuote = Gson().fromJson<Any>(json, type) as StockQuote
                    stockQuoteList.add(stockQuote)
                }
            }
        }

        if (stockQuoteList.size == 0) {
            binding.noFavoritesTextView.visibility = View.VISIBLE
        }
        else {
            binding.noFavoritesTextView.visibility = View.GONE
        }

        val favoritesAdapter = FavoritesAdapter(stockQuoteList)
        binding.favoritesRecyclerView.adapter = favoritesAdapter

        return binding.root
    }

}