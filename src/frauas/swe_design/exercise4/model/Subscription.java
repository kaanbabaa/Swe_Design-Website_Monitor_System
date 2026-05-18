package frauas.swe_design.exercise4.model;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import frauas.swe_design.exercise4.notification.Notifier;

public class Subscription {
	private String subID;
	private int freqInMin;
	private LocalDateTime lastChecked;
	
	private User user;
	private Website website;
	private List<Notifier> notifiers;
	
	public Subscription(String subID, User user, Website website, int freqInMin, List<Notifier> notifiers) {
		this.subID = subID;
		this.user = user;
		this.website = website;
		setFrequency(freqInMin);
		this.notifiers = notifiers;
		this.lastChecked = LocalDateTime.now();
	}
	
	public boolean isTimeToCheck() {
		LocalDateTime now = LocalDateTime.now();
		long minutesPassed = ChronoUnit.MINUTES.between(lastChecked, now);
		
		if(minutesPassed >= freqInMin) {
			lastChecked = now;
			return true;
		}
		return false;
	}
	
	public void triggerNotification(String message) {
		for(Notifier notifier : this.notifiers) {
			notifier.notify(user, message);
		}
	}
	
	public void setFrequency(int freqInMin) {
		if(freqInMin <= 0) {
			throw new IllegalArgumentException("Error, Frequency must be greater than 0! (" + freqInMin + ")");
		}
		this.freqInMin = freqInMin;
	}
	
	public void changeNotifier(List<Notifier> newNotifiers) {
		if(newNotifiers == null || newNotifiers.isEmpty()) {
			throw new IllegalArgumentException("Error, Subscription must have at least one Notifier.");
		}
		this.notifiers = newNotifiers;
	}
	
	public String getSubID() {
		return subID;
	}
	public User getUser() {
		return user;
	}
	
	public Website getWebsite() {
		return website;
	}
	
	public int getFrequency() {
		return freqInMin;
	}
	
	public List<Notifier> getNotifiers() {
		return notifiers;
	}
}
