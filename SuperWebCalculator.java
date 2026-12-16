import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

public class SuperWebCalculator {

    private String calculatorName;

    // 1. CONSTRUCTOR: Object create aagum podhu calculator-ku peru vaikkum
    public SuperWebCalculator(String name) {
        this.calculatorName = name;
        System.out.println("=== " + this.calculatorName + " Initialized ===");
    }

    // 2. METHOD OVERLOADING (Instance Methods):
    // 2 numbers add panna idhu run aagum
    public double add(double a, double b) {
        return a + b;
    }

    // 3 numbers add panna adhe 'add' method-la idhu run aagum
    public double add(double a, double b, double c) {
        return a + b + c;
    }

    // 3. VARARGS METHOD (Instance Method):
    // Ethana numbers kuduthaalum ellathayum add pannum
    public double addMultiple(double... numbers) {
        double total = 0;
        for (double n : numbers) {
            total += n;
        }
        return total;
    }

    // 4. STATIC METHODS: Direct-aa call panra basic operations
    public static double subtract(double a, double b) {
        return a - b;
    }

    public static double multiply(double a, double b) {
        return a * b;
    }

    public static double divide(double a, double b) {
        if (b == 0) {
            throw new ArithmeticException("Zero-vaala divide panna mudiyadhu!");
        }
        return a / b;
    }

    // 5. BUILT-IN METHOD: Math.sqrt() use panni square root kandupudikkirom
    public static double findSquareRoot(double a) {
        if (a < 0) {
            throw new IllegalArgumentException("Negative number-ku square root edukka mudiyadhu!");
        }
        return Math.sqrt(a);
    }

    public static void main(String[] args) throws IOException {
        // Constructor call panni object create panrom
        SuperWebCalculator myCalc = new SuperWebCalculator("Java Super Web Calculator");

        int port = 8080;
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        // Route 1: Frontend Web Page
        server.createContext("/", new PageHandler(myCalc.calculatorName));

        // Route 2: Backend Java Methods execution
        server.createContext("/calculate", new CalculateHandler(myCalc));

        server.setExecutor(null);
        server.start();
        System.out.println("Server started! Browser-la indha link-ah open pannunga: http://localhost:" + port);
    }

    // Frontend UI anuppura Handler
    static class PageHandler implements HttpHandler {
        private final String title;

