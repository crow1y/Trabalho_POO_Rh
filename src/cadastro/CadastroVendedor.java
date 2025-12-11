package cadastro;

import java.util.Scanner;
import modelo.Vendedor;
import BD.FuncionarioDAO;

public class CadastroVendedor {
    private Scanner scanner = new Scanner(System.in);

    public void cadastrarVendedor(FuncionarioDAO dao) {
        System.out.println("\n--- Cadastro de Vendedor ---");
        System.out.print("Nome: ");
        String nome = scanner.nextLine();
        System.out.print("CPF: ");
        String cpf = scanner.nextLine();
        System.out.print("Idade: ");
        int idade = scanner.nextInt();
        scanner.nextLine();
        System.out.print("Matrícula: ");
        String matricula = scanner.nextLine();
        System.out.print("Data de Admissão (DD/MM/YYYY): ");
        String dataAdmissao = scanner.nextLine();
        System.out.print("Nível do Cargo: ");
        String nivelCargo = scanner.nextLine();
        System.out.print("Salário Base: ");
        double salarioBase = scanner.nextDouble();
        System.out.print("Percentual de Comissão (ex: 0.05): ");
        double comissao = scanner.nextDouble();
        scanner.nextLine();

        Vendedor novoVendedor = new Vendedor(nome, cpf, matricula, dataAdmissao, nivelCargo, salarioBase, idade, comissao);
        
        try {
            dao.salvar(novoVendedor);
            System.out.println("Vendedor cadastrado com sucesso!");
        } catch (RuntimeException e) {
            System.err.println("Falha ao cadastrar Vendedor. Erro: " + e.getMessage());
        }
    }
}