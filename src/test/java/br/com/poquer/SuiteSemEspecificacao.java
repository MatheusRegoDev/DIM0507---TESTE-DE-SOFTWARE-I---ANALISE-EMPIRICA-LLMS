package br.com.poquer;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

class SuiteSemEspecificacao {

    private Mao criarMao(List<ValorCarta> valores, List<Naipe> naipes) {
        return new Mao(valores, naipes);
    }

    @Test
    void listaValoresNulaDeveLancarNullPointerException() {
        assertThrows(NullPointerException.class,
                () -> new Mao(null, List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS)));
    }

    @Test
    void listaNaipesNulaDeveLancarNullPointerException() {
        assertThrows(NullPointerException.class,
                () -> new Mao(List.of(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO), null));
    }

    @Test
    void elementoValorNuloDeveLancarNullPointerException() {
        List<ValorCarta> valores = Arrays.asList(ValorCarta.AS, null, ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO);
        List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
        assertThrows(NullPointerException.class, () -> new Mao(valores, naipes));
    }

    @Test
    void elementoNaipeNuloDeveLancarNullPointerException() {
        List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO);
        List<Naipe> naipes = Arrays.asList(Naipe.COPAS, null, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
        assertThrows(NullPointerException.class, () -> new Mao(valores, naipes));
    }

    @Test
    void tamanhoInvalidoMenorQueCincoDeveLancarIllegalArgumentException() {
        List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO);
        List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS);
        assertThrows(IllegalArgumentException.class, () -> new Mao(valores, naipes));
    }

    @Test
    void tamanhoInvalidoMaiorQueCincoDeveLancarIllegalArgumentException() {
        List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO, ValorCarta.SEIS);
        List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS, Naipe.OUROS);
        assertThrows(IllegalArgumentException.class, () -> new Mao(valores, naipes));
    }

    @Test
    void cartasDuplicadasDeveLancarIllegalArgumentException() {
        List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.AS, ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO);
        List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.COPAS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
        assertThrows(IllegalArgumentException.class, () -> new Mao(valores, naipes));
    }

    @Test
    void cartasDistintasAceitaCriacao() {
        List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO);
        List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
        assertDoesNotThrow(() -> criarMao(valores, naipes));
    }

    @Test
    void sequenciaRealDoMesmoNaipe() {
        List<ValorCarta> valores = List.of(ValorCarta.DEZ, ValorCarta.VALETE, ValorCarta.DAMA, ValorCarta.REI, ValorCarta.AS);
        List<Naipe> naipes = List.of(Naipe.ESPADAS, Naipe.ESPADAS, Naipe.ESPADAS, Naipe.ESPADAS, Naipe.ESPADAS);
        Mao mao = criarMao(valores, naipes);
        assertEquals(ClassificacaoMao.SEQUENCIA_REAL_DO_MESMO_NAIPE, mao.classificar());
    }

    @Test
    void sequenciaDoMesmoNaipeSemAsAlto() {
        List<ValorCarta> valores = List.of(ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO, ValorCarta.SEIS, ValorCarta.SETE);
        List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS);
        Mao mao = criarMao(valores, naipes);
        assertEquals(ClassificacaoMao.SEQUENCIA_DO_MESMO_NAIPE, mao.classificar());
    }

    @Test
    void sequenciaDoMesmoNaipeComAsBaixo() {
        List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO);
        List<Naipe> naipes = List.of(Naipe.OUROS, Naipe.OUROS, Naipe.OUROS, Naipe.OUROS, Naipe.OUROS);
        Mao mao = criarMao(valores, naipes);
        assertEquals(ClassificacaoMao.SEQUENCIA_DO_MESMO_NAIPE, mao.classificar());
    }

    @Test
    void quadra() {
        List<ValorCarta> valores = List.of(ValorCarta.REI, ValorCarta.REI, ValorCarta.REI, ValorCarta.REI, ValorCarta.AS);
        List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
        Mao mao = criarMao(valores, naipes);
        assertEquals(ClassificacaoMao.QUADRA, mao.classificar());
    }

    @Test
    void trincaEPar() {
        List<ValorCarta> valores = List.of(ValorCarta.NOVE, ValorCarta.NOVE, ValorCarta.NOVE, ValorCarta.DAMA, ValorCarta.DAMA);
        List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.COPAS, Naipe.OUROS);
        Mao mao = criarMao(valores, naipes);
        assertEquals(ClassificacaoMao.TRINCA_E_PAR, mao.classificar());
    }

    @Test
    void cincoDoMesmoNaipeSemSequencia() {
        List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.TRES, ValorCarta.SEIS, ValorCarta.NOVE, ValorCarta.REI);
        List<Naipe> naipes = List.of(Naipe.PAUS, Naipe.PAUS, Naipe.PAUS, Naipe.PAUS, Naipe.PAUS);
        Mao mao = criarMao(valores, naipes);
        assertEquals(ClassificacaoMao.CINCO_DO_MESMO_NAIPE, mao.classificar());
    }

    @Test
    void sequenciaComNaipesMisturados() {
        List<ValorCarta> valores = List.of(ValorCarta.SEIS, ValorCarta.SETE, ValorCarta.OITO, ValorCarta.NOVE, ValorCarta.DEZ);
        List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.COPAS, Naipe.PAUS, Naipe.ESPADAS);
        Mao mao = criarMao(valores, naipes);
        assertEquals(ClassificacaoMao.SEQUENCIA, mao.classificar());
    }

    @Test
    void trincaSemPar() {
        List<ValorCarta> valores = List.of(ValorCarta.QUATRO, ValorCarta.QUATRO, ValorCarta.QUATRO, ValorCarta.AS, ValorCarta.DOIS);
        List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
        Mao mao = criarMao(valores, naipes);
        assertEquals(ClassificacaoMao.TRINCA, mao.classificar());
    }

    @Test
    void doisPares() {
        List<ValorCarta> valores = List.of(ValorCarta.CINCO, ValorCarta.CINCO, ValorCarta.NOVE, ValorCarta.NOVE, ValorCarta.REI);
        List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
        Mao mao = criarMao(valores, naipes);
        assertEquals(ClassificacaoMao.DOIS_PARES, mao.classificar());
    }

    @Test
    void umPar() {
        List<ValorCarta> valores = List.of(ValorCarta.SEIS, ValorCarta.SEIS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.AS);
        List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
        Mao mao = criarMao(valores, naipes);
        assertEquals(ClassificacaoMao.UM_PAR, mao.classificar());
    }

    @Test
    void cartaAlta() {
        List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.TRES, ValorCarta.CINCO, ValorCarta.SETE, ValorCarta.NOVE);
        List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
        Mao mao = criarMao(valores, naipes);
        assertEquals(ClassificacaoMao.CARTA_ALTA, mao.classificar());
    }

    @Test
    void prioridadeSequenciaRealSobreSequenciaDoMesmoNaipe() {
        // mesma combinação que seria sequencia do mesmo naipe, mas inclui o ás alto
        List<ValorCarta> valores = List.of(ValorCarta.DEZ, ValorCarta.VALETE, ValorCarta.DAMA, ValorCarta.REI, ValorCarta.AS);
        List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS);
        Mao mao = criarMao(valores, naipes);
        assertEquals(ClassificacaoMao.SEQUENCIA_REAL_DO_MESMO_NAIPE, mao.classificar());
    }

    @Test
    void prioridadeSequenciaSobreFlush() {
        // cinco do mesmo naipe e também sequência, deve ser sequência do mesmo naipe
        List<ValorCarta> valores = List.of(ValorCarta.NOVE, ValorCarta.DEZ, ValorCarta.VALETE, ValorCarta.DAMA, ValorCarta.REI);
        List<Naipe> naipes = List.of(Naipe.ESPADAS, Naipe.ESPADAS, Naipe.ESPADAS, Naipe.ESPADAS, Naipe.ESPADAS);
        Mao mao = criarMao(valores, naipes);
        assertEquals(ClassificacaoMao.SEQUENCIA_DO_MESMO_NAIPE, mao.classificar());
    }

    @Test
    void sequenciaBaixaComAs() {
        List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO);
        List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
        Mao mao = criarMao(valores, naipes);
        assertEquals(ClassificacaoMao.SEQUENCIA, mao.classificar());
    }

    @Test
    void naoSequenciaQuandoAsIntermediario() {
        List<ValorCarta> valores = List.of(ValorCarta.NOVE, ValorCarta.DEZ, ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES);
        List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
        Mao mao = criarMao(valores, naipes);
        // não forma sequência, nem par, nem flush
        assertEquals(ClassificacaoMao.CARTA_ALTA, mao.classificar());
    }

    @Test
    void ordemDosElementosNaoAfetaClassificacao() {
        List<ValorCarta> valoresOriginal = List.of(ValorCarta.DEZ, ValorCarta.VALETE, ValorCarta.DAMA, ValorCarta.REI, ValorCarta.AS);
        List<Naipe> naipesOriginal = List.of(Naipe.ESPADAS, Naipe.ESPADAS, Naipe.ESPADAS, Naipe.ESPADAS, Naipe.ESPADAS);
        Mao maoOriginal = criarMao(valoresOriginal, naipesOriginal);
        ClassificacaoMao esperado = maoOriginal.classificar();

        // reordena mantendo pares valor/naipe
        List<ValorCarta> valoresReordenado = List.of(ValorCarta.AS, ValorCarta.DEZ, ValorCarta.REI, ValorCarta.DAMA, ValorCarta.VALETE);
        List<Naipe> naipesReordenado = List.of(Naipe.ESPADAS, Naipe.ESPADAS, Naipe.ESPADAS, Naipe.ESPADAS, Naipe.ESPADAS);
        Mao maoReordenado = criarMao(valoresReordenado, naipesReordenado);
        assertEquals(esperado, maoReordenado.classificar());
    }
}
