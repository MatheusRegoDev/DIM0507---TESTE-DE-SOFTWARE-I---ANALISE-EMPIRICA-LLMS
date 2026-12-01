package br.com.aluguelcarros;

import br.com.aluguelcarros.CalculadoraCustoLocacao;
import br.com.aluguelcarros.CategoriaVeiculo;
import br.com.aluguelcarros.NivelCliente;
import br.com.aluguelcarros.TipoSeguro;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static org.junit.jupiter.api.Assertions.*;

class SuiteSemEspecificacao {

    private final CalculadoraCustoLocacao calc = new CalculadoraCustoLocacao();

    private static BigDecimal bd(String s) {
        return new BigDecimal(s).setScale(2, RoundingMode.HALF_UP);
    }


    @Test
    void nullCategoriaDeveLancarNPE() {
        assertThrows(NullPointerException.class,
                () -> calc.calcularCustoLocacao(null, NivelCliente.COMUM, 1, 0, 0, TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    void nullNivelDeveLancarNPE() {
        assertThrows(NullPointerException.class,
                () -> calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, null, 1, 0, 0, TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    void nullSeguroDeveLancarNPE() {
        assertThrows(NullPointerException.class,
                () -> calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, 0, null, false));
    }

    @Test
    void numeroDiariasZeroDeveLancarIAE() {
        assertThrows(IllegalArgumentException.class,
                () -> calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 0, 0, 0, TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    void quilometragemNegativaDeveLancarIAE() {
        assertThrows(IllegalArgumentException.class,
                () -> calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, -1, 0, TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    void horasAtrasoNegativasDeveLancarIAE() {
        assertThrows(IllegalArgumentException.class,
                () -> calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, -1, TipoSeguro.SEM_SEGURO, false));
    }


    @Test
    void categoriaEconomicoSemDescontos() {
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM,
                1, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(bd("120.00"), total);
    }

    @Test
    void categoriaIntermediarioSemDescontos() {
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.INTERMEDIARIO, NivelCliente.COMUM,
                1, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(bd("180.00"), total);
    }

    @Test
    void categoriaSuvSemDescontos() {
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.SUV, NivelCliente.COMUM,
                1, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(bd("280.00"), total);
    }


    @Test
    void duasDiariasSemDesconto() {
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM,
                2, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(bd("240.00"), total);
    }

    @Test
    void tresDiariasCom5Porcento() {
        // 3 * 120 = 360 ; 5% = 18 ; total = 342
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM,
                3, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(bd("342.00"), total);
    }

    @Test
    void seteDiariasCom10Porcento() {
        // 7*120=840 ; 10% =84 ; total=756
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM,
                7, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(bd("756.00"), total);
    }

    @Test
    void quinzeDiariasCom15Porcento() {
        // 15*120=1800 ; 15% =270 ; total=1530
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM,
                15, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(bd("1530.00"), total);
    }


    @Test
    void prataSeteDiariasSemAtrasoAnteriorAplicado() {
        // Diária bruta 7*120=840 ; desconto duracao 10% =84 => 756
        // fidelidade 5% sobre 756 = 37.80 => final 718.20
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.PRATA,
                7, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(bd("718.20"), total);
    }

    @Test
    void prataSeisDiariasSemFidelidade() {
        // 6*120=720 ; desconto 5% =36 => 684 ; sem fidelidade
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.PRATA,
                6, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(bd("684.00"), total);
    }

    @Test
    void ouroCincoDiariasSemAtrasoAnteriorAplicado() {
        // 5*120=600 ; desconto 5% =30 => 570
        // fidelidade 10% => 57 => 513
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.OURO,
                5, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(bd("513.00"), total);
    }

    @Test
    void ouroQuatroDiariasSemFidelidade() {
        // 4*120=480 ; desconto de duração 5% = 24 => 456 ; sem fidelidade (OURO exige 5 diárias)
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.OURO,
                4, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(bd("456.00"), total);
    }

    @Test
    void ouroCincoDiariasComAtrasoAnteriorSemFidelidade() {
        // mesmo cálculo de ouro cinco, mas sem fidelidade
        // 5*120=600 ; desconto 5% =30 => 570
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.OURO,
                5, 0, 0, TipoSeguro.SEM_SEGURO, true);
        assertEquals(bd("570.00"), total);
    }


    @Test
    void dentroDaFranquiaSemCusto() {
        // 2 diárias => franquia 200 km
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM,
                2, 200, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(bd("240.00"), total);
    }

    @Test
    void umKmAcimaDaFranquiaTarifa0_80() {
        // 1 diária => franquia 100 km, kmRodados 101 => excedente 1 *0.80 =0.80
        // diária 120 + 0.80 =120.80
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM,
                1, 101, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(bd("120.80"), total);
    }

    @Test
    void excedente100Tarifa0_80() {
        // 1 diária, kmRodados 200 => excedente 100 *0.80 =80
        // total =120+80=200
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM,
                1, 200, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(bd("200.00"), total);
    }

    @Test
    void excedente101Tarifa1_00() {
        // excedente 101 *1.00 =101
        // total =120+101=221
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM,
                1, 201, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(bd("221.00"), total);
    }

    @Test
    void excedente300Tarifa1_00() {
        // excedente 300 *1.00 =300
        // total =120+300=420
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM,
                1, 400, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(bd("420.00"), total);
    }

    @Test
    void excedente301Tarifa1_50() {
        // excedente 301 *1.50 =451.5
        // total =120+451.50=571.50
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM,
                1, 401, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(bd("571.50"), total);
    }


    @Test
    void semSeguroZero() {
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM,
                2, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(bd("240.00"), total);
    }

    @Test
    void seguroBasico25PorDiaria() {
        // 2 diárias 240 + 2*25=50 => 290
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM,
                2, 0, 0, TipoSeguro.BASICO, false);
        assertEquals(bd("290.00"), total);
    }

    @Test
    void seguroCompleto45PorDiaria() {
        // 2 diárias 240 + 2*45=90 => 330
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM,
                2, 0, 0, TipoSeguro.COMPLETO, false);
        assertEquals(bd("330.00"), total);
    }


    @Test
    void atrasoZeroIsento() {
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM,
                1, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(bd("120.00"), total);
    }

    @Test
    void atrasoUmaHoraIsento() {
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM,
                1, 0, 1, TipoSeguro.SEM_SEGURO, false);
        assertEquals(bd("120.00"), total);
    }

    @Test
    void atrasoDuasHorasCobrada20PorHora() {
        // 2* (120*0.20)=48 ; total =120+48=168
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM,
                1, 0, 2, TipoSeguro.SEM_SEGURO, false);
        assertEquals(bd("168.00"), total);
    }

    @Test
    void atrasoTresHorasCobrada20PorHora() {
        // 3* (120*0.20)=72 ; total =192
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM,
                1, 0, 3, TipoSeguro.SEM_SEGURO, false);
        assertEquals(bd("192.00"), total);
    }

    @Test
    void atrasoQuatroHorasCobradaUmaDiaria() {
        // custo atraso = diaria inteira 120
        // total =240
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM,
                1, 0, 4, TipoSeguro.SEM_SEGURO, false);
        assertEquals(bd("240.00"), total);
    }

