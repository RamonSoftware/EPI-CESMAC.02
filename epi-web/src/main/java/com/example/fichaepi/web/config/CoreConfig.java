package com.example.fichaepi.web.config;

import com.example.fichaepi.core.dao.CargoDAO;
import com.example.fichaepi.core.dao.ColaboradorDAO;
import com.example.fichaepi.core.dao.EquipamentoDAO;
import com.example.fichaepi.core.dao.FichaDAO;
import com.example.fichaepi.core.dao.UsuarioDAO;
import com.example.fichaepi.core.dao.jdbc.CargoJdbcDAO;
import com.example.fichaepi.core.dao.jdbc.ColaboradorJdbcDAO;
import com.example.fichaepi.core.dao.jdbc.EquipamentoJdbcDAO;
import com.example.fichaepi.core.dao.jdbc.FichaJdbcDAO;
import com.example.fichaepi.core.dao.jdbc.UsuarioJdbcDAO;
import com.example.fichaepi.core.service.CargoService;
import com.example.fichaepi.core.service.ColaboradorService;
import com.example.fichaepi.core.service.EpiFacade;
import com.example.fichaepi.core.service.EquipamentoService;
import com.example.fichaepi.core.service.FichaService;
import com.example.fichaepi.core.service.UsuarioService;
import com.example.fichaepi.core.util.ConnectionFactory;
import com.example.fichaepi.core.util.DatabaseInitializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configura e expõe como beans Spring as classes da biblioteca {@code epi-core}.
 * O módulo {@code epi-core} permanece totalmente desacoplado do Spring.
 */
@Configuration
public class CoreConfig {

    @Bean
    public ConnectionFactory connectionFactory() {
        return new ConnectionFactory();
    }

    @Bean
    public DatabaseInitializer databaseInitializer(ConnectionFactory connectionFactory) {
        DatabaseInitializer initializer = new DatabaseInitializer(connectionFactory);
        initializer.inicializar();
        return initializer;
    }

    @Bean
    public CargoDAO cargoDAO(ConnectionFactory connectionFactory, DatabaseInitializer initializer) {
        return new CargoJdbcDAO(connectionFactory);
    }

    @Bean
    public ColaboradorDAO colaboradorDAO(ConnectionFactory connectionFactory, DatabaseInitializer initializer) {
        return new ColaboradorJdbcDAO(connectionFactory);
    }

    @Bean
    public EquipamentoDAO equipamentoDAO(ConnectionFactory connectionFactory, DatabaseInitializer initializer) {
        return new EquipamentoJdbcDAO(connectionFactory);
    }

    @Bean
    public FichaDAO fichaDAO(ConnectionFactory connectionFactory, DatabaseInitializer initializer) {
        return new FichaJdbcDAO(connectionFactory);
    }

    @Bean
    public UsuarioDAO usuarioDAO(ConnectionFactory connectionFactory, DatabaseInitializer initializer) {
        return new UsuarioJdbcDAO(connectionFactory);
    }

    @Bean
    public CargoService cargoService(CargoDAO cargoDAO) {
        return new CargoService(cargoDAO);
    }

    @Bean
    public ColaboradorService colaboradorService(ColaboradorDAO colaboradorDAO, CargoDAO cargoDAO) {
        return new ColaboradorService(colaboradorDAO, cargoDAO);
    }

    @Bean
    public EquipamentoService equipamentoService(EquipamentoDAO equipamentoDAO) {
        return new EquipamentoService(equipamentoDAO);
    }

    @Bean
    public FichaService fichaService(FichaDAO fichaDAO, ColaboradorDAO colaboradorDAO, EquipamentoDAO equipamentoDAO) {
        return new FichaService(fichaDAO, colaboradorDAO, equipamentoDAO);
    }

    @Bean
    public UsuarioService usuarioService(UsuarioDAO usuarioDAO) {
        return new UsuarioService(usuarioDAO);
    }

    @Bean
    public EpiFacade epiFacade(CargoService cargoService,
                               ColaboradorService colaboradorService,
                               EquipamentoService equipamentoService,
                               FichaService fichaService) {
        return new EpiFacade(cargoService, colaboradorService, equipamentoService, fichaService);
    }
}
