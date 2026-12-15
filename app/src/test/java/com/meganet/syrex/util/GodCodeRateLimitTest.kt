package com.meganet.syrex.util

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class GodCodeRateLimitTest {

    private val inicio = 1_700_000_000_000L

    @Test
    fun `bloqueia apos terceira falha e mantem o bloqueio ate expirar`() {
        var estado = GodCodeRateLimitPolicy.VAZIO
        repeat(2) { indice ->
            estado = GodCodeRateLimitPolicy.registarFalha(estado, inicio + indice * 1_000L)
            assertThat(GodCodeRateLimitPolicy.estaBloqueado(estado, inicio + indice * 1_000L)).isFalse()
        }

        val terceiraTentativaEm = inicio + 2_000L
        estado = GodCodeRateLimitPolicy.registarFalha(estado, terceiraTentativaEm)

        assertThat(estado.tentativas).isEqualTo(3)
        assertThat(GodCodeRateLimitPolicy.estaBloqueado(estado, terceiraTentativaEm)).isTrue()
        assertThat(
            GodCodeRateLimitPolicy.normalizar(estado, estado.bloqueadoAte - 1L)
        ).isEqualTo(estado)
    }

    @Test
    fun `bloqueio e contador limpam ao fim de uma hora`() {
        var estado = GodCodeRateLimitPolicy.VAZIO
        repeat(3) { indice ->
            estado = GodCodeRateLimitPolicy.registarFalha(estado, inicio + indice * 1_000L)
        }

        assertThat(
            GodCodeRateLimitPolicy.normalizar(estado, estado.bloqueadoAte)
        ).isEqualTo(GodCodeRateLimitPolicy.VAZIO)
    }

    @Test
    fun `contador de falhas nao bloqueado expira apos uma hora`() {
        var estado = GodCodeRateLimitPolicy.VAZIO
        repeat(2) { indice ->
            estado = GodCodeRateLimitPolicy.registarFalha(estado, inicio + indice * 1_000L)
        }

        val agora = estado.ultimaTentativaEm + GodCodeRateLimitPolicy.JANELA_MS
        assertThat(GodCodeRateLimitPolicy.normalizar(estado, agora))
            .isEqualTo(GodCodeRateLimitPolicy.VAZIO)
    }

    @Test
    fun `estado legado com tres falhas e sem data de bloqueio e recuperado`() {
        val legado = GodCodeRateState(
            tentativas = 3,
            ultimaTentativaEm = inicio,
            bloqueadoAte = 0L
        )

        val recuperado = GodCodeRateLimitPolicy.normalizar(legado, inicio + 1_000L)
        assertThat(GodCodeRateLimitPolicy.estaBloqueado(recuperado, inicio + 1_000L)).isTrue()
        assertThat(recuperado.bloqueadoAte).isEqualTo(inicio + GodCodeRateLimitPolicy.JANELA_MS)
    }

    @Test
    fun `ajuste do relogio para tras nao apaga tentativas`() {
        val estado = GodCodeRateState(
            tentativas = 2,
            ultimaTentativaEm = inicio,
            bloqueadoAte = 0L
        )

        assertThat(GodCodeRateLimitPolicy.normalizar(estado, inicio - 60_000L))
            .isEqualTo(estado)
    }
}
