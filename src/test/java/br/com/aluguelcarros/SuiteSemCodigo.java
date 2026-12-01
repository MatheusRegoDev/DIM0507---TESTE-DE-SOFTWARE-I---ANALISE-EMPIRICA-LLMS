package br.com.aluguelcarros;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class SuiteSemCodigo {

    private CalculadoraCustoLocacao calculadora;

    @BeforeEach
    void setUp() {
        calculadora = new CalculadoraCustoLocacao();
    }

    /* ---------- validações de nulidade ---------- */

    @Test
    void categoriaNulaDeveLancarNPE() {
        assertThrows(NullPointerException.class,
                () -> calculadora.calcularCustoLocacao(null, NivelCliente.COMUM, 1, 0, 0,
                        TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    void nivelClienteNuloDeveLancarNPE() {
        assertThrows(NullPointerException.class,
                () -> calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, null, 1, 0, 0,
                        TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    void tipoSeguroNuloDeveLancarNPE() {
        assertThrows(NullPointerException.class,
                () -> calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, 0,
                        null, false));
    }

    /* ---------- validações numéricas ---------- */

    @Test
    void numeroDiariasZeroDeveLancarIAE() {
        assertThrows(IllegalArgumentException.class,
                () -> calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 0, 0, 0,
                        TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    void quilometragemNegativaDeveLancarIAE() {
        assertThrows(IllegalArgumentException.class,
                () -> calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, -1, 0,
                        TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    void horasAtrasoNegativasDeveLancarIAE() {
        assertThrows(IllegalArgumentException.class,
                () -> calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, -1,
                        TipoSeguro.SEM_SEGURO, false));
    }

    /* ---------- cálculo da diária ---------- */

    private BigDecimal diaria(CategoriaVeiculo cat) {
        switch (cat) {
            case ECONOMICO:
                return BigDecimal.valueOf(120);
            case INTERMEDIARIO:
                return BigDecimal.valueOf(180);
            case SUV:
                return BigDecimal.valueOf(280);
            default:
                throw new IllegalArgumentException();
        }
    }

    private BigDecimal descontoDuracao(int diarias) {
        if (diarias <= 2) return BigDecimal.ZERO;
        if (diarias <= 6) return BigDecimal.valueOf(0.05);
        if (diarias <= 14) return BigDecimal.valueOf(0.10);
        return BigDecimal.valueOf(0.15);
    }

    private BigDecimal aplicarDesconto(BigDecimal valor, BigDecimal taxa) {
        return valor.multiply(BigDecimal.ONE.subtract(taxa));
    }

    @Test
    void descontoDuracaoZeroPara1e2Diarias() {
        for (int d : new int[]{1, 2}) {
            BigDecimal esperado = diaria(CategoriaVeiculo.ECONOMICO)
                    .multiply(BigDecimal.valueOf(d));
            assertEquals(esperado.setScale(2, RoundingMode.HALF_UP),
                    calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, d,
                            0, 0, TipoSeguro.SEM_SEGURO, false));
        }
    }

    @Test
    void descontoDuracaoCincoPorcentoPara3e6Diarias() {
        for (int d : new int[]{3, 6}) {
            BigDecimal bruto = diaria(CategoriaVeiculo.INTERMEDIARIO).multiply(BigDecimal.valueOf(d));
            BigDecimal esperado = aplicarDesconto(bruto, BigDecimal.valueOf(0.05));
            assertEquals(esperado.setScale(2, RoundingMode.HALF_UP),
                    calculadora.calcularCustoLocacao(CategoriaVeiculo.INTERMEDIARIO, NivelCliente.COMUM, d,
                            0, 0, TipoSeguro.SEM_SEGURO, false));
        }
    }

    @Test
    void descontoDuracaoDezPorcentoPara7e14Diarias() {
        for (int d : new int[]{7, 14}) {
            BigDecimal bruto = diaria(CategoriaVeiculo.SUV).multiply(BigDecimal.valueOf(d));
            BigDecimal esperado = aplicarDesconto(bruto, BigDecimal.valueOf(0.10));
            assertEquals(esperado.setScale(2, RoundingMode.HALF_UP),
                    calculadora.calcularCustoLocacao(CategoriaVeiculo.SUV, NivelCliente.COMUM, d,
                            0, 0, TipoSeguro.SEM_SEGURO, false));
        }
    }

    @Test
    void descontoDuracaoQuinzePorcentoPara15Diarias() {
        int d = 15;
        BigDecimal bruto = diaria(CategoriaVeiculo.ECONOMICO).multiply(BigDecimal.valueOf(d));
        BigDecimal esperado = aplicarDesconto(bruto, BigDecimal.valueOf(0.15));
        assertEquals(esperado.setScale(2, RoundingMode.HALF_UP),
                calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, d,
                        0, 0, TipoSeguro.SEM_SEGURO, false));
    }

    /* ---------- fidelidade ---------- */

    @Test
    void prataCom7DiariasSemAtrasoAnteriorAplica5Porcento() {
        int diarias = 7;
        BigDecimal bruto = diaria(CategoriaVeiculo.ECONOMICO).multiply(BigDecimal.valueOf(diarias));
        BigDecimal comDescontoDuracao = aplicarDesconto(bruto, descontoDuracao(diarias));
        BigDecimal esperado = aplicarDesconto(comDescontoDuracao, BigDecimal.valueOf(0.05));
        assertEquals(esperado.setScale(2, RoundingMode.HALF_UP),
                calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.PRATA, diarias,
                        0, 0, TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    void ouroCom5DiariasSemAtrasoAnteriorAplica10Porcento() {
        int diarias = 5;
        BigDecimal bruto = diaria(CategoriaVeiculo.INTERMEDIARIO).multiply(BigDecimal.valueOf(diarias));
        BigDecimal comDescontoDuracao = aplicarDesconto(bruto, descontoDuracao(diarias));
        BigDecimal esperado = aplicarDesconto(comDescontoDuracao, BigDecimal.valueOf(0.10));
        assertEquals(esperado.setScale(2, RoundingMode.HALF_UP),
                calculadora.calcularCustoLocacao(CategoriaVeiculo.INTERMEDIARIO, NivelCliente.OURO, diarias,
                        0, 0, TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    void prataCom6DiariasNaoAplicaFidelidade() {
        int diarias = 6;
        BigDecimal bruto = diaria(CategoriaVeiculo.SUV).multiply(BigDecimal.valueOf(diarias));
        BigDecimal esperado = aplicarDesconto(bruto, descontoDuracao(diarias));
        assertEquals(esperado.setScale(2, RoundingMode.HALF_UP),
                calculadora.calcularCustoLocacao(CategoriaVeiculo.SUV, NivelCliente.PRATA, diarias,
                        0, 0, TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    void ouroCom4DiariasNaoAplicaFidelidade() {
        int diarias = 4;
        BigDecimal bruto = diaria(CategoriaVeiculo.SUV).multiply(BigDecimal.valueOf(diarias));
        BigDecimal esperado = aplicarDesconto(bruto, descontoDuracao(diarias));
        assertEquals(esperado.setScale(2, RoundingMode.HALF_UP),
                calculadora.calcularCustoLocacao(CategoriaVeiculo.SUV, NivelCliente.OURO, diarias,
                        0, 0, TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    void prataComAtrasoAnteriorNaoAplicaFidelidade() {
        int diarias = 7;
        BigDecimal bruto = diaria(CategoriaVeiculo.ECONOMICO).multiply(BigDecimal.valueOf(diarias));
        BigDecimal esperado = aplicarDesconto(bruto, descontoDuracao(diarias));
        assertEquals(esperado.setScale(2, RoundingMode.HALF_UP),
                calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.PRATA, diarias,
                        0, 0, TipoSeguro.SEM_SEGURO, true));
    }

    /* ---------- quilometragem ---------- */

    @Test
    void dentroDaFranquiaNaoCobra() {
        int diarias = 2;
        int km = 200; // 100 * 2
        BigDecimal esperado = BigDecimal.valueOf(120).multiply(BigDecimal.valueOf(diarias));
        assertEquals(esperado.setScale(2, RoundingMode.HALF_UP),
                calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, diarias,
                        km, 0, TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    void excedente100kmCobra0_80PorKm() {
        int diarias = 1;
        int km = 100 + 100; // franquia 100, excedente 100
        BigDecimal diaria = BigDecimal.valueOf(180);
        BigDecimal kmCharge = BigDecimal.valueOf(100).multiply(BigDecimal.valueOf(0.80));
        BigDecimal esperado = diaria.add(kmCharge);
        assertEquals(esperado.setScale(2, RoundingMode.HALF_UP),
                calculadora.calcularCustoLocacao(CategoriaVeiculo.INTERMEDIARIO, NivelCliente.COMUM, 1,
                        km, 0, TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    void excedente101kmCobra1_00PorKm() {
        int diarias = 1;
        int km = 100 + 101;
        BigDecimal diaria = BigDecimal.valueOf(280);
        BigDecimal kmCharge = BigDecimal.valueOf(101).multiply(BigDecimal.valueOf(1.00));
        BigDecimal esperado = diaria.add(kmCharge);
        assertEquals(esperado.setScale(2, RoundingMode.HALF_UP),
                calculadora.calcularCustoLocacao(CategoriaVeiculo.SUV, NivelCliente.COMUM, 1,
                        km, 0, TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    void excedente301kmCobra1_50PorKm() {
        int diarias = 1;
        int km = 100 + 301;
        BigDecimal diaria = BigDecimal.valueOf(120);
        BigDecimal kmCharge = BigDecimal.valueOf(301).multiply(BigDecimal.valueOf(1.50));
        BigDecimal esperado = diaria.add(kmCharge);
        assertEquals(esperado.setScale(2, RoundingMode.HALF_UP),
                calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1,
                        km, 0, TipoSeguro.SEM_SEGURO, false));
    }

    /* ---------- seguro ---------- */

    @Test
    void semSeguroZero() {
        BigDecimal esperado = BigDecimal.valueOf(120);
        assertEquals(esperado.setScale(2, RoundingMode.HALF_UP),
                calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1,
                        0, 0, TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    void seguroBasicoCobra25PorDiaria() {
        int diarias = 3;
        BigDecimal diaria = BigDecimal.valueOf(180);
        // 3 diárias têm desconto de duração de 5% sobre as diárias.
        BigDecimal esperado = diaria.multiply(BigDecimal.valueOf(diarias))
                .multiply(BigDecimal.valueOf(0.95))
                .add(BigDecimal.valueOf(25).multiply(BigDecimal.valueOf(diarias)));
        assertEquals(esperado.setScale(2, RoundingMode.HALF_UP),
                calculadora.calcularCustoLocacao(CategoriaVeiculo.INTERMEDIARIO, NivelCliente.COMUM, diarias,
                        0, 0, TipoSeguro.BASICO, false));
    }

    @Test
    void seguroCompletoCobra45PorDiaria() {
        int diarias = 2;
        BigDecimal diaria = BigDecimal.valueOf(280);
        BigDecimal esperado = diaria.multiply(BigDecimal.valueOf(diarias))
                .add(BigDecimal.valueOf(45).multiply(BigDecimal.valueOf(diarias)));
        assertEquals(esperado.setScale(2, RoundingMode.HALF_UP),
                calculadora.calcularCustoLocacao(CategoriaVeiculo.SUV, NivelCliente.COMUM, diarias,
                        0, 0, TipoSeguro.COMPLETO, false));
    }

    /* ---------- atraso ---------- */

    @Test
    void atraso0ou1HoraIsento() {
        for (int h : new int[]{0, 1}) {
            BigDecimal esperado = BigDecimal.valueOf(120);
            assertEquals(esperado.setScale(2, RoundingMode.HALF_UP),
                    calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1,
                            0, h, TipoSeguro.SEM_SEGURO, false));
        }
    }

    @Test
    void atraso2ou3HorasCobra20PorcentoDaDiariaPorHora() {
        for (int h : new int[]{2, 3}) {
            BigDecimal diaria = BigDecimal.valueOf(180);
            BigDecimal atraso = diaria.multiply(BigDecimal.valueOf(0.20)).multiply(BigDecimal.valueOf(h));
            BigDecimal esperado = diaria.add(atraso);
            assertEquals(esperado.setScale(2, RoundingMode.HALF_UP),
                    calculadora.calcularCustoLocacao(CategoriaVeiculo.INTERMEDIARIO, NivelCliente.COMUM, 1,
                            0, h, TipoSeguro.SEM_SEGURO, false));
        }
    }

    @Test
    void atraso4HorasOuMaisCobraUmaDiariaInteira() {
        for (int h : new int[]{4, 10}) {
            BigDecimal diaria = BigDecimal.valueOf(280);
            BigDecimal esperado = diaria.multiply(BigDecimal.valueOf(2)); // 1 diária base + 1 diária atraso
            assertEquals(esperado.setScale(2, RoundingMode.HALF_UP),
                    calculadora.calcularCustoLocacao(CategoriaVeiculo.SUV, NivelCliente.COMUM, 1,
                            0, h, TipoSeguro.SEM_SEGURO, false));
        }
    }

    /* ---------- composição completa ---------- */

    @Test
    void casoComplexo() {
        // Dados
        CategoriaVeiculo categoria = CategoriaVeiculo.SUV; // diária 280
        NivelCliente nivel = NivelCliente.PRATA; // elegível fidelidade 5% (diárias >=7)
        int diarias = 8;
        int kmRodados = 100 * diarias + 150; // franquia 800, excedente 150 -> tarifa 1,00/km
        int horasAtraso = 3; // 20% da diária por hora
        TipoSeguro seguro = TipoSeguro.COMPLETO; // 45 por diária
        boolean atrasoAnterior = false;

        // Cálculo esperado passo a passo
        BigDecimal diaria = BigDecimal.valueOf(280);
        BigDecimal totalDiariasBruto = diaria.multiply(BigDecimal.valueOf(diarias)); // 2240

        // desconto duração 10% (8 diárias -> faixa 7-14)
        BigDecimal descontoDuracao = totalDiariasBruto.multiply(BigDecimal.valueOf(0.10));
        BigDecimal afterDuracao = totalDiariasBruto.subtract(descontoDuracao); // 2016

        // fidelidade prata 5%
        BigDecimal descontoFidelidade = afterDuracao.multiply(BigDecimal.valueOf(0.05)); // 100.80
        BigDecimal afterFidelidade = afterDuracao.subtract(descontoFidelidade); // 1915.20

        // quilometragem excedente: 150 km a 1,00
        BigDecimal kmCharge = BigDecimal.valueOf(150).multiply(BigDecimal.valueOf(1.00));

        // seguro completo: 45 por diária
        BigDecimal seguroTotal = BigDecimal.valueOf(45).multiply(BigDecimal.valueOf(diarias));

        // atraso de 3 horas: 20% da diária por hora
        BigDecimal atraso = diaria.multiply(BigDecimal.valueOf(0.20)).multiply(BigDecimal.valueOf(horasAtraso));

        BigDecimal esperado = afterFidelidade.add(kmCharge).add(seguroTotal).add(atraso); // 2593.20
        assertEquals(esperado.setScale(2, RoundingMode.HALF_UP),
                calculadora.calcularCustoLocacao(categoria, nivel, diarias, kmRodados, horasAtraso, seguro,
                        atrasoAnterior));
    }
}
