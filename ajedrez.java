//este codigo solo es valido en linux/mac; en windows no funciona. No funciona porque se depende de una funcion con codigos ansi los cuales el cmd de windows no soporta
//ademas, la paleta de colores de windows es muy limitada y no permite colores RGB, solo 16 colores, así que tampoco se imprimiría bien en pantalla

//la logica está escrita todo lo larga que pueda ser, porque me he querido limitar a la sintaxis que dio el profesor hasta la fecha
//podria ser mucho mas corta, pero prefiero dejarlo así y actualizarlo una vez demos la sintaxis nueva

import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ajedrez {

	static int turno = 0; // 0 == blancas, 1 == negras

	public static void main(String args[]) {
		char[][] tablero = new char[8][8];
		tablero = resetearTablero(tablero);
		Scanner sc = new Scanner(System.in);

		turno = 0;
		String movimiento = "";
		boolean terminado = false;

		limpiarPantalla();
		imprimirTablero(tablero, turno);

		while (!terminado) {
			movimiento = sc.nextLine();
			if (esMovValido(tablero, movimiento)) {
				if (turno == 0) {
					turno = 1;
				} else {
					turno = 0;
				}
				tablero = invertirTablero(tablero);
				limpiarPantalla();
				imprimirTablero(tablero, turno);

				boolean turnoBlancas = (turno == 0);
				if (!tieneMovimientosLegales(tablero, turnoBlancas)) {
					if (reyAtacado(tablero, turnoBlancas)) {
						if (turnoBlancas) {
							System.out.println("Jaque mate. Ganan las negras.");
						} else {
							System.out.println("Jaque mate. Ganan las blancas.");
						}
					} else {
						System.out.println("Rey ahogado. Tablas.");
					}
					terminado = true;
				}
			} else {
				System.out.println("Movimiento no valido, prueba otra vez:");
			}
		}
		sc.close();
	}

	public static boolean tieneMovimientosLegales(char[][] tablero, boolean esBlancas) {
		for (int r = 0; r < 8; r++) {
			for (int c = 0; c < 8; c++) {
				char p = tablero[r][c];
				if (p == ' ') {
					continue;
				}
				if (esPiezaBlanca(p) != esBlancas) {
					continue;
				}

				char tipo = tipoPieza(p);

				for (int toR = 0; toR < 8; toR++) {
					for (int toC = 0; toC < 8; toC++) {
						if (r == toR && c == toC) {
							continue;
						}

						char dest = tablero[toR][toC];
						if (dest != ' ' && esPiezaBlanca(dest) == esBlancas) {
							continue;
						}

						int dr = toR - r;
						int dc = toC - c;
						boolean puedeMover = false;

						if (tipo == 'N') {
							if (Math.abs(dr) * Math.abs(dc) == 2) {
								puedeMover = true;
							}
						} else if (tipo == 'K') {
							if (Math.abs(dr) <= 1 && Math.abs(dc) <= 1) {
								puedeMover = true;
							}
						} else if (tipo == 'R' || tipo == 'B' || tipo == 'Q') {
							boolean recta = (dr == 0 || dc == 0);
							boolean diagonal = (Math.abs(dr) == Math.abs(dc));
							boolean dirOk = false;

							if (tipo == 'R' && recta) {
								dirOk = true;
							}
							if (tipo == 'B' && diagonal) {
								dirOk = true;
							}
							if (tipo == 'Q' && (recta || diagonal)) {
								dirOk = true;
							}

							if (dirOk) {
								int pasoR = 0;
								if (dr > 0) {
									pasoR = 1;
								} else if (dr < 0) {
									pasoR = -1;
								}

								int pasoC = 0;
								if (dc > 0) {
									pasoC = 1;
								} else if (dc < 0) {
									pasoC = -1;
								}

								int cr = r + pasoR;
								int cc = c + pasoC;
								boolean libre = true;
								while (cr != toR || cc != toC) {
									if (tablero[cr][cc] != ' ') {
										libre = false;
										break;
									}
									cr += pasoR;
									cc += pasoC;
								}
								if (libre) {
									puedeMover = true;
								}
							}
						} else if (tipo == 'P') {
							int dir = -1;
							int filaInicial = 6;

							if (dest == ' ') {
								if (dc == 0 && dr == dir) {
									puedeMover = true;
								}
								if (dc == 0 && r == filaInicial && dr == 2 * dir && tablero[r + dir][c] == ' ') {
									puedeMover = true;
								}
							} else {
								if (Math.abs(dc) == 1 && dr == dir) {
									puedeMover = true;
								}
							}
						}

						if (puedeMover) {
							char respaldoOrigen = tablero[r][c];
							char respaldoDestino = tablero[toR][toC];
							tablero[toR][toC] = respaldoOrigen;
							tablero[r][c] = ' ';

							boolean dejaEnJaque = reyAtacado(tablero, esBlancas);

							tablero[r][c] = respaldoOrigen;
							tablero[toR][toC] = respaldoDestino;

							if (!dejaEnJaque) {
								return true;
							}
						}
					}
				}
			}
		}
		return false;
	}

	public static boolean esMovValido(char[][] tablero, String movimiento) {
		if (tablero == null) {
			System.out.println("El tablero no esta inicializado");
			return false;
		}
		if (movimiento == null) {
			System.out.println("No se ha introducido ningun movimiento");
			return false;
		}

		Pattern pattern = Pattern.compile(
			"^([KQRBNkqrbn])?([a-h])?([1-8])?(x)?([a-h])([1-8])(?:=([QRBNqrnb]))?([+#])?$"
		);

		String san = movimiento.trim().replaceAll("[!?]+$", "");
		if (san.isEmpty()) {
			System.out.println("El movimiento esta vacio");
			return false;
		}

		boolean esBlancas = (turno == 0);
		boolean kingside = san.equals("O-O") || san.equals("0-0") || san.equals("O-O+") || san.equals("O-O#");
		boolean queenside = san.equals("O-O-O") || san.equals("0-0-0") || san.equals("O-O-O+") || san.equals("O-O-O#");

		if (kingside || queenside) {
			int fila;
			if (esBlancas) {
				fila = 7;
			} else {
				fila = 0;
			}

			char rey;
			char torre;
			if (esBlancas) {
				rey = '\u2654';
				torre = '\u2656';
			} else {
				rey = '\u265A';
				torre = '\u265C';
			}

			if (tablero[fila][4] != rey) {
				System.out.println("No se puede enrocar porque el rey no esta en su casilla inicial");
				return false;
			}

			if (kingside) {
				if (tablero[fila][7] != torre) {
					System.out.println("No se puede hacer el enroque corto porque la torre no esta en su esquina");
					return false;
				}
				if (tablero[fila][5] != ' ' || tablero[fila][6] != ' ') {
					System.out.println("No se puede hacer el enroque corto porque hay piezas bloqueando el paso");
					return false;
				}
				tablero[fila][4] = ' ';
				tablero[fila][7] = ' ';
				tablero[fila][6] = rey;
				tablero[fila][5] = torre;
				return true;
			} else {
				if (tablero[fila][0] != torre) {
					System.out.println("No se puede hacer el enroque largo porque la torre no esta en su esquina");
					return false;
				}
				if (tablero[fila][1] != ' ' || tablero[fila][2] != ' ' || tablero[fila][3] != ' ') {
					System.out.println("No se puede hacer el enroque largo porque hay piezas bloqueando el paso");
					return false;
				}
				tablero[fila][4] = ' ';
				tablero[fila][0] = ' ';
				tablero[fila][2] = rey;
				tablero[fila][3] = torre;
				return true;
			}
		}

		Matcher m = pattern.matcher(san);
		if (!m.matches()) {
			System.out.println("La notacion \"" + san + "\" no tiene un formato valido de ajedrez");
			return false;
		}

		Character piezaSan = null;
		if (m.group(1) != null) {
			piezaSan = Character.toUpperCase(m.group(1).charAt(0));
		}

		Character colOrigenSan = null;
		if (m.group(2) != null) {
			colOrigenSan = m.group(2).charAt(0);
		}

		Integer filaOrigenSan = null;
		if (m.group(3) != null) {
			filaOrigenSan = Integer.parseInt(m.group(3));
		}

		boolean captura = false;
		if (m.group(4) != null) {
			captura = true;
		}

		char colDestChar = m.group(5).charAt(0);
		char filaDestChar = m.group(6).charAt(0);
		int destRank = filaDestChar - '0';
		String casillaDest = "" + colDestChar + filaDestChar;

		Character coronacion = null;
		if (m.group(7) != null) {
			coronacion = Character.toUpperCase(m.group(7).charAt(0));
		}

		char tipoBuscado = 'P';
		if (piezaSan != null) {
			tipoBuscado = piezaSan;
		}

		boolean ultimaFila = (destRank == 8 || destRank == 1);
		if (piezaSan != null && coronacion != null) {
			System.out.println("La pieza " + tipoBuscado + " no puede coronar, solo los peones pueden hacerlo");
			return false;
		}
		if (piezaSan == null && captura && colOrigenSan == null) {
			System.out.println("La captura de peon hacia " + casillaDest + " debe indicar la columna de origen");
			return false;
		}
		if (piezaSan == null && ultimaFila && coronacion == null) {
			System.out.println("El peon se mueve a " + casillaDest + " pero falta indicar a que pieza corona");
			return false;
		}
		if (coronacion != null && !ultimaFila) {
			System.out.println("El peon se quiere mover a " + casillaDest + " pero no puede coronar fuera de la ultima fila");
			return false;
		}

		int toRow;
		int toCol;
		if (esBlancas) {
			toRow = '8' - filaDestChar;
			toCol = colDestChar - 'a';
		} else {
			toRow = filaDestChar - '1';
			toCol = 'h' - colDestChar;
		}

		char destinoActual = tablero[toRow][toCol];
		if (captura) {
			if (destinoActual == ' ') {
				System.out.println("La pieza " + tipoBuscado + " intenta capturar en " + casillaDest + " pero la casilla esta vacia");
				return false;
			}
			if (esPiezaBlanca(destinoActual) == esBlancas) {
				System.out.println("La pieza " + tipoBuscado + " intenta capturar en " + casillaDest + " pero ahi hay una pieza propia");
				return false;
			}
		} else {
			if (destinoActual != ' ') {
				System.out.println("La pieza " + tipoBuscado + " se quiere mover a " + casillaDest + " pero la casilla esta ocupada");
				return false;
			}
		}

		int piezasDelTipo = 0;
		int filtradasPorCol = 0;
		int filtradasPorFila = 0;
		int conCaminoValido = 0;
		int dejaReyEnJaqueCount = 0;

		int origenRow = -1;
		int origenCol = -1;
		int candidatos = 0;

		for (int r = 0; r < 8; r++) {
			for (int c = 0; c < 8; c++) {
				char p = tablero[r][c];
				if (p == ' ') {
					continue;
				}
				if (esPiezaBlanca(p) != esBlancas) {
					continue;
				}
				if (tipoPieza(p) != tipoBuscado) {
					continue;
				}

				piezasDelTipo++;

				if (colOrigenSan != null) {
					int colEsperada;
					if (esBlancas) {
						colEsperada = colOrigenSan - 'a';
					} else {
						colEsperada = 'h' - colOrigenSan;
					}
					if (c != colEsperada) {
						continue;
					}
				}

				filtradasPorCol++;

				if (filaOrigenSan != null) {
					int filaEsperada;
					if (esBlancas) {
						filaEsperada = '8' - (char) (filaOrigenSan + '0');
					} else {
						filaEsperada = (char) (filaOrigenSan + '0') - '1';
					}
					if (r != filaEsperada) {
						continue;
					}
				}

				filtradasPorFila++;

				boolean puedeMover = false;
				int dr = toRow - r;
				int dc = toCol - c;

				if (tipoBuscado == 'N') {
					if (Math.abs(dr) * Math.abs(dc) == 2) {
						puedeMover = true;
					}
				} else if (tipoBuscado == 'K') {
					if (Math.abs(dr) <= 1 && Math.abs(dc) <= 1 && (dr != 0 || dc != 0)) {
						puedeMover = true;
					}
				} else if (tipoBuscado == 'R' || tipoBuscado == 'B' || tipoBuscado == 'Q') {
					boolean recta = (dr == 0 || dc == 0);
					boolean diagonal = (Math.abs(dr) == Math.abs(dc));
					boolean direccionOk = false;

					if (tipoBuscado == 'R' && recta) {
						direccionOk = true;
					}
					if (tipoBuscado == 'B' && diagonal) {
						direccionOk = true;
					}
					if (tipoBuscado == 'Q' && (recta || diagonal)) {
						direccionOk = true;
					}

					if (direccionOk && (dr != 0 || dc != 0)) {
						int pasoR = 0;
						if (dr > 0) {
							pasoR = 1;
						} else if (dr < 0) {
							pasoR = -1;
						}

						int pasoC = 0;
						if (dc > 0) {
							pasoC = 1;
						} else if (dc < 0) {
							pasoC = -1;
						}

						int cr = r + pasoR;
						int cc = c + pasoC;
						boolean libre = true;
						while (cr != toRow || cc != toCol) {
							if (tablero[cr][cc] != ' ') {
								libre = false;
								break;
							}
							cr += pasoR;
							cc += pasoC;
						}
						if (libre) {
							puedeMover = true;
						}
					}
				} else if (tipoBuscado == 'P') {
					int dir = -1;
					int filaInicial = 6;

					if (!captura) {
						if (dc == 0 && dr == dir) {
							puedeMover = true;
						}
						if (dc == 0 && r == filaInicial && dr == 2 * dir && tablero[r + dir][c] == ' ') {
							puedeMover = true;
						}
					} else {
						if (Math.abs(dc) == 1 && dr == dir) {
							puedeMover = true;
						}
					}
				}

				if (!puedeMover) {
					continue;
				}

				conCaminoValido++;

				char respaldoOrigen = tablero[r][c];
				char respaldoDestino = tablero[toRow][toCol];
				tablero[toRow][toCol] = respaldoOrigen;
				tablero[r][c] = ' ';

				boolean dejaEnJaque = reyAtacado(tablero, esBlancas);

				tablero[r][c] = respaldoOrigen;
				tablero[toRow][toCol] = respaldoDestino;

				if (dejaEnJaque) {
					dejaReyEnJaqueCount++;
				} else {
					origenRow = r;
					origenCol = c;
					candidatos++;
				}
			}
		}

		if (candidatos == 1) {
			char piezaMovida = tablero[origenRow][origenCol];
			if (coronacion != null) {
				piezaMovida = simboloUnicode(coronacion, esBlancas);
			}

			tablero[toRow][toCol] = piezaMovida;
			tablero[origenRow][origenCol] = ' ';
			return true;
		}

		if (piezasDelTipo == 0) {
			System.out.println("La pieza " + tipoBuscado + " no existe en tu bando en el tablero");
			return false;
		}
		if (filtradasPorCol == 0) {
			System.out.println("No hay ninguna pieza " + tipoBuscado + " en la columna " + colOrigenSan + " que pueda moverse a " + casillaDest);
			return false;
		}
		if (filtradasPorFila == 0) {
			System.out.println("No hay ninguna pieza " + tipoBuscado + " en la fila " + filaOrigenSan + " que pueda moverse a " + casillaDest);
			return false;
		}
		if (conCaminoValido == 0) {
			System.out.println("La pieza " + tipoBuscado + " se quiere mover a " + casillaDest + " pero no tiene un movimiento valido o el camino esta bloqueado");
			return false;
		}
		if (candidatos == 0 && dejaReyEnJaqueCount > 0) {
			System.out.println("La pieza " + tipoBuscado + " no puede moverse a " + casillaDest + " porque deja a tu rey en jaque");
			return false;
		}
		if (candidatos > 1) {
			System.out.println("El movimiento de la pieza " + tipoBuscado + " a " + casillaDest + " es ambiguo, especifica fila o columna de origen");
			return false;
		}

		System.out.println("El movimiento " + san + " no es valido");
		return false;
	}

	private static boolean esPiezaBlanca(char p) {
		return p >= '\u2654' && p <= '\u2659';
	}

	private static char tipoPieza(char p) {
		if (p == '\u2654' || p == '\u265A') return 'K';
		if (p == '\u2655' || p == '\u265B') return 'Q';
		if (p == '\u2656' || p == '\u265C') return 'R';
		if (p == '\u2657' || p == '\u265D') return 'B';
		if (p == '\u2658' || p == '\u265E') return 'N';
		return 'P';
	}

	private static char simboloUnicode(char tipo, boolean blanca) {
		if (blanca) {
			if (tipo == 'K') return '\u2654';
			if (tipo == 'Q') return '\u2655';
			if (tipo == 'R') return '\u2656';
			if (tipo == 'B') return '\u2657';
			if (tipo == 'N') return '\u2658';
			return '\u2659';
		} else {
			if (tipo == 'K') return '\u265A';
			if (tipo == 'Q') return '\u265B';
			if (tipo == 'R') return '\u265C';
			if (tipo == 'B') return '\u265D';
			if (tipo == 'N') return '\u265E';
			return '\u265F';
		}
	}

	private static boolean reyAtacado(char[][] tablero, boolean reyBlanco) {
		char reyBuscado;
		if (reyBlanco) {
			reyBuscado = '\u2654';
		} else {
			reyBuscado = '\u265A';
		}

		int reyR = -1;
		int reyC = -1;
		for (int r = 0; r < 8; r++) {
			for (int c = 0; c < 8; c++) {
				if (tablero[r][c] == reyBuscado) {
					reyR = r;
					reyC = c;
					break;
				}
			}
		}
		if (reyR == -1) {
			return false;
		}

		for (int r = 0; r < 8; r++) {
			for (int c = 0; c < 8; c++) {
				char p = tablero[r][c];
				if (p == ' ') {
					continue;
				}
				if (esPiezaBlanca(p) == reyBlanco) {
					continue;
				}

				char tipo = tipoPieza(p);
				int dr = reyR - r;
				int dc = reyC - c;

				if (tipo == 'N' && Math.abs(dr) * Math.abs(dc) == 2) {
					return true;
				}
				if (tipo == 'K' && Math.abs(dr) <= 1 && Math.abs(dc) <= 1) {
					return true;
				}
				if (tipo == 'P') {
					int dirAtaca;
					if (esPiezaBlanca(p)) {
						dirAtaca = -1;
					} else {
						dirAtaca = 1;
					}
					if (Math.abs(dc) == 1 && dr == dirAtaca) {
						return true;
					}
				}
				if (tipo == 'R' || tipo == 'B' || tipo == 'Q') {
					boolean recta = (dr == 0 || dc == 0);
					boolean diagonal = (Math.abs(dr) == Math.abs(dc));
					boolean dirOk = false;

					if (tipo == 'R' && recta) {
						dirOk = true;
					}
					if (tipo == 'B' && diagonal) {
						dirOk = true;
					}
					if (tipo == 'Q' && (recta || diagonal)) {
						dirOk = true;
					}

					if (dirOk) {
						int pasoR = 0;
						if (dr > 0) {
							pasoR = 1;
						} else if (dr < 0) {
							pasoR = -1;
						}

						int pasoC = 0;
						if (dc > 0) {
							pasoC = 1;
						} else if (dc < 0) {
							pasoC = -1;
						}

						int cr = r + pasoR;
						int cc = c + pasoC;
						boolean libre = true;
						while (cr != reyR || cc != reyC) {
							if (tablero[cr][cc] != ' ') {
								libre = false;
								break;
							}
							cr += pasoR;
							cc += pasoC;
						}
						if (libre) {
							return true;
						}
					}
				}
			}
		}
		return false;
	}

	public static char[][] resetearTablero(char[][] tablero) {
		tablero[7][0] = '\u2656';
		tablero[7][1] = '\u2658';
		tablero[7][2] = '\u2657';
		tablero[7][3] = '\u2655';
		tablero[7][4] = '\u2654';
		tablero[7][5] = '\u2657';
		tablero[7][6] = '\u2658';
		tablero[7][7] = '\u2656';
		tablero[0][0] = '\u265C';
		tablero[0][1] = '\u265E';
		tablero[0][2] = '\u265D';
		tablero[0][3] = '\u265B';
		tablero[0][4] = '\u265A';
		tablero[0][5] = '\u265D';
		tablero[0][6] = '\u265E';
		tablero[0][7] = '\u265C';
		for (int i = 0; i < 8; i++) {
			tablero[6][i] = '\u2659';
		}
		for (int i = 0; i < 8; i++) {
			tablero[1][i] = '\u265F';
		}
		for (int i = 0; i < 8; i++) {
			for (int j = 0; j < 4; j++) {
				tablero[j + 2][i] = ' ';
			}
		}
		return tablero;
	}

	public static void imprimirTablero(char[][] tablero, int turno) {
		String FONDO_AMBAR = "\u001B[48;2;209;135;0m";
		String FONDO_MELOCOTON = "\u001B[48;2;249;174;99m";
		String BLANCO_SOBRE_AMBAR = "\u001B[97;48;2;209;135;0m";
		String BLANCO_SOBRE_MELOCOTON = "\u001B[97;48;2;249;174;99m";
		String NEGRO_SOBRE_AMBAR = "\u001B[30;48;2;209;135;0m";
		String NEGRO_SOBRE_MELOCOTON = "\u001B[30;48;2;249;174;99m";
		String NEGRO_SOBRE_BLANCO = "\u001B[30;47m";
		String BLANCO_SOBRE_ROJO = "\u001B[37;41m";
		String GRIS_OSCURO = "\u001B[37m";
		String RESET = "\u001B[0m";

		boolean enJaque = reyAtacado(tablero, turno == 0);
		char[] abecedario = {'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h'};
		int alternar = 0;

		if (turno == 0) {
			System.out.print("            " + NEGRO_SOBRE_BLANCO + "Turno de las blancas" + RESET);
		} else {
			System.out.print("            " + NEGRO_SOBRE_BLANCO + "Turno de las negras" + RESET);
		}
		if (enJaque) {
			System.out.print(" " + BLANCO_SOBRE_ROJO + "JAQUE" + RESET);
		}
		System.out.println("\n");

		for (int i = 0; i < tablero.length; i++) {
			for (int k = 0; k < 3; k++) {
				if (turno == 0) {
					if (k == 1) {
						System.out.print(GRIS_OSCURO + (8 - i) + " " + RESET);
					} else {
						System.out.print("  ");
					}
				} else {
					if (k == 1) {
						System.out.print(GRIS_OSCURO + (i + 1) + " " + RESET);
					} else {
						System.out.print("  ");
					}
				}
				for (int j = 0; j < tablero[0].length; j++) {
					if (k != 1) {
						if (alternar == 0) {
							System.out.print(FONDO_AMBAR + "     " + RESET);
							alternar = 1;
						} else {
							System.out.print(FONDO_MELOCOTON + "     " + RESET);
							alternar = 0;
						}
					} else {
						if (alternar == 0) {
							if (tablero[i][j] == ' ') {
								System.out.print(FONDO_AMBAR + "     " + RESET);
							} else {
								if (tablero[i][j] >= '\u2654' && tablero[i][j] <= '\u2659') {
									System.out.print(BLANCO_SOBRE_AMBAR + "  " + tablero[i][j] + "  " + RESET);
								} else {
									System.out.print(NEGRO_SOBRE_AMBAR + "  " + tablero[i][j] + "  " + RESET);
								}
							}
							alternar = 1;
						} else {
							if (tablero[i][j] == ' ') {
								System.out.print(FONDO_MELOCOTON + "     " + RESET);
							} else {
								if (tablero[i][j] >= '\u2654' && tablero[i][j] <= '\u2659') {
									System.out.print(BLANCO_SOBRE_MELOCOTON + "  " + tablero[i][j] + "  " + RESET);
								} else {
									System.out.print(NEGRO_SOBRE_MELOCOTON + "  " + tablero[i][j] + "  " + RESET);
								}
							}
							alternar = 0;
						}
					}
				}
				System.out.println();
			}
			if (alternar == 1) {
				alternar = 0;
			} else {
				alternar = 1;
			}
		}
		System.out.print("  ");
		if (turno == 0) {
			for (int i = 0; i < 8; i++) {
				System.out.print("  " + abecedario[i] + "  ");
			}
		} else {
			for (int i = 0; i < 8; i++) {
				System.out.print("  " + abecedario[7 - i] + "  ");
			}
		}
		System.out.println("\n");
		System.out.print("┌── ~/ajedrez\n└› ");
	}

	public static void debugtablero(char[][] tablero) {
		for (int i = 0; i < tablero.length; i++) {
			for (int j = 0; j < tablero[0].length; j++) {
				System.out.print(tablero[i][j]);
			}
			System.out.println();
		}
	}

	public static char[][] invertirTablero(char[][] tablero) {
		char[][] adevolver = new char[tablero.length][tablero[0].length];
		for (int i = 0; i < tablero.length; i++) {
			for (int j = 0; j < tablero[0].length; j++) {
				adevolver[i][j] = tablero[tablero.length - 1 - i][tablero[0].length - 1 - j];
			}
		}
		return adevolver;
	}

	public static void limpiarPantalla() {
		System.out.print("\033[H\033[2J");
		System.out.flush();
	}
}
