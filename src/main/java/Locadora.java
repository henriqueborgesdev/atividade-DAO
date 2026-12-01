import java.util.List;

import dao.AcessorioDAO;
import dao.AdministradorDAO;
import dao.AluguelDAO;
import dao.ClienteDAO;
import dao.VeiculoDAO;
import jakarta.persistence.EntityManager;
import model.Acessorio;
import model.Administrador;
import model.Aluguel;
import model.Cliente;
import model.Endereco;
import model.StatusAluguel;
import model.Veiculo;

// Regras de negócio da locadora. Quem fala com o banco são os DAOs.
public class Locadora {
    private final ClienteDAO clienteDAO;
    private final AdministradorDAO administradorDAO;
    private final VeiculoDAO veiculoDAO;
    private final AcessorioDAO acessorioDAO;
    private final AluguelDAO aluguelDAO;

    // Todos os DAOs usam o mesmo EntityManager (a mesma "sessão" com o banco)
    public Locadora(EntityManager em) {
        clienteDAO = new ClienteDAO(em);
        administradorDAO = new AdministradorDAO(em);
        veiculoDAO = new VeiculoDAO(em);
        acessorioDAO = new AcessorioDAO(em);
        aluguelDAO = new AluguelDAO(em);
    }

    public void cadastrarCliente(Cliente cliente) {
        clienteDAO.salvar(cliente);
    }

    public void cadastrarAdministrador(Administrador administrador) {
        administradorDAO.salvar(administrador);
    }

    public void cadastrarVeiculo(Veiculo veiculo) {
        veiculoDAO.salvar(veiculo);
    }

    public void cadastrarAcessorio(Acessorio acessorio) {
        acessorioDAO.salvar(acessorio);
    }

    public Aluguel alugarVeiculo(Cliente cliente, Veiculo veiculo, Administrador administrador,
                                 int dias, List<Acessorio> acessorios) {
        // O construtor calcula o valor e marca o veículo como indisponível
        Aluguel aluguel = new Aluguel(cliente, veiculo, administrador, dias, acessorios);
        cliente.adicionarAluguel(aluguel);

        // CASCATA: não chamamos aluguelDAO.salvar(aluguel).
        // Como Cliente tem cascade = ALL na lista de aluguéis, salvar o cliente
        // também salva o aluguel novo (e a tabela aluguel_acessorio).
        // A mudança em veiculo.disponivel também é gravada nesta mesma transação.
        clienteDAO.salvar(cliente);
        return aluguel;
    }

    public void devolverVeiculo(Aluguel aluguel) {
        aluguel.finalizar(); // status = FINALIZADO e veículo volta a ficar disponível
        aluguelDAO.atualizar(aluguel);
    }

    public void removerVeiculo(Veiculo veiculo) {
        if (!veiculo.isDisponivel()) {
            throw new IllegalStateException("Não é possível remover um veículo que está alugado.");
        }
        veiculoDAO.remover(veiculo);
    }

    // Usa o primeiro administrador do banco; se não existir nenhum, cria um padrão
    public Administrador administradorPadrao() {
        List<Administrador> administradores = administradorDAO.listarTodos();
        if (!administradores.isEmpty()) {
            return administradores.get(0);
        }
        Administrador admin = new Administrador("Administrador", "00000000000", "62900000000",
                "admin@locadora.com", new Endereco("Sede da locadora", "1", "Goiânia", "GO"), "admin");
        administradorDAO.salvar(admin);
        return admin;
    }

    public Cliente buscarCliente(Long id) {
        Cliente cliente = clienteDAO.buscarPorId(id);
        if (cliente == null) {
            throw new IllegalArgumentException("Cliente " + id + " não encontrado.");
        }
        return cliente;
    }

    public Veiculo buscarVeiculo(Long id) {
        Veiculo veiculo = veiculoDAO.buscarPorId(id);
        if (veiculo == null) {
            throw new IllegalArgumentException("Veículo " + id + " não encontrado.");
        }
        return veiculo;
    }

    public Acessorio buscarAcessorio(Long id) {
        Acessorio acessorio = acessorioDAO.buscarPorId(id);
        if (acessorio == null) {
            throw new IllegalArgumentException("Acessório " + id + " não encontrado.");
        }
        return acessorio;
    }

    public Aluguel buscarAluguel(Long id) {
        Aluguel aluguel = aluguelDAO.buscarPorId(id);
        if (aluguel == null) {
            throw new IllegalArgumentException("Aluguel " + id + " não encontrado.");
        }
        return aluguel;
    }

    public List<Cliente> listarClientes() {
        return clienteDAO.listarTodos();
    }

    public List<Acessorio> listarAcessorios() {
        return acessorioDAO.listarTodos();
    }

    public List<Aluguel> listarAlugueis() {
        return aluguelDAO.listarTodos();
    }

    public List<Veiculo> listarVeiculos() {
        return veiculoDAO.listarTodos();
    }

    public List<Veiculo> listarVeiculosDisponiveis() {
        return veiculoDAO.listarDisponiveis();
    }

    public List<Aluguel> listarAlugueis(StatusAluguel status) {
        return aluguelDAO.listarPorStatus(status);
    }
}
