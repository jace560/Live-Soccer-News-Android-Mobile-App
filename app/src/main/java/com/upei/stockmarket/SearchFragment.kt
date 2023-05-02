package com.upei.stockmarket

import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import com.upei.stockmarket.databinding.FragmentSearchBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

private const val BASE_URL = "https://www.alphavantage.co"

class SearchFragment : Fragment() {

    private lateinit var binding: FragmentSearchBinding

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View {

        binding = FragmentSearchBinding.inflate(layoutInflater)

        binding.findInputEditText.setOnEditorActionListener { _, actionId, _ ->
            when (actionId) {
                EditorInfo.IME_ACTION_SEARCH -> {
                    if (binding.findInputEditText.text?.isNotEmpty() == true) {
                        findStocks(binding.findInputEditText.text.toString())
                    }
                    else {
                        binding.stocksRecyclerView.adapter = StocksAdapter(ArrayList())
                    }
                    val inputManager = requireActivity().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                    inputManager.hideSoftInputFromWindow(requireActivity().currentFocus?.windowToken, 0)
                    true
                }
                else -> {
                    false
                }
            }
        }

        return binding.root
    }

    override fun onStart() {
        super.onStart()
        if (binding.findInputEditText.text?.isNotEmpty() == true) {
            findStocks(binding.findInputEditText.text.toString())
        }
    }

    private fun findStocks(keywords: String) {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val retrofitApi = retrofit.create(RetrofitApi::class.java)
        val call = retrofitApi.findStock(keywords = keywords)
        binding.searchStatusImageView.setImageResource(R.drawable.loading_animation)
        binding.searchStatusImageView.visibility = View.VISIBLE

        call.enqueue(object: Callback<StocksResult>{
            override fun onResponse(call: Call<StocksResult>, response: Response<StocksResult>) {
                if (response.isSuccessful) {
                    val stocksList = response.body()?.bestMatches as ArrayList<Stocks>
                    val stocksAdapter = StocksAdapter(stocksList)
                    binding.stocksRecyclerView.adapter = stocksAdapter
                    binding.searchStatusImageView.visibility = View.GONE
                    if (stocksList.size == 0) {
                        val error = resources.getString(R.string.no_result)
                        binding.findTextInputLayout.error = error
                    }
                    else {
                        binding.findTextInputLayout.error = ""
                    }
                }
                else {
                    Log.i("Stock Market", response.errorBody().toString())
                }
            }

            override fun onFailure(call: Call<StocksResult>, t: Throwable) {
                Toast.makeText(requireContext(), t.localizedMessage, Toast.LENGTH_LONG).show()
                binding.searchStatusImageView.setImageResource(R.drawable.ic_connection_error)
            }

        })

    }
}