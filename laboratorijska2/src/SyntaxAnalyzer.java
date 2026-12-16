import java.io.IOException;
import java.util.Stack;

public class SyntaxAnalyzer {
	private MPLexer lexer;
	private Yytoken currentToken;

	private static final int CS = 19;   // CaseStatement
	private static final int WSL = 20;  // WhenStatementList
	private static final int WSL1 = 21; // WhenStatementList'
	private static final int WS = 22;   // WhenStatement
	private static final int S = 23;    // Statement
	private static final int S1 = 24;   // Statement'

	private static final int ERR = 0;
	private static final int POP = -1;
	private static final int ACC = -2;

	private int[][] M = new int[25][19];
	private int[][] pravila = new int[10][];

	public SyntaxAnalyzer(MPLexer lexer) {
		this.lexer = lexer;
		initPravila();
		initTable();
	}

	private void initPravila() {
		
		// (1) CS -> case ( ID ) { WSL }
		pravila[1] = new int[] { sym.RIGHTBRACE, WSL, sym.LEFTBRACE, sym.RIGHTPAR, sym.ID, sym.LEFTPAR, sym.CASE };
		// (2) WSL -> WS WSL'
		pravila[2] = new int[] { WSL1, WS };
		// (3) WSL' -> WS WSL'
		pravila[3] = new int[] { WSL1, WS };
		// (4) WSL' -> ε
		pravila[4] = new int[] {};
		// (5) WS -> when CONST : S
		pravila[5] = new int[] { S, sym.COLON, sym.CONST, sym.WHEN };
		// (6) S -> CS
		pravila[6] = new int[] { CS };
		// (7) S -> ID = S'
		pravila[7] = new int[] { S1, sym.ASSIGN, sym.ID };
		// (8) S' -> ID ;
		pravila[8] = new int[] { sym.SEMICOLON, sym.ID };
		// (9) S' -> CONST ;
		pravila[9] = new int[] { sym.SEMICOLON, sym.CONST };
	}

	private void initTable() {
		for (int i = 0; i < M.length; i++) {
			for (int j = 0; j < M[i].length; j++) {
				M[i][j] = ERR;
			}
		}

		M[sym.EOF][sym.EOF] = ACC;
		M[sym.MAIN][sym.MAIN] = POP;
		M[sym.INT][sym.INT] = POP;
		M[sym.CHAR][sym.CHAR] = POP;
		M[sym.FLOAT][sym.FLOAT] = POP;
		M[sym.CASE][sym.CASE] = POP;
		M[sym.WHEN][sym.WHEN] = POP;
		M[sym.ID][sym.ID] = POP;
		M[sym.CONST][sym.CONST] = POP;
		M[sym.PLUS][sym.PLUS] = POP;
		M[sym.MINUS][sym.MINUS] = POP;
		M[sym.ASSIGN][sym.ASSIGN] = POP;
		M[sym.LEFTPAR][sym.LEFTPAR] = POP;
		M[sym.RIGHTPAR][sym.RIGHTPAR] = POP;
		M[sym.LEFTBRACE][sym.LEFTBRACE] = POP;
		M[sym.RIGHTBRACE][sym.RIGHTBRACE] = POP;
		M[sym.SEMICOLON][sym.SEMICOLON] = POP;
		M[sym.COMMA][sym.COMMA] = POP;
		M[sym.COLON][sym.COLON] = POP;

		M[CS][sym.CASE] = 1;

		M[WSL][sym.WHEN] = 2;

		M[WSL1][sym.WHEN] = 3;
		M[WSL1][sym.RIGHTBRACE] = 4;

		M[WS][sym.WHEN] = 5;

		M[S][sym.CASE] = 6;
		M[S][sym.ID] = 7;

		M[S1][sym.ID] = 8;
		M[S1][sym.CONST] = 9;
	}

	private void nextToken() throws IOException {
		currentToken = lexer.next_token();
	}

	public boolean analiza() {
		Stack<Integer> stack = new Stack<Integer>();
		stack.push(sym.EOF);
		stack.push(CS);
		
		boolean prepoznat = false;
		boolean greska = false;

		try {
			Yytoken currentToken = lexer.next_token();
			do {
				int top = stack.peek();
				int next = (currentToken == null) ? sym.EOF : currentToken.m_index;

				if (next < 0 || next >= M[0].length) {
					greska = true;
					System.err.println("Sintaksna greska linija: " + ((currentToken != null ? currentToken.m_line : 0) + 1));
					break;
				}

				int action = M[top][next];

				if (action == POP) {
					stack.pop();
					currentToken = lexer.next_token();
				} else if (action > 0) {
					int k = action;
					stack.pop();
					for (int i = 0; i < pravila[k].length; i++) {
						stack.push(pravila[k][i]);
					}
					System.out.println("Primenjeno pravilo " + k);
				} else if (action == ACC) {
					prepoznat = true;
					break;
				} else if (action == ERR) {
					greska = true;
					int linija = (currentToken != null) ? (currentToken.m_line + 1) : 1;
					int kolona = (currentToken != null) ? (currentToken.m_charBegin + 1) : 1;
					System.err.println("Sintaksna greska linija: " + linija + ", pozicija: " + kolona);
					break;
				}
			} while (!(prepoznat || greska));
		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}

		return prepoznat;
	}
}