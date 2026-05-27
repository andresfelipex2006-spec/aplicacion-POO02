import java.util.Scanner;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Aplicación de consola Java 8.2 - POO02
 * Shell interactivo con comandos básicos
 */
public class ConsoleShell {
    private Scanner scanner;
    private List<String> commandHistory;
    private boolean running;

    public ConsoleShell() {
        this.scanner = new Scanner(System.in);
        this.commandHistory = new ArrayList<>();
        this.running = true;
    }

    public static void main(String[] args) {
        ConsoleShell shell = new ConsoleShell();
        shell.start();
    }

    public void start() {
        System.out.println("╔════════════════════════════════════════╗");
        System.out.println("║  JAVA 8.2 CONSOLE SHELL - POO02      ║");
        System.out.println("║  Escribe 'ayuda' para ver comandos    ║");
        System.out.println("╚════════════════════════════════════════╝");
        System.out.println();

        while (running) {
            printPrompt();
            String input = scanner.nextLine().trim();

            if (input.isEmpty()) {
                continue;
            }

            commandHistory.add(input);
            processCommand(input);
        }

        scanner.close();
        System.out.println("¡Hasta luego!");
    }

    private void printPrompt() {
        System.out.print(">>> ");
    }

    private void processCommand(String command) {
        String[] parts = command.split(" ", 2);
        String cmd = parts[0].toLowerCase();
        String args = parts.length > 1 ? parts[1] : "";

        switch (cmd) {
            case "ayuda":
                showHelp();
                break;
            case "echo":
                echo(args);
                break;
            case "fecha":
                showDate();
                break;
            case "historial":
                showHistory();
                break;
            case "limpiar":
            case "clear":
                clearScreen();
                break;
            case "version":
                showVersion();
                break;
            case "calcular":
                calculate(args);
                break;
            case "salir":
            case "exit":
                running = false;
                break;
            default:
                System.out.println("Comando no reconocido: " + cmd);
                System.out.println("Escribe 'ayuda' para ver los comandos disponibles.");
        }
        System.out.println();
    }

    private void showHelp() {
        System.out.println("╔══════════════════════════════════════════╗");
        System.out.println("║       COMANDOS DISPONIBLES               ║");
        System.out.println("╠══════════════════════════════════════════╣");
        System.out.println("║ ayuda          - Muestra este menú       ║");
        System.out.println("║ echo <texto>   - Imprime el texto        ║");
        System.out.println("║ fecha          - Muestra fecha y hora    ║");
        System.out.println("║ historial      - Muestra historial       ║");
        System.out.println("║ version        - Versión de Java         ║");
        System.out.println("║ calcular <op>  - Calcula (ej: 5+3)       ║");
        System.out.println("║ clear          - Limpia la consola       ║");
        System.out.println("║ salir/exit     - Cierra la aplicación    ║");
        System.out.println("╚══════════════════════════════════════════╝");
    }

    private void echo(String text) {
        if (text.isEmpty()) {
            System.out.println("Uso: echo <texto>");
        } else {
            System.out.println(text);
        }
    }

    private void showDate() {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        System.out.println("Fecha y Hora: " + now.format(formatter));
    }

    private void showHistory() {
        if (commandHistory.isEmpty()) {
            System.out.println("El historial está vacío.");
        } else {
            System.out.println("═ Historial de Comandos ═");
            for (int i = 0; i < commandHistory.size(); i++) {
                System.out.println((i + 1) + ". " + commandHistory.get(i));
            }
        }
    }

    private void clearScreen() {
        try {
            if (System.getProperty("os.name").contains("Windows")) {
                new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
            } else {
                System.out.print("\033[H\033[2J");
                System.out.flush();
            }
        } catch (Exception e) {
            System.out.println("No se pudo limpiar la pantalla.");
        }
    }

    private void showVersion() {
        System.out.println("Java Version: " + System.getProperty("java.version"));
        System.out.println("Java Runtime: " + System.getProperty("java.runtime.name"));
        System.out.println("OS: " + System.getProperty("os.name"));
    }

    private void calculate(String expression) {
        if (expression.isEmpty()) {
            System.out.println("Uso: calcular <operación> (ej: calcular 10+5)");
            return;
        }

        try {
            // Reemplazar × y ÷ con * y /
            expression = expression.replace("×", "*").replace("÷", "/");
            
            // Evaluar usando ScriptEngine
            double result = eval(expression);
            System.out.println("Resultado: " + result);
        } catch (Exception e) {
            System.out.println("Error en la operación: " + e.getMessage());
        }
    }

    private double eval(String expression) {
        return Double.parseDouble(new Object() {
            int pos = -1, ch;

            void nextChar() {
                ch = (++pos < expression.length()) ? expression.charAt(pos) : -1;
            }

            boolean eat(int charToEat) {
                while (ch == ' ') nextChar();
                if (ch == charToEat) {
                    nextChar();
                    return true;
                }
                return false;
            }

            double parse() {
                nextChar();
                double x = parseExpression();
                if (pos < expression.length()) throw new RuntimeException("Carácter inesperado: " + (char)ch);
                return x;
            }

            double parseExpression() {
                double x = parseTerm();
                while (true) {
                    if (eat('+')) x += parseTerm();
                    else if (eat('-')) x -= parseTerm();
                    else return x;
                }
            }

            double parseTerm() {
                double x = parseFactor();
                while (true) {
                    if (eat('*')) x *= parseFactor();
                    else if (eat('/')) x /= parseFactor();
                    else return x;
                }
            }

            double parseFactor() {
                if (eat('+')) return parseFactor();
                if (eat('-')) return -parseFactor();

                double x;
                int startPos = this.pos;
                if (eat('(')) {
                    x = parseExpression();
                    eat(')');
                } else if ((ch >= '0' && ch <= '9') || ch == '.') {
                    while ((ch >= '0' && ch <= '9') || ch == '.') nextChar();
                    x = Double.parseDouble(expression.substring(startPos, this.pos));
                } else {
                    throw new RuntimeException("Token inesperado");
                }

                return x;
            }
        }.parse() + "");
    }
}
