package com.example.fichaepi.core;

import com.example.fichaepi.core.exception.RegistroNaoEncontradoException;
import com.example.fichaepi.core.exception.ValidacaoException;
import com.example.fichaepi.core.model.Cargo;
import com.example.fichaepi.core.model.Colaborador;
import com.example.fichaepi.core.model.Equipamento;
import com.example.fichaepi.core.model.FichaEpi;
import com.example.fichaepi.core.model.StatusFicha;
import com.example.fichaepi.core.service.EpiFacade;
import com.example.fichaepi.core.util.DataUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class FichaServiceTest {

    private EpiFacade facade;

    @BeforeEach
    void setup() {
        facade = EpiFacade.criarComConexao(TestDatabaseSupport.criarBancoEmMemoria());
    }

    @Test
    void deveCalcularStatusDinamicamente() {
        LocalDate hoje = LocalDate.now();

        assertEquals(StatusFicha.ATIVO, DataUtil.calcularStatus(hoje, hoje));
        assertEquals(StatusFicha.ATIVO, DataUtil.calcularStatus(hoje.plusDays(1), hoje));
        assertEquals(StatusFicha.VENCIDO, DataUtil.calcularStatus(hoje.minusDays(1), hoje));
        assertEquals("badge-ativo", StatusFicha.ATIVO.getClasseCss());
        assertEquals("badge-vencido", StatusFicha.VENCIDO.getClasseCss());
    }

    @Test
    void deveRejeitarDataInvalidaEValidadeAnteriorAEntrega() {
        assertThrows(ValidacaoException.class, () -> DataUtil.parse("31/02/2026", "Data de Entrega"));
        assertThrows(ValidacaoException.class, () -> DataUtil.parse("", "Data de Entrega"));

        Colaborador colab = facade.colaboradores().listarTodos().get(0);
        Equipamento equip = facade.equipamentos().listarTodos().get(0);

        FichaEpi fichaInvalida = new FichaEpi(0, colab.getId(), equip.getId(),
                LocalDate.of(2026, 5, 10),
                LocalDate.of(2026, 5, 1));

        ValidacaoException ex = assertThrows(ValidacaoException.class, () -> facade.fichas().salvar(fichaInvalida));
        assertTrue(ex.getMessage().contains("anterior"));
    }

    @Test
    void deveSugerirValidadePadraoQuandoNaoInformada() {
        Colaborador colab = facade.colaboradores().listarTodos().get(0);
        Equipamento equip = facade.equipamentos().listarTodos().get(0);
        LocalDate entrega = LocalDate.of(2026, 6, 1);

        FichaEpi ficha = new FichaEpi(0, colab.getId(), equip.getId(), entrega, null);
        FichaEpi salva = facade.fichas().salvar(ficha);

        assertEquals(entrega.plusMonths(equip.getValidadePadraoMeses()), salva.getValidade());
    }

    @Test
    void deveImpedirMatriculaDuplicadaEExclusaoDeRegistrosEmUso() {
        Cargo cargo = facade.cargos().listarTodos().get(0);

        Colaborador duplicado = new Colaborador(0, "Teste Duplicado", "MAT-1001", cargo.getId());
        assertThrows(ValidacaoException.class, () -> facade.colaboradores().salvar(duplicado));

        // Matrícula vazia deve ser gerada automaticamente sem colidir
        Colaborador semMatricula = new Colaborador(0, "Novo Colaborador", "", cargo.getId());
        Colaborador salvo = facade.colaboradores().salvar(semMatricula);
        assertNotNull(salvo.getMatricula());
        assertTrue(salvo.getMatricula().startsWith("MAT-"));

        // Cargo vinculado a colaborador não pode ser excluído
        assertThrows(ValidacaoException.class, () -> facade.cargos().excluir(cargo.getId()));

        // Colaborador e equipamento com fichas não podem ser excluídos
        FichaEpi ficha = facade.fichas().listarTodas().get(0);
        assertThrows(ValidacaoException.class, () -> facade.colaboradores().excluir(ficha.getColaboradorId()));
        assertThrows(ValidacaoException.class, () -> facade.equipamentos().excluir(ficha.getEquipamentoId()));

        // Registro inexistente deve lançar RegistroNaoEncontradoException
        assertThrows(RegistroNaoEncontradoException.class, () -> facade.fichas().buscarPorId(99999));

        Map<StatusFicha, Integer> contagem = facade.fichas().contarPorStatus();
        assertEquals(facade.fichas().contarTotal(),
                contagem.get(StatusFicha.ATIVO) + contagem.get(StatusFicha.VENCIDO));
    }
}
