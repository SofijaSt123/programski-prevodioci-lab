import java.io.FileReader;

public class Main {
	public static void main(String[] args) {
		try {
			FileReader f = new FileReader("src/testinput.txt");
			MPLexer lexer = new MPLexer(f);
			SyntaxAnalyzer sa = new SyntaxAnalyzer(lexer);

			boolean ispravan = sa.analiza();
			if (ispravan) {
				System.out.println("Tekst je ispravan");
			} else {
				System.out.println("Tekst neispravan");
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}