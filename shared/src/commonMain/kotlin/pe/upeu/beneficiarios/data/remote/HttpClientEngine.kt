package pe.upeu.beneficiarios.data.remote

import io.ktor.client.engine.HttpClientEngine

expect fun createHttpClientEngine(): HttpClientEngine
