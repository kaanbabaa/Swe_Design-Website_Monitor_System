package frauas.swe_design.exercise4.controller;

import frauas.swe_design.exercise4.model.*;
import frauas.swe_design.exercise4.notification.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class Controller {
	private Map<String, Subscription> subscriptions; //subID, subscription
	private Map<String, Set<String>> userSubscriptionKeys; // email, list of subIDs
	private Map<String, Website> websites;
	private Map<String, User> users;
	private int subCounter;
	
	public Controller() {
		this.subscriptions = new ConcurrentHashMap<>();
		this.userSubscriptionKeys = new ConcurrentHashMap<>();
		this.websites = new ConcurrentHashMap<>();
		this.users = new ConcurrentHashMap<>();
		this.subCounter = 1;
	}
	
	private User getUserOrThrow(String email) {
	    User user = this.users.get(email);
	    if (user == null) {
	        throw new IllegalArgumentException("User not found with email: " + email);
	    }
	    return user;
	}
	
	private List<Notifier> convertStringsToNotifiers(List<String> notifierTypes) {
		List<Notifier> notifiers = new ArrayList<>();
		
		for(String type : notifierTypes) {
			if (type.equalsIgnoreCase("Email")) {
				notifiers.add(new EmailNotifier());
			}
			// Add new notifiers with else if 
		}
		return notifiers;
	}
	
	public void runPeriodicChecks() {
		for(Subscription sub : subscriptions.values()) {
			if(sub.isTimeToCheck()) {
				if(sub.getWebsite().detectUpdate()) {
					String message = "Alert! The website " + sub.getWebsite().getURL() + " has changed!";
					sub.triggerNotification(message);
				}
			}
		}
	}
	
	public String registerUser(String name, String email, String phone) {
		if(this.users.containsKey(email)) { return "Error, A user with this email already exists (" + email + ")";}
		
		try {
			User newUser = new User(name, email, phone);
			this.users.put(email, newUser);
			this.userSubscriptionKeys.put(email, ConcurrentHashMap.newKeySet());
			return "SUCCESS";
		} catch(IllegalArgumentException e) {
			return e.getMessage();
		}
	}
	
	public Website getOrCreateWebsite(String url) {
		if(this.websites.containsKey(url)) {
			return this.websites.get(url);
		}
		Website newWebsite = new Website(url);
		this.websites.put(url, newWebsite);
		return newWebsite;
	}
	
	public String createSubscription(String email, String url, int freqInMin, List<String> notifierTypes) {
		try {
			User user = getUserOrThrow(email);
			Website website = getOrCreateWebsite(url);
			
			List<Notifier> actualNotifiers = convertStringsToNotifiers(notifierTypes);
			
			if(actualNotifiers.isEmpty()) { return "Error: At leas one notification method must be selected!";}
			
			String subID = "SUB-" + (subCounter++);
			Subscription newSub = new Subscription(subID, user, website, freqInMin, actualNotifiers); 
			
			subscriptions.put(subID, newSub);
			this.userSubscriptionKeys.get(email).add(subID);
			
			return "SUCCESS: Subscription added with ID: " + subID;
		} catch (IllegalArgumentException e) {
			return e.getMessage();
		}
	}
	
	public List<String[]> getUserSubscriptionsAsStrings(String email) {
	    List<String[]> userSubsAsStrings = new ArrayList<>();
	    
	    try {
	        getUserOrThrow(email); 
	        
	        Set<String> subIds = this.userSubscriptionKeys.get(email);
	        for (String id : subIds) {
	            Subscription sub = subscriptions.get(id);
	            
	            List<String> notifierNames = new ArrayList<>();
	            for(Notifier n : sub.getNotifiers()) {
	                notifierNames.add(n.getClass().getSimpleName().replace("Notifier", ""));
	            }
	            String notifsStr = notifierNames.isEmpty() ? "None" : String.join(", ", notifierNames);
	            
	            String[] rowData = new String[] {
	                sub.getSubID(),
	                sub.getWebsite().getURL(),
	                String.valueOf(sub.getFrequency()),
	                notifsStr
	            };
	            
	            userSubsAsStrings.add(rowData);
	        }
	        return userSubsAsStrings;

	    } catch (IllegalArgumentException e) {
	        return userSubsAsStrings; 
	    }
	}
	
	public String modifySubscription(String subID, int newFrequency, List<String> newNotifierTypes) {
		Subscription sub = subscriptions.get(subID);
		if(sub == null) { return "ERROR: Subscription doesnt exists(" + subID + ")";}
		
		try {
			sub.setFrequency(newFrequency);
			sub.changeNotifier(convertStringsToNotifiers(newNotifierTypes));
			return "SUCCESS: Subscription modified (" + subID + ")";
		} catch(IllegalArgumentException e) {
			return e.getMessage();
		}
	}
	
	public String cancelSubscription(String email, String subID) {
		try {
			getUserOrThrow(email);
			
			if(!subscriptions.containsKey(subID)) {
                return "Error: Subscription ID " + subID + " not found";
            }
			
			subscriptions.remove(subID);
			userSubscriptionKeys.get(email).remove(subID);
			
			return "SUCCESS: Subscription " + subID + " cancelled.";
		} catch(IllegalArgumentException e) {
			return e.getMessage();
		}
		
	}
}

