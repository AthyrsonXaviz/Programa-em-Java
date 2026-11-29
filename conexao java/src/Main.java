
import java.sql.Connection; ///TESTE DE CONEXÃO COM O BANCO DE DADOS 
import java.sql.SQLException;

public class Main {

    public static void main(String[] args) {

        try (Connection conexao = Conexao.conectar()) {

            System.out.println("Conexão realizada com sucesso!");

        } catch (SQLException e) {

            System.out.println("Erro ao conectar:");
            e.printStackTrace();
        }
    }
}
