package com.carlosvpinto.pagomovilmercantil

import java.net.URL

object Constants {
    const val API_URL = "https://apimbu.mercantilbanco.com/mercantil-banco/sandbox/v1/payment/transfer-search"
    const val merchantId = 11103402
    const val integratorId = 31
    const val terminalId = "abcde"
    const val clientId = "17ebe62df9a1ca008b912ddd92f3d486"
    const val secretKey = "0011103402J000000405660872000000000000"

}

//API PRODUCION **************************************************
//object Constants {
//    const val API_URL = "https://apimbu.mercantilbanco.com/mercantil-banco/prod/v1/payment/transfer-search"
//    const val merchantId = 11868431
//    const val integratorId = 31
//    const val terminalId = "abcde"
//    const val clientId = "1bf63ae7e8fa753af36d5ff03b531783"
//    const val secretKey = "0011868431J000000506818817202503200000"
//
//}