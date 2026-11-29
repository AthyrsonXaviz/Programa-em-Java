import java.sql.Connection; // ARQUIVO DE CONEXÃO COM O BANCO DE DADOS
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexao {

    public static Connection conectar() throws SQLException {

        String url = "jdbc:mysql://localhost:3306/projeto%20a3";
        String usuario = "root";
        String senha = "";

        return DriverManager.getConnection(
            url,
            usuario,
            senha
        );
    }
}