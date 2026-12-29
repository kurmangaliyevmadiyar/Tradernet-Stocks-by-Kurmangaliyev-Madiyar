package com.example.tradernetstocks.core.stocks.data.top

import com.example.tradernetstocks.core.domain.Mapper
import com.example.tradernetstocks.core.stocks.domain.TopSecuritiesRequest

class TopSecuritiesRequestApiMapper : Mapper<TopSecuritiesRequest, TopSecuritiesRequestApi> {

    override fun map(from: TopSecuritiesRequest): TopSecuritiesRequestApi =
        TopSecuritiesRequestApi(
            cmd = COMMAND,
            params = TopSecuritiesRequestApi.ParamsApi(
                type = from.type,
                exchange = from.exchange,
                gainers = from.gainers,
                limit = from.limit,
            ),
        )

    private companion object {
        const val COMMAND = "getTopSecurities"
    }
}
