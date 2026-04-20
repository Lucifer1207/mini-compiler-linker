package compiler;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class WebServer {

    public static void start() throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(8000), 0);

        // Home page
        server.createContext("/", exchange -> {
            String html = getHTML("");
            sendResponse(exchange, html);
        });

        // Compile endpoint
        server.createContext("/compile", exchange -> {
            if ("POST".equals(exchange.getRequestMethod())) {

                InputStream is = exchange.getRequestBody();
                String body = new String(is.readAllBytes(), StandardCharsets.UTF_8);

                // Extract and decode input
                String input = "";
                if (body.contains("=")) {
                    input = body.split("=", 2)[1];
                    input = URLDecoder.decode(input, StandardCharsets.UTF_8);
                }

                String result;
                try {
                    result = processInput(input);
                } catch (Exception e) {
                    result = "Error: " + e.getMessage();
                }

                String html = getHTML(result);
                sendResponse(exchange, html);
            }
        });

        server.start();
        System.out.println("Server started at http://localhost:8000");
    }

    private static String processInput(String input) {

        Lexer lexer = new Lexer(input);
        List<Token> tokens = lexer.tokenize();

        Parser parser = new Parser(tokens);
        ASTNode root = parser.parse();

        CodeGenerator generator = new CodeGenerator();
        List<String> instructions = generator.generate(root);

        SymbolTable symbolTable = new SymbolTable();

        // Extract variable from assignment (left side)
        String variable = input.split("=")[0].trim();
        symbolTable.add(variable);

        Linker linker = new Linker(symbolTable);
        List<String> finalCode = linker.link(instructions);

        StringBuilder sb = new StringBuilder();

        sb.append("Input: ").append(input).append("\n\n");

        sb.append("Symbolic Code:\n");
        for (String s : instructions) {
            sb.append(s).append("\n");
        }

        sb.append("\nLinked Code:\n");
        for (String s : finalCode) {
            sb.append(s).append("\n");
        }

        sb.append("\nSymbol Table:\n");
        sb.append(variable).append(" -> ").append(symbolTable.get(variable));

        return sb.toString();
    }

    private static String getHTML(String output) {

        return "<html>" +
                "<head>" +
                "<title>Mini Compiler</title>" +
                "<style>" +
                "body { font-family: Arial; background:#0f172a; color:#e2e8f0; display:flex; justify-content:center; align-items:center; height:100vh; margin:0; }" +
                ".container { background:#1e293b; padding:30px; border-radius:12px; width:600px; box-shadow:0 10px 25px rgba(0,0,0,0.5); }" +
                "h2 { text-align:center; color:#38bdf8; }" +
                "input { width:75%; padding:10px; border-radius:6px; border:none; font-size:16px; }" +
                "button { padding:10px 15px; margin-left:10px; border:none; border-radius:6px; background:#38bdf8; cursor:pointer; }" +
                ".output { margin-top:20px; background:#020617; padding:15px; border-radius:8px; font-family:monospace; white-space:pre-wrap; max-height:300px; overflow-y:auto; }" +
                "</style>" +
                "</head>" +

                "<body>" +
                "<div class='container'>" +
                "<h2>Mini Compiler + Linker</h2>" +

                "<form method='POST' action='/compile'>" +
                "<input type='text' name='code' placeholder='Enter expression (e.g. a = 5 + 3 * 2)' required/>" +
                "<button type='submit'>Compile</button>" +
                "</form>" +

                "<div class='output'>" + output + "</div>" +

                "</div>" +
                "</body>" +
                "</html>";
    }

    private static void sendResponse(HttpExchange exchange, String response) throws IOException {
        exchange.sendResponseHeaders(200, response.getBytes().length);
        OutputStream os = exchange.getResponseBody();
        os.write(response.getBytes());
        os.close();
    }
}