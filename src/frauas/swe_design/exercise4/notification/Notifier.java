package frauas.swe_design.exercise4.notification;

import frauas.swe_design.exercise4.model.User;

public interface Notifier {
	void notify(User user, String message);
}
