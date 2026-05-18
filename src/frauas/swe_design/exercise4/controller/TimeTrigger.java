package frauas.swe_design.exercise4.controller;

public class TimeTrigger implements Runnable {
	private Controller controller;
	private long checkInterval; // in milliseconds
	private volatile boolean running;
	private Thread thread;

	public TimeTrigger(Controller controller, int checkIntervalInSeconds) {
		this.controller = controller;
		this.checkInterval = checkIntervalInSeconds * 1000L; // Convert to ms
		this.running = false;
	}

	public void start() {
		if (running) return;
		this.running = true;
		this.thread = new Thread(this, "TimeTrigger-Thread");
		this.thread.start();
		System.out.println(">>> TimeTrigger STARTED (Interval: " + (checkInterval / 1000) + "s)");
	}

	public void stop() {
		this.running = false;
		if (thread != null) {
			thread.interrupt();
		}
		System.out.println(">>> TimeTrigger STOPPED.");
	}

	public void trigger() {
		controller.runPeriodicChecks();
	}

	@Override
	public void run() {
		while (running) {
			try {
				trigger();
				Thread.sleep(checkInterval);
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
			}
		}
	}
}