import java.io.InputStream;
import java.util.Scanner;

public class Hex {

	byte[][] grid;
	int dpi, dpj, ipi, ipj = 0;

	public static void main (String args[]) {
		new Hex().run(args[0]);
	}

	public void run(String progFile) {

		String prog = "";
		int lineCount = 0;

		try {
			InputStream is = getClass().getResourceAsStream(progFile);
			Scanner scanner = new Scanner(is);

			// loop through search terms
			while (scanner.hasNextLine()) {
				prog += scanner.nextLine().replaceAll(" ","") + "\n";
				lineCount++;
			}

			scanner.close();
		} catch (Exception e) {
			System.out.println("Error reading input file");
			System.exit(1);
		}

		grid = new byte[lineCount][];
		int n = 0;

		for (String line : prog.split("\n")) {
			grid[n] = new byte[line.length()];
			for (int i = 0; i < grid[n].length; i++) {
				if (getByteFromHex(line.charAt(i)) == -1) {
					System.exit(1);
				}
				grid[n][i] = getByteFromHex(line.charAt(i));
			}
			n++;
		}

		evaluate();
	}

	public void evaluate() {
		dpi = dpj = ipi = ipj = 0;
		boolean running = true;

		while (running) {
			// default move distance
			int move = 2;

			//System.out.print(getHexFromByte(grid[ipi][ipj])+""+getHexFromByte(grid[ipi][ipj+1]));
			//System.out.println(" | "+grid[dpi][dpj]);

			// do instruction
			if (grid[ipi][ipj] < 2) {
				// noop except for program exit
				if (grid[ipi][ipj] == 0 && grid[ipi][ipj + 1] == 0) {
					System.out.println("\nProgram terminated.");
					System.exit(0);
				}
			} else if (grid[ipi][ipj] < 0xa) {
				moveDP(grid[ipi][ipj], grid[ipi][ipj + 1]);
			} else if (grid[ipi][ipj] == 0xa) {
				printChar(grid[ipi][ipj + 1]);
			} else if (grid[ipi][ipj] == 0xb) {
				addToDPValue(grid[ipi][ipj + 1]);
			} else if (grid[ipi][ipj] == 0xc) {
				setDPValue(grid[ipi][ipj + 1]);
			} else if (grid[ipi][ipj] == 0xd) {
				moveIP(grid[ipi][ipj + 1], grid[ipi][ipj + 2], grid[ipi][ipj + 3]);
				move = 4;
			} else if (grid[ipi][ipj] == 0xe) {
				//getDPValue(grid[ipi][ipj + 1]);
			} else if (grid[ipi][ipj] == 0xf) {
			}

			// move ip
			ipj += move;
			if (ipj >= grid[ipi].length) {
				ipj %= grid[ipi].length;
				ipi++;
				if (ipi >= grid.length) {
					System.out.println("\nProgram terminated");
					System.exit(0);
				}
			}
		}
	}

	private void moveIP(byte dir, byte ff, byte f) {
		if (dir == 7 || dir == 8 || dir == 9) { // north
			ipi -= ff * 0x10 + f;
			ipi %= grid.length;
			if (ipi < 0) {
				ipi += grid.length;
			}
		}
		if (dir == 3 || dir == 4 || dir == 5) { // south
			ipi += ff * 0x10 + f;
			ipi %= grid.length;
		}
		if (dir == 5 || dir == 6 || dir == 7) { // west
			ipj -= ff * 0x10 + f;
			ipj %= grid[ipi].length;
			if (ipj < 0) {
				ipj += grid[ipi].length;
			}
		}
		if (dir == 2 || dir == 3 || dir == 9) { // east
			ipj += ff * 0x10 + f;
			ipj %= grid[ipi].length;
		}
	}

	private byte getDPValue(int dir) {
		int i;
		int j;
		if (dir == 7 || dir == 8 || dir == 9) { // north
			i--;
			if (dpi - i < 0) {
				i = grid.length - 1;
			}
		}
		if (dir == 3 || dir == 4 || dir == 5) { // south
			i++;
			i %= grid.length;
		}
		if (dir == 5 || dir == 6 || dir == 7) { // west
			j--;
			if (dpj - j < 0) {
				j = grid[dpi].length - 1;
			}
		}
		if (dir == 2 || dir == 3 || dir == 9) { // east
			j++;
			j %= grid[dpi].length;
		}
		return grid[dpi][dpj];
	}

	private void setDPValue(byte b) {
		grid[dpi][dpj] = b;
	}

	private void addToDPValue(byte b) {
		grid[dpi][dpj] += b;
		grid[dpi][dpj] %= 0x10;
	}

	private void printChar(byte dir) {
		char c = (char)(grid[dpi][dpj] * 0x10);
		int i = 0;
		int j = 0;
		if (dir == 7 || dir == 8 || dir == 9) { // north
			i--;
			if (dpi - i < 0) {
				i = grid.length - 1;
			}
		}
		if (dir == 3 || dir == 4 || dir == 5) { // south
			i++;
			i %= grid.length;
		}
		if (dir == 5 || dir == 6 || dir == 7) { // west
			j--;
			if (dpj - j < 0) {
				j = grid[dpi].length - 1;
			}
		}
		if (dir == 2 || dir == 3 || dir == 9) { // east
			j++;
			j %= grid[dpi].length;
		}
		//System.out.println("  Print: ("+dpi+","+dpj+")-("+dpi + i+","+dpj + j+")");
		c += grid[dpi + i][dpj + j];
		System.out.print(c);
	}

	private void moveDP(byte dir, byte dist) {
		if (dir == 7 || dir == 8 || dir == 9) { // north
			dpi -= dist;
			dpi %= grid.length;
			if (dpi < 0) {
				dpi += grid.length;
			}
		}
		if (dir == 3 || dir == 4 || dir == 5) { // south
			dpi += dist;
			dpi %= grid.length;
		}
		if (dir == 5 || dir == 6 || dir == 7) { // west
			dpj -= dist;
			dpj %= grid[dpi].length;
			if (dpj < 0) {
				dpj += grid[dpi].length;
			}
		}
		if (dir == 2 || dir == 3 || dir == 9) { // east
			dpj += dist;
			dpj %= grid[dpi].length;
		}
	}

	public void printGrid() {
		for (int i = 0; i < grid.length; i++) {
			for (int j = 0; j < grid[i].length; j++) {
				System.out.print(getHexFromByte(grid[i][j]));
			}
			System.out.println();
		}
	}

	public char getHexFromByte(byte b) {
		if (b < 10) {
			return (char)(b + 0x30);
		}
		return (char)(b + 0x37);
	}

	public byte getByteFromHex(char c) {
		if (c >= 0x41 && c <= 0x5a) {
			return (byte)(c - 0x37);
		}
		if (c >= 0x61 && c <= 0x7a) {
			return (byte)(c - 0x57);
		}
		if (c >= 0x30 && c <= 0x39) {
			return (byte)(c - 0x30);
		}
		return -1;
	}
}