    @Test
    void atrasoSeteHorasCobradaUmaDiaria() {
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM,
                1, 0, 7, TipoSeguro.SEM_SEGURO, false);
        assertEquals(bd("240.00"), total);
    }


    @Test
    void casoComplexo() {
        // Categoria SUV 280
        // 8 diárias => bruto 2240
        // desconto duração 10% => 224
        // valor após duracao 2016
        // cliente OURO, 8 diárias, sem atraso anterior => 10% fidelidade sobre 2016 =201.60
        // valor diarias final 1814.40
        // franquia 800 km, kmRodados 950 => excedente 150 => tarifa 1.00 => 150
        // seguro COMPLETO 45*8=360
        // atraso 3 horas => 20% da diária *3 = 0.20*280*3 =168
        // total =1814.40+150+360+168 = 2492.40
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.SUV, NivelCliente.OURO,
                8, 950, 3, TipoSeguro.COMPLETO, false);
        assertEquals(bd("2492.40"), total);
    }

    @Test
    void escalaSempreDuasCasas() {
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.INTERMEDIARIO, NivelCliente.COMUM,
                1, 0, 2, TipoSeguro.BASICO, false);
        // 180 + atraso 2* (180*0.20)=72 + seguro 25 =277
        assertEquals(2, total.scale());
        assertEquals(bd("277.00"), total);
    }
}
