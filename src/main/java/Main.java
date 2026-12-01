import java.util.List;

import dao.JPAUtil;
import jakarta.persistence.EntityManager;
import model.Acessorio;
import model.Administrador;
import model.Alugavel;
import model.Aluguel;
import model.Caminhonete;
import model.Carro;
import model.Cliente;
import model.Endereco;
import model.Moto;
import model.StatusAluguel;
import model.Veiculo;

public class Main {
    public static void main(String[] args) {
        EntityManager em = JPAUtil.getEntityManager();
        Locadora locadora = new Locadora(em);

        try {
            // 1. CREATE ---------------------------------------------------------
            System.out.println("--- 1. Cadastrando no banco ---");
            Endereco endereco = new Endereco("Rua Exemplo", "100", "Goiânia", "GO"); // @Embeddable

            Cliente cliente = new Cliente("Cliente Exemplo", "111.222.333-44", "62999990000",
                    "cliente@example.com", endereco, "12345678901");
            Administrador administrador = new Administrador("Administrador Exemplo", "99988877766",
                    "62988880000", "admin@example.com", new Endereco("Av. Central", "1", "Goiânia", "GO"), "admin");

            Carro carro = new Carro("Carro exemplo", "ABC-1234", 100.0);
            Moto moto = new Moto("Moto exemplo", "DEF-5678", 100.0);
            Caminhonete caminhonete = new Caminhonete("Caminhonete exemplo", "GHI-9012", 100.0);

            Acessorio gps = new Acessorio("GPS", 10.0);
            Acessorio cadeirinha = new Acessorio("Cadeirinha de bebê", 15.0);

            locadora.cadastrarCliente(cliente);
            locadora.cadastrarAdministrador(administrador);
            locadora.cadastrarVeiculo(carro);
            locadora.cadastrarVeiculo(moto);
            locadora.cadastrarVeiculo(caminhonete);
            locadora.cadastrarAcessorio(gps);
            locadora.cadastrarAcessorio(cadeirinha);
            System.out.println("Cliente criado com ID " + cliente.getId() + ", morando em " + cliente.getEndereco());

            // 2. READ -----------------------------------------------------------
            System.out.println("\n--- 2. Veículos cadastrados (valores para 7 dias) ---");
            for (Veiculo veiculo : locadora.listarVeiculos()) {
                System.out.printf("[%d] %s (%s): R$ %.2f%n", veiculo.getId(), veiculo.getModelo(),
                        veiculo.getClass().getSimpleName(), veiculo.calcularValorAluguel(7));
            }
            Alugavel alugavel = moto;
            System.out.printf("Moto calculada pela interface: R$ %.2f%n", alugavel.calcularValorAluguel(7));

            // 3. ALUGUEL (cascata + N:N) ----------------------------------------
            System.out.println("\n--- 3. Alugando o carro com GPS e cadeirinha ---");
            Aluguel aluguel = locadora.alugarVeiculo(cliente, carro, administrador, 3, List.of(gps, cadeirinha));
            System.out.println("Aluguel ID " + aluguel.getId() + " salvo em cascata junto com o cliente");
            System.out.printf("Valor total: R$ %.2f (3 diárias + acessórios)%n", aluguel.getValorTotal());
            System.out.println("Status: " + aluguel.getStatus());
            System.out.println("Disponíveis agora: " + locadora.listarVeiculosDisponiveis().size() + " veículo(s)");

            try {
                locadora.alugarVeiculo(cliente, carro, administrador, 2, List.of());
            } catch (IllegalStateException e) {
                System.out.println("Não foi possível alugar de novo: " + e.getMessage());
            }

            // Lado "Um" do relacionamento bidirecional: o cliente enxerga os seus aluguéis
            System.out.println("Aluguéis do cliente " + cliente.getNome() + ":");
            for (Aluguel a : cliente.getAlugueis()) {
                System.out.println("  #" + a.getId() + " - " + a.getVeiculo().getModelo()
                        + " com " + a.getAcessorios().size() + " acessório(s)");
            }

            // 4. UPDATE ---------------------------------------------------------
            System.out.println("\n--- 4. Devolvendo o carro ---");
            locadora.devolverVeiculo(aluguel);
            System.out.println("Status: " + aluguel.getStatus() + " | Carro disponível: " + carro.isDisponivel());
            System.out.println("Aluguéis finalizados no banco: " + locadora.listarAlugueis(StatusAluguel.FINALIZADO).size());

            // 5. DELETE ---------------------------------------------------------
            System.out.println("\n--- 5. Removendo a caminhonete ---");
            locadora.removerVeiculo(caminhonete);
            System.out.println("Veículos restantes: " + locadora.listarVeiculos().size());

        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Erro: " + e.getMessage());
        } finally {
            em.close();
            JPAUtil.fechar();
        }
    }
}
