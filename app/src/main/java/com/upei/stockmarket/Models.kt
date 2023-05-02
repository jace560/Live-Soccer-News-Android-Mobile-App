package com.upei.stockmarket

import com.google.gson.annotations.SerializedName
import java.util.Date

data class Stocks(

    @SerializedName("1. symbol")
    val symbol: String,

    @SerializedName("2. name")
    val name: String,

    @SerializedName("3. type")
    val type: String,

    @SerializedName("4. region")
    val region: String,

    @SerializedName("5. marketOpen")
    val marketOpen: String,

    @SerializedName("6. marketClose")
    val marketClose: String,

    @SerializedName("7. timezone")
    val timezone: String,

    @SerializedName("8. currency")
    val currency: String,

    @SerializedName("9. matchScore")
    val matchScore: String
)

data class StockQuote(

    var name: String,

    var currency: String,

    @SerializedName("01. symbol")
    val symbol: String,

    @SerializedName("02. open")
    val open: String,

    @SerializedName("03. high")
    val high: String,

    @SerializedName("04. low")
    val low: String,

    @SerializedName("05. price")
    val price: String,

    @SerializedName("06. volume")
    val volume: String,

    @SerializedName("07. latest trading day")
    val latestTradingDay: String,

    @SerializedName("08. previous close")
    val previousClose: String,

    @SerializedName("09. change")
    val change: String,

    @SerializedName("10. change percent")
    val changePercent: String
)

data class StocksResult(
    val bestMatches: List<Stocks>
)

data class StockQuoteResult(
    @SerializedName("Global Quote")
    val globalQuote: StockQuote
)

data class SymbolCurrency(
    var quantity: Int,
    val currency: String
)

data class User(
    val username: String,
    val password: String,
    val name: String,
    val favorites: ArrayList<String>,
    val wealth: MutableMap<String, SymbolCurrency>
)

data class Wealth(
    val name: String,
    val symbol: String,
    val price: String,
    val quantity: Int,
    val currency: String
)
