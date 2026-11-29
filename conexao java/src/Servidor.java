import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.Base64;

public class Servidor {

    public static void main(String[] args) throws IOException {

        HttpServer servidor = HttpServer.create(
            new InetSocketAddress(8080), 0
        );

        servidor.createContext("/cadastrar", Servidor::cadastrar);

        servidor.createContext("/buscar", Servidor::buscar);

        servidor.start();

        System.out.println("Servidor iniciado!");
        System.out.println("Endereço: http://localhost:8080");
    }

    private static void cadastrar(HttpExchange requisicao)
            throws IOException {

        adicionarCabecalhos(requisicao);

        if (requisicao.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
            requisicao.sendResponseHeaders(204, -1);
            return;
        }

        if (!requisicao.getRequestMethod().equalsIgnoreCase("POST")) {
            responder(requisicao, 405, "Método não permitido.");
            return;
        }

        Path caminhoFoto = null;

        try {
            byte[] corpo = requisicao.getRequestBody().readNBytes(8_000_000);

            if (corpo.length == 8_000_000) {
                responder(requisicao, 413, "Arquivo muito grande.");
                return;
            }

            String dados = new String(corpo, StandardCharsets.UTF_8);
            Map<String, String> campos = interpretarDados(dados);

            String nome = campos.getOrDefault("nome", "").trim();
            String numeroTexto = campos.getOrDefault("numero", "").trim();
            String foto = campos.getOrDefault("foto", "");

            if (nome.isEmpty() || numeroTexto.isEmpty() || foto.isEmpty()) {
                responder(requisicao, 400,
                    "Preencha nome, número e foto do candidato.");
                return;
            }

            int numero = Integer.parseInt(numeroTexto);

            if (numero < 1 || numero > 9999) {
                responder(requisicao, 400, "Número de candidato inválido.");
                return;
            }

            if (!foto.startsWith("data:image/")) {
                responder(requisicao, 400, "Formato de imagem inválido.");
                return;
            }

            int separador = foto.indexOf(",");
            if (separador < 0) {
                responder(requisicao, 400, "Imagem inválida.");
                return;
            }

            String cabecalhoFoto = foto.substring(0, separador);
            String extensao;

            if (cabecalhoFoto.startsWith("data:image/jpeg")) {
                extensao = "jpg";
            } else if (cabecalhoFoto.startsWith("data:image/png")) {
                extensao = "png";
            } else if (cabecalhoFoto.startsWith("data:image/webp")) {
                extensao = "webp";
            } else {
                responder(requisicao, 400,
                    "Use uma imagem JPG, PNG ou WEBP.");
                return;
            }

            byte[] imagem = Base64.getDecoder().decode(
                foto.substring(separador + 1)
            );

            if (imagem.length > 5_000_000) {
                responder(requisicao, 413,
                    "A imagem deve ter no máximo 5 MB.");
                return;
            }

            Path pasta = Path.of("uploads");
            Files.createDirectories(pasta);

            caminhoFoto = pasta.resolve("candidato_" + numero + "." + extensao);
            Files.write(caminhoFoto, imagem);

            String sql = """
                INSERT INTO cadastro_candidato
                (Nome, Numero, Foto_identificacao)
                VALUES (?, ?, ?)
                """;

            try (Connection conexao = Conexao.conectar();
                 PreparedStatement comando = conexao.prepareStatement(sql)) {

                comando.setString(1, nome);
                comando.setInt(2, numero);
                comando.setString(3, caminhoFoto.toString().replace("\\", "/"));

                comando.executeUpdate();
            }

            responder(requisicao, 200, "Candidato cadastrado com sucesso!");

        } catch (NumberFormatException e) {
            apagarFoto(caminhoFoto);
            responder(requisicao, 400, "O número deve ser válido.");

        } catch (IllegalArgumentException e) {
            apagarFoto(caminhoFoto);
            responder(requisicao, 400, "Não foi possível ler a imagem.");

        } catch (SQLException e) {
            apagarFoto(caminhoFoto);

            if (e.getErrorCode() == 1062) {
                responder(requisicao, 409,
                    "Já existe um candidato com esse número.");
            } else {
                e.printStackTrace();
                responder(requisicao, 500, "Erro ao salvar no banco de dados.");
            }

        } catch (Exception e) {
            apagarFoto(caminhoFoto);
            e.printStackTrace();
            responder(requisicao, 500, "Ocorreu um erro no servidor.");
        }
    }

