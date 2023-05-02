package com.upei.stockmarket

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.navigation.fragment.navArgs
import com.google.android.material.snackbar.Snackbar
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.upei.stockmarket.databinding.FragmentStockDetailsBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

private const val BASE_URL = "https://www.alphavantage.co"

class StockDetailsFragment : Fragment() {

    lateinit var binding: FragmentStockDetailsBinding
    private lateinit var sharedPreferences: SharedPreferences
    private var usersList = ArrayList<User>()
    private var currentUser = ""
    private var mySymbol = ""
    lateinit var myStockQuote: StockQuote

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View {

        binding = FragmentStockDetailsBinding.inflate(inflater)

        binding.favoriteDetailsImageView.isEnabled = false

        val args by navArgs<StockDetailsFragmentArgs>()
        binding.stockNameDetailsTextView.text = args.name
        binding.stockNameDetailsTextView.tag = args.currency

        stockQuote(args.symbol)


        sharedPreferences = requireActivity().getSharedPreferences("com.upei.stockmarket", Context.MODE_PRIVATE)
        var json = sharedPreferences.getString("users", null)
        val type = object : TypeToken<ArrayList<User>>() {}.type
        usersList = Gson().fromJson<Any>(json, type) as ArrayList<User>
        currentUser = sharedPreferences.getString("currentUser", "").toString()

        for (user in usersList) {
            if (user.username == currentUser) {
                Log.i("spark", user.wealth.toString())
            }
        }

        binding.favoriteDetailsImageView.setOnClickListener {
            if (binding.favoriteDetailsImageView.tag == "unselected") {
                binding.favoriteDetailsImageView.setImageResource(R.drawable.filled_heart)
                binding.favoriteDetailsImageView.tag = "selected"
                updateStockInSP()
                for (user in usersList) {
                    if (user.username == currentUser) {
                        user.favorites.add(binding.symbolNameDetailsTextView.text.toString())
                        break
                    }
                }
            }
            else {
                binding.favoriteDetailsImageView.setImageResource(R.drawable.empty_heart)
                binding.favoriteDetailsImageView.tag = "unselected"
                for (user in usersList) {
                    if (user.username == currentUser) {
                        user.favorites.remove(binding.symbolNameDetailsTextView.text.toString())
                    }
                }
            }
            with (sharedPreferences.edit()) {
                val updatedJson = Gson().toJson(usersList)
                putString("users", updatedJson)
                apply()
            }
        }

        binding.trashButton.setOnClickListener {
            val alert = resources.getString(R.string.delete_stock_alert)
            val yes = resources.getString(R.string.yes)
            val no = resources.getString(R.string.no)

            Snackbar.make(it, alert, Snackbar.LENGTH_LONG)
                .setAction(yes) {
                    for (user in usersList) {
                        if (user.username == currentUser) {
                            user.wealth.remove(mySymbol)
                            with (sharedPreferences.edit()) {
                                json = Gson().toJson(usersList)
                                putString("users", json)
                                apply()
                            }
                            binding.trashButton.visibility = View.INVISIBLE
                            binding.currentStockQuantityTextView.text = resources.getString(R.string.current_stock_quantity, 0)
                        }
                    }
                }
                .show()
        }

        binding.buyButton.setOnClickListener {

            if (binding.quantityInputEditText.text.toString().isEmpty()) return@setOnClickListener

            binding.trashButton.visibility = View.VISIBLE

            val quantity = binding.quantityInputEditText.text.toString().toInt()
            for (user in usersList) {
                if (user.username == currentUser) {
                    for (symbol in user.wealth.keys) {
                        if (symbol == mySymbol) {
                            updateStockInSP()
                            user.wealth[symbol]?.quantity = user.wealth[symbol]?.quantity?.plus(quantity)!!
                            with (sharedPreferences.edit()) {
                                json = Gson().toJson(usersList)
                                putString("users", json)
                                apply()
                            }
                            val msg = resources.getString(R.string.buying_notification)
                            Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show()

                            val newQuantity = user.wealth[mySymbol]?.quantity.toString().toInt()
                            val newStockQuantity = resources.getString(R.string.current_stock_quantity, newQuantity)
                            binding.currentStockQuantityTextView.text = newStockQuantity

                            binding.quantityInputEditText.setText("")

                            return@setOnClickListener
                        }
                    }
                    user.wealth[mySymbol] = SymbolCurrency(quantity, args.currency)
                    updateStockInSP()
                    with (sharedPreferences.edit()) {
                        json = Gson().toJson(usersList)
                        putString("users", json)
                        apply()
                    }
                    val msg = resources.getString(R.string.buying_notification)
                    Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show()

                    val newQuantity = user.wealth[mySymbol]?.quantity.toString().toInt()
                    val newStockQuantity = resources.getString(R.string.current_stock_quantity, newQuantity)
                    binding.currentStockQuantityTextView.text = newStockQuantity

                    binding.quantityInputEditText.setText("")
                }
            }
        }

        return binding.root
    }

