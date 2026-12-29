package com.example.tradernetstocks.core.domain

interface Mapper<From, To> {

    fun map(from: From): To
}
