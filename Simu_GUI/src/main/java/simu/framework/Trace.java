package simu.framework;

/**
 * Prints messages from the simulation. Only messages that are important
 * enough (the same level or higher than the chosen level) are printed.
 */
public class Trace {

	/** How important a message is: information, warning or error */
	public enum Level {
		/** Normal information */
		INFO,
		/** Warning */
		WAR,
		/** Error */
		ERR
	}

	/** The lowest level that is printed */
	private static Level traceLevel;

	/**
	 * Sets the lowest level that is printed.
	 *
	 * @param lvl the lowest level to print
	 */
	public static void setTraceLevel(Level lvl){
		traceLevel = lvl;
	}

	/**
	 * Prints a message if its level is high enough.
	 *
	 * @param lvl level of the message
	 * @param txt the message
	 */
	public static void out(Level lvl, String txt){
		if (lvl.ordinal() >= traceLevel.ordinal()){
			System.out.println(txt);
		}
	}
}
