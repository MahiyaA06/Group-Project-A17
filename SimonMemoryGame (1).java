import swiftbot.*;
import java.util.Random;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

public class DoesMySwiftBotWork {
	static SwiftBotAPI swiftBot;
	// ANSI color codes
	static final String RESET = "\u001B[0m";
	static final String CYAN = "\u001B[36m";
	static final String YELLOW = "\u001B[33m";
	static final String GREEN = "\u001B[32m";
	static final String WHITE = "\u001B[37m";
	static final String BOLD = "\u001B[1m";
	static int score = 0;
	static int round = 0;
	static boolean userQuit = false;
	static final int MAX_SPEED_CM_PER_SEC = 30;
	static final Scanner console = new Scanner(System.in);

	public static void main(String[] args) throws InterruptedException {
		try {
			swiftBot = SwiftBotAPI.INSTANCE;
		} catch (Exception e) {
			/*
			 * Outputs a warning if I2C is disabled. This only needs to be turned on once by
			 * our staff. Let us know if this problem occurs!
			 */
			System.out.println("\nI2C disabled!");
			System.exit(5);
		}

		// --- HEADER (printed once) ---
		
		System.out.println("===============================");
		System.out.println("       SIMON MEMORY GAME!      ");
		System.out.println("===============================");
		System.out.println("");
		System.out.println("RULES OF THE GAME: ");
		System.out.println("");
		System.out.println("1) Repeat the order identically to the colours on the bot");
		System.out.println("2) You have 3 lives before GAME OVER");
		System.out.println("3) You will get the choice to continue or leave the game");
		System.out.println("");
		System.out.println("===============================");
		
		LoopsForRound();
		endGame();
	}

	static int[][] colours = { { 255, 0, 0 }, { 0, 0, 255 }, { 255, 255, 0 }, { 0, 255, 0 } };
	// 0 =red, 1 =blue, 2 =yellow, 3 =green

	static int[] button_Assignments = { 0, 1, 2, 3 };

	public static boolean showContinue_QuitScreen() {
		System.out.println("===============================");
		System.out.println("    CONTINUE OR QUIT GAME ?    ");
		System.out.println("===============================");
		System.out.println("                               ");
		System.out.println("          1 = Continue         ");
		System.out.println("          2 = Quit Game        ");
		System.out.println("                               ");
		System.out.println("===============================");
		while (true) {
			String ans = console.nextLine();
			if (ans.equals("1")) {
				return true;
			} else if (ans.equals("2")) {
				return false;
			}
			System.out.println("ERROR: Please enter a valid number.");
		}
	}
	

	static Random random = new Random();

	public static void LoopsForRound() throws InterruptedException {

		int lives = 3;
		String sequence = "";
		boolean addNewColour = true;


		System.out.println("Welcome to SwiftBot Simon!");
		System.out.println("A = Red, X = Blue, B = Yellow, Y = Green");
		System.out.println("You have " + lives + " lives.");

		try {
			while (lives > 0) {

				if (addNewColour) {
					int nextColour = random.nextInt(4);
					sequence = sequence + nextColour;
				}

				System.out.println("Watch the lights! Round " + sequence.length());
				Thread.sleep(1000);

				for (int i = 0; i < sequence.length(); i++) {
					int colour = sequence.charAt(i) - '0';
					flashColour(colour);
				}

				System.out.println("Enter the colours in order (A, X, B, Y). Spaces are optional:");
				String entered = console.nextLine().replaceAll("\\s+", "").toUpperCase();
				boolean correct = entered.length() == sequence.length();

				for (int i = 0; correct && i < sequence.length(); i++) {
					int expected = sequence.charAt(i) - '0';
					if (colourFromInput(entered.charAt(i)) != expected) {
						correct = false;
					}
				}
	
					if (correct) {
						System.out.println("Correct! Next round.");
						addNewColour = true;
						round += 1;
						score += 1;
						
						if (round % 5 == 0 && !showContinue_QuitScreen()) {
							userQuit = true;
							break;
						}
					} else {
						lives--;
						System.out.println("Wrong! Lives left: " + lives);
	
						if (lives > 0) {
							System.out.println("Try the same sequence again.");
							addNewColour = false;
						}
				}
				
				Thread.sleep(600);
			}

		} finally {
			swiftBot.disableUnderlights();
		}
	}

	static int colourFromInput(char input) {
		switch (input) {
		case 'A':
			return 0;
		case 'X':
			return 1;
		case 'B':
			return 2;
		case 'Y':
			return 3;
		default:
			return -1;
		}
	}

	static void flashColour(int colour) throws InterruptedException {

		int[] rgb;

		if (colour == 0) {
			rgb = new int[] { 255, 0, 0 };
		} else if (colour == 1) {
			rgb = new int[] { 0, 0, 255 };
		} else if (colour == 2) {
			rgb = new int[] { 255, 255, 0 };
		} else {
			rgb = new int[] { 0, 255, 0 };
		}

		swiftBot.fillUnderlights(rgb);
		Thread.sleep(700);
		swiftBot.disableUnderlights();
		Thread.sleep(350);
	}
	
	public static void GameOver() {
        System.out.println("===============================");
        System.out.println("            Game Over!         ");
        System.out.println("===============================");
        System.out.println("");
        System.out.println("You lost at round: " + round);
        System.out.println("Current Score: " + score);
        System.out.println("");
        System.out.println("===============================");
    }

	static void endGame() throws InterruptedException {
		if (userQuit) {
			System.out.println("See you again champ!");
			System.out.println("Last round: " + round);
			System.out.println("Last score: " + score);
		} else {
			GameOver();
		}

		if (score >= 5) {
			performCelebrationDive(score);
		}
	}

	static void performCelebrationDive(int userScore) throws InterruptedException {
		int speed = userScore < 5 ? 40 : userScore >= 10 ? 100 : userScore * 10;
		int armDurationMs = (int) ((30.0 / (MAX_SPEED_CM_PER_SEC * speed / 100.0)) * 1000);

		try {
			blinkRandomColours();
			swiftBot.startMove(speed, speed);
			Thread.sleep(armDurationMs);
			swiftBot.stopMove();

			swiftBot.startMove(60, -60);
			Thread.sleep(650);
			swiftBot.stopMove();

			swiftBot.startMove(speed, speed);
			Thread.sleep(armDurationMs);
			swiftBot.stopMove();
			blinkRandomColours();
		} finally {
			swiftBot.stopMove();
			swiftBot.disableUnderlights();
		}
	}

	static void blinkRandomColours() throws InterruptedException {
		List<int[]> colours = new ArrayList<>();
		colours.add(new int[] { 255, 0, 0 });
		colours.add(new int[] { 0, 255, 0 });
		colours.add(new int[] { 0, 0, 255 });
		colours.add(new int[] { 255, 255, 0 });
		Collections.shuffle(colours);

		for (int[] colour : colours) {
			swiftBot.fillUnderlights(colour);
			Thread.sleep(400);
			swiftBot.disableUnderlights();
			Thread.sleep(200);
		}
	}

}
