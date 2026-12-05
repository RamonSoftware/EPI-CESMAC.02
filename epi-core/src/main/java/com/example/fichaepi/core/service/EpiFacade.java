package com.example.fichaepi.core.service;

import com.example.fichaepi.core.dao.CargoDAO;
import com.example.fichaepi.core.dao.ColaboradorDAO;
import com.example.fichaepi.core.dao.EquipamentoDAO;
import com.example.fichaepi.core.dao.FichaDAO;
import com.example.fichaepi.core.dao.jdbc.CargoJdbcDAO;
import com.example.fichaepi.core.dao.jdbc.ColaboradorJdbcDAO;
import com.example.fichaepi.core.dao.jdbc.EquipamentoJdbcDAO;
import com.example.fichaepi.core.dao.jdbc.FichaJdbcDAO;
import com.example.fichaepi.core.util.ConnectionFactory;
import com.example.fichaepi.core.util.DatabaseInitializer;

/**
 * Fachada principal (Facade) da biblioteca {@code epi-core}.
 * Ponto de entrada único e documentado para consumo por aplicações Web, Console ou Desktop,
 * funcionando de forma equivalente a uma DLL reutilizável.
 */
public class EpiFacade {

    private final CargoService cargoService;
    private final ColaboradorService colaboradorService;
    private final EquipamentoService equipamentoService;
    private final FichaService fichaService;

    public EpiFacade(CargoService cargoService,
                     ColaboradorService colaboradorService,
                     EquipamentoService equipamentoService,
                     FichaService fichaService) {
        this.cargoService = cargoService;
        this.colaboradorService = colaboradorService;
        this.equipamentoService = equipamentoService;
        this.fichaService = fichaService;
    }

    /**
     * Cria uma instância pronta para uso da biblioteca com {@code db.properties} padrão
     * e garante que o esquema e dados iniciais do banco estejam inicializados.
     *
     * @return fachada configurada
     */
    public static EpiFacade criarPadrao() {
        return criarComConexao(new ConnectionFactory());
    }

    /**
     * Cria uma instância da biblioteca utilizando uma {@link ConnectionFactory} customizada.
     *
     * @param connectionFactory fábrica de conexões JDBC
     * @return fachada configurada
     */
    public static EpiFacade criarComConexao(ConnectionFactory connectionFactory) {
        DatabaseInitializer initializer = new DatabaseInitializer(connectionFactory);
        initializer.inicializar();

        CargoDAO cargoDAO = new CargoJdbcDAO(connectionFactory);
        ColaboradorDAO colaboradorDAO = new ColaboradorJdbcDAO(connectionFactory);
        EquipamentoDAO equipamentoDAO = new EquipamentoJdbcDAO(connectionFactory);
        FichaDAO fichaDAO = new FichaJdbcDAO(connectionFactory);

        CargoService cargoService = new CargoService(cargoDAO);
        ColaboradorService colaboradorService = new ColaboradorService(colaboradorDAO, cargoDAO);
        EquipamentoService equipamentoService = new EquipamentoService(equipamentoDAO);
        FichaService fichaService = new FichaService(fichaDAO, colaboradorDAO, equipamentoDAO);

        return new EpiFacade(cargoService, colaboradorService, equipamentoService, fichaService);
    }

    public CargoService cargos() {
        return cargoService;
    }

    public ColaboradorService colaboradores() {
        return colaboradorService;
    }

    public EquipamentoService equipamentos() {
        return equipamentoService;
    }

    public FichaService fichas() {
        return fichaService;
    }
}