    private static Map<String, String> interpretarDados(String dados) {
        Map<String, String> campos = new HashMap<>();

        for (String parte : dados.split("&")) {
            String[] item = parte.split("=", 2);

            if (item.length == 2) {
                String chave = URLDecoder.decode(item[0], StandardCharsets.UTF_8);
                String valor = URLDecoder.decode(item[1], StandardCharsets.UTF_8);
                campos.put(chave, valor);
            }
        }

        return campos;
    }

    private static void adicionarCabecalhos(HttpExchange requisicao) {
    requisicao.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
    requisicao.getResponseHeaders().set(
        "Access-Control-Allow-Methods", "POST, GET, OPTIONS"
    );
    requisicao.getResponseHeaders().set(
        "Access-Control-Allow-Headers", "Content-Type"
    );
    requisicao.getResponseHeaders().set(
        "Content-Type", "text/plain; charset=UTF-8"
    );
}

    private static void responder(
            HttpExchange requisicao, int codigo, String mensagem)
            throws IOException {

        byte[] resposta = mensagem.getBytes(StandardCharsets.UTF_8);
        requisicao.sendResponseHeaders(codigo, resposta.length);

        try (var saida = requisicao.getResponseBody()) {
            saida.write(resposta);
        }
    }

    private static void apagarFoto(Path caminho) {
        if (caminho != null) {
            try {
                Files.deleteIfExists(caminho);
            } catch (IOException e) {
                System.out.println("Não foi possível apagar a foto temporária.");
            }
        }
    }

private static void buscar(HttpExchange requisicao) ///MÉTODO DE BUSCAR OS DADOS
        throws IOException {

    adicionarCabecalhos(requisicao);
    requisicao.getResponseHeaders().set(
        "Content-Type", "application/json; charset=UTF-8"
    );

    if (requisicao.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
        requisicao.sendResponseHeaders(204, -1);
        return;
    }

    if (!requisicao.getRequestMethod().equalsIgnoreCase("GET")) {
        responder(requisicao, 405, "{\"erro\":\"Método não permitido.\"}");
        return;
    }

    try {
        String consulta = requisicao.getRequestURI().getRawQuery();

        if (consulta == null || !consulta.startsWith("numero=")) {
            responder(requisicao, 400, "{\"erro\":\"Informe o número.\"}");
            return;
        }

        String numeroTexto = URLDecoder.decode(
            consulta.substring("numero=".length()),
            StandardCharsets.UTF_8
        );

        int numero = Integer.parseInt(numeroTexto);

        String sql = """
            SELECT Nome, Numero, Foto_identificacao
            FROM cadastro_candidato
            WHERE Numero = ?
            """;

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setInt(1, numero);

            try (var resultado = comando.executeQuery()) {

                if (!resultado.next()) {
                    responder(requisicao, 404,
                        "{\"erro\":\"Candidato não encontrado.\"}");
                    return;
                }

                String nome = resultado.getString("Nome");
                String caminho = resultado.getString("Foto_identificacao");

                byte[] imagem = Files.readAllBytes(Path.of(caminho));

                String extensao = caminho.toLowerCase().endsWith(".png")
                    ? "image/png"
                    : caminho.toLowerCase().endsWith(".webp")
                        ? "image/webp"
                        : "image/jpeg";

                String fotoBase64 = Base64.getEncoder()
                    .encodeToString(imagem);

                String resposta = """
                    {"nome":"%s","numero":%d,"foto":"data:%s;base64,%s"}
                    """.formatted(
                        escaparJson(nome),
                        numero,
                        extensao,
                        fotoBase64
                    ).trim();

                responder(requisicao, 200, resposta);
            }
        }

    } catch (NumberFormatException e) {
        responder(requisicao, 400, "{\"erro\":\"Número inválido.\"}");

    } catch (SQLException e) {
        e.printStackTrace();
        responder(requisicao, 500, "{\"erro\":\"Erro ao consultar o banco.\"}");

    } catch (Exception e) {
        e.printStackTrace();
        responder(requisicao, 500, "{\"erro\":\"Erro ao buscar candidato.\"}");
    }
}

private static String escaparJson(String texto) {
    return texto
        .replace("\\", "\\\\")
        .replace("\"", "\\\"")
        .replace("\n", "\\n")
        .replace("\r", "\\r");
}

    
}