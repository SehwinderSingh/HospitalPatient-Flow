package test;

import eduni.distributions.ContinuousGenerator;
import eduni.distributions.Negexp;
import eduni.distributions.Normal;
import simu.framework.Engine;
import simu.framework.Trace;
import simu.framework.Trace.Level;
import simu.model.MyEngine;

public class Simulator {
	public static void main(String[] args) {
		Trace.setTraceLevel(Level.INFO);

		Engine m = new MyEngine();
		m.setSimulationTime(100);
		m.run();
	}
}
