package br.com.aluguelcarros;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class SuiteCompleta {

    private final CalculadoraCustoLocacao calculadora = new CalculadoraCustoLocacao();


    @Test
    void deveLancarNullPointerExceptionQuandoCategoriaNula() {
        assertThrows(NullPointerException.class, () ->
                calculadora.calcularCustoLocacao(null, NivelCliente.COMUM, 1, 0, 0, TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    void deveLancarNullPointerExceptionQuandoNivelNulo() {
        assertThrows(NullPointerException.class, () ->
                calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, null, 1, 0, 0, TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    void deveLancarNullPointerExceptionQuandoSeguroNulo() {
        assertThrows(NullPointerException.class, () ->
                calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, 0, null, false));
    }

    @Test
    void deveLancarIllegalArgumentExceptionQuandoNumeroDiariasZero() {
        assertThrows(IllegalArgumentException.class, () ->
                calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 0, 0, 0, TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    void deveLancarIllegalArgumentExceptionQuandoQuilometragemNegativa() {
        assertThrows(IllegalArgumentException.class, () ->
                calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, -1, 0, TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    void deveLancarIllegalArgumentExceptionQuandoHorasAtrasoNegativas() {
        assertThrows(IllegalArgumentException.class, () ->
                calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, -1, TipoSeguro.SEM_SEGURO, false));
    }


    @ParameterizedTest
    @EnumSource(CategoriaVeiculo.class)
    void deveCalcularValorDiariaSemDescontos(CategoriaVeiculo categoria) {
        BigDecimal esperado;
        switch (categoria) {
            case ECONOMICO:
                esperado = new BigDecimal("120.00");
                break;
            case INTERMEDIARIO:
                esperado = new BigDecimal("180.00");
                break;
            case SUV:
                esperado = new BigDecimal("280.00");
                break;
            default:
                throw new IllegalArgumentException();
        }
        BigDecimal total = calculadora.calcularCustoLocacao(categoria, NivelCliente.COMUM, 1, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(esperado, total);
    }

    @Test
    void descontoDuracao5Porcento() {
        // 3 diárias ECONOMICO: 120*3 = 360, 5% = 18, total = 342
        BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 3, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(new BigDecimal("342.00"), total);
    }

    @Test
    void descontoDuracao10Porcento() {
        // 7 diárias INTERMEDIARIO: 180*7 = 1260, 10% = 126, total = 1134
        BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.INTERMEDIARIO, NivelCliente.COMUM, 7, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(new BigDecimal("1134.00"), total);
    }

    @Test
    void descontoDuracao15Porcento() {
        // 15 diárias SUV: 280*15 = 4200, 15% = 630, total = 3570
        BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.SUV, NivelCliente.COMUM, 15, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(new BigDecimal("3570.00"), total);
    }


    @Test
    void fidelidadePrataApos7DiariasSemAtrasoAnterior() {
        // ECONOMICO, 7 diárias: bruto 840, desconto 10% = 84 => 756
        // fidelidade 5% sobre 756 = 37.80 => 718.20
        BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.PRATA, 7, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(new BigDecimal("718.20"), total);
    }

    @Test
    void fidelidadeOuroApos5DiariasSemAtrasoAnterior() {
        // INTERMEDIARIO, 5 diárias: bruto 900, desconto 5% = 45 => 855
        // fidelidade 10% sobre 855 = 85.50 => 769.50
        BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.INTERMEDIARIO, NivelCliente.OURO, 5, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(new BigDecimal("769.50"), total);
    }

    @Test
    void fidelidadeNaoAplicadaQuandoAtrasoAnterior() {
        // PRATA, 7 diárias, atraso anterior true -> same as sem fidelidade
        // bruto 840, desconto 10% = 84 => 756
        BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.PRATA, 7, 0, 0, TipoSeguro.SEM_SEGURO, true);
        assertEquals(new BigDecimal("756.00"), total);
    }

    @Test
    void fidelidadeNaoAplicadaParaNivelComum() {
        BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.SUV, NivelCliente.COMUM, 10, 0, 0, TipoSeguro.SEM_SEGURO, false);
        // 10 diárias SUV: 2800, desconto 10% = 280 => 2520, sem fidelidade
        assertEquals(new BigDecimal("2520.00"), total);
    }


    @Test
    void dentroDaFranquiaNaoCobra() {
        BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 2, 200, 0, TipoSeguro.SEM_SEGURO, false);
        // 2 diárias = 240, franquia = 200, km = 200 => 0 extra
        assertEquals(new BigDecimal("240.00"), total);
    }

    @Test
    void excedenteAte100KmCobra0_80PorKm() {
        // 2 diárias, franquia 200, km 250 => excedente 50 *0.80 = 40
        BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 2, 250, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(new BigDecimal("280.00"), total);
    }

    @Test
    void excedente101a300KmCobra1_00PorKm() {
        // 2 diárias, km 350 => excedente 150 *1.00 = 150
        BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 2, 350, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(new BigDecimal("390.00"), total);
    }

    @Test
    void excedenteAcimaDe300KmCobra1_50PorKm() {
        // 2 diárias, km 600 => excedente 400 *1.50 = 600
        BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 2, 600, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(new BigDecimal("840.00"), total);
    }


    @Test
    void semSeguroCustoZero() {
        BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.INTERMEDIARIO, NivelCliente.COMUM, 3, 0, 0, TipoSeguro.SEM_SEGURO, false);
        // 3 diárias, 5% desconto -> 180*3=540, -27 = 513
        assertEquals(new BigDecimal("513.00"), total);
    }

    @Test
    void seguroBasicoCustoPorDiaria() {
        // 3 diárias ECONOMICO, 5% desconto, seguro 25*3=75
        // bruto 360, desconto 18 => 342 +75 = 417
        BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 3, 0, 0, TipoSeguro.BASICO, false);
        assertEquals(new BigDecimal("417.00"), total);
    }

    @Test
    void seguroCompletoCustoPorDiaria() {
        // 2 diárias SUV, sem desconto, seguro 45*2=90
        // 280*2=560 +90 = 650
        BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.SUV, NivelCliente.COMUM, 2, 0, 0, TipoSeguro.COMPLETO, false);
        assertEquals(new BigDecimal("650.00"), total);
    }


    @Test
    void atrasoAte1HoraIsento() {
        BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, 1, TipoSeguro.SEM_SEGURO, false);
        assertEquals(new BigDecimal("120.00"), total);
    }

    @Test
    void atraso2HorasCobra20PorHora() {
        // 1 diária ECONOMICO 120, 20%*2 = 48
        BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, 2, TipoSeguro.SEM_SEGURO, false);
        assertEquals(new BigDecimal("168.00"), total);
    }

    @Test
    void atraso3HorasCobra20PorHora() {
        // 1 diária 120, 20%*3 = 72
        BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, 3, TipoSeguro.SEM_SEGURO, false);
        assertEquals(new BigDecimal("192.00"), total);
    }

    @Test
    void atraso4HorasCobraUmaDiaria() {
        // 1 diária 120 + atraso de uma diária 120 = 240
        BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, 4, TipoSeguro.SEM_SEGURO, false);
        assertEquals(new BigDecimal("240.00"), total);
    }

    @Test
    void atrasoMaisDe4HorasCobraUmaDiaria() {
        BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.SUV, NivelCliente.COMUM, 2, 0, 10, TipoSeguro.SEM_SEGURO, false);
        // 2 diárias SUV 280*2=560, sem descontos, atraso = uma diária (280)
        assertEquals(new BigDecimal("840.00"), total);
    }


    @Test
    void casoComplexoComTodosComponentes() {
        // Categoria SUV, OURO, 6 diárias, km 800, atraso 3h, seguro COMPLETO, sem atraso anterior
        // Diárias brutas: 280*6 = 1680
        // Desconto duração (6 dias) 5% => 84 => 1596
        // Fidelidade OURO não aplica (precisa >=5 e sem atraso anterior, ok) -> 10% => 159.60 => 1436.40
        // Franquia km = 600, excedente = 200 -> tarifa 1.00 => 200
        // Seguro = 45*6 = 270
        // Atraso 3h => 20% da diária *3 = 280*0.2*3 = 168
        // Total = 1436.40 + 200 + 270 + 168 = 2074.40
        BigDecimal total = calculadora.calcularCustoLocacao(
                CategoriaVeiculo.SUV,
                NivelCliente.OURO,
                6,
                800,
                3,
                TipoSeguro.COMPLETO,
                false);
        assertEquals(new BigDecimal("2074.40"), total);
    }

    @Test
    void escalaDoResultadoSempreComDuasCasasDecimais() {
        BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(2, total.scale());
    }
}