        public PageHandler(String title) {
            this.title = title;
        }

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String html = """
                <!DOCTYPE html>
                <html>
                <head>
                    <title>Super Java Calculator</title>
                    <style>
                        body { font-family: 'Segoe UI', Arial, sans-serif; display: flex; justify-content: center; margin-top: 60px; background-color: #eef2f5; }
                        .card { background: white; padding: 30px; border-radius: 12px; box-shadow: 0 6px 15px rgba(0,0,0,0.1); width: 350px; text-align: center; }
                        h2 { color: #2c3e50; margin-bottom: 5px; }
                        p.sub { color: #7f8c8d; font-size: 13px; margin-bottom: 20px; }
                        select, input, button { width: 100%; padding: 10px; margin: 8px 0; font-size: 15px; border-radius: 6px; border: 1px solid #ccc; box-sizing: border-box; }
                        button { background-color: #007bff; color: white; border: none; cursor: pointer; font-weight: bold; margin-top: 12px; }
                        button:hover { background-color: #0056b3; }
                        #result { margin-top: 18px; padding: 12px; background: #f8f9fa; border-radius: 6px; font-size: 18px; font-weight: bold; color: #28a745; }
                    </style>
                </head>
                <body>
                    <div class="card">
                        <h2>""" + title + """
                        </h2>
                        <p class="sub">Constructor, Overloading, Varargs & Static Methods</p>

                        <select id="op" onchange="updateInputs()">
                            <option value="add2">Add 2 Numbers (Overloading)</option>
                            <option value="add3">Add 3 Numbers (Overloading)</option>
                            <option value="varargs">Add Multiple Numbers (Varargs)</option>
                            <option value="sub">Subtract (Static Method)</option>
                            <option value="mul">Multiply (Static Method)</option>
                            <option value="div">Divide (Static Method)</option>
                            <option value="sqrt">Square Root (Math.sqrt)</option>
                        </select>

                        <div id="standardInputs">
                            <input type="number" id="num1" placeholder="First Number" step="any">
                            <input type="number" id="num2" placeholder="Second Number" step="any">
                            <input type="number" id="num3" placeholder="Third Number" step="any" style="display:none;">
                        </div>

                        <div id="varargsInput" style="display:none;">
                            <input type="text" id="multiNums" placeholder="Numbers comma pottu podunga (e.g. 10, 20, 30, 40)">
                        </div>

                        <button onclick="calculate()">Calculate</button>
                        <div id="result">Result: -</div>
                    </div>

                    <script>
                        function updateInputs() {
                            const op = document.getElementById('op').value;
                            const stdDiv = document.getElementById('standardInputs');
                            const varDiv = document.getElementById('varargsInput');
                            const n2 = document.getElementById('num2');
                            const n3 = document.getElementById('num3');

                            stdDiv.style.display = 'block';
                            varDiv.style.display = 'none';
                            n2.style.display = 'block';
                            n3.style.display = 'none';

                            if (op === 'add3') {
                                n3.style.display = 'block';
                            } else if (op === 'sqrt') {
                                n2.style.display = 'none';
                            } else if (op === 'varargs') {
                                stdDiv.style.display = 'none';
                                varDiv.style.display = 'block';
                            }
                        }

                        async function calculate() {
                            const op = document.getElementById('op').value;
                            let url = `/calculate?op=${op}`;

                            if (op === 'varargs') {
                                const list = encodeURIComponent(document.getElementById('multiNums').value);
                                url += `&list=${list}`;
                            } else {
                                const n1 = document.getElementById('num1').value || 0;
                                const n2 = document.getElementById('num2').value || 0;
                                const n3 = document.getElementById('num3').value || 0;
                                url += `&n1=${n1}&n2=${n2}&n3=${n3}`;
                            }

                            const response = await fetch(url);
                            const text = await response.text();
                            const resDiv = document.getElementById('result');
                            resDiv.style.color = text.startsWith('Error') ? '#dc3545' : '#28a745';
                            resDiv.innerText = text;
                        }
                    </script>
                </body>
                </html>
                """;

            byte[] bytes = html.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        }
    }

    // Backend Java Methods-ah call panra Handler
    static class CalculateHandler implements HttpHandler {
        private final SuperWebCalculator calcInstance;

        public CalculateHandler(SuperWebCalculator calcInstance) {
            this.calcInstance = calcInstance;
        }

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String query = exchange.getRequestURI().getQuery();
            String op = "", list = "";
            double n1 = 0, n2 = 0, n3 = 0;

            if (query != null) {
                for (String param : query.split("&")) {
                    String[] pair = param.split("=", 2);
                    if (pair.length == 2) {
                        String key = pair[0];
                        String val = java.net.URLDecoder.decode(pair[1], StandardCharsets.UTF_8);
                        switch (key) {
                            case "op" -> op = val;
                            case "n1" -> n1 = Double.parseDouble(val);
                            case "n2" -> n2 = Double.parseDouble(val);
                            case "n3" -> n3 = Double.parseDouble(val);
                            case "list" -> list = val;
                        }
                    }
                }
            }

            String responseText;
            try {
                double res = switch (op) {
                    // Instance Method Overloading calls
                    case "add2" -> calcInstance.add(n1, n2);
                    case "add3" -> calcInstance.add(n1, n2, n3);

                    // Instance Varargs Method call
                    case "varargs" -> {
                        String[] parts = list.split(",");
                        double[] nums = new double[parts.length];
                        for (int i = 0; i < parts.length; i++) {
                            nums[i] = Double.parseDouble(parts[i].trim());
                        }
                        yield calcInstance.addMultiple(nums);
                    }

                    // Static Method calls
                    case "sub" -> SuperWebCalculator.subtract(n1, n2);
                    case "mul" -> SuperWebCalculator.multiply(n1, n2);
                    case "div" -> SuperWebCalculator.divide(n1, n2);
                    case "sqrt" -> SuperWebCalculator.findSquareRoot(n1);

                    default -> throw new IllegalArgumentException("Invalid operation");
                };
                responseText = "Result: " + res;
            } catch (NumberFormatException e) {
                responseText = "Error: Correct-aa numbers mattum enter pannunga!";
            } catch (Exception e) {
                responseText = "Error: " + e.getMessage();
            }

            byte[] bytes = responseText.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=UTF-8");
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        }
    }
}