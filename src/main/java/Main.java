import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import dao.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceException;
import model.Acessorio;
import model.Administrador;
import model.Aluguel;
import model.Caminhonete;
import model.Carro;
import model.Cliente;
import model.Endereco;
import model.Moto;
import model.Veiculo;

// Menu no console: tudo o que é cadastrado aqui é salvo no MySQL pelo Hibernate
public class Main {
    private static final Scanner entrada = new Scanner(System.in);
    private static Locadora locadora;
    private static Administrador administrador;

    public static void main(String[] args) {
        EntityManager em = JPAUtil.getEntityManager();
        locadora = new Locadora(em);
        administrador = locadora.administradorPadrao();

        int opcao = -1;
        while (opcao != 0) {
            System.out.println("\n===== LOCADORA =====");
            System.out.println("1 - Cadastrar cliente");
            System.out.println("2 - Cadastrar veículo");
            System.out.println("3 - Cadastrar acessório");
            System.out.println("4 - Listar clientes");
            System.out.println("5 - Listar veículos");
            System.out.println("6 - Alugar veículo");
            System.out.println("7 - Devolver veículo");
            System.out.println("8 - Listar aluguéis");
            System.out.println("0 - Sair");
            opcao = lerInteiro("Opção: ");

            try {
                switch (opcao) {
                    case 1 -> cadastrarCliente();
                    case 2 -> cadastrarVeiculo();
                    case 3 -> cadastrarAcessorio();
                    case 4 -> listarClientes();
                    case 5 -> listarVeiculos();
                    case 6 -> alugarVeiculo();
                    case 7 -> devolverVeiculo();
                    case 8 -> listarAlugueis();
                    case 0 -> System.out.println("Até logo!");
                    default -> System.out.println("Opção inválida.");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                // Erros das regras de negócio (campo vazio, veículo já alugado...)
                System.out.println("Erro: " + e.getMessage());
            } catch (PersistenceException e) {
                // Erros do banco (ex.: CPF, CNH ou placa repetidos)
                System.out.println("Erro ao salvar no banco: verifique se o CPF, a CNH, a placa ou o nome já foram cadastrados.");
            }
        }

        em.close();
        JPAUtil.fechar();
    }

    private static void cadastrarCliente() {
        String nome = lerTexto("Nome: ");
        String cpf = lerTexto("CPF: ");
        String telefone = lerTexto("Telefone: ");
        String email = lerTexto("E-mail: ");
        String cnh = lerTexto("CNH: ");
        Endereco endereco = new Endereco(lerTexto("Rua: "), lerTexto("Número: "),
                lerTexto("Cidade: "), lerTexto("Estado (UF): "));

        Cliente cliente = new Cliente(nome, cpf, telefone, email, endereco, cnh);
        locadora.cadastrarCliente(cliente);
        System.out.println("Cliente cadastrado com ID " + cliente.getId());
    }

    private static void cadastrarVeiculo() {
        System.out.println("Tipo: 1 - Carro | 2 - Moto | 3 - Caminhonete");
        int tipo = lerInteiro("Escolha: ");
        String modelo = lerTexto("Modelo: ");
        String placa = lerTexto("Placa: ");
        double diaria = lerDecimal("Valor da diária: ");

        Veiculo veiculo = switch (tipo) {
            case 1 -> new Carro(modelo, placa, diaria);
            case 2 -> new Moto(modelo, placa, diaria);
            case 3 -> new Caminhonete(modelo, placa, diaria);
            default -> throw new IllegalArgumentException("Tipo de veículo inválido.");
        };
        locadora.cadastrarVeiculo(veiculo);
        System.out.println(veiculo.getClass().getSimpleName() + " cadastrado com ID " + veiculo.getId());
    }

    private static void cadastrarAcessorio() {
        Acessorio acessorio = new Acessorio(lerTexto("Nome: "), lerDecimal("Valor por dia: "));
        locadora.cadastrarAcessorio(acessorio);
        System.out.println("Acessório cadastrado com ID " + acessorio.getId());
    }

    private static void listarClientes() {
        List<Cliente> clientes = locadora.listarClientes();
        if (clientes.isEmpty()) {
            System.out.println("Nenhum cliente cadastrado.");
        }
        for (Cliente c : clientes) {
            System.out.println("[" + c.getId() + "] " + c.getNome() + " | CPF " + c.getCpf()
                    + " | " + c.getEndereco() + " | " + c.getAlugueis().size() + " aluguel(is)");
        }
    }

    private static void listarVeiculos() {
        List<Veiculo> veiculos = locadora.listarVeiculos();
        if (veiculos.isEmpty()) {
            System.out.println("Nenhum veículo cadastrado.");
        }
        for (Veiculo v : veiculos) {
            System.out.printf("[%d] %s %s - placa %s - R$ %.2f/dia - %s%n", v.getId(),
                    v.getClass().getSimpleName(), v.getModelo(), v.getPlaca(), v.getValorDiaria(),
                    v.isDisponivel() ? "disponível" : "alugado");
        }
    }

    private static void alugarVeiculo() {
        listarClientes();
        Cliente cliente = locadora.buscarCliente((long) lerInteiro("ID do cliente: "));

        System.out.println("Veículos disponíveis:");
        for (Veiculo v : locadora.listarVeiculosDisponiveis()) {
            System.out.println("[" + v.getId() + "] " + v.getModelo());
        }
        Veiculo veiculo = locadora.buscarVeiculo((long) lerInteiro("ID do veículo: "));
        if (!veiculo.isDisponivel()) {
            throw new IllegalStateException("O veículo " + veiculo.getModelo() + " já está alugado.");
        }
        int dias = lerInteiro("Quantidade de dias: ");

        // Escolha dos acessórios (relacionamento N:N)
        List<Acessorio> escolhidos = new ArrayList<>();
        List<Acessorio> acessorios = locadora.listarAcessorios();
        if (!acessorios.isEmpty()) {
            System.out.println("Acessórios:");
            for (Acessorio a : acessorios) {
                System.out.printf("[%d] %s - R$ %.2f/dia%n", a.getId(), a.getNome(), a.getValorDiaria());
            }
            String ids = lerTextoOpcional("IDs dos acessórios separados por vírgula (Enter para nenhum): ");
            for (String id : ids.split(",")) {
                if (!id.isBlank()) {
                    escolhidos.add(locadora.buscarAcessorio(Long.parseLong(id.trim())));
                }
            }
        }

        Aluguel aluguel = locadora.alugarVeiculo(cliente, veiculo, administrador, dias, escolhidos);
        System.out.printf("Aluguel %d registrado! Valor total: R$ %.2f%n", aluguel.getId(), aluguel.getValorTotal());
    }

    private static void devolverVeiculo() {
        listarAlugueis();
        Aluguel aluguel = locadora.buscarAluguel((long) lerInteiro("ID do aluguel: "));
        locadora.devolverVeiculo(aluguel);
        System.out.println("Veículo " + aluguel.getVeiculo().getModelo() + " devolvido.");
    }

    private static void listarAlugueis() {
        List<Aluguel> alugueis = locadora.listarAlugueis();
        if (alugueis.isEmpty()) {
            System.out.println("Nenhum aluguel registrado.");
        }
        for (Aluguel a : alugueis) {
            System.out.printf("[%d] %s - %s - %d dia(s) - %d acessório(s) - R$ %.2f - %s%n", a.getId(),
                    a.getCliente().getNome(), a.getVeiculo().getModelo(), a.getQuantidadeDias(),
                    a.getAcessorios().size(), a.getValorTotal(), a.getStatus());
        }
    }

    // ---------- Leitura do teclado ----------

    private static String lerTexto(String mensagem) {
        String texto = lerTextoOpcional(mensagem);
        while (texto.isBlank()) {
            texto = lerTextoOpcional("Campo obrigatório. " + mensagem);
        }
        return texto;
    }

    private static String lerTextoOpcional(String mensagem) {
        System.out.print(mensagem);
        return entrada.nextLine().trim();
    }

    private static int lerInteiro(String mensagem) {
        while (true) {
            try {
                return Integer.parseInt(lerTexto(mensagem));
            } catch (NumberFormatException e) {
                System.out.println("Digite um número inteiro.");
            }
        }
    }

    private static double lerDecimal(String mensagem) {
        while (true) {
            try {
                return Double.parseDouble(lerTexto(mensagem).replace(",", "."));
            } catch (NumberFormatException e) {
                System.out.println("Digite um número (ex.: 120,50).");
            }
        }
    }
}
