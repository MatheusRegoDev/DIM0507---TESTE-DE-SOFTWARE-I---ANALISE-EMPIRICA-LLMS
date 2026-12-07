package br.com.poquer;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SuiteSemEspecificacao {

    private Mao criarMao(List<ValorCarta> valores, List<Naipe> naipes) {
        return new Mao(valores, naipes);
    }

    private void assertClassificacao(ClassificacaoMao esperado, List<ValorCarta> valores, List<Naipe> naipes) {
        Mao mao = criarMao(valores, naipes);
        assertEquals(esperado, mao.classificar());
    }

    @Test
    @DisplayName("deve lançar NullPointerException quando valores é null")
    void valoresNulo() {
        List<Naipe> naipes = Arrays.asList(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS);
        assertThrows(NullPointerException.class, () -> new Mao(null, naipes));
    }

    @Test
    @DisplayName("deve lançar NullPointerException quando naipes é null")
    void naipesNulo() {
        List<ValorCarta> valores = Arrays.asList(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES,
                ValorCarta.QUATRO, ValorCarta.CINCO);
        assertThrows(NullPointerException.class, () -> new Mao(valores, null));
    }

    @Test
    @DisplayName("deve lançar NullPointerException quando algum elemento das listas é null")
    void elementoNulo() {
        List<ValorCarta> valores = Arrays.asList(ValorCarta.AS, null, ValorCarta.TRES,
                ValorCarta.QUATRO, ValorCarta.CINCO);
        List<Naipe> naipes = Arrays.asList(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS);
        assertThrows(NullPointerException.class, () -> new Mao(valores, naipes));

        List<ValorCarta> valores2 = Arrays.asList(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES,
                ValorCarta.QUATRO, ValorCarta.CINCO);
        List<Naipe> naipes2 = Arrays.asList(Naipe.COPAS, null, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS);
        assertThrows(NullPointerException.class, () -> new Mao(valores2, naipes2));
    }

    @Test
    @DisplayName("deve lançar IllegalArgumentException quando tamanho das listas é diferente de 5")
    void tamanhoInvalido() {
        List<ValorCarta> quatro = Arrays.asList(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO);
        List<Naipe> cinco = Arrays.asList(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS);
        assertThrows(IllegalArgumentException.class, () -> new Mao(quatro, cinco));

        List<ValorCarta> cincoValores = Arrays.asList(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES,
                ValorCarta.QUATRO, ValorCarta.CINCO);
        List<Naipe> seis = Arrays.asList(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS);
        assertThrows(IllegalArgumentException.class, () -> new Mao(cincoValores, seis));
    }

    @Test
    @DisplayName("deve lançar IllegalArgumentException quando há carta duplicada")
    void cartaDuplicada() {
        List<ValorCarta> valores = Arrays.asList(ValorCarta.AS, ValorCarta.AS, ValorCarta.TRES,
                ValorCarta.QUATRO, ValorCarta.CINCO);
        List<Naipe> naipes = Arrays.asList(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS);
        assertThrows(IllegalArgumentException.class, () -> new Mao(valores, naipes));
    }

    @Test
    @DisplayName("copia defensivamente as listas")
    void copiaDefensiva() {
        List<ValorCarta> valores = new ArrayList<>(Arrays.asList(ValorCarta.AS, ValorCarta.DOIS,
                ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO));
        List<Naipe> naipes = new ArrayList<>(Arrays.asList(Naipe.COPAS, Naipe.COPAS,
                Naipe.COPAS, Naipe.COPAS, Naipe.COPAS));

        Mao mao = new Mao(valores, naipes);
        valores.set(0, ValorCarta.REI);
        naipes.set(0, Naipe.OUROS);
        assertEquals(ClassificacaoMao.SEQUENCIA_DO_MESMO_NAIPE, mao.classificar(),
                "A classificação deve permanecer baseada nos valores originais");
    }

    @Test
    @DisplayName("SEQUENCIA_REAL_DO_MESMO_NAIPE (10‑J‑Q‑K‑A)")
    void sequenciaRealMesmoNaipe() {
        List<ValorCarta> valores = Arrays.asList(ValorCarta.DEZ, ValorCarta.VALETE,
                ValorCarta.DAMA, ValorCarta.REI, ValorCarta.AS);
        List<Naipe> naipes = Arrays.asList(Naipe.ESPADAS, Naipe.ESPADAS,
                Naipe.ESPADAS, Naipe.ESPADAS, Naipe.ESPADAS);
        assertClassificacao(ClassificacaoMao.SEQUENCIA_REAL_DO_MESMO_NAIPE, valores, naipes);
    }

    @Test
    @DisplayName("SEQUENCIA_DO_MESMO_NAIPE (A‑2‑3‑4‑5)")
    void sequenciaMesmoNaipeBaixa() {
        List<ValorCarta> valores = Arrays.asList(ValorCarta.AS, ValorCarta.DOIS,
                ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO);
        List<Naipe> naipes = Collections.nCopies(5, Naipe.COPAS);
        assertClassificacao(ClassificacaoMao.SEQUENCIA_DO_MESMO_NAIPE, valores, naipes);
    }

    @Test
    @DisplayName("SEQUENCIA_DO_MESMO_NAIPE (7‑8‑9‑10‑J)")
    void sequenciaMesmoNaipeIntermediaria() {
        List<ValorCarta> valores = Arrays.asList(ValorCarta.SETE, ValorCarta.OITO,
                ValorCarta.NOVE, ValorCarta.DEZ, ValorCarta.VALETE);
        List<Naipe> naipes = Collections.nCopies(5, Naipe.OUROS);
        assertClassificacao(ClassificacaoMao.SEQUENCIA_DO_MESMO_NAIPE, valores, naipes);
    }

    @Test
    @DisplayName("QUADRA")
    void quadra() {
        List<ValorCarta> valores = Arrays.asList(ValorCarta.REI, ValorCarta.REI,
                ValorCarta.REI, ValorCarta.REI, ValorCarta.AS);
        List<Naipe> naipes = Arrays.asList(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS,
                Naipe.ESPADAS, Naipe.COPAS);
        assertClassificacao(ClassificacaoMao.QUADRA, valores, naipes);
    }

    @Test
    @DisplayName("TRINCA_E_PAR (Full House)")
    void trincaEPar() {
        List<ValorCarta> valores = Arrays.asList(ValorCarta.DAMA, ValorCarta.DAMA,
                ValorCarta.DAMA, ValorCarta.CINCO, ValorCarta.CINCO);
        List<Naipe> naipes = Arrays.asList(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS,
                Naipe.COPAS, Naipe.OUROS);
        assertClassificacao(ClassificacaoMao.TRINCA_E_PAR, valores, naipes);
    }

    @Test
    @DisplayName("CINCO_DO_MESMO_NAIPE sem sequência")
    void cincoMesmoNaipe() {
        List<ValorCarta> valores = Arrays.asList(ValorCarta.AS, ValorCarta.TRES,
                ValorCarta.SEIS, ValorCarta.NOVE, ValorCarta.REI);
        List<Naipe> naipes = Collections.nCopies(5, Naipe.PAUS);
        assertClassificacao(ClassificacaoMao.CINCO_DO_MESMO_NAIPE, valores, naipes);
    }

    @Test
    @DisplayName("SEQUENCIA (mistura de naipes)")
    void sequenciaMisturada() {
        List<ValorCarta> valores = Arrays.asList(ValorCarta.NOVE, ValorCarta.DEZ,
                ValorCarta.VALETE, ValorCarta.DAMA, ValorCarta.REI);
        List<Naipe> naipes = Arrays.asList(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS,
                Naipe.ESPADAS, Naipe.COPAS);
        assertClassificacao(ClassificacaoMao.SEQUENCIA, valores, naipes);
    }

    @Test
    @DisplayName("TRINCA")
    void trinca() {
        List<ValorCarta> valores = Arrays.asList(ValorCarta.QUATRO, ValorCarta.QUATRO,
                ValorCarta.QUATRO, ValorCarta.SEIS, ValorCarta.NOVE);
        List<Naipe> naipes = Arrays.asList(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS,
                Naipe.COPAS, Naipe.OUROS);
        assertClassificacao(ClassificacaoMao.TRINCA, valores, naipes);
    }

    @Test
    @DisplayName("DOIS_PARES")
    void doisPares() {
        List<ValorCarta> valores = Arrays.asList(ValorCarta.AS, ValorCarta.AS,
                ValorCarta.DEZ, ValorCarta.DEZ, ValorCarta.TRES);
        List<Naipe> naipes = Arrays.asList(Naipe.COPAS, Naipe.OUROS,
                Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
        assertClassificacao(ClassificacaoMao.DOIS_PARES, valores, naipes);
    }

    @Test
    @DisplayName("UM_PAR")
    void umPar() {
        List<ValorCarta> valores = Arrays.asList(ValorCarta.SEIS, ValorCarta.SEIS,
                ValorCarta.NOVE, ValorCarta.VALETE, ValorCarta.REI);
        List<Naipe> naipes = Arrays.asList(Naipe.COPAS, Naipe.OUROS,
                Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
        assertClassificacao(ClassificacaoMao.UM_PAR, valores, naipes);
    }

    @Test
    @DisplayName("CARTA_ALTA")
    void cartaAlta() {
        List<ValorCarta> valores = Arrays.asList(ValorCarta.DOIS, ValorCarta.CINCO,
                ValorCarta.NOVE, ValorCarta.VALETE, ValorCarta.REI);
        List<Naipe> naipes = Arrays.asList(Naipe.COPAS, Naipe.OUROS,
                Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
        assertClassificacao(ClassificacaoMao.CARTA_ALTA, valores, naipes);
    }

    @Test
    @DisplayName("Classificação invariável a reordenação")
    void reordenacaoMantemClassificacao() {
        List<ValorCarta> valoresOriginal = Arrays.asList(ValorCarta.AS, ValorCarta.DOIS,
                ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO);
        List<Naipe> naipesOriginal = Collections.nCopies(5, Naipe.COPAS);
        Mao maoOriginal = criarMao(valoresOriginal, naipesOriginal);
        ClassificacaoMao esperado = maoOriginal.classificar();

        List<ValorCarta> valoresReord = new ArrayList<>(valoresOriginal);
        List<Naipe> naipesReord = new ArrayList<>(naipesOriginal);
        Collections.shuffle(valoresReord);
        Collections.shuffle(naipesReord);
        Mao maoReord = criarMao(valoresReord, naipesReord);
        assertEquals(esperado, maoReord.classificar(),
                "A classificação deve ser independente da ordem de inserção");
    }
}