    private fun stockQuote(symbol: String) {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val retrofitApi = retrofit.create(RetrofitApi::class.java)

        val call = retrofitApi.stockQuote(symbol = symbol)
        binding.stockStatusImageView.setImageResource(R.drawable.loading_animation)
        binding.stockStatusImageView.visibility = View.VISIBLE

        call.enqueue(object: Callback<StockQuoteResult> {
            override fun onResponse(call: Call<StockQuoteResult>, response: Response<StockQuoteResult>) {
                if (response.isSuccessful) {
                    val stockQuote = response.body()?.globalQuote
                    binding.symbolNameDetailsTextView.text = stockQuote?.symbol
                    binding.openNameDetailsTextView.text = stockQuote?.open
                    binding.highNameDetailsTextView.text = stockQuote?.high
                    binding.lowNameDetailsTextView.text = stockQuote?.low
                    binding.priceNameDetailsTextView.text = stockQuote?.price
                    binding.volumeNameDetailsTextView.text = stockQuote?.volume
                    binding.lastDayNameDetailsTextView.text = stockQuote?.latestTradingDay
                    binding.previousCloseNameDetailsTextView.text = stockQuote?.previousClose
                    binding.changeNameDetailsTextView.text = stockQuote?.change
                    binding.changePercentNameDetailsTextView.text = stockQuote?.changePercent
                    if (stockQuote?.symbol?.isNotEmpty() == true) {
                        binding.stockStatusImageView.visibility = View.GONE
                        binding.favoriteDetailsImageView.isEnabled = true
                        binding.quantityTextInputLayout.isEnabled = true
                        binding.buyButton.isEnabled = true
                        stockQuote.name = binding.stockNameDetailsTextView.text.toString()
                        stockQuote.currency = binding.stockNameDetailsTextView.tag.toString()
                        mySymbol = stockQuote.symbol
                        myStockQuote = stockQuote

                        var currentQuantity = 0
                        for (user in usersList) {
                            if (user.username == currentUser) {
                                for (stockSymbol in user.wealth.keys) {
                                    if (stockSymbol == mySymbol) {
                                        currentQuantity = user.wealth[mySymbol]?.quantity!!
                                        binding.trashButton.visibility = View.VISIBLE
                                    }
                                }
                            }
                        }
                        val currentStocks = resources.getString(R.string.current_stock_quantity, currentQuantity)
                        binding.currentStockQuantityTextView.text = currentStocks
                    }
                    else {
                        binding.stockStatusImageView.setImageResource(R.drawable.ic_connection_error)
                        binding.favoriteDetailsImageView.isEnabled = false
                        binding.quantityTextInputLayout.isEnabled = false
                        binding.buyButton.isEnabled = false
                    }

                    for (user in usersList) {
                        if (user.username == currentUser) {
                            for (favorite in user.favorites) {
                                if (favorite == stockQuote?.symbol) {
                                    binding.favoriteDetailsImageView.setImageResource(R.drawable.filled_heart)
                                    binding.favoriteDetailsImageView.tag = "selected"
                                    updateStockInSP()
                                    break
                                }
                            }
                        }
                    }
                }
                else {
                    Log.i("Stock Market", response.errorBody().toString())
                }
            }

            override fun onFailure(call: Call<StockQuoteResult>, t: Throwable) {
                Toast.makeText(requireContext(), t.localizedMessage, Toast.LENGTH_LONG).show()
                binding.stockStatusImageView.setImageResource(R.drawable.ic_connection_error)
                binding.favoriteDetailsImageView.isEnabled = false
            }
        })
    }

    private fun updateStockInSP() {
        with (sharedPreferences.edit()) {
            val json = Gson().toJson(myStockQuote)
            putString(mySymbol, json)
            apply()
        }
    }
}