package BD;

import modelo.Funcionario;
import modelo.Gerente;
import modelo.Vendedor;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class FuncionarioDAO {

    private static final String INSERT_FUNCIONARIO = "INSERT INTO Funcionario (matricula, nome, cpf, idade, data_admissao, nivel_cargo, salario_base, tipo_funcionario) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String INSERT_GERENTE = "INSERT INTO Gerente (matricula, bonus_anual) VALUES (?, ?)";
    private static final String INSERT_VENDEDOR = "INSERT INTO Vendedor (matricula, percentual_comissao) VALUES (?, ?)";
    private static final String SELECT_ALL_FUNCIONARIOS = "SELECT f.*, g.bonus_anual, v.percentual_comissao FROM Funcionario f LEFT JOIN Gerente g ON f.matricula = g.matricula LEFT JOIN Vendedor v ON f.matricula = v.matricula";
    private static final String DELETE_FUNCIONARIO = "DELETE FROM Funcionario WHERE matricula = ?";
    private static final String UPDATE_FUNCIONARIO = "UPDATE Funcionario SET nome = ?, cpf = ?, idade = ?, data_admissao = ?, nivel_cargo = ?, salario_base = ?, tipo_funcionario = ? WHERE matricula = ?";
    private static final String UPDATE_GERENTE = "UPDATE Gerente SET bonus_anual = ? WHERE matricula = ?";
    private static final String UPDATE_VENDEDOR = "UPDATE Vendedor SET percentual_comissao = ? WHERE matricula = ?";

    public void salvar(Funcionario funcionario) {
        Connection con = null;
        PreparedStatement psFuncionario = null;
        PreparedStatement psEspecial = null;
        
        try {
            con = ConexaoDB.getConnection();
            con.setAutoCommit(false); 

            psFuncionario = con.prepareStatement(INSERT_FUNCIONARIO);
            psFuncionario.setString(1, funcionario.getMatricula());
            psFuncionario.setString(2, funcionario.getNome());
            psFuncionario.setString(3, funcionario.getCpf());
            psFuncionario.setInt(4, funcionario.getIdade());
            psFuncionario.setString(5, funcionario.getDataAdmissao());
            psFuncionario.setString(6, funcionario.getNivelCargo());
            psFuncionario.setDouble(7, funcionario.getSalarioBase());

            if (funcionario instanceof Gerente) {
                psFuncionario.setString(8, "Gerente");
                psFuncionario.executeUpdate();

                Gerente g = (Gerente) funcionario;
                psEspecial = con.prepareStatement(INSERT_GERENTE);
                psEspecial.setString(1, g.getMatricula());
                psEspecial.setDouble(2, g.getBonusAnual());
                psEspecial.executeUpdate();

            } else if (funcionario instanceof Vendedor) {
                psFuncionario.setString(8, "Vendedor");
                psFuncionario.executeUpdate();

                Vendedor v = (Vendedor) funcionario;
                psEspecial = con.prepareStatement(INSERT_VENDEDOR);
                psEspecial.setString(1, v.getMatricula());
                psEspecial.setDouble(2, v.getPercentualComissao());
                psEspecial.executeUpdate();

            } else {
                psFuncionario.setString(8, "Funcionario");
                psFuncionario.executeUpdate();
            }

            con.commit();
            
        } catch (SQLException e) {
            try {
                if (con != null) con.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            throw new RuntimeException("Erro ao salvar funcionário: " + e.getMessage(), e);
        } finally {
            ConexaoDB.closeConnection(con);
            try {
                if (psFuncionario != null) psFuncionario.close();
                if (psEspecial != null) psEspecial.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public List<Funcionario> listarTodos() {
        List<Funcionario> funcionarios = new ArrayList<>();
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            con = ConexaoDB.getConnection();
            ps = con.prepareStatement(SELECT_ALL_FUNCIONARIOS);
            rs = ps.executeQuery();

            while (rs.next()) {
                String tipo = rs.getString("tipo_funcionario");
                Funcionario f;
                
                String nome = rs.getString("nome");
                String cpf = rs.getString("cpf");
                String matricula = rs.getString("matricula");
                String dataAdmissao = rs.getString("data_admissao");
                String nivelCargo = rs.getString("nivel_cargo");
                double salarioBase = rs.getDouble("salario_base");
                int idade = rs.getInt("idade");

                if ("Gerente".equals(tipo)) {
                    double bonusAnual = rs.getDouble("bonus_anual");
                    f = new Gerente(nome, cpf, matricula, dataAdmissao, nivelCargo, salarioBase, idade, bonusAnual);
                } else if ("Vendedor".equals(tipo)) {
                    double percentualComissao = rs.getDouble("percentual_comissao");
                    f = new Vendedor(nome, cpf, matricula, dataAdmissao, nivelCargo, salarioBase, idade, percentualComissao);
                } else {
                    f = new Funcionario(nome, cpf, matricula, dataAdmissao, nivelCargo, salarioBase, idade) {
                        @Override
                        public double calcularSalarioTotal() {
                            return getSalarioBase();
                        }
                    };
                }
                funcionarios.add(f);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar funcionários: " + e.getMessage(), e);
        } finally {
            ConexaoDB.closeConnection(con);
            try {
                if (ps != null) ps.close();
                if (rs != null) rs.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return funcionarios;
    }

    public Funcionario buscarPorMatricula(String matricula) {
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        Funcionario funcionario = null;

        try {
            con = ConexaoDB.getConnection();
            
            String SELECT_BY_MATRICULA = SELECT_ALL_FUNCIONARIOS + " WHERE f.matricula = ?";
            ps = con.prepareStatement(SELECT_BY_MATRICULA);
            ps.setString(1, matricula);
            rs = ps.executeQuery();

            if (rs.next()) {
                String tipo = rs.getString("tipo_funcionario");
                String nome = rs.getString("nome");
                String cpf = rs.getString("cpf");
                String dataAdmissao = rs.getString("data_admissao");
                String nivelCargo = rs.getString("nivel_cargo");
                double salarioBase = rs.getDouble("salario_base");
                int idade = rs.getInt("idade");

                if ("Gerente".equals(tipo)) {
                    double bonusAnual = rs.getDouble("bonus_anual");
                    funcionario = new Gerente(nome, cpf, matricula, dataAdmissao, nivelCargo, salarioBase, idade, bonusAnual);
                } else if ("Vendedor".equals(tipo)) {
                    double percentualComissao = rs.getDouble("percentual_comissao");
                    funcionario = new Vendedor(nome, cpf, matricula, dataAdmissao, nivelCargo, salarioBase, idade, percentualComissao);
                } else {
                    funcionario = new Funcionario(nome, cpf, matricula, dataAdmissao, nivelCargo, salarioBase, idade) {
                        @Override
                        public double calcularSalarioTotal() {
                            return getSalarioBase();
                        }
                    };
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar funcionário por matrícula: " + e.getMessage(), e);
        } finally {
            ConexaoDB.closeConnection(con);
            try {
                if (ps != null) ps.close();
                if (rs != null) rs.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return funcionario;
    }

    public void atualizar(Funcionario funcionario) {
        Connection con = null;
        PreparedStatement psFuncionario = null;
        PreparedStatement psEspecial = null;

        try {
            con = ConexaoDB.getConnection();
            con.setAutoCommit(false); 

            psFuncionario = con.prepareStatement(UPDATE_FUNCIONARIO);
            psFuncionario.setString(1, funcionario.getNome());
            psFuncionario.setString(2, funcionario.getCpf());
            psFuncionario.setInt(3, funcionario.getIdade());
            psFuncionario.setString(4, funcionario.getDataAdmissao());
            psFuncionario.setString(5, funcionario.getNivelCargo());
            psFuncionario.setDouble(6, funcionario.getSalarioBase());

            if (funcionario instanceof Gerente) {
                psFuncionario.setString(7, "Gerente");
            } else if (funcionario instanceof Vendedor) {
                psFuncionario.setString(7, "Vendedor");
            } else {
                psFuncionario.setString(7, "Funcionario");
            }
            psFuncionario.setString(8, funcionario.getMatricula());
            
            int rowsAffected = psFuncionario.executeUpdate();
            if (rowsAffected == 0) {
                throw new RuntimeException("Funcionário com matrícula " + funcionario.getMatricula() + " não encontrado para atualização.");
            }

            if (funcionario instanceof Gerente) {
                Gerente g = (Gerente) funcionario;
                psEspecial = con.prepareStatement(UPDATE_GERENTE);
                psEspecial.setDouble(1, g.getBonusAnual());
                psEspecial.setString(2, g.getMatricula());
                psEspecial.executeUpdate();

            } else if (funcionario instanceof Vendedor) {
                Vendedor v = (Vendedor) funcionario;
                psEspecial = con.prepareStatement(UPDATE_VENDEDOR);
                psEspecial.setDouble(1, v.getPercentualComissao());
                psEspecial.setString(2, v.getMatricula());
                psEspecial.executeUpdate();
            }

            con.commit();

        } catch (SQLException e) {
            try {
                if (con != null) con.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            throw new RuntimeException("Erro ao atualizar funcionário: " + e.getMessage(), e);
        } finally {
            ConexaoDB.closeConnection(con);
            try {
                if (psFuncionario != null) psFuncionario.close();
                if (psEspecial != null) psEspecial.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public void excluir(String matricula) {
        Connection con = null;
        PreparedStatement ps = null;

        try {
            con = ConexaoDB.getConnection();
            ps = con.prepareStatement(DELETE_FUNCIONARIO);
            
            ps.setString(1, matricula);
            
            int rowsAffected = ps.executeUpdate();
            if (rowsAffected == 0) {
                throw new RuntimeException("Funcionário com matrícula " + matricula + " não encontrado para exclusão.");
            }
            
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao excluir funcionário: " + e.getMessage(), e);
        } finally {
            ConexaoDB.closeConnection(con);
            try {
                if (ps != null) ps.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}