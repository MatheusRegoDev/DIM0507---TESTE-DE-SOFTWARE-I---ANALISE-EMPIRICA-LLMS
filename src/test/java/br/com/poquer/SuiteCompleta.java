package br.com.poquer;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

import org.junit.jupiter.api.Test;

class SuiteCompleta {

    private Mao criarMao(List<ValorCarta> valores, List<Naipe> naipes) {
        return new Mao(valores, naipes);
    }

    @Test
    void deveLancarNullPointerExceptionQuandoListaValoresEhNula() {
        List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
        assertThrows(NullPointerException.class, () -> new Mao(null, naipes));
    }

    @Test
    void deveLancarNullPointerExceptionQuandoListaNaipesEhNula() {
        List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO);
        assertThrows(NullPointerException.class, () -> new Mao(valores, null));
    }

    @Test
    void deveLancarNullPointerExceptionQuandoAlgumValorEhNulo() {
        List<ValorCarta> valores = Arrays.asList(ValorCarta.AS, null, ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO);
        List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
        assertThrows(NullPointerException.class, () -> new Mao(valores, naipes));
    }

    @Test
    void deveLancarNullPointerExceptionQuandoAlgumNaipeEhNulo() {
        List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO);
        List<Naipe> naipes = Arrays.asList(Naipe.COPAS, null, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
        assertThrows(NullPointerException.class, () -> new Mao(valores, naipes));
    }

    @Test
    void deveLancarIllegalArgumentExceptionQuandoTamanhoInvalidoMenorQueCinco() {
        List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO);
        List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS);
        assertThrows(IllegalArgumentException.class, () -> new Mao(valores, naipes));
    }

    @Test
    void deveLancarIllegalArgumentExceptionQuandoTamanhoInvalidoMaiorQueCinco() {
        List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO, ValorCarta.SEIS);
        List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS, Naipe.OUROS);
        assertThrows(IllegalArgumentException.class, () -> new Mao(valores, naipes));
    }

    @Test
    void deveLancarIllegalArgumentExceptionQuandoCartaRepetida() {
        List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.AS, ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO);
        List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.COPAS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
        assertThrows(IllegalArgumentException.class, () -> new Mao(valores, naipes));
    }

    @Test
    void deveClassificarSequenciaRealDoMesmoNaipe() {
        List<ValorCarta> valores = List.of(ValorCarta.DEZ, ValorCarta.VALETE, ValorCarta.DAMA, ValorCarta.REI, ValorCarta.AS);
        List<Naipe> naipes = List.of(Naipe.ESPADAS, Naipe.ESPADAS, Naipe.ESPADAS, Naipe.ESPADAS, Naipe.ESPADAS);
        Mao mao = criarMao(valores, naipes);
        assertEquals(ClassificacaoMao.SEQUENCIA_REAL_DO_MESMO_NAIPE, mao.classificar());
    }

    @Test
    void deveClassificarSequenciaDoMesmoNaipe() {
        List<ValorCarta> valores = List.of(ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO, ValorCarta.SEIS, ValorCarta.SETE);
        List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS);
        Mao mao = criarMao(valores, naipes);
        assertEquals(ClassificacaoMao.SEQUENCIA_DO_MESMO_NAIPE, mao.classificar());
    }

    @Test
    void deveClassificarQuadra() {
        List<ValorCarta> valores = List.of(ValorCarta.NOVE, ValorCarta.NOVE, ValorCarta.NOVE, ValorCarta.NOVE, ValorCarta.AS);
        List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
        Mao mao = criarMao(valores, naipes);
        assertEquals(ClassificacaoMao.QUADRA, mao.classificar());
    }

    @Test
    void deveClassificarTrincaEPar() {
        List<ValorCarta> valores = List.of(ValorCarta.DAMA, ValorCarta.DAMA, ValorCarta.DAMA, ValorCarta.CINCO, ValorCarta.CINCO);
        List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.COPAS, Naipe.OUROS);
        Mao mao = criarMao(valores, naipes);
        assertEquals(ClassificacaoMao.TRINCA_E_PAR, mao.classificar());
    }

    @Test
    void deveClassificarCincoDoMesmoNaipeSemSequencia() {
        List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.TRES, ValorCarta.SEIS, ValorCarta.NOVE, ValorCarta.REI);
        List<Naipe> naipes = List.of(Naipe.PAUS, Naipe.PAUS, Naipe.PAUS, Naipe.PAUS, Naipe.PAUS);
        Mao mao = criarMao(valores, naipes);
        assertEquals(ClassificacaoMao.CINCO_DO_MESMO_NAIPE, mao.classificar());
    }

    @Test
    void deveClassificarSequenciaComNaipesDiversos() {
        List<ValorCarta> valores = List.of(ValorCarta.SEIS, ValorCarta.SETE, ValorCarta.OITO, ValorCarta.NOVE, ValorCarta.DEZ);
        List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.COPAS, Naipe.OUROS, Naipe.COPAS);
        Mao mao = criarMao(valores, naipes);
        assertEquals(ClassificacaoMao.SEQUENCIA, mao.classificar());
    }

    @Test
    void deveClassificarTrinca() {
        List<ValorCarta> valores = List.of(ValorCarta.VALETE, ValorCarta.VALETE, ValorCarta.VALETE, ValorCarta.DOIS, ValorCarta.TRES);
        List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.COPAS, Naipe.OUROS);
        Mao mao = criarMao(valores, naipes);
        assertEquals(ClassificacaoMao.TRINCA, mao.classificar());
    }

    @Test
    void deveClassificarDoisPares() {
        List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.AS, ValorCarta.REI, ValorCarta.REI, ValorCarta.CINCO);
        List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
        Mao mao = criarMao(valores, naipes);
        assertEquals(ClassificacaoMao.DOIS_PARES, mao.classificar());
    }

    @Test
    void deveClassificarUmPar() {
        List<ValorCarta> valores = List.of(ValorCarta.SEIS, ValorCarta.SEIS, ValorCarta.TRES, ValorCarta.NOVE, ValorCarta.DAMA);
        List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
        Mao mao = criarMao(valores, naipes);
        assertEquals(ClassificacaoMao.UM_PAR, mao.classificar());
    }

    @Test
    void deveClassificarCartaAlta() {
        List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.TRES, ValorCarta.SEIS, ValorCarta.NOVE, ValorCarta.DAMA);
        List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
        Mao mao = criarMao(valores, naipes);
        assertEquals(ClassificacaoMao.CARTA_ALTA, mao.classificar());
    }

    @Test
    void deveClassificarSequenciaBaixaComAs() {
        List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO);
        List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
        Mao mao = criarMao(valores, naipes);
        assertEquals(ClassificacaoMao.SEQUENCIA, mao.classificar());
    }

    @Test
    void prioridadeSequenciaRealSobreSequenciaDoMesmoNaipe() {
        // mesma mão que seria sequencia do mesmo naipe, mas é a sequência real
        List<ValorCarta> valores = List.of(ValorCarta.DEZ, ValorCarta.VALETE, ValorCarta.DAMA, ValorCarta.REI, ValorCarta.AS);
        List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS);
        Mao mao = criarMao(valores, naipes);
        assertEquals(ClassificacaoMao.SEQUENCIA_REAL_DO_MESMO_NAIPE, mao.classificar());
    }

    @Test
    void prioridadeQuadraSobreTrincaEPar() {
        List<ValorCarta> valores = List.of(ValorCarta.OITO, ValorCarta.OITO, ValorCarta.OITO, ValorCarta.OITO, ValorCarta.NOVE);
        List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
        Mao mao = criarMao(valores, naipes);
        assertEquals(ClassificacaoMao.QUADRA, mao.classificar());
    }

    @Test
    void ordemDasCartasNaoAfetaClassificacao() {
        List<ValorCarta> valores = new ArrayList<>(List.of(ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO, ValorCarta.SEIS, ValorCarta.SETE));
        List<Naipe> naipes = new ArrayList<>(List.of(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS));
        // embaralha mantendo pares
        Collections.shuffle(valores);
        Collections.shuffle(naipes);
        // reconstitui pares corretos (para o teste usamos pares já corretos)
        // aqui simplesmente criamos nova mão com as listas embaralhadas, a classificação deve continuar sendo sequência do mesmo naipe
        Mao mao = criarMao(valores, naipes);
        assertEquals(ClassificacaoMao.SEQUENCIA_DO_MESMO_NAIPE, mao.classificar());
    }

    @Test
    void naoDeveConsiderarSequenciaQuandoReiSegueAsSemSerSequenciaAlta() {
        List<ValorCarta> valores = List.of(ValorCarta.REI, ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.CINCO);
        List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
        Mao mao = criarMao(valores, naipes);
        // não é sequência, nem flush, nem par etc → carta alta
        assertEquals(ClassificacaoMao.CARTA_ALTA, mao.classificar());
    }
}
