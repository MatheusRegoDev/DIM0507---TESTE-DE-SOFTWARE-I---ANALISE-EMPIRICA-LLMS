package br.com.aluguelcarros;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static org.junit.jupiter.api.Assertions.*;

class SuiteSemCodigo {

    private final CalculadoraCustoLocacao calc = new CalculadoraCustoLocacao();

    private static BigDecimal bd(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP);
    }

    @Test
    void nullCategoriaDeveLancarNPE() {
        assertThrows(NullPointerException.class, () ->
                calc.calcularCustoLocacao(null, NivelCliente.COMUM, 1, 0, 0,
                        TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    void nullNivelClienteDeveLancarNPE() {
        assertThrows(NullPointerException.class, () ->
                calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, null, 1, 0, 0,
                        TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    void nullTipoSeguroDeveLancarNPE() {
        assertThrows(NullPointerException.class, () ->
                calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, 0,
                        null, false));
    }

    @Test
    void numeroDiariasZeroDeveLancarIAE() {
        assertThrows(IllegalArgumentException.class, () ->
                calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 0, 0, 0,
                        TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    void quilometragemNegativaDeveLancarIAE() {
        assertThrows(IllegalArgumentException.class, () ->
                calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, -5, 0,
                        TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    void atrasoNegativoDeveLancarIAE() {
        assertThrows(IllegalArgumentException.class, () ->
                calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, -1,
                        TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    void semDescontoDuracaoUmDiaEconomico() {
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM,
                1, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(bd(120.00), total);
    }

    @Test
    void descontoDuracaoTresDiasIntermediario() {
        // 3 dias * 180 = 540 ; 5% desconto => 513
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.INTERMEDIARIO, NivelCliente.COMUM,
                3, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(bd(513.00), total);
    }

    @Test
    void descontoDuracaoSeteDiasSuv() {
        // 7 dias * 280 = 1960 ; 10% desconto => 1764
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.SUV, NivelCliente.COMUM,
                7, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(bd(1764.00), total);
    }

    @Test
    void descontoDuracaoQuinzeDiasEconomico() {
        // 15 * 120 = 1800 ; 15% desconto => 1530
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM,
                15, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(bd(1530.00), total);
    }

    @Test
    void prataSeteDiariasSemAtrasoAnterior() {
        // bruto 7*120=840 ; 10% duracao => 756 ; 5% fidelidade => 718.20
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.PRATA,
                7, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(bd(718.20), total);
    }

    @Test
    void ouroCincoDiariasSemAtrasoAnterior() {
        // bruto 5*180=900 ; 5% duracao => 855 ; 10% fidelidade => 769.50
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.INTERMEDIARIO, NivelCliente.OURO,
                5, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(bd(769.50), total);
    }

    @Test
    void prataSeisDiariasNaoAplicaFidelidade() {
        // bruto 6*120=720 ; 5% duracao => 684 ; sem fidelidade
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.PRATA,
                6, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(bd(684.00), total);
    }

    @Test
    void ouroQuatroDiariasNaoAplicaFidelidade() {
        // bruto 4*180=720 ; 5% duracao (3-6 diárias) => 684 ; sem fidelidade
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.INTERMEDIARIO, NivelCliente.OURO,
                4, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(bd(684.00), total);
    }

    @Test
    void clienteComAtrasoAnteriorNaoRecebeFidelidade() {
        // ouro 5 dias, mas possui atraso anterior
        // bruto 5*180=900 ; 5% duracao => 855 ; sem fidelidade
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.INTERMEDIARIO, NivelCliente.OURO,
                5, 0, 0, TipoSeguro.SEM_SEGURO, true);
        assertEquals(bd(855.00), total);
    }

    @Test
    void dentroDaFranquiaNenhumCusto() {
        // 2 dias, franquia 200 km, km = 150
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM,
                2, 150, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(bd(240.00), total);
    }

    @Test
    void excedenteAte100kmTarifa0_80() {
        // 2 dias, franquia 200 km, km = 250 => excedente 50 km *0.80 = 40
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM,
                2, 250, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(bd(280.00), total);
    }

    @Test
    void excedente101a300Tarifa1_00() {
        // 1 dia, franquia 100 km, km = 250 => excedente 150 km *1.00 = 150
        // diária 280
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.SUV, NivelCliente.COMUM,
                1, 250, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(bd(430.00), total);
    }

    @Test
    void excedenteAcima300Tarifa1_50() {
        // 1 dia, franquia 100 km, km = 450 => excedente 350 km *1.5 = 525
        // diária 280
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.SUV, NivelCliente.COMUM,
                1, 450, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(bd(805.00), total);
    }

    @Test
    void seguroBasico() {
        // 2 dias Intermediario 180*2=360 + seguro 25*2=50 => 410
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.INTERMEDIARIO, NivelCliente.COMUM,
                2, 0, 0, TipoSeguro.BASICO, false);
        assertEquals(bd(410.00), total);
    }

    @Test
    void seguroCompleto() {
        // 3 dias SUV 280*3=840 com 5% duracao => 798 + seguro 45*3=135 => 933
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.SUV, NivelCliente.COMUM,
                3, 0, 0, TipoSeguro.COMPLETO, false);
        assertEquals(bd(933.00), total);
    }

    @Test
    void semSeguro() {
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM,
                1, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(bd(120.00), total);
    }

    @Test
    void atrasoZeroHorasIsento() {
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM,
                1, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(bd(120.00), total);
    }

    @Test
    void atrasoUmaHoraIsento() {
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM,
                1, 0, 1, TipoSeguro.SEM_SEGURO, false);
        assertEquals(bd(120.00), total);
    }

    @Test
    void atrasoDuasHorasVintePorCento() {
        // 20% da diária bruta (120) por hora: 2 * 24 = 48 => 168
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM,
                1, 0, 2, TipoSeguro.SEM_SEGURO, false);
        assertEquals(bd(168.00), total);
    }

    @Test
    void atrasoTresHorasVintePorCento() {
        // 20% da diária bruta (120) por hora: 3 * 24 = 72 => 192
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM,
                1, 0, 3, TipoSeguro.SEM_SEGURO, false);
        assertEquals(bd(192.00), total);
    }

    @Test
    void atrasoQuatroHorasUmaDiaria() {
        // adiciona uma diária inteira (120)
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM,
                1, 0, 4, TipoSeguro.SEM_SEGURO, false);
        assertEquals(bd(240.00), total);
    }

    @Test
    void atrasoCincoHorasUmaDiaria() {
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM,
                1, 0, 5, TipoSeguro.SEM_SEGURO, false);
        assertEquals(bd(240.00), total);
    }

    @Test
    void exemploCompleto() {
        // Diárias após duração (10%) e OURO (10%): 1814.40 + seguro 360 + km 150 + atraso 3h (3 * 56 = 168) => 2492.40
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.SUV, NivelCliente.OURO,
                8, 950, 3, TipoSeguro.COMPLETO, false);
        assertEquals(bd(2492.40), total);
    }
}
